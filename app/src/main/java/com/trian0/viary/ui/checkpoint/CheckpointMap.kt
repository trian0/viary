package com.trian0.viary.ui.checkpoint

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.MapInitOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxDelicateApi
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.animation.camera
import com.mapbox.maps.plugin.attribution.attribution
import com.mapbox.maps.plugin.logo.logo
import com.mapbox.maps.plugin.scalebar.scalebar
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotation
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import com.mapbox.maps.plugin.gestures.gestures
import com.trian0.viary.ViaryApplication
import com.trian0.viary.data.models.GeoPoint
import com.trian0.viary.ui.theme.Travel

private val CREDITS_GAP = 6.dp
private const val FOCUS_ZOOM = 15.0
private const val EMPTY_ZOOM = 3.0
private const val HALO_RADIUS = 18.0
private const val DOT_RADIUS = 8.0
private val LiveBlue = Color(0xFF0095D0)
private val LiveHalo = Color(0xFF45B5F2)

@Composable
fun CheckpointMap(
    location: GeoPoint?,
    bottomInset: Dp,
    modifier: Modifier = Modifier,
) {
    if (ViaryApplication.isMapAvailable) {
        CheckpointMapContent(location, bottomInset, modifier)
    } else {
        Box(
            modifier = modifier.background(Travel.Info),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = Travel.Muted,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@OptIn(MapboxDelicateApi::class)
@Composable
private fun CheckpointMapContent(
    location: GeoPoint?,
    bottomInset: Dp,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val insetPx = with(density) { bottomInset.toPx().toDouble() }

    val mapView = remember {
        MapView(context, MapInitOptions(context, styleUri = Style.LIGHT, textureView = true)).apply {
            gestures.updateSettings {
                scrollEnabled = false
                pinchToZoomEnabled = false
                rotateEnabled = false
                pitchEnabled = false
                doubleTapToZoomInEnabled = false
                doubleTouchToZoomOutEnabled = false
                quickZoomEnabled = false
            }
            scalebar.updateSettings { enabled = false }
            val creditsMargin = insetPx.toFloat() + with(density) { CREDITS_GAP.toPx() }
            logo.updateSettings { marginBottom = creditsMargin }
            attribution.updateSettings { marginBottom = creditsMargin }
        }
    }
    val manager = remember { mutableStateOf<CircleAnnotationManager?>(null) }
    val marker = remember { mutableStateOf<Pair<CircleAnnotation, CircleAnnotation>?>(null) }

    LaunchedEffect(location, insetPx) {
        val point = location?.takeIf { it.isSet }
            ?.let { Point.fromLngLat(it.longitude, it.latitude) }

        mapView.mapboxMap.getStyle {
            if (point == null) {
                mapView.camera.easeTo(CameraOptions.Builder().zoom(EMPTY_ZOOM).build())
                return@getStyle
            }

            val annotations = manager.value ?: mapView.annotations
                .createCircleAnnotationManager()
                .also { manager.value = it }

            val current = marker.value
            if (current == null) {
                val halo = annotations.create(
                    CircleAnnotationOptions()
                        .withPoint(point)
                        .withCircleRadius(HALO_RADIUS)
                        .withCircleColor(LiveHalo.toArgb())
                        .withCircleOpacity(0.35)
                )
                val dot = annotations.create(
                    CircleAnnotationOptions()
                        .withPoint(point)
                        .withCircleRadius(DOT_RADIUS)
                        .withCircleColor(LiveBlue.toArgb())
                        .withCircleStrokeWidth(3.0)
                        .withCircleStrokeColor(Color.White.toArgb())
                )
                marker.value = halo to dot
            } else {
                current.first.point = point
                current.second.point = point
                annotations.update(listOf(current.first, current.second))
            }

            mapView.camera.easeTo(
                CameraOptions.Builder()
                    .center(point)
                    .zoom(FOCUS_ZOOM)
                    .padding(EdgeInsets(0.0, 0.0, insetPx, 0.0))
                    .build()
            )
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier.fillMaxSize())
}
