package com.pulse.mobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: Long,
    val sourceEventId: String,
    val type: String,
    val title: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val region: String,
    val timestamp: Long,
    val severity: String,
    val source: String,
    val sourceUrl: String?
) {
    fun toDomain() = PulseEvent(
        id = id,
        sourceEventId = sourceEventId,
        type = EventType.valueOf(type),
        title = title,
        description = description,
        latitude = latitude,
        longitude = longitude,
        country = country,
        region = region,
        timestamp = java.time.Instant.ofEpochMilli(timestamp),
        severity = EventSeverity.valueOf(severity),
        source = source,
        sourceUrl = sourceUrl
    )

    companion object {
        fun fromDomain(event: PulseEvent) = EventEntity(
            id = event.id,
            sourceEventId = event.sourceEventId,
            type = event.type.name,
            title = event.title,
            description = event.description,
            latitude = event.latitude,
            longitude = event.longitude,
            country = event.country,
            region = event.region,
            timestamp = event.timestamp.toEpochMilli(),
            severity = event.severity.name,
            source = event.source,
            sourceUrl = event.sourceUrl
        )
    }
}

@Entity(tableName = "event_cache_metadata")
data class EventCacheMetadata(
    @PrimaryKey val id: Int = 1,
    val refreshedAt: Long
)
