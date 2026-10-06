package com.pulse.mobile.data

import com.google.gson.GsonBuilder
import com.pulse.mobile.data.remote.EventDto
import com.pulse.mobile.data.remote.InstantTypeAdapter
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventDtoTest {
    private val gson = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, InstantTypeAdapter())
        .create()

    @Test
    fun readsAndWritesTheBackendEventDtoFields() {
        val json = """
            {
              "id": 42,
              "sourceEventId": "usgs-abc",
              "type": "EARTHQUAKE",
              "title": "Earthquake",
              "description": "Reported event",
              "latitude": 35.1,
              "longitude": 33.2,
              "country": "Cyprus",
              "region": "Eastern Mediterranean",
              "timestamp": "2026-10-06T16:30:00.123Z",
              "severity": "HIGH",
              "source": "USGS",
              "sourceUrl": "https://example.test/event"
            }
        """.trimIndent()

        val dto = gson.fromJson(json, EventDto::class.java)
        val event = dto.toDomain()
        val serialized = gson.toJson(dto)

        assertNotNull(event)
        assertEquals(42L, event.id)
        assertEquals(EventType.EARTHQUAKE, event.type)
        assertEquals(EventSeverity.HIGH, event.severity)
        assertEquals(Instant.parse("2026-10-06T16:30:00.123Z"), event.timestamp)
        listOf(
            "sourceEventId", "type", "title", "description", "latitude", "longitude",
            "country", "region", "timestamp", "severity", "source", "sourceUrl"
        ).forEach { assertTrue(serialized.contains("\"$it\"")) }
    }

    @Test
    fun rejectsRecordsMissingFieldsRequiredByTheMapAndTimeline() {
        val dto = EventDto(
            id = 9,
            sourceEventId = null,
            type = null,
            title = "Missing type",
            description = null,
            latitude = 10.0,
            longitude = 20.0,
            country = null,
            region = null,
            timestamp = Instant.EPOCH,
            severity = EventSeverity.LOW,
            source = null,
            sourceUrl = null
        )

        val exception = org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            dto.toDomain()
        }
        assertTrue(exception.message.orEmpty().contains("missing its type"))
    }

    @Test
    fun rejectsCoordinatesOutsideWorldBounds() {
        val dto = EventDto(
            id = 10,
            sourceEventId = "invalid-coordinate",
            type = EventType.FIRE,
            title = "Invalid",
            description = null,
            latitude = 120.0,
            longitude = 20.0,
            country = null,
            region = null,
            timestamp = Instant.EPOCH,
            severity = EventSeverity.LOW,
            source = null,
            sourceUrl = null
        )

        val exception = org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            dto.toDomain()
        }
        assertTrue(exception.message.orEmpty().contains("invalid latitude"))
    }
}
