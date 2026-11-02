package com.pulse.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.EventType
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.ui.components.severityColor
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun EventDetailsSheet(
    event: PulseEvent,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailPill(
                label = severityLabel(event.severity),
                color = severityColor(event.severity)
            )
            DetailPill(
                label = eventTypeLabel(event.type),
                color = MaterialTheme.colorScheme.primary
            )
        }
        DetailRow(
            label = stringResource(R.string.detail_location),
            value = listOf(event.region, event.country)
                .filter(String::isNotBlank)
                .joinToString(", ")
        )
        DetailRow(
            label = stringResource(R.string.detail_time),
            value = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm 'UTC'")
                .withZone(ZoneOffset.UTC)
                .format(event.timestamp)
        )
        DetailRow(
            label = stringResource(R.string.detail_source),
            value = event.source
        )
        Text(
            text = event.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.coordinates, event.latitude, event.longitude),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val uriHandler = LocalUriHandler.current
        event.sourceUrl
            ?.takeIf { it.startsWith("https://", ignoreCase = true) }
            ?.let { sourceUrl ->
                OutlinedButton(onClick = { uriHandler.openUri(sourceUrl) }) {
                    Text(stringResource(R.string.open_source))
                }
            }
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

@Composable
private fun DetailPill(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = color.copy(alpha = 0.18f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { stringResource(R.string.value_unavailable) },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
