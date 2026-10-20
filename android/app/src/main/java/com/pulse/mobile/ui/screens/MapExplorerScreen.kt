package com.pulse.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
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
import com.pulse.mobile.ui.map.MapEventLayer
import com.pulse.mobile.ui.map.MapLayerControls
import com.pulse.mobile.ui.map.MapSeverityLegend
import com.pulse.mobile.ui.map.PulseMapView
import com.pulse.mobile.ui.map.filterByMapLayers

@Composable
fun MapExplorerScreen(
    events: List<PulseEvent>,
    category: EventCategory,
    timeRange: TimeRange,
    query: String,
    onCategorySelected: (EventCategory) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
    onQueryChanged: (String) -> Unit,
    onEventSelected: (PulseEvent) -> Unit
) {
    var searchVisible by remember { mutableStateOf(false) }
    var enabledMapLayers by remember { mutableStateOf(MapEventLayer.entries.toSet()) }
    val mapEvents = remember(events, enabledMapLayers) {
        events.filterByMapLayers(enabledMapLayers)
    }
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseHeader(onSearchClick = {
            if (searchVisible || query.isNotBlank()) {
                onQueryChanged("")
                searchVisible = false
            } else {
                searchVisible = true
            }
        })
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.global_situation),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.live_data_notice),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = pluralStringResource(R.plurals.events_count, events.size, events.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            PulseMapView(
                events = mapEvents,
                onEventSelected = onEventSelected,
                modifier = Modifier.fillMaxSize()
            )
            MapSeverityLegend(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 52.dp)
            )
            TextButton(
                onClick = {
                    uriHandler.openUri("https://www.openstreetmap.org/copyright")
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(stringResource(R.string.map_attribution))
            }
            MapLayerControls(
                enabledLayers = enabledMapLayers,
                onLayerToggled = { layer ->
                    enabledMapLayers = if (layer in enabledMapLayers) {
                        enabledMapLayers - layer
                    } else {
                        enabledMapLayers + layer
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 46.dp, end = 8.dp)
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(100.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(7.dp)
                            .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = stringResource(R.string.map_live_label),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            mapEvents.firstOrNull()?.let { event ->
                EventCard(
                    event = event,
                    onClick = { onEventSelected(event) },
                    compact = true,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                )
            }
            if (mapEvents.isEmpty()) {
                Surface(
                    modifier = Modifier.align(Alignment.Center),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = stringResource(
                            if (events.isEmpty()) {
                                R.string.no_events_match
                            } else {
                                R.string.map_no_events_in_layers
                            }
                        ),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
