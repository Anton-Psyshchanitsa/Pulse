package com.pulse.mobile.data

import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.repository.EventRepository
import java.time.Instant
import java.time.temporal.ChronoUnit

class DemoEventRepository : EventRepository {
    private val now: Instant
        get() = Instant.now()

    override fun getEvents(): List<PulseEvent> {
        val reference = now
        return listOf(
            PulseEvent(
                id = 1,
                sourceEventId = "demo-usgs-001",
                type = EventType.EARTHQUAKE,
                title = "Earthquake · M 5.8",
                description = "Moderate earthquake reported near the eastern Mediterranean.",
                latitude = 35.18,
                longitude = 33.42,
                country = "Cyprus",
                region = "Eastern Mediterranean",
                timestamp = reference.minus(18, ChronoUnit.MINUTES),
                severity = EventSeverity.HIGH,
                source = "USGS",
                sourceUrl = null
            ),
            PulseEvent(
                id = 2,
                sourceEventId = "demo-gdacs-001",
                type = EventType.CONFLICT,
                title = "Security incident reported",
                description = "A developing security event is being monitored by humanitarian services.",
                latitude = 48.38,
                longitude = 35.04,
                country = "Ukraine",
                region = "Dnipro region",
                timestamp = reference.minus(42, ChronoUnit.MINUTES),
                severity = EventSeverity.CRITICAL,
                source = "GDACS",
                sourceUrl = null
            ),
            PulseEvent(
                id = 3,
                sourceEventId = "demo-firms-001",
                type = EventType.FIRE,
                title = "Thermal anomaly detected",
                description = "Satellite detection requires confirmation from local authorities.",
                latitude = -33.87,
                longitude = 151.21,
                country = "Australia",
                region = "New South Wales",
                timestamp = reference.minus(2, ChronoUnit.HOURS),
                severity = EventSeverity.MEDIUM,
                source = "NASA FIRMS",
                sourceUrl = null
            ),
            PulseEvent(
                id = 4,
                sourceEventId = "demo-eonet-001",
                type = EventType.HUMANITARIAN,
                title = "Severe weather alert",
                description = "An active weather hazard is affecting coastal communities.",
                latitude = 14.60,
                longitude = 120.98,
                country = "Philippines",
                region = "Manila",
                timestamp = reference.minus(5, ChronoUnit.HOURS),
                severity = EventSeverity.HIGH,
                source = "NASA EONET",
                sourceUrl = null
            ),
            PulseEvent(
                id = 5,
                sourceEventId = "demo-usgs-002",
                type = EventType.EARTHQUAKE,
                title = "Earthquake · M 4.6",
                description = "Light earthquake detected in the Pacific region.",
                latitude = 35.68,
                longitude = 139.69,
                country = "Japan",
                region = "Tokyo",
                timestamp = reference.minus(9, ChronoUnit.HOURS),
                severity = EventSeverity.LOW,
                source = "USGS",
                sourceUrl = null
            ),
            PulseEvent(
                id = 6,
                sourceEventId = "demo-gdacs-002",
                type = EventType.HUMANITARIAN,
                title = "Flood impact update",
                description = "Response teams are assessing the impact of regional flooding.",
                latitude = 23.81,
                longitude = 90.41,
                country = "Bangladesh",
                region = "Dhaka",
                timestamp = reference.minus(2, ChronoUnit.DAYS),
                severity = EventSeverity.MEDIUM,
                source = "GDACS",
                sourceUrl = null
            )
        )
    }
}
