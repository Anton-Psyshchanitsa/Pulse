package com.pulse.mobile.ui.screens

import androidx.compose.runtime.Composable
import com.pulse.mobile.domain.model.PulseEvent

@Composable
fun MapExplorerScreen(
    events: List<PulseEvent>,
    source: String,
    focusedEventId: Long?,
    returnToken: Int,
    detailVisible: Boolean,
    onEventOpen: (Long) -> Unit,
    onSelectionCleared: () -> Unit
) {
    OrbitWebView(
        events = events,
        source = source,
        focusedEventId = focusedEventId,
        returnToken = returnToken,
        detailVisible = detailVisible,
        onEventOpen = onEventOpen,
        onSelectionCleared = onSelectionCleared
    )
}
