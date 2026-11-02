package com.pulse.mobile.domain.model

import android.content.res.AssetManager
import com.google.gson.JsonParser

class OfflinePlaceResolver private constructor(
    private val countries: List<Country>,
    private val cities: List<City>
) {
    fun countryFor(latitude: Double, longitude: Double, preferredCountry: String = ""): String {
        preferredCountry.trim().takeIf(String::isNotEmpty)?.let { return it }
        return countryAt(latitude, longitude)
    }

    fun displayPlace(latitude: Double, longitude: Double, preferredCountry: String = ""): String {
        val providedCountry = preferredCountry.trim()
        val country = providedCountry.ifEmpty { countryAt(latitude, longitude) }
        if (country == INTERNATIONAL_WATERS) return country
        nearestCity(latitude, longitude, country)?.let { return "${it.name}, $country" }
        if (providedCountry.isNotEmpty()) {
            val boundaryCountry = countryAt(latitude, longitude)
            if (boundaryCountry != country) {
                nearestCity(latitude, longitude, boundaryCountry)
                    ?.let { return "${it.name}, $country" }
            }
        }
        return country
    }

    private fun nearestCity(latitude: Double, longitude: Double, country: String): City? =
        cities.asSequence()
            .filter { it.country.equals(country, ignoreCase = true) }
            .map { it to distanceKm(latitude, longitude, it.latitude, it.longitude) }
            .filter { (_, distance) -> distance <= MAX_CITY_DISTANCE_KM }
            .minByOrNull { (_, distance) -> distance }
            ?.first

    private fun countryAt(latitude: Double, longitude: Double): String =
        countries.firstOrNull { shape ->
            shape.rings.any { ring -> contains(ring, latitude, longitude) }
        }?.name
            ?: INTERNATIONAL_WATERS

    private data class Country(val name: String, val rings: List<List<Coordinate>>)
    private data class Coordinate(val longitude: Double, val latitude: Double)
    private data class City(
        val name: String,
        val country: String,
        val latitude: Double,
        val longitude: Double
    )

    companion object {
        const val INTERNATIONAL_WATERS = "International waters"

        fun fromAssets(assets: AssetManager): OfflinePlaceResolver {
            val countryGeoJson =
                assets.open(COUNTRY_BOUNDARIES_ASSET).bufferedReader().use { it.readText() }
            val cityGeoJson =
                assets.open(MAJOR_CITIES_ASSET).bufferedReader().use { it.readText() }
            return fromGeoJson(countryGeoJson, cityGeoJson)
        }

        internal fun fromGeoJson(
            countryGeoJson: String,
            cityGeoJson: String = """{"features":[]}"""
        ): OfflinePlaceResolver {
            val countries = parseCountries(countryGeoJson)
            val cities = JsonParser.parseString(cityGeoJson).asJsonObject
                .getAsJsonArray("features").mapNotNull { featureElement ->
                    val feature = featureElement.asJsonObject
                    val properties = feature.getAsJsonObject("properties") ?: return@mapNotNull null
                    val name = properties.get("name")?.asString?.takeIf(String::isNotBlank)
                        ?: return@mapNotNull null
                    val country = properties.get("country")?.asString?.takeIf(String::isNotBlank)
                        ?: return@mapNotNull null
                    val coordinates = feature.getAsJsonObject("geometry")
                        ?.getAsJsonArray("coordinates") ?: return@mapNotNull null
                    if (coordinates.size() < 2) return@mapNotNull null
                    City(name, country, coordinates[1].asDouble, coordinates[0].asDouble)
                }
            return OfflinePlaceResolver(countries, cities)
        }

        private fun parseCountries(countryGeoJson: String): List<Country> {
            val features = JsonParser.parseString(countryGeoJson)
                .asJsonObject.getAsJsonArray("features")
            return features.mapNotNull { featureElement ->
                val feature = featureElement.asJsonObject
                val name = feature.getAsJsonObject("properties")
                    ?.get("name")?.asString?.takeIf(String::isNotBlank) ?: return@mapNotNull null
                val geometry = feature.getAsJsonObject("geometry") ?: return@mapNotNull null
                if (geometry.get("type")?.asString != "MultiLineString") return@mapNotNull null
                val lines = geometry.getAsJsonArray("coordinates") ?: return@mapNotNull null
                val rings = lines.mapNotNull { lineElement ->
                    val points = lineElement.asJsonArray.mapNotNull { pointElement ->
                        val point = pointElement.asJsonArray
                        if (point.size() < 2) null else Coordinate(
                            longitude = point[0].asDouble,
                            latitude = point[1].asDouble
                        )
                    }
                    points.takeIf { it.size >= 4 }
                }
                Country(name, rings).takeIf { it.rings.isNotEmpty() }
            }
        }

        private fun distanceKm(
            latitudeA: Double,
            longitudeA: Double,
            latitudeB: Double,
            longitudeB: Double
        ): Double {
            val latA = Math.toRadians(latitudeA)
            val latB = Math.toRadians(latitudeB)
            val deltaLat = latB - latA
            val deltaLon = Math.toRadians(longitudeB - longitudeA)
            val haversine = kotlin.math.sin(deltaLat / 2).let { it * it } +
                kotlin.math.cos(latA) * kotlin.math.cos(latB) *
                kotlin.math.sin(deltaLon / 2).let { it * it }
            return EARTH_RADIUS_KM * 2 * kotlin.math.asin(kotlin.math.sqrt(haversine.coerceIn(0.0, 1.0)))
        }

        private fun contains(
            ring: List<Coordinate>,
            latitude: Double,
            longitude: Double
        ): Boolean {
            val queryLongitude = normalizeLongitude(longitude)
            val unwrappedLongitudes = DoubleArray(ring.size)
            unwrappedLongitudes[0] = normalizeLongitude(ring[0].longitude)
            for (index in 1 until ring.size) {
                unwrappedLongitudes[index] = unwrappedLongitudes[index - 1] +
                    normalizeLongitude(ring[index].longitude - unwrappedLongitudes[index - 1])
            }
            val ringCenter = unwrappedLongitudes.average()
            val unwrappedQueryLongitude = queryLongitude +
                360.0 * kotlin.math.round((ringCenter - queryLongitude) / 360.0)
            var inside = false
            for (index in ring.indices) {
                val a = ring[index]
                val b = ring[(index + 1) % ring.size]
                val ax = unwrappedLongitudes[index]
                val bx = if (index == ring.lastIndex && ring.first().longitude == b.longitude) {
                    unwrappedLongitudes.first()
                } else {
                    unwrappedLongitudes[(index + 1) % ring.size]
                }
                if (isOnSegment(unwrappedQueryLongitude, latitude, ax, a.latitude, bx, b.latitude)) {
                    return true
                }
                if ((a.latitude > latitude) != (b.latitude > latitude) &&
                    unwrappedQueryLongitude < (bx - ax) * (latitude - a.latitude) /
                    (b.latitude - a.latitude) + ax
                ) {
                    inside = !inside
                }
            }
            return inside
        }

        private fun isOnSegment(
            x: Double,
            y: Double,
            ax: Double,
            ay: Double,
            bx: Double,
            by: Double
        ): Boolean {
            val cross = (x - ax) * (by - ay) - (y - ay) * (bx - ax)
            if (kotlin.math.abs(cross) > BOUNDARY_EPSILON) return false
            return x in minOf(ax, bx) - BOUNDARY_EPSILON..maxOf(ax, bx) + BOUNDARY_EPSILON &&
                y in minOf(ay, by) - BOUNDARY_EPSILON..maxOf(ay, by) + BOUNDARY_EPSILON
        }

        private fun normalizeLongitude(longitude: Double): Double =
            ((longitude + 540.0) % 360.0) - 180.0

        private const val BOUNDARY_EPSILON = 1e-8
        private const val EARTH_RADIUS_KM = 6371.0
        private const val MAX_CITY_DISTANCE_KM = 50.0
        private const val COUNTRY_BOUNDARIES_ASSET =
            "orbit/data/natural_earth_country_boundaries.geojson"
        private const val MAJOR_CITIES_ASSET = "orbit/data/natural_earth_major_cities.geojson"
    }
}
