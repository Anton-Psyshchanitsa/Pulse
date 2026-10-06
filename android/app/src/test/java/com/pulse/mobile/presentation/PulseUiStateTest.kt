package com.pulse.mobile.presentation

import com.pulse.mobile.domain.model.TimeRange
import org.junit.Assert.assertEquals
import org.junit.Test

class PulseUiStateTest {
    @Test
    fun defaultsToTheFullBackendFeedWindow() {
        assertEquals(TimeRange.WEEK, PulseUiState().timeRange)
    }
}
