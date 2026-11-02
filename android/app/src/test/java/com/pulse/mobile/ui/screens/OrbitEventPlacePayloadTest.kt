package com.pulse.mobile.ui.screens

import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import java.time.Instant
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrbitEventPlacePayloadTest {
    @Test
    fun sendsCountryWithoutRegionToTheGlobe() {
        val event = PulseEvent(
            id = 1,
            sourceEventId = "event-1",
            type = EventType.EARTHQUAKE,
            title = "Earthquake",
            description = "",
            latitude = 35.0,
            longitude = 33.0,
            country = "Cyprus",
            region = "Must not be shown",
            timestamp = Instant.EPOCH,
            severity = EventSeverity.HIGH,
            source = "USGS",
            sourceUrl = null
        )

        val script = createEventUpdateScript(listOf(event), "live")

        assertTrue(script.contains("Cyprus"))
        assertFalse(script.contains("Must not be shown"))
        assertFalse(script.contains("region"))
    }
}
