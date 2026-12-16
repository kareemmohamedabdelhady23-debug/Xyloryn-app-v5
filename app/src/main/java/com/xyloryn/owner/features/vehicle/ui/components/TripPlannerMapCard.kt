package com.xyloryn.owner.features.vehicle.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import android.view.ViewGroup
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker as OsmMarker
import org.osmdroid.views.overlay.Polyline as OsmPolyline
import org.osmdroid.views.overlay.TilesOverlay
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun TripPlannerMapCard(
    language: AppLanguage,
    plan: ScheduledTripPlan,
    presets: List<TripRoutePreset>,
    onSavePlan: (ScheduledTripPlan) -> Unit
) {
    val colors = LocalXylorynColors.current
    val context = LocalContext.current
    val isAr = language == AppLanguage.AR

    var destText by remember(plan.destinationName) { mutableStateOf(plan.destinationName) }
    var timeText by remember(plan.departureTimeLabel) { mutableStateOf(plan.departureTimeLabel) }
    var selectedX by remember(plan.endX) { mutableStateOf(plan.endX) }
    var selectedY by remember(plan.endY) { mutableStateOf(plan.endY) }
    var estKm by remember(plan.distanceKm) { mutableStateOf(plan.distanceKm) }
    var estEta by remember(plan.etaMin) { mutableStateOf(plan.etaMin) }
    var showFullMapDialog by remember { mutableStateOf(false) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasLocationPermission = (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
    }

    val hasMapsApiKey = remember {
        runCatching {
            val ai = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            val key = ai.metaData?.getString("com.google.android.geo.API_KEY").orEmpty().trim()
            key.isNotEmpty() && !key.startsWith("\${")
        }.getOrDefault(false)
    }

    val originLatLng = remember { LatLng(30.0444, 31.2357) } // Cairo Hub
    val destLatLng = remember(destText, selectedX, selectedY) {
        when {
            destText.contains("Sokhna", ignoreCase = true) || destText.contains("السخنة") -> LatLng(29.6000, 32.3167)
            destText.contains("Alex", ignoreCase = true) || destText.contains("الإسكندرية") -> LatLng(31.2001, 29.9187)
            destText.contains("Zayed", ignoreCase = true) || destText.contains("زايد") -> LatLng(30.0265, 30.9733)
            destText.contains("Capital", ignoreCase = true) || destText.contains("العاصمة") -> LatLng(30.0074, 31.7376)
            else -> LatLng(
                30.0444 + (0.5f - selectedY) * 1.4,
                31.2357 + (selectedX - 0.5f) * 1.6
            )
        }
    }

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "خرائط Google والملاحة" else "In-App Google Maps & Planner",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!hasLocationPermission) {
                        LiquidGlassPill(
                            onClick = {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAr) "تفعيل الموقع" else "Enable GPS",
                                color = colors.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (plan.isScheduled) {
                        LiquidGlassPill {
                            Text(
                                text = if (isAr) "مجدولة ✓" else "Scheduled ✓",
                                color = Color(0xFF22C55E),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // In-App Google Maps View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0A101D))
                    .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
            ) {
                if (hasMapsApiKey) {
                    InAppGoogleMapView(
                        origin = originLatLng,
                        destination = destLatLng,
                        destLabel = destText.ifBlank { "Destination" },
                        hasLocationPermission = hasLocationPermission,
                        accentColor = colors.accent,
                        interactive = true
                    )
                } else {
                    FallbackInAppRouteCanvas(
                        selectedX = selectedX,
                        selectedY = selectedY,
                        accentColor = colors.accent,
                        isAr = isAr
                    )
                }

                // Expand In-App Fullscreen Map Button
                IconButton(
                    onClick = { showFullMapDialog = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = if (isAr) "تكبير الخريطة" else "Expand Map",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.70f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "$estKm km • $estEta min",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = plan.departureDateLabel,
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
            }

            // Quick Destination Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    val label = if (isAr) preset.nameAr else preset.nameEn
                    LiquidGlassPill(
                        selected = destText.contains(label),
                        onClick = {
                            destText = "${preset.nameEn} • ${preset.nameAr}"
                            selectedX = preset.endX
                            selectedY = preset.endY
                            estKm = preset.distanceKm
                            estEta = preset.etaMin
                        }
                    ) {
                        Text(
                            text = label,
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = destText,
                    onValueChange = { destText = it },
                    label = { Text(if (isAr) "الوجهة" else "Destination") },
                    singleLine = true,
                    modifier = Modifier.weight(1.5f)
                )
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text(if (isAr) "الساعة غداً" else "Tomorrow Time") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onSavePlan(
                            plan.copy(
                                destinationName = destText.ifBlank { "Ain Sokhna" },
                                departureTimeLabel = timeText.ifBlank { "08:30" },
                                distanceKm = estKm,
                                etaMin = estEta,
                                endX = selectedX,
                                endY = selectedY,
                                isScheduled = true
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "جدولة الرحلة غداً" else "Schedule Trip", color = Color.White, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        if (!hasLocationPermission) {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                        showFullMapDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "الملاحة داخل التطبيق" else "In-App Navigation", color = colors.textPrimary, fontSize = 12.sp)
                }
            }
        }
    }

    if (showFullMapDialog) {
        Dialog(
            onDismissRequest = { showFullMapDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                shape = RoundedCornerShape(24.dp),
                color = colors.glassElevated
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "الملاحة المباشرة — XYLORYN" else "XYLORYN In-App Navigation",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${destText.ifBlank { "Ain Sokhna" }} • $estKm km ($estEta min)",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { showFullMapDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.textPrimary)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        if (hasMapsApiKey) {
                            InAppGoogleMapView(
                                origin = originLatLng,
                                destination = destLatLng,
                                destLabel = destText.ifBlank { "Destination" },
                                hasLocationPermission = hasLocationPermission,
                                accentColor = colors.accent,
                                interactive = true
                            )
                        } else {
                            FallbackInAppRouteCanvas(
                                selectedX = selectedX,
                                selectedY = selectedY,
                                accentColor = colors.accent,
                                isAr = isAr
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InAppGoogleMapView(
    origin: LatLng,
    destination: LatLng,
    destLabel: String,
    hasLocationPermission: Boolean,
    accentColor: Color,
    interactive: Boolean
) {
    val context = LocalContext.current
    val hasMapsApiKey = remember {
        runCatching {
            val ai = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            val key = ai.metaData?.getString("com.google.android.geo.API_KEY").orEmpty().trim()
            key.isNotEmpty() && !key.startsWith("\${")
        }.getOrDefault(false)
    }

    if (!hasMapsApiKey) {
        val osmKey = "${origin.latitude},${origin.longitude},${destination.latitude},${destination.longitude},$destLabel,$interactive"
        AndroidView(
            factory = { ctx ->
                Configuration.getInstance().apply {
                    userAgentValue = ctx.packageName
                    osmdroidBasePath = ctx.cacheDir
                    osmdroidTileCache = File(ctx.cacheDir, "osmdroid")
                }
                MapView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(interactive)
                    overlayManager.tilesOverlay.setColorFilter(TilesOverlay.INVERT_COLORS)
                    controller.setZoom(11.5)
                    controller.setCenter(GeoPoint(origin.latitude, origin.longitude))
                    onResume()
                }
            },
            update = { mapView ->
                if (mapView.tag != osmKey) {
                    mapView.tag = osmKey
                    val originGeo = GeoPoint(origin.latitude, origin.longitude)
                    val destGeo = GeoPoint(destination.latitude, destination.longitude)
                    mapView.overlays.clear()
                    mapView.overlays.add(OsmPolyline(mapView).apply {
                        setPoints(listOf(originGeo, destGeo))
                        outlinePaint.color = 0xFFE6C875.toInt()
                        outlinePaint.strokeWidth = 8f
                    })
                    mapView.overlays.add(OsmMarker(mapView).apply {
                        position = originGeo
                        title = "XYLORYN Start"
                    })
                    mapView.overlays.add(OsmMarker(mapView).apply {
                        position = destGeo
                        title = destLabel
                    })
                    mapView.controller.setCenter(originGeo)
                    mapView.invalidate()
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(origin, 9.5f)
    }

    LaunchedEffect(origin, destination) {
        runCatching {
            val bounds = LatLngBounds.builder()
                .include(origin)
                .include(destination)
                .build()
            cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 90))
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            isMyLocationEnabled = hasLocationPermission
        ),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = interactive,
            myLocationButtonEnabled = hasLocationPermission,
            compassEnabled = true,
            scrollGesturesEnabled = interactive,
            zoomGesturesEnabled = interactive
        )
    ) {
        Marker(
            state = MarkerState(position = origin),
            title = "XYLORYN Start"
        )
        Marker(
            state = MarkerState(position = destination),
            title = destLabel
        )
        Polyline(
            points = listOf(origin, destination),
            color = accentColor,
            width = 10f
        )
    }
}

@Composable
private fun FallbackInAppRouteCanvas(
    selectedX: Float,
    selectedY: Float,
    accentColor: Color,
    isAr: Boolean
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gridColor = Color.White.copy(alpha = 0.05f)
            for (i in 1..5) {
                drawLine(gridColor, Offset(0f, h * i / 6f), Offset(w, h * i / 6f), 1f)
                drawLine(gridColor, Offset(w * i / 6f, 0f), Offset(w * i / 6f, h), 1f)
            }
            val start = Offset(w * 0.48f, h * 0.50f)
            val end = Offset(w * selectedX, h * selectedY)
            val ctrl = Offset((start.x + end.x) / 2f + 26f, (start.y + end.y) / 2f - 34f)
            val path = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
            }
            drawPath(
                path = path,
                color = accentColor.copy(alpha = 0.35f),
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                color = accentColor,
                style = Stroke(
                    width = 4f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )
            drawCircle(Color(0xFF22C55E).copy(alpha = 0.25f), radius = 18f, center = start)
            drawCircle(Color(0xFF22C55E), radius = 7f, center = start)
            drawCircle(accentColor.copy(alpha = 0.25f), radius = 18f, center = end)
            drawCircle(accentColor, radius = 7f, center = end)
        }
        Text(
            text = if (isAr) "أضف MAPS_API_KEY في إعدادات البناء لتفعيل خرائط Google الحية" else "Configure MAPS_API_KEY in build settings to enable live Google Maps tiles",
            color = Color(0xFFCBD5E1),
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
