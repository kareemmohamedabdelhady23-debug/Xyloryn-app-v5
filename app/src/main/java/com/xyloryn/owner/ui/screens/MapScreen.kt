package com.xyloryn.owner.ui.screens

import android.content.pm.PackageManager
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Car, 1 = Transit, 2 = Bike, 3 = Walk
    var audioMuted by remember { mutableStateOf(false) }
    var showDestinationDialog by remember { mutableStateOf(false) }
    var destInput by remember(plan.destinationName) { mutableStateOf(plan.destinationName) }

    val hasMapsApiKey = remember {
        runCatching {
            val ai = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            val key = ai.metaData?.getString("com.google.android.geo.API_KEY").orEmpty().trim()
            key.isNotEmpty() && !key.startsWith("\${")
        }.getOrDefault(false)
    }

    val originLatLng = remember { LatLng(30.0444, 31.2357) }
    val destLatLng = remember(plan.endX, plan.endY) {
        LatLng(30.0444 + (plan.endY - 0.5) * 0.12, 31.2357 + (plan.endX - 0.5) * 0.12)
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
            .background(Color(0xFF0C1018))
            .padding(bottom = contentPadding.calculateBottomPadding())
    ) {
        // Dark Map Canvas (Real Google Map when API key exists, or sleek dark route vector map)
        if (hasMapsApiKey) {
            val cameraState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(originLatLng, 12.5f)
            }
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraState,
                properties = MapProperties(isTrafficEnabled = true),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, compassEnabled = false)
            ) {
                Marker(state = MarkerState(position = originLatLng), title = "XYLORYN")
                Marker(state = MarkerState(position = destLatLng), title = plan.destinationName)
                Polyline(
                    points = listOf(originLatLng, destLatLng),
                    color = Color(0xFF2563EB),
                    width = 12f
                )
            }
        } else {
            DarkVectorNavigationCanvas(modifier = Modifier.fillMaxSize())
        }

        // Top Turn-by-Turn Card (inspired by reference)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xEE161B26))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                    .clickable { showDestinationDialog = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.TurnRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "200 m",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "اتجه يميناً" else "Turn right",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "نحو ${plan.destinationName}" else "toward ${plan.destinationName}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = { showDestinationDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Routes",
                        tint = Color.White
                    )
                }
            }

            // Left Floating Quick Buttons (Mic, Volume, Search)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MapFloatingButton(icon = Icons.Rounded.Mic, onClick = onOpenAiVoice)
                MapFloatingButton(
                    icon = if (audioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    onClick = { audioMuted = !audioMuted }
                )
                MapFloatingButton(icon = Icons.Rounded.Search, onClick = { showDestinationDialog = true })
            }
        }

        // Bottom Travel Mode & ETA Card (inspired by reference)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF2161B26))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TravelModePill(
                    icon = Icons.Rounded.DirectionsCar,
                    label = "${modeEtas[0]} min",
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 }
                )
                TravelModePill(
                    icon = Icons.Rounded.DirectionsTransit,
                    label = "${modeEtas[1]} min",
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 }
                )
                TravelModePill(
                    icon = Icons.AutoMirrored.Rounded.DirectionsBike,
                    label = "${modeEtas[2]} min",
                    selected = selectedMode == 2,
                    onClick = { selectedMode = 2 }
                )
                TravelModePill(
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$activeEta min (${plan.distanceKm} km)",
                        color = Color(0xFF10B981),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) "عبر موقعك الحالي • ${plan.destinationName}" else "via Your location • ${plan.destinationName}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF232938))
                            .clickable { showDestinationDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .clickable {
                                if (presets.isNotEmpty()) {
                                    val first = presets.first()
                                    onSavePlan(
                                        plan.copy(
                                            destinationName = if (isAr) first.nameAr else first.nameEn,
                                            distanceKm = first.distanceKm,
                                            etaMin = first.etaMin
                                        )
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Reset Route", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (showDestinationDialog) {
        AlertDialog(
            onDismissRequest = { showDestinationDialog = false },
            containerColor = colors.background,
            title = {
                Text(
                    text = if (isAr) "تحديد الوجهة" else "Choose Destination",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = destInput,
                        onValueChange = { destInput = it },
                        label = { Text(if (isAr) "الوجهة" else "Destination") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    presets.take(4).forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.glassSurface)
                                .clickable {
                                    onSavePlan(
                                        plan.copy(
                                            destinationName = if (isAr) preset.nameAr else preset.nameEn,
                                            distanceKm = preset.distanceKm,
                                            etaMin = preset.etaMin,
                                            endX = preset.endX,
                                            endY = preset.endY
                                        )
                                    )
                                    showDestinationDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(if (isAr) preset.nameAr else preset.nameEn, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("${preset.etaMin} min", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    Text(if (isAr) "انطلاق" else "Navigate", color = Color.White)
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
private fun MapFloatingButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color(0xEE181E2B))
            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun TravelModePill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (selected) Color(0xFF2563EB) else Color(0xFF232938)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            color = if (selected) Color(0xFF60A5FA) else Color(0xFF9CA3AF),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun DarkVectorNavigationCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.background(Color(0xFF0C1018))) {
        val w = size.width
        val h = size.height

        // Subtle dark city road grid
        val roadColor = Color(0xFF171E2E)
        for (i in 1..6) {
            val y = h * (i / 7f)
            drawLine(roadColor, Offset(0f, y), Offset(w, y - 40f), strokeWidth = 3f)
        }
        for (j in 1..5) {
            val x = w * (j / 6f)
            drawLine(roadColor, Offset(x, 0f), Offset(x + 35f, h), strokeWidth = 3f)
        }

        // Glowing blue navigation route curve
        val route = Path().apply {
            moveTo(w * 0.44f, h * 0.92f)
            cubicTo(w * 0.46f, h * 0.70f, w * 0.62f, h * 0.62f, w * 0.56f, h * 0.48f)
            cubicTo(w * 0.48f, h * 0.36f, w * 0.40f, h * 0.30f, w * 0.66f, h * 0.16f)
        }
        drawPath(
            path = route,
            color = Color(0x442563EB),
            style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = route,
            brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))),
            style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Car location halo & white chevron
        val cx = w * 0.53f
        val cy = h * 0.60f
        drawCircle(Color(0x333B82F6), radius = 38f, center = Offset(cx, cy))
        drawCircle(Color.White, radius = 16f, center = Offset(cx, cy))
        drawCircle(Color(0xFF2563EB), radius = 9f, center = Offset(cx, cy))
    }
}
