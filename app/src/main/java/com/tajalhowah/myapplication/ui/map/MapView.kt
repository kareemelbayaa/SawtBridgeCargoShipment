package com.tajalhowah.myapplication.ui.map

import android.content.Context
import android.graphics.Color
import android.graphics.DashPathEffect
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.GeoPoint
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

data class MapMarkerSpec(
    val point: GeoPoint,
    val title: String,
    val anchorDP: Pair<Float, Float> = 0.5f to 1.0f,
)

enum class MapMarkerKind { PICKUP, DROPOFF, DRIVER, SELECTED }

data class MapMarker(
    val point: GeoPoint,
    val title: String,
    val kind: MapMarkerKind,
)

data class MapState(
    val center: GeoPoint,
    val zoom: Double = 12.0,
    val markers: List<MapMarker> = emptyList(),
    val routePoints: List<GeoPoint> = emptyList(),
    val routeIsFallback: Boolean = false,
    val interactive: Boolean = true,
    val showScaleBar: Boolean = true,
    val recenterKey: Int = 0,
    val onPointSelected: ((GeoPoint) -> Unit)? = null,
)

object EgyptDefaults {
    val CAIRO = GeoPoint(30.0444, 31.2357, "القاهرة")
    val ALEXANDRIA = GeoPoint(31.2001, 29.9187, "الإسكندرية")
    const val DEFAULT_ZOOM = 12.0
}

@Composable
fun SawtMapView(
    state: MapState,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(280.dp),
) {
    val context = LocalContext.current
    val mapView = remember { createMapView(context) }
    val overlayController = remember { MapOverlayController(mapView) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = isSystemInDarkTheme()

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(
        state.center,
        state.zoom,
        state.markers,
        state.routePoints,
        state.routeIsFallback,
        state.interactive,
        state.recenterKey,
    ) {
        overlayController.apply(state)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            if (isDark) {
                val invert = floatArrayOf(
                    -0.9f, 0f, 0f, 0f, 240f,
                    0f, -0.9f, 0f, 0f, 240f,
                    0f, 0f, -0.9f, 0f, 245f,
                    0f, 0f, 0f, 1f, 0f,
                )
                view.overlayManager.tilesOverlay.setColorFilter(android.graphics.ColorMatrixColorFilter(invert))
            } else {
                view.overlayManager.tilesOverlay.setColorFilter(null)
            }
        },
    )
}

@Composable
fun LocationPickerMap(
    selectedPoint: GeoPoint?,
    onPointSelected: (GeoPoint) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(300.dp),
    initialCenter: GeoPoint = EgyptDefaults.CAIRO,
) {
    val center = selectedPoint ?: initialCenter
    val markers = if (selectedPoint != null) {
        listOf(MapMarker(selectedPoint, stringResource(R.string.marker_selected), MapMarkerKind.SELECTED))
    } else {
        emptyList()
    }
    SawtMapView(
        state = MapState(
            center = center,
            zoom = if (selectedPoint != null) 14.0 else EgyptDefaults.DEFAULT_ZOOM,
            markers = markers,
            interactive = true,
            onPointSelected = onPointSelected,
        ),
        modifier = modifier,
    )
}

@Composable
fun TrackingMap(
    pickup: GeoPoint,
    dropoff: GeoPoint?,
    driverPoint: GeoPoint?,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(320.dp),
) {
    val markers = buildList {
        add(MapMarker(pickup, stringResource(R.string.marker_pickup), MapMarkerKind.PICKUP))
        dropoff?.let { add(MapMarker(it, stringResource(R.string.marker_dropoff), MapMarkerKind.DROPOFF)) }
        driverPoint?.let { add(MapMarker(it, stringResource(R.string.marker_driver), MapMarkerKind.DRIVER)) }
    }
    // مركز الخريطة: موقع السائق إن وُجد، وإلا منتصف المسار أو موقع الاستلام
    val center = driverPoint ?: if (dropoff != null) {
        GeoPoint(
            latitude = (pickup.latitude + dropoff.latitude) / 2.0,
            longitude = (pickup.longitude + dropoff.longitude) / 2.0,
        )
    } else {
        pickup
    }
    val zoom = when {
        driverPoint != null -> 12.0
        dropoff != null -> 10.0
        else -> 13.0
    }
    val routePoints = buildList {
        add(pickup)
        dropoff?.let { add(it) }
    }
    SawtMapView(
        state = MapState(
            center = center,
            zoom = zoom,
            markers = markers,
            routePoints = if (routePoints.size >= 2) routePoints else emptyList(),
            interactive = true,
        ),
        modifier = modifier,
    )
}

private fun createMapView(context: Context): MapView {
    val appContext = context.applicationContext
    Configuration.getInstance().apply {
        load(appContext, appContext.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        userAgentValue = appContext.packageName
    }
    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        isHorizontalScrollBarEnabled = true
        isVerticalScrollBarEnabled = true
        minZoomLevel = 4.0
        maxZoomLevel = 19.0
        controller.setZoom(EgyptDefaults.DEFAULT_ZOOM)
        controller.setCenter(OsmGeoPoint(EgyptDefaults.CAIRO.latitude, EgyptDefaults.CAIRO.longitude))
        // منع التمرير العمودي من التنازع مع تمرير الشاشة عند إتاحة التفاعل
        setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            false
        }
    }
}

