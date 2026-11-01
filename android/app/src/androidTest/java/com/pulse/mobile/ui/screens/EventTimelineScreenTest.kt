package com.pulse.mobile.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EventTimelineScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tappingEventCardSelectsThatEvent() {
        var selected: PulseEvent? = null
        val event = sampleEvent()

        composeRule.setContent {
            MaterialTheme {
                EventTimelineScreen(
                    events = listOf(event),
                    category = EventCategory.ALL,
                    timeRange = TimeRange.WEEK,
                    query = "",
                    onCategorySelected = {},
                    onTimeRangeSelected = {},
                    onQueryChanged = {},
                    onEventSelected = { selected = it }
                )
            }
        }

        composeRule.onNodeWithText(event.title).assertIsDisplayed().performClick()
        composeRule.runOnIdle { assertEquals(event, selected) }
    }

    @Test
    fun emptyTimelineShowsEmptyState() {
        composeRule.setContent {
            MaterialTheme {
                EventTimelineScreen(
                    events = emptyList(),
                    category = EventCategory.ALL,
                    timeRange = TimeRange.WEEK,
                    query = "",
                    onCategorySelected = {},
                    onTimeRangeSelected = {},
                    onQueryChanged = {},
                    onEventSelected = {}
                )
            }
        }

        composeRule.onNodeWithText(
            InstrumentationRegistry.getInstrumentation().targetContext
                .getString(R.string.timeline_empty)
        ).assertIsDisplayed()
    }

    @Test
    fun searchInputUpdatesSharedQuery() {
        var query by mutableStateOf("")
        composeRule.setContent {
            MaterialTheme {
                EventTimelineScreen(
                    events = listOf(sampleEvent()),
                    category = EventCategory.ALL,
                    timeRange = TimeRange.WEEK,
                    query = query,
                    onCategorySelected = {},
                    onTimeRangeSelected = {},
                    onQueryChanged = { query = it },
                    onEventSelected = {}
                )
            }
        }

        val searchLabel = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.search_events)
        composeRule.onNodeWithContentDescription(searchLabel).performClick()
        composeRule.onNodeWithText(
            InstrumentationRegistry.getInstrumentation().targetContext
                .getString(R.string.search_placeholder)
        ).performTextInput("Japan")
        composeRule.runOnIdle { assertEquals("Japan", query) }
    }

    @Test
    fun eventDetailsShowSelectedEvent() {
        val event = sampleEvent()
        composeRule.setContent {
            MaterialTheme {
                EventDetailsSheet(event)
            }
        }

        composeRule.onNodeWithText(event.title).assertIsDisplayed()
        composeRule.onNodeWithText(event.description).assertIsDisplayed()
    }

    private fun sampleEvent() = PulseEvent(
        id = 1,
        sourceEventId = "test-event-1",
        type = EventType.EARTHQUAKE,
        title = "Test earthquake",
        description = "Test details",
        latitude = 35.0,
        longitude = 139.0,
        country = "Japan",
        region = "Tokyo",
        timestamp = Instant.now(),
        severity = EventSeverity.HIGH,
        source = "Test source",
        sourceUrl = null
    )
}
