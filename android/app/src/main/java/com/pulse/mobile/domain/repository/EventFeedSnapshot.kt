package com.pulse.mobile.domain.repository

import com.pulse.mobile.domain.model.PulseEvent
import java.time.Instant

data class EventFeedSnapshot(
    val events: List<PulseEvent>,
    val refreshedAt: Instant?
)

sealed interface EventRefreshResult {
    data object Success : EventRefreshResult
    data object Failure : EventRefreshResult
}
