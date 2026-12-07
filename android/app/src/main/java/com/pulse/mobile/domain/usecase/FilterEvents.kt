package com.pulse.mobile.domain.usecase

import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class FilterEvents {
    operator fun invoke(
        events: List<PulseEvent>,
        category: EventCategory,
        timeRange: TimeRange,
        query: String,
        now: Instant
    ): List<PulseEvent> {
        val cutoff = when (timeRange) {
            TimeRange.DAY -> now.minus(Duration.ofDays(1))
            TimeRange.WEEK -> now.minus(Duration.ofDays(7))
            TimeRange.TWO_WEEKS -> now.minus(Duration.ofDays(14))
            TimeRange.TWO_MONTHS -> now.atZone(ZoneOffset.UTC).minusMonths(2).toInstant()
        }
        val normalizedQuery = query.trim()

        return events.asSequence()
            .filter { it.timestamp >= cutoff && it.timestamp <= now }
            .filter { event -> category.matches(event.type) }
            .filter { event ->
                normalizedQuery.isEmpty() ||
                    event.title.contains(normalizedQuery, ignoreCase = true) ||
                    event.description.contains(normalizedQuery, ignoreCase = true) ||
                    event.country.contains(normalizedQuery, ignoreCase = true) ||
                    event.region.contains(normalizedQuery, ignoreCase = true) ||
                    event.source.contains(normalizedQuery, ignoreCase = true)
            }
            .sortedByDescending(PulseEvent::timestamp)
            .toList()
    }

    private fun EventCategory.matches(type: EventType): Boolean =
        when (this) {
            EventCategory.ALL -> true
            EventCategory.HAZARDS -> type == EventType.EARTHQUAKE || type == EventType.FIRE
            EventCategory.CONFLICTS ->
                type == EventType.CONFLICT || type == EventType.PROTEST || type == EventType.POLITICAL

            EventCategory.HUMANITARIAN -> type == EventType.HUMANITARIAN
        }
}
