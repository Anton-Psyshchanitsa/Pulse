package com.pulse.mobile.domain.model

import java.time.Instant

enum class EventType {
    CONFLICT,
    PROTEST,
    EARTHQUAKE,
    FIRE,
    POLITICAL,
    ECONOMIC,
    HUMANITARIAN,
    OTHER
}

enum class EventSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class EventCategory {
    ALL,
    HAZARDS,
    CONFLICTS,
    HUMANITARIAN
}

enum class TimeRange {
    DAY,
    WEEK,
    TWO_WEEKS,
    TWO_MONTHS
}

data class PulseEvent(
    val id: Long,
    val sourceEventId: String,
    val type: EventType,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val region: String,
    val timestamp: Instant,
    val severity: EventSeverity,
    val source: String,
    val sourceUrl: String?
)
