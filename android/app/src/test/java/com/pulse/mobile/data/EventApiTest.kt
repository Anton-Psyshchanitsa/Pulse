package com.pulse.mobile.data

import com.pulse.mobile.data.remote.PulseNetwork
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

class EventApiTest {
    @Test
    fun usesTheBackendEventsAndAreaQueryParameters() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("[]"))
            server.enqueue(MockResponse().setBody("[]"))
            val api = PulseNetwork.createApi(server.url("/").toString())

            api.getEvents(hours = 48, types = "EARTHQUAKE,FIRE", severity = "HIGH", query = "quake")
            val eventsRequest = server.takeRequest()

            assertEquals("/api/events", eventsRequest.requestUrl?.encodedPath)
            assertEquals("48", eventsRequest.requestUrl?.queryParameter("hours"))
            assertEquals("EARTHQUAKE,FIRE", eventsRequest.requestUrl?.queryParameter("types"))
            assertEquals("HIGH", eventsRequest.requestUrl?.queryParameter("severity"))
            assertEquals("quake", eventsRequest.requestUrl?.queryParameter("q"))

            api.getEventsInArea(
                minLatitude = -10.0,
                maxLatitude = 20.0,
                minLongitude = 30.0,
                maxLongitude = 40.0,
                hours = 72
            )
            val areaRequest = server.takeRequest()

            assertEquals("/api/events/area", areaRequest.requestUrl?.encodedPath)
            assertEquals("-10.0", areaRequest.requestUrl?.queryParameter("minLat"))
            assertEquals("20.0", areaRequest.requestUrl?.queryParameter("maxLat"))
            assertEquals("30.0", areaRequest.requestUrl?.queryParameter("minLon"))
            assertEquals("40.0", areaRequest.requestUrl?.queryParameter("maxLon"))
            assertEquals("72", areaRequest.requestUrl?.queryParameter("hours"))
        }
    }
}
