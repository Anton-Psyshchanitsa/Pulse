package com.pulse.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.domain.model.TimeRange
import com.pulse.mobile.ui.components.EventFilterControls
import com.pulse.mobile.ui.map.MapEventLayer
import com.pulse.mobile.ui.map.MapLayerControls
import com.pulse.mobile.ui.map.MapSeverityLegend
import com.pulse.mobile.ui.map.PulseMapView
import com.pulse.mobile.ui.map.filterByMapLayers
import java.time.Duration
import java.time.Instant

private val OrbitGold = Color(0xFFFFCF2A)
private val OrbitText = Color(0xFFF4EAD6)
private val OrbitMuted = Color(0xFFB8B8C2)
private val OrbitPanel = Color(0xD90A0C18)
private val OrbitBorder = Color(0x38FFD9A0)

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
    val summary = remember(events) {
        val since = Instant.now().minus(Duration.ofHours(24))
        EventSummary(
            total = events.size,
            lastDay = events.count { !it.timestamp.isBefore(since) },
            critical = events.count { it.severity == EventSeverity.CRITICAL }
        )
    }
    val feedEvents = remember(events) {
        events.sortedWith(
            compareByDescending<PulseEvent> { it.severity.ordinal }
                .thenByDescending { it.timestamp }
        ).take(6)
    }
    val uriHandler = LocalUriHandler.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050711))
    ) {
        val compact = maxHeight < 560.dp
        PulseMapView(
            events = mapEvents,
            onEventSelected = onEventSelected,
            modifier = Modifier.fillMaxSize()
        )
        if (mapEvents.isEmpty()) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(14.dp),
                color = OrbitPanel,
                border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
            ) {
                Text(
                    text = stringResource(
                        if (events.isEmpty()) R.string.no_events_match
                        else R.string.map_no_events_in_layers
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    color = OrbitText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = if (compact) 6.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)
        ) {
            OrbitHeader(
                searchVisible = searchVisible,
                query = query,
                onSearchClick = {
                    if (searchVisible || query.isNotBlank()) {
                        onQueryChanged("")
                        searchVisible = false
                    } else {
                        searchVisible = true
                    }
                }
            )

            if (!compact) {
                OrbitStats(summary)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = OrbitPanel,
                border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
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
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MapSeverityLegend()
                Spacer(Modifier.weight(1f))
                MapLayerControls(
                    enabledLayers = enabledMapLayers,
                    onLayerToggled = { layer ->
                        enabledMapLayers = if (layer in enabledMapLayers) {
                            enabledMapLayers - layer
                        } else {
                            enabledMapLayers + layer
                        }
                    }
                )
            }
            androidx.compose.material3.TextButton(
                modifier = Modifier.align(Alignment.End),
                onClick = { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
            ) {
                Text(
                    text = stringResource(R.string.map_attribution),
                    color = OrbitText,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.weight(1f))

            if (feedEvents.isNotEmpty()) {
                OrbitEventFeed(
                    events = feedEvents,
                    total = events.size,
                    onEventSelected = onEventSelected,
                    compact = compact
                )
            }
        }
    }
}

@Composable
private fun OrbitHeader(
    searchVisible: Boolean,
    query: String,
    onSearchClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = OrbitPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
    ) {
        Row(
            modifier = Modifier.padding(start = 11.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFFF6C2), Color(0xFFFFB52A), Color(0xFF1E488F))
                            ),
                            CircleShape
                        )
                )
                Column {
                    Text(
                        text = stringResource(R.string.orbit_brand),
                        color = OrbitGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )
                    Text(
                        text = stringResource(R.string.orbit_subtitle),
                        color = OrbitMuted,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.6.sp
                    )
                }
            }
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(
                        if (searchVisible || query.isNotBlank()) {
                            R.string.close_search
                        } else {
                            R.string.search_events
                        }
                    ),
                    tint = OrbitText
                )
            }
        }
    }
}

@Composable
private fun OrbitStats(summary: EventSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        OrbitStat(
            modifier = Modifier.weight(1f),
            value = summary.total,
            label = stringResource(R.string.orbit_stat_total)
        )
        OrbitStat(
            modifier = Modifier.weight(1f),
            value = summary.lastDay,
            label = stringResource(R.string.orbit_stat_day)
        )
        OrbitStat(
            modifier = Modifier.weight(1f),
            value = summary.critical,
            label = stringResource(R.string.orbit_stat_critical)
        )
    }
}

@Composable
private fun OrbitStat(modifier: Modifier, value: Int, label: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        color = OrbitPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value.toString(),
                color = OrbitGold,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = OrbitMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OrbitEventFeed(
    events: List<PulseEvent>,
    total: Int,
    onEventSelected: (PulseEvent) -> Unit,
    compact: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 116.dp else 154.dp),
        shape = RoundedCornerShape(18.dp),
        color = OrbitPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
    ) {
        Column(
            modifier = Modifier.padding(top = 8.dp, bottom = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.orbit_feed_title),
                    color = OrbitText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = pluralStringResource(R.plurals.events_count, total, total),
                    color = OrbitMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(events, key = PulseEvent::sourceEventId) { event ->
                    OrbitEventCard(
                        event = event,
                        compact = compact,
                        onClick = { onEventSelected(event) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrbitEventCard(
    event: PulseEvent,
    compact: Boolean,
    onClick: () -> Unit
) {
    val severityColor = when (event.severity) {
        EventSeverity.LOW -> Color(0xFF5EC8FF)
        EventSeverity.MEDIUM -> OrbitGold
        EventSeverity.HIGH -> Color(0xFFFF8A3D)
        EventSeverity.CRITICAL -> Color(0xFFFF3B4F)
    }
    Surface(
        modifier = Modifier
            .width(if (compact) 230.dp else 280.dp)
            .height(if (compact) 78.dp else 108.dp),
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = Color(0xB8141725),
        border = androidx.compose.foundation.BorderStroke(1.dp, OrbitBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = event.title,
                color = OrbitText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(event.region, event.country, event.source)
                    .filter(String::isNotBlank)
                    .joinToString(" · "),
                color = severityColor,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class EventSummary(
    val total: Int,
    val lastDay: Int,
    val critical: Int
)