private class MapOverlayController(private val mapView: MapView) {
    private val ctx = mapView.context
    private val pickupMarker = Marker(mapView).apply { title = ctx.getString(R.string.marker_pickup) }
    private val dropoffMarker = Marker(mapView).apply { title = ctx.getString(R.string.marker_dropoff) }
    private val driverMarker = Marker(mapView).apply { title = ctx.getString(R.string.marker_driver) }
    private val selectedMarker = Marker(mapView).apply { title = ctx.getString(R.string.marker_selected) }
    private var routeLine: Polyline? = null
    private var tapOverlay: MapEventsOverlay? = null
    private val managedMarkers = listOf(pickupMarker, dropoffMarker, driverMarker, selectedMarker)

    private val primaryColor = Color.parseColor("#0F5E68")
    private val tertiaryColor = Color.parseColor("#B86A0A")

    fun apply(state: MapState) {
        // الخط
        routeLine?.let { mapView.overlays.remove(it) }
        routeLine = null
        if (state.routePoints.size >= 2) {
            val line = Polyline().apply {
                outlinePaint.color = primaryColor
                outlinePaint.strokeWidth = 8f
                outlinePaint.pathEffect = if (state.routeIsFallback) {
                    DashPathEffect(floatArrayOf(18f, 12f), 0f)
                } else {
                    null
                }
                setPoints(state.routePoints.map { OsmGeoPoint(it.latitude, it.longitude) })
            }
            routeLine = line
            mapView.overlays.add(line)
        }

        // النقر للاختيار
        tapOverlay?.let { mapView.overlays.remove(it) }
        tapOverlay = null
        state.onPointSelected?.let { callback ->
            val receiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: OsmGeoPoint): Boolean {
                    callback(GeoPoint(p.latitude, p.longitude))
                    return true
                }
                override fun longPressHelper(p: OsmGeoPoint): Boolean {
                    callback(GeoPoint(p.latitude, p.longitude))
                    return true
                }
            }
            MapEventsOverlay(receiver).also {
                tapOverlay = it
                mapView.overlays.add(it)
            }
        }

        // العلامات
        managedMarkers.forEach { marker ->
            if (mapView.overlays.contains(marker)) mapView.overlays.remove(marker)
        }
        for (markerState in state.markers) {
            val marker = when (markerState.kind) {
                MapMarkerKind.PICKUP -> pickupMarker
                MapMarkerKind.DROPOFF -> dropoffMarker
                MapMarkerKind.DRIVER -> driverMarker
                MapMarkerKind.SELECTED -> selectedMarker
            }
            marker.position = OsmGeoPoint(markerState.point.latitude, markerState.point.longitude)
            marker.title = markerState.title
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.icon = when (markerState.kind) {
                MapMarkerKind.PICKUP -> ContextCompat.getDrawable(mapView.context, R.drawable.ic_pin_pickup)
                MapMarkerKind.DROPOFF -> ContextCompat.getDrawable(mapView.context, R.drawable.ic_pin_dropoff)
                MapMarkerKind.DRIVER -> ContextCompat.getDrawable(mapView.context, R.drawable.ic_marker_truck)
                MapMarkerKind.SELECTED -> ContextCompat.getDrawable(mapView.context, R.drawable.ic_pin_pickup)
            }
            mapView.overlays.add(marker)
        }

        mapView.controller.setZoom(state.zoom)
        mapView.controller.setCenter(OsmGeoPoint(state.center.latitude, state.center.longitude))
        mapView.invalidate()
    }

    private fun createPinIcon(context: Context, fillColor: Int): android.graphics.drawable.Drawable {
        val density = context.resources.displayMetrics.density
        val widthPx = (36 * density).toInt().coerceAtLeast(48)
        val heightPx = (48 * density).toInt().coerceAtLeast(64)
        val bitmap = android.graphics.Bitmap.createBitmap(widthPx, heightPx, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val cx = widthPx / 2f
        val cy = heightPx * 0.38f
        val radius = widthPx * 0.32f
        val path = android.graphics.Path().apply {
            moveTo(cx, heightPx.toFloat())
            cubicTo(cx - radius * 1.15f, heightPx * 0.62f, cx - radius, cy, cx - radius, cy)
            addCircle(cx, cy, radius, android.graphics.Path.Direction.CW)
            close()
        }
        canvas.drawPath(path, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = fillColor
            style = android.graphics.Paint.Style.FILL
        })
        canvas.drawPath(path, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 4f
        })
        canvas.drawCircle(cx, cy, radius * 0.45f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = android.graphics.Paint.Style.FILL
        })
        return android.graphics.drawable.BitmapDrawable(context.resources, bitmap).apply {
            setBounds(0, 0, widthPx, heightPx)
        }
    }
}
