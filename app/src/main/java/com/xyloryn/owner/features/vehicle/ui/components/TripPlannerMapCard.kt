package com.xyloryn.owner.features.vehicle.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "خرائط وتخطيط الرحلة (قبل الانطلاق بيوم)" else "Trip Map & Day-Ahead Planner",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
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

            // In-App Interactive Route Map Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0A101D))
                    .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Subtle grid lines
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
                        color = colors.accent.copy(alpha = 0.35f),
                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = path,
                        color = colors.accent,
                        style = Stroke(
                            width = 4f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                    // Origin Pin (Current Car Location)
                    drawCircle(Color(0xFF22C55E).copy(alpha = 0.25f), radius = 18f, center = start)
                    drawCircle(Color(0xFF22C55E), radius = 7f, center = start)
                    // Destination Pin
                    drawCircle(colors.accent.copy(alpha = 0.25f), radius = 18f, center = end)
                    drawCircle(colors.accent, radius = 7f, center = end)
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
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
                        val q = Uri.encode(destText.ifBlank { "Ain Sokhna, Egypt" })
                        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$q")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "فتح الخرائط" else "Open Maps", color = colors.textPrimary, fontSize = 12.sp)
                }
            }
        }
    }
}
