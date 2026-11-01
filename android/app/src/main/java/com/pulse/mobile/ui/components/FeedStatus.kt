package com.pulse.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.presentation.PulseUiState
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.ZoneId

@Composable
fun FeedStatus(state: PulseUiState, onRefresh: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val message = when {
        state.error && state.hasLoaded -> R.string.feed_offline_cached
        state.error -> R.string.feed_load_failed
        state.isRefreshing && !state.hasLoaded -> R.string.feed_loading
        state.isStale -> R.string.feed_stale
        state.hasLoaded -> R.string.feed_updated
        else -> R.string.feed_loading
    }
    val updatedTime = state.lastUpdated?.let { instant ->
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(locale)
            .withZone(ZoneId.systemDefault())
            .format(instant)
    }
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                }
                Column {
                    Text(
                        text = stringResource(message),
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (updatedTime != null) {
                        Text(
                            text = stringResource(R.string.feed_last_updated, updatedTime),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            TextButton(
                onClick = onRefresh,
                enabled = !state.isRefreshing
            ) {
                Text(stringResource(R.string.feed_refresh))
            }
        }
    }
}
