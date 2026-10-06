package com.pulse.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.PulseEvent
import java.time.Duration
import java.time.Instant

@Composable
fun EventCard(
    event: PulseEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 14.dp else 18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = severityLabel(event.severity),
                modifier = Modifier
                    .background(severityColor(event.severity), RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.surface,
                fontWeight = FontWeight.Bold
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(event.region, event.country).filter(String::isNotBlank).joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = event.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = relativeTime(event.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
fun severityColor(severity: EventSeverity) = when (severity) {
    EventSeverity.LOW -> MaterialTheme.colorScheme.tertiary
    EventSeverity.MEDIUM -> MaterialTheme.colorScheme.secondary
    EventSeverity.HIGH -> MaterialTheme.colorScheme.error
    EventSeverity.CRITICAL -> MaterialTheme.colorScheme.error
}

@Composable
private fun relativeTime(timestamp: Instant): String {
    val elapsed = Duration.between(timestamp, Instant.now()).coerceAtLeast(Duration.ZERO)
    return when {
        elapsed.toMinutes() < 1 -> stringResource(R.string.time_just_now)
        elapsed.toHours() < 1 -> stringResource(R.string.time_minutes, elapsed.toMinutes())
        elapsed.toDays() < 1 -> stringResource(R.string.time_hours, elapsed.toHours())
        else -> stringResource(R.string.time_days, elapsed.toDays())
    }
}
