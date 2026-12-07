package com.pulse.mobile.ui.screens

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.ui.components.severityColor
import com.pulse.mobile.ui.share.shareEventSummary
import java.io.IOException
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
fun EventDetailsSheet(
    event: PulseEvent,
    nearbyEvents: List<PulseEvent>,
    onEventSelected: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNearbyEvents by remember { mutableStateOf(false) }
    var nearbyQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val accent = severityColor(event.severity)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 410.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xF20B1020),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.62f)),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EventPill(eventTypeLabel(event.type), accent)
                EventPill(severityLabel(event.severity), accent)
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }
            }
            AnimatedContent(
                targetState = event,
                transitionSpec = {
                    (
                        fadeIn(tween(180)) +
                            slideInVertically(tween(220)) { height -> height / 16 }
                        ) togetherWith (
                        fadeOut(tween(120)) +
                            slideOutVertically(tween(180)) { height -> -height / 24 }
                        )
                },
                label = "event-details-transition"
            ) { displayedEvent ->
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        text = displayedEvent.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (
                        displayedEvent.description.isNotBlank() &&
                        displayedEvent.description != displayedEvent.title
                    ) {
                        Text(
                            text = displayedEvent.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBEC6D7),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    try {
                        shareEventSummary(context, event)
                    } catch (_: IOException) {
                        Toast.makeText(
                            context,
                            R.string.share_event_failed,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            R.string.share_event_failed,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.share_event),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = "${event.country} · ${reportedAt(event)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD8DDE8)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(4) { index ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = if (index <= event.severity.ordinal) {
                            accent
                        } else {
                            Color(0xFF42495A)
                        }
                    ) {}
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${stringResource(R.string.detail_source)}: ${event.source}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9BA5B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                event.sourceUrl
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                    ?.let { sourceUrl ->
                        val uriHandler = LocalUriHandler.current
                        Text(
                            text = stringResource(R.string.open_source),
                            modifier = Modifier.clickable { uriHandler.openUri(sourceUrl) },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
            }
            if (nearbyEvents.isNotEmpty()) {
                HorizontalDivider(color = Color(0x334A5365))
                OutlinedButton(
                    onClick = { showNearbyEvents = true },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = stringResource(R.string.nearby_events_count, nearbyEvents.size),
                        color = Color.White
                    )
                }
            }
            Text(
                text = stringResource(R.string.map_attribution),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF8791A4)
            )
        }
    }

    if (showNearbyEvents) {
        ModalBottomSheet(onDismissRequest = { showNearbyEvents = false }) {
            Text(
                text = stringResource(R.string.nearby_events_title),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = nearbyQuery,
                onValueChange = { nearbyQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true,
                label = { Text(stringResource(R.string.search_nearby_events)) }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                nearbyEvents.filter { nearby ->
                    val query = nearbyQuery.trim()
                    query.isEmpty() ||
                        nearby.title.contains(query, ignoreCase = true) ||
                        nearby.country.contains(query, ignoreCase = true) ||
                        nearby.source.contains(query, ignoreCase = true) ||
                        nearby.latitude.toString().contains(query) ||
                        nearby.longitude.toString().contains(query)
                }.forEach { nearby ->
                    ListItem(
                        modifier = Modifier.clickable {
                            showNearbyEvents = false
                            onEventSelected(nearby.id)
                        },
                        headlineContent = {
                            Text(nearby.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        },
                        supportingContent = {
                            Text(
                                "${nearby.country} · ${eventTypeLabel(nearby.type)} · " +
                                    "${"%.3f".format(nearby.latitude)}, " +
                                    "${"%.3f".format(nearby.longitude)} · ${reportedAt(nearby)}"
                            )
                        },
                        trailingContent = {
                            Text(
                                severityLabel(nearby.severity),
                                color = severityColor(nearby.severity),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EventPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.38f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun severityLabel(severity: EventSeverity): String = when (severity) {
    EventSeverity.LOW -> stringResource(R.string.severity_low)
    EventSeverity.MEDIUM -> stringResource(R.string.severity_medium)
    EventSeverity.HIGH -> stringResource(R.string.severity_high)
    EventSeverity.CRITICAL -> stringResource(R.string.severity_critical)
}

@Composable
private fun eventTypeLabel(type: EventType): String = when (type) {
    EventType.CONFLICT -> stringResource(R.string.type_conflict)
    EventType.PROTEST -> stringResource(R.string.type_protest)
    EventType.EARTHQUAKE -> stringResource(R.string.type_earthquake)
    EventType.FIRE -> stringResource(R.string.type_fire)
    EventType.POLITICAL -> stringResource(R.string.type_political)
    EventType.ECONOMIC -> stringResource(R.string.type_economic)
    EventType.HUMANITARIAN -> stringResource(R.string.type_humanitarian)
    EventType.OTHER -> stringResource(R.string.type_other)
}

private fun reportedAt(event: PulseEvent): String =
    DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm 'UTC'")
        .withZone(ZoneOffset.UTC)
        .format(event.timestamp)
