package com.pulse.mobile.presentation

import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import java.time.Instant

data class PulseUiState(
    val events: List<PulseEvent> = emptyList(),
    val category: EventCategory = EventCategory.ALL,
    val timeRange: TimeRange = TimeRange.TWO_MONTHS,
    val query: String = "",
    val selectedEvent: PulseEvent? = null,
    val isRefreshing: Boolean = true,
    val hasLoaded: Boolean = false,
    val isStale: Boolean = false,
    val error: Boolean = false,
    val lastUpdated: Instant? = null
)
