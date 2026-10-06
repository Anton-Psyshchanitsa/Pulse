package com.pulse.mobile.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface EventApi {
    @GET("api/events")
    suspend fun getEvents(
        @Query("hours") hours: Int = 168,
        @Query("types") types: String? = null,
        @Query("severity") severity: String? = null,
        @Query("q") query: String? = null
    ): List<EventDto>

    @GET("api/events/area")
    suspend fun getEventsInArea(
        @Query("minLat") minLatitude: Double,
        @Query("maxLat") maxLatitude: Double,
        @Query("minLon") minLongitude: Double,
        @Query("maxLon") maxLongitude: Double,
        @Query("hours") hours: Int = 168
    ): List<EventDto>
}
