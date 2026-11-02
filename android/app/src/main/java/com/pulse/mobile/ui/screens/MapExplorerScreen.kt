package com.pulse.mobile.ui.screens

import androidx.compose.runtime.Composable
import com.pulse.mobile.domain.model.PulseEvent

@Composable
fun MapExplorerScreen(
    events: List<PulseEvent>,
    source: String,
    onEventOpen: (Long) -> Unit,
    onSelectionCleared: () -> Unit
) {
    OrbitWebView(
        events = events,
        source = source,
        onEventOpen = onEventOpen,
        onSelectionCleared = onSelectionCleared
    )
}
