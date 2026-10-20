package com.pulse.mobile.ui.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R

@Composable
fun MapLayerControls(
    enabledLayers: Set<MapEventLayer>,
    onLayerToggled: (MapEventLayer) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = androidx.compose.ui.Alignment.End) {
        TextButton(
            onClick = { expanded = !expanded },
            shape = RoundedCornerShape(100.dp)
        ) {
            Text(
                text = stringResource(
                    if (expanded) R.string.map_layers_hide else R.string.map_layers_show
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MapEventLayer.entries.forEach { layer ->
                        FilterChip(
                            selected = layer in enabledLayers,
                            onClick = { onLayerToggled(layer) },
                            label = { Text(stringResource(layer.labelResource())) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapEventLayer.labelResource(): Int = when (this) {
    MapEventLayer.HAZARDS -> R.string.map_layer_hazards
    MapEventLayer.CONFLICTS -> R.string.map_layer_conflicts
    MapEventLayer.HUMANITARIAN -> R.string.map_layer_humanitarian
    MapEventLayer.OTHER -> R.string.map_layer_other
}
