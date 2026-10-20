package com.pulse.mobile.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity

@Composable
fun MapSeverityLegend(modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = Alignment.Start) {
        TextButton(
            onClick = { expanded = !expanded },
            shape = RoundedCornerShape(100.dp)
        ) {
            Icon(Icons.Outlined.Info, contentDescription = null)
            Text(
                text = stringResource(
                    if (expanded) R.string.map_legend_hide else R.string.map_legend_show
                )
            )
        }
        if (expanded) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.map_legend_title),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    EventSeverity.entries.forEach { severity ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(
                                        Color(android.graphics.Color.parseColor(
                                            MapEventStyle.severityColor(severity)
                                        )),
                                        CircleShape
                                    )
                            )
                            Text(
                                text = severityLabel(severity),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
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
