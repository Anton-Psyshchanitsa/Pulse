package com.pulse.mobile.domain.usecase

import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterEventsTest {
    private val now = Instant.parse("2026-10-06T12:00:00Z")
    private val filterEvents = FilterEvents()
    private val events = listOf(
        event("eq-recent", EventType.EARTHQUAKE, "Earthquake in Japan", "Japan", now.minusSeconds(600)),
        event("fire-week", EventType.FIRE, "Wildfire detected", "Canada", now.minusSeconds(172_800)),
        event("conflict", EventType.CONFLICT, "Conflict report", "Ukraine", now.minusSeconds(3_600)),
        event("future", EventType.FIRE, "Future event", "Chile", now.plusSeconds(60))
    )

    @Test
    fun filtersByCategoryAndDayAndExcludesFutureEvents() {
        val result = filterEvents(
            events = events,
            category = EventCategory.HAZARDS,
            timeRange = TimeRange.DAY,
            query = "",
            now = now
        )

        assertEquals(listOf("eq-recent"), result.map(PulseEvent::sourceEventId))
    }

    @Test
    fun searchesCaseInsensitivelyAcrossLocationFields() {
        val result = filterEvents(
            events = events,
            category = EventCategory.ALL,
            timeRange = TimeRange.WEEK,
            query = "  JAPAN ",
            now = now
        )

        assertEquals(listOf("eq-recent"), result.map(PulseEvent::sourceEventId))
    }

    @Test
    fun searchesRegionAndSource() {
        val byRegion = filterEvents(
            events = events.map {
                if (it.sourceEventId == "eq-recent") it.copy(region = "Hokkaido") else it
            },
            category = EventCategory.ALL,
            timeRange = TimeRange.WEEK,
            query = "hokkaido",
            now = now
        )
        val bySource = filterEvents(
            events = events,
            category = EventCategory.ALL,
            timeRange = TimeRange.WEEK,
            query = "test",
            now = now
        )

        assertEquals(listOf("eq-recent"), byRegion.map(PulseEvent::sourceEventId))
        assertEquals(3, bySource.size)
    }

    @Test
    fun returnsMatchingEventsNewestFirst() {
        val result = filterEvents(
            events = events,
            category = EventCategory.ALL,
            timeRange = TimeRange.WEEK,
            query = "",
            now = now
        )

        assertEquals(
            listOf("eq-recent", "conflict", "fire-week"),
            result.map(PulseEvent::sourceEventId)
        )
        assertTrue(result.zipWithNext().all { (newer, older) -> newer.timestamp >= older.timestamp })
    }

    private fun event(
        id: String,
        type: EventType,
        title: String,
        country: String,
        timestamp: Instant
    ) = PulseEvent(
        id = id.hashCode().toLong(),
        sourceEventId = id,
        type = type,
        title = title,
        description = "",
        latitude = 0.0,
        longitude = 0.0,
        country = country,
        region = "",
        timestamp = timestamp,
        severity = EventSeverity.MEDIUM,
        source = "TEST",
        sourceUrl = null
    )
}
