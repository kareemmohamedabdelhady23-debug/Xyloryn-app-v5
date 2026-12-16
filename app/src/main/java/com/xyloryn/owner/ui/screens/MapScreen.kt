package com.xyloryn.owner.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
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
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapScreen(
    language: AppLanguage,
    plan: ScheduledTripPlan,
    presets: List<TripRoutePreset>,
    onSavePlan: (ScheduledTripPlan) -> Unit,
    onOpenAiVoice: () -> Unit,
    contentPadding: PaddingValues
) {
    val colors = LocalXylorynColors.current
    val context = LocalContext.current
    val isAr = language == AppLanguage.AR

    var selectedMode by remember { mutableIntStateOf(0) }
    var audioMuted by remember { mutableStateOf(false) }
    var showDestinationDialog by remember { mutableStateOf(false) }
    var destInput by remember(plan.destinationName) { mutableStateOf(plan.destinationName) }

    var userLat by remember { mutableDoubleStateOf(30.0444) }
    var userLng by remember { mutableDoubleStateOf(31.2357) }
    var hasLiveGps by remember { mutableStateOf(false) }
    var mapRefreshTick by remember { mutableIntStateOf(0) }

    fun refreshLiveLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return
        runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@runCatching
            val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            if (loc != null) {
                userLat = loc.latitude
                userLng = loc.longitude
                hasLiveGps = true
                mapRefreshTick++
            }
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    userLat = location.latitude
                    userLng = location.longitude
                    hasLiveGps = true
                    mapRefreshTick++
                    runCatching { lm.removeUpdates(this) }
                }
            }
            val provider = when {
                fine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (provider != null) {
                lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
            }
        }
    }

    LaunchedEffect(Unit) { refreshLiveLocation() }

    val hasMapsApiKey = remember {
        runCatching {
            val ai = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            val key = ai.metaData?.getString("com.google.android.geo.API_KEY").orEmpty().trim()
            key.isNotEmpty() && !key.startsWith("\${")
        }.getOrDefault(false)
    }

    val originLatLng = LatLng(userLat, userLng)
    val destLatLng = remember(userLat, userLng, plan.endX, plan.endY) {
        LatLng(userLat + (plan.endY - 0.5) * 0.04, userLng + (plan.endX - 0.5) * 0.04)
    }

    val baseEta = plan.etaMin.coerceAtLeast(8)
    val modeEtas = listOf(
        baseEta,
        (baseEta * 0.85).toInt().coerceAtLeast(6),
        (baseEta * 1.15).toInt().coerceAtLeast(10),
        (baseEta * 2.4).toInt().coerceAtLeast(18)
    )
    val activeEta = modeEtas[selectedMode]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(bottom = contentPadding.calculateBottomPadding())
    ) {
        if (hasMapsApiKey) {
            val cameraState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(originLatLng, 14f)
            }
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                properties = MapProperties(isMyLocationEnabled = hasLiveGps),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
            ) {
                Marker(
                    state = MarkerState(position = originLatLng),
                    title = if (isAr) "موقعي الحالي" else "My Live Location"
                )
                Marker(
                    state = MarkerState(position = destLatLng),
                    title = plan.destinationName
                )
                Polyline(
                    points = listOf(originLatLng, destLatLng),
                    color = colors.accent,
                    width = 12f
                )
            }
        } else {
            // Real Interactive OpenStreetMap Dark Map via Leaflet WebView
            val mapKey = "$userLat,$userLng,${destLatLng.latitude},${destLatLng.longitude},${plan.destinationName},$mapRefreshTick"
            val leafletHtml = remember(mapKey) {
                """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
                  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css"/>
                  <script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
                  <style>
                    html, body, #map { margin:0; padding:0; width:100%; height:100%; background:#1A1D24; }
                    .leaflet-control-attribution { display:none; }
                  </style>
                </head>
                <body>
                  <div id="map"></div>
                  <script>
                    var map = L.map('map', { zoomControl: false }).setView([$userLat, $userLng], 14);
                    var darkTiles = L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', { maxZoom: 19 });
                    darkTiles.on('tileerror', function() {
                      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map);
                    });
                    darkTiles.addTo(map);
                    L.circleMarker([$userLat, $userLng], {
                      radius: 9, color: '#FFFFFF', weight: 3, fillColor: '#E6C875', fillOpacity: 1
                    }).addTo(map).bindPopup('My Location');
                    L.circleMarker([${destLatLng.latitude}, ${destLatLng.longitude}], {
                      radius: 9, color: '#E6C875', weight: 3, fillColor: '#10B981', fillOpacity: 1
                    }).addTo(map).bindPopup('${plan.destinationName.replace("'", "")}');
                    L.polyline([[$userLat, $userLng], [${destLatLng.latitude}, ${destLatLng.longitude}]], {
                      color: '#E6C875', weight: 4, opacity: 0.85
                    }).addTo(map);
                  </script>
                </body>
                </html>
                """.trimIndent()
            }
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(0xFF1A1D24.toInt())
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString = "XylorynOwnerApp/7.0 (Android)"
                        webViewClient = WebViewClient()
                        tag = mapKey
                        loadDataWithBaseURL("https://cdn.jsdelivr.net", leafletHtml, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    if (webView.tag != mapKey) {
                        webView.tag = mapKey
                        webView.loadDataWithBaseURL("https://cdn.jsdelivr.net", leafletHtml, "text/html", "UTF-8", null)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Navigation Direction Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xEE232730))
                .border(1.dp, colors.glassBorder, RoundedCornerShape(20.dp))
                .clickable { showDestinationDialog = true }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.TurnRight,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (hasLiveGps) "GPS" else "200m",
                        color = if (hasLiveGps) Color(0xFF10B981) else colors.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.destinationName,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasLiveGps) {
                            String.format("%.4f, %.4f", userLat, userLng)
                        } else {
                            if (isAr) "اضغط لتحديد الوجهة أو موقعك" else "Tap to set destination"
                        },
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = "Destination",
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        // Floating Action Stack (Mic, Volume, Search, Live Locate Me)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MapFloatingCircleButton(
                icon = Icons.Rounded.MyLocation,
                onClick = { refreshLiveLocation() },
                tint = if (hasLiveGps) Color(0xFF10B981) else colors.accent
            )
            MapFloatingCircleButton(icon = Icons.Rounded.Mic, onClick = onOpenAiVoice, tint = colors.textPrimary)
            MapFloatingCircleButton(
                icon = if (audioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                onClick = { audioMuted = !audioMuted },
                tint = colors.textPrimary
            )
            MapFloatingCircleButton(icon = Icons.Rounded.Search, onClick = { showDestinationDialog = true }, tint = colors.textPrimary)
        }

        // Bottom Travel Mode & ETA Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF2232730))
                .border(1.dp, colors.glassBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TravelModeChip(
                    icon = Icons.Rounded.DirectionsCar,
                    label = "${modeEtas[0]} min",
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 }
                )
                TravelModeChip(
                    icon = Icons.Rounded.DirectionsTransit,
                    label = "${modeEtas[1]} min",
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 }
                )
                TravelModeChip(
                    icon = Icons.AutoMirrored.Rounded.DirectionsBike,
                    label = "${modeEtas[2]} min",
                    selected = selectedMode == 2,
                    onClick = { selectedMode = 2 }
                )
                TravelModeChip(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    label = "${modeEtas[3]} min",
                    selected = selectedMode == 3,
                    onClick = { selectedMode = 3 }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$activeEta min (${plan.distanceKm} km)",
                        color = Color(0xFF10B981),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isAr) "عبر موقعك المباشر • XYLORYN V7" else "via Your live location • XYLORYN V7",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { showDestinationDialog = true }) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "Options", tint = colors.textSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .clickable { refreshLiveLocation() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showDestinationDialog) {
        AlertDialog(
            onDismissRequest = { showDestinationDialog = false },
            containerColor = colors.glassElevated,
            title = {
                Text(
                    text = if (isAr) "تحديد الوجهة" else "Set Destination",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = destInput,
                        onValueChange = { destInput = it },
                        label = { Text(if (isAr) "اسم الوجهة" else "Destination") },
                        singleLine = true
                    )
                    presets.take(3).forEach { preset ->
                        val title = if (isAr) preset.nameAr else preset.nameEn
                        TextButton(
                            onClick = {
                                onSavePlan(
                                    plan.copy(
                                        destinationName = title,
                                        etaMin = preset.etaMin,
                                        distanceKm = preset.distanceKm,
                                        endX = preset.endX,
                                        endY = preset.endY
                                    )
                                )
                                showDestinationDialog = false
                            }
                        ) {
                            Text("$title • ${preset.distanceKm} km", color = colors.accent)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (destInput.isNotBlank()) {
                            onSavePlan(plan.copy(destinationName = destInput.trim()))
                        }
                        showDestinationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isAr) "حفظ" else "Save", color = Color(0xFF1A1D24), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDestinationDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun MapFloatingCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color
) {
    val colors = LocalXylorynColors.current
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color(0xEE232730))
            .border(1.dp, colors.glassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun TravelModeChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalXylorynColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (selected) colors.accent else colors.glassElevated)
                .border(1.dp, if (selected) colors.accent else colors.glassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color(0xFF1A1D24) else colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (selected) colors.accent else colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
