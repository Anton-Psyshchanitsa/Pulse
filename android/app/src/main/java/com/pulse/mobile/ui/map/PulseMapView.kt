package com.pulse.mobile.ui.map

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.gson.JsonObject
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventSeverity
import com.pulse.mobile.domain.model.PulseEvent
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val EVENT_SOURCE_ID = "pulse-events"
private const val EVENT_LAYER_ID = "pulse-event-points"
private const val EVENT_ID_PROPERTY = "pulse_event_id"
private const val EVENT_COLOR_PROPERTY = "pulse_event_color"

internal object MapEventStyle {
    fun severityColor(severity: EventSeverity): String = when (severity) {
        EventSeverity.LOW -> "#58C6A9"
        EventSeverity.MEDIUM -> "#E6B85C"
        EventSeverity.HIGH -> "#F28A5C"
        EventSeverity.CRITICAL -> "#B48BFF"
    }
}

@Composable
fun PulseMapView(
    events: List<PulseEvent>,
    onEventSelected: (PulseEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapDescription = stringResource(R.string.map_canvas_description)
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnEventSelected by rememberUpdatedState(onEventSelected)
    val eventsById by rememberUpdatedState(events.associateBy(PulseEvent::sourceEventId))
    val featureCollection = remember(events) { events.toFeatureCollection() }
    val latestFeatureCollection by rememberUpdatedState(featureCollection)
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = remember(context, mapDescription) {
        MapLibre.getInstance(context)
        MapView(context).apply {
            contentDescription = mapDescription
            onCreate(Bundle())
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                mapView.onPause()
            }
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                mapView.onStop()
            }
            mapView.onDestroy()
        }
    }

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { map ->
                    mapLibreMap = map
                    map.setStyle(Style.Builder().fromJson(OpenStreetMapStyle.JSON)) { style ->
                        style.addSource(GeoJsonSource(EVENT_SOURCE_ID, latestFeatureCollection))
                        style.addLayer(
                            CircleLayer(EVENT_LAYER_ID, EVENT_SOURCE_ID)
                                .withProperties(
                                    circleColor(Expression.get(EVENT_COLOR_PROPERTY)),
                                    circleRadius(5f),
                                    circleStrokeColor("#F4F7FB"),
                                    circleStrokeWidth(1.5f)
                                )
                        )
                        map.cameraPosition = CameraPosition.Builder()
                            .target(LatLng(24.0, 12.0))
                            .zoom(1.4)
                            .build()
                        map.addOnMapClickListener { point ->
                            val screenPoint = map.projection.toScreenLocation(point)
                            val feature = map.queryRenderedFeatures(screenPoint, EVENT_LAYER_ID)
                                .firstOrNull()
                            feature?.getStringProperty(EVENT_ID_PROPERTY)
                                ?.let { eventsById[it] }
                                ?.let(latestOnEventSelected)
                            feature != null
                        }
                    }
                }
            }
        },
        update = {
            mapLibreMap?.style
                ?.getSourceAs<GeoJsonSource>(EVENT_SOURCE_ID)
                ?.setGeoJson(latestFeatureCollection)
        },
        modifier = modifier
    )
}

private fun List<PulseEvent>.toFeatureCollection(): FeatureCollection {
    val features = map { event ->
        Feature.fromGeometry(
            Point.fromLngLat(event.longitude, event.latitude),
            JsonObject().apply {
                addProperty(EVENT_ID_PROPERTY, event.sourceEventId)
                addProperty(EVENT_COLOR_PROPERTY, MapEventStyle.severityColor(event.severity))
            }
        )
    }
    return FeatureCollection.fromFeatures(features)
}
