package com.pulse.mobile.data.remote

import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import java.time.Instant

data class EventDto(
    val id: Long?,
    val sourceEventId: String?,
    val type: EventType?,
    val title: String?,
    val description: String?,
    val latitude: Double?,
    val longitude: Double?,
    val country: String?,
    val region: String?,
    val timestamp: Instant?,
    val severity: EventSeverity?,
    val source: String?,
    val sourceUrl: String?
) {
    fun toDomain(): PulseEvent {
        val eventId = requireNotNull(id) { "Event is missing its database id" }
        val eventType = requireNotNull(type) { "Event $eventId is missing its type" }
        val eventTitle = title?.takeIf(String::isNotBlank)
            ?: error("Event $eventId is missing its title")
        val eventLatitude = requireNotNull(latitude) { "Event $eventId is missing latitude" }
        val eventLongitude = requireNotNull(longitude) { "Event $eventId is missing longitude" }
        require(eventLatitude in -90.0..90.0) { "Event $eventId has invalid latitude" }
        require(eventLongitude in -180.0..180.0) { "Event $eventId has invalid longitude" }
        val eventTimestamp = requireNotNull(timestamp) { "Event $eventId is missing its timestamp" }
        val eventSeverity = requireNotNull(severity) { "Event $eventId is missing its severity" }
        return PulseEvent(
            id = eventId,
            sourceEventId = sourceEventId?.takeIf(String::isNotBlank) ?: eventId.toString(),
            type = eventType,
            title = eventTitle,
            description = description.orEmpty(),
            latitude = eventLatitude,
            longitude = eventLongitude,
            country = country.orEmpty(),
            region = region.orEmpty(),
            timestamp = eventTimestamp,
            severity = eventSeverity,
            source = source.orEmpty(),
            sourceUrl = sourceUrl
        )
    }
}
