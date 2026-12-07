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
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.PulseEvent
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

private const val DETAIL_SOURCE_ID = "pulse-detail-event"
private const val DETAIL_LAYER_ID = "pulse-detail-marker"
private const val NEARBY_SOURCE_ID = "pulse-nearby-events"
private const val NEARBY_LAYER_ID = "pulse-nearby-markers"
private const val EVENT_CAMERA_ANIMATION_MS = 550

@Composable
fun PulseEventDetailMapView(
    event: PulseEvent,
    nearbyEvents: List<PulseEvent>,
    onEventSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val description = stringResource(R.string.map_detail_canvas_description)
    val lifecycleOwner = LocalLifecycleOwner.current
    val featureCollection = remember(event.sourceEventId, event.latitude, event.longitude) {
        FeatureCollection.fromFeatures(
            arrayOf(
                Feature.fromGeometry(
                    Point.fromLngLat(
                        event.longitude.coerceIn(-180.0, 180.0),
                        event.latitude.coerceIn(-85.0511, 85.0511)
                    )
                )
            )
        )
    }
    val latestFeatureCollection by rememberUpdatedState(featureCollection)
    val nearbyFeatureCollection = remember(nearbyEvents) {
        FeatureCollection.fromFeatures(
            nearbyEvents.map { nearby ->
                Feature.fromGeometry(
                    Point.fromLngLat(
                        nearby.longitude.coerceIn(-180.0, 180.0),
                        nearby.latitude.coerceIn(-85.0511, 85.0511)
                    )
                ).apply {
                    addStringProperty("event_id", nearby.id.toString())
                }
            }.toTypedArray()
        )
    }
    val latestNearbyFeatureCollection by rememberUpdatedState(nearbyFeatureCollection)
    val latestEvent by rememberUpdatedState(event)
    val nearbyEventsById by rememberUpdatedState(nearbyEvents.associateBy { it.id.toString() })
    val latestOnEventSelected by rememberUpdatedState(onEventSelected)
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var centeredEventId by remember { mutableStateOf<String?>(null) }
    val mapView = remember(context, description) {
        MapLibre.getInstance(context)
        MapView(context).apply {
            contentDescription = description
            onCreate(Bundle())
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, state ->
            when (state) {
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
                    map.setStyle(Style.Builder().fromUri(OpenFreeMapStyle.URI)) { style ->
                        style.addSource(
                            GeoJsonSource(NEARBY_SOURCE_ID, latestNearbyFeatureCollection)
                        )
                        style.addLayer(
                            CircleLayer(NEARBY_LAYER_ID, NEARBY_SOURCE_ID)
                                .withProperties(
                                    circleColor("#FFD36E"),
                                    circleRadius(7f),
                                    circleStrokeColor("#182033"),
                                    circleStrokeWidth(2f)
                                )
                        )
                        style.addSource(GeoJsonSource(DETAIL_SOURCE_ID, latestFeatureCollection))
                        style.addLayer(
                            CircleLayer(DETAIL_LAYER_ID, DETAIL_SOURCE_ID)
                                .withProperties(
                                    circleColor(MapEventStyle.severityColor(latestEvent.severity)),
                                    circleRadius(9f),
                                    circleStrokeColor("#FFFFFF"),
                                    circleStrokeWidth(2.5f)
                                )
                        )
                        map.cameraPosition = eventCameraPosition(latestEvent)
                        centeredEventId = latestEvent.sourceEventId
                        map.addOnMapClickListener { point ->
                            val screenPoint = map.projection.toScreenLocation(point)
                            val feature = map.queryRenderedFeatures(screenPoint, NEARBY_LAYER_ID)
                                .firstOrNull()
                            feature?.getStringProperty("event_id")
                                ?.let { nearbyEventsById[it] }
                                ?.let { latestOnEventSelected(it.id) }
                            feature != null
                        }
                    }
                }
            }
        },
        update = {
            mapLibreMap?.let { map ->
                map.style?.getSourceAs<GeoJsonSource>(NEARBY_SOURCE_ID)
                    ?.setGeoJson(latestNearbyFeatureCollection)
                map.style?.getSourceAs<GeoJsonSource>(DETAIL_SOURCE_ID)
                    ?.setGeoJson(latestFeatureCollection)
                map.style?.getLayerAs<CircleLayer>(DETAIL_LAYER_ID)
                    ?.setProperties(circleColor(MapEventStyle.severityColor(event.severity)))
                if (centeredEventId != event.sourceEventId) {
                    map.animateCamera(
                        CameraUpdateFactory.newCameraPosition(eventCameraPosition(event)),
                        EVENT_CAMERA_ANIMATION_MS
                    )
                    centeredEventId = event.sourceEventId
                }
            }
        },
        modifier = modifier
    )
}

private fun eventCameraPosition(event: PulseEvent) = CameraPosition.Builder()
    .target(
        LatLng(
            event.latitude.coerceIn(-85.0511, 85.0511),
            event.longitude.coerceIn(-180.0, 180.0)
        )
    )
    .zoom(12.0)
    .build()
