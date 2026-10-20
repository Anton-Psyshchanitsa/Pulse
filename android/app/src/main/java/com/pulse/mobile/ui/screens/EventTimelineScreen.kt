package com.pulse.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import com.pulse.mobile.ui.components.EventCard
import com.pulse.mobile.ui.components.EventFilterControls
import com.pulse.mobile.ui.components.PulseHeader

@Composable
fun EventTimelineScreen(
    events: List<PulseEvent>,
    category: EventCategory,
    timeRange: TimeRange,
    query: String,
    onCategorySelected: (EventCategory) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
    onQueryChanged: (String) -> Unit,
    onEventSelected: (PulseEvent) -> Unit
) {
    var searchVisible by remember(query.isNotBlank()) { mutableStateOf(query.isNotBlank()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp)
    ) {
        PulseHeader(onSearchClick = {
            if (searchVisible || query.isNotBlank()) {
                onQueryChanged("")
                searchVisible = false
            } else {
                searchVisible = true
            }
        })
        Text(
            text = stringResource(R.string.timeline_title),
            modifier = Modifier.padding(top = 24.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.timeline_subtitle),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        EventFilterControls(
            category = category,
            timeRange = timeRange,
            query = query,
            searchVisible = searchVisible,
            onCategorySelected = onCategorySelected,
            onTimeRangeSelected = onTimeRangeSelected,
            onQueryChanged = onQueryChanged,
            onSearchVisibilityChanged = { searchVisible = it }
        )
        if (events.isEmpty()) {
            Text(
                text = stringResource(R.string.timeline_empty),
                modifier = Modifier.padding(top = 28.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(events, key = PulseEvent::sourceEventId) { event ->
                    EventCard(
                        event = event,
                        onClick = { onEventSelected(event) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
