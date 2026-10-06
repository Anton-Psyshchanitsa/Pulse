package com.pulse.mobile.presentation

import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange

data class PulseUiState(
    val events: List<PulseEvent> = emptyList(),
    val category: EventCategory = EventCategory.ALL,
    val timeRange: TimeRange = TimeRange.DAY,
    val query: String = "",
    val selectedEvent: PulseEvent? = null
)
