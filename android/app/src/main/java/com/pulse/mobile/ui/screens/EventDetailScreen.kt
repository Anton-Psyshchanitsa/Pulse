package com.pulse.mobile.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.mobile.domain.model.PulseEvent
import com.pulse.mobile.ui.map.PulseEventDetailMapView

@Composable
fun EventDetailScreen(
    event: PulseEvent,
    nearbyEvents: List<PulseEvent>,
    onEventSelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        PulseEventDetailMapView(
            event = event,
            nearbyEvents = nearbyEvents,
            onEventSelected = onEventSelected,
            modifier = Modifier.fillMaxSize()
        )
        EventDetailsSheet(
            event = event,
            nearbyEvents = nearbyEvents,
            onEventSelected = onEventSelected,
            onBack = onBack,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 16.dp)
        )
    }
}
