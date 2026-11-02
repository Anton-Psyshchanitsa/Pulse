package com.pulse.mobile.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflinePlaceResolverTest {
    private val resolver = OfflinePlaceResolver.fromGeoJson(
        """
        {
          "features": [
            {
              "properties": {"name": "Dateline Republic"},
              "geometry": {
                "type": "MultiLineString",
                "coordinates": [[
                  [179, -10], [-179, -10], [-179, 10], [179, 10], [179, -10]
                ]]
              }
            },
            {
              "properties": {"name": "Cyprus"},
              "geometry": {
                "type": "MultiLineString",
                "coordinates": [[
                  [32, 34], [34, 34], [34, 36], [32, 36], [32, 34]
                ]]
              }
            }
          ]
        }
        """.trimIndent(),
        """
        {
          "features": [
            {
              "properties": {"name": "Nicosia", "country": "Cyprus"},
              "geometry": {"type": "Point", "coordinates": [33.3823, 35.1856]}
            }
          ]
        }
        """.trimIndent()
    )

    @Test
    fun usesProvidedCountryBeforeCoordinateFallback() {
        assertEquals("Backend country", resolver.countryFor(35.0, 33.0, "Backend country"))
    }

    @Test
    fun resolvesCoordinatesInsideCountryBoundary() {
        assertEquals("Cyprus", resolver.countryFor(35.0, 33.0))
    }

    @Test
    fun resolvesCountryAcrossTheAntimeridian() {
        assertEquals("Dateline Republic", resolver.countryFor(0.0, 180.0))
    }

    @Test
    fun labelsUnmatchedCoordinatesAsInternationalWaters() {
        assertEquals(
            OfflinePlaceResolver.INTERNATIONAL_WATERS,
            resolver.countryFor(0.0, 0.0)
        )
    }

    @Test
    fun usesNearbyMajorCityAndCountryWhenAvailable() {
        assertEquals("Nicosia, Cyprus", resolver.displayPlace(35.19, 33.38))
    }

    @Test
    fun usesBoundaryCountryToMatchCityWhenFeedCountryNameDiffers() {
        assertEquals("Nicosia, Republic of Cyprus", resolver.displayPlace(35.19, 33.38, "Republic of Cyprus"))
    }

    @Test
    fun usesCountryWhenNoMajorCityIsNearby() {
        assertEquals("Cyprus", resolver.displayPlace(34.0, 32.0))
    }
}
