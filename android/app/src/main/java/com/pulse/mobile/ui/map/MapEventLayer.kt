package com.pulse.mobile.ui.map

import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent

enum class MapEventLayer {
    HAZARDS,
    CONFLICTS,
    HUMANITARIAN,
    OTHER;

    fun includes(type: EventType): Boolean = when (this) {
        HAZARDS -> type == EventType.EARTHQUAKE || type == EventType.FIRE
        CONFLICTS -> type == EventType.CONFLICT ||
            type == EventType.PROTEST ||
            type == EventType.POLITICAL
        HUMANITARIAN -> type == EventType.HUMANITARIAN
        OTHER -> type == EventType.ECONOMIC || type == EventType.OTHER
    }
}

internal fun List<PulseEvent>.filterByMapLayers(enabledLayers: Set<MapEventLayer>): List<PulseEvent> =
    filter { event -> enabledLayers.any { it.includes(event.type) } }
