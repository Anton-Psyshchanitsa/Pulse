package com.pulse.mobile.ui.map

import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class MapEventLayerTest {
    @Test
    fun categorizesEveryEventTypeIntoAMapLayer() {
        assertEquals(
            listOf(MapEventLayer.CONFLICTS, MapEventLayer.CONFLICTS, MapEventLayer.HAZARDS,
                MapEventLayer.HAZARDS, MapEventLayer.CONFLICTS, MapEventLayer.OTHER,
                MapEventLayer.HUMANITARIAN, MapEventLayer.OTHER),
            EventType.entries.map { type -> MapEventLayer.entries.single { it.includes(type) } }
        )
    }

    @Test
    fun filtersMapEventsWithoutChangingSourceList() {
        val events = EventType.entries.mapIndexed { index, type -> event(index, type) }
        val visible = events.filterByMapLayers(setOf(MapEventLayer.HAZARDS, MapEventLayer.OTHER))

        assertEquals(
            listOf(EventType.EARTHQUAKE, EventType.FIRE, EventType.ECONOMIC, EventType.OTHER),
            visible.map(PulseEvent::type)
        )
        assertEquals(EventType.entries, events.map(PulseEvent::type))
    }

    private fun event(id: Int, type: EventType) = PulseEvent(
        id = id.toLong(),
        sourceEventId = "event-$id",
        type = type,
        title = "Event $id",
        description = "",
        latitude = 0.0,
        longitude = 0.0,
        country = "",
        region = "",
        timestamp = Instant.EPOCH,
        severity = EventSeverity.LOW,
        source = "test",
        sourceUrl = null
    )
}
