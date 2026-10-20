package com.pulse.mobile.ui.map

import com.pulse.mobile.domain.model.EventSeverity
import org.junit.Assert.assertEquals
import org.junit.Test

class MapEventStyleTest {
    @Test
    fun assignsConsistentSeverityColors() {
        assertEquals("#58C6A9", MapEventStyle.severityColor(EventSeverity.LOW))
        assertEquals("#E6B85C", MapEventStyle.severityColor(EventSeverity.MEDIUM))
        assertEquals("#F28A5C", MapEventStyle.severityColor(EventSeverity.HIGH))
        assertEquals("#F06464", MapEventStyle.severityColor(EventSeverity.CRITICAL))
    }
}
