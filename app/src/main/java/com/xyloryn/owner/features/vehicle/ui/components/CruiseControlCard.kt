package com.xyloryn.owner.features.vehicle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun CruiseControlCard(
    language: AppLanguage,
    speedLimitEnabled: Boolean,
    speedLimitKmh: Int,
    geofenceEnabled: Boolean,
    geofenceRadiusKm: Int,
    onSetSpeedLimit: (Boolean, Int) -> Unit,
    onSetGeofence: (Boolean, Int) -> Unit
) {
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    val activeColor = if (speedLimitEnabled) Color(0xFF10B981) else colors.textSecondary

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        highlightAccent = speedLimitEnabled
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = if (speedLimitEnabled) Color(0xFF10B981) else colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isAr) "مثبت السرعة وسقف الأداء (Cruise Control)" else "Cruise Control & Speed Cap",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "إعداد محاكاة النظام داخل التطبيق" else "In-app system simulation preset",
                            color = colors.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
                LiquidGlassPill {
                    Text(
                        text = if (speedLimitEnabled) {
                            if (isAr) "مفعّل" else "ACTIVE"
                        } else {
                            if (isAr) "استعداد" else "STANDBY"
                        },
                        color = activeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Digital Target Speed Readout Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.glassSurface,
                                if (speedLimitEnabled) Color(0x1810B981) else colors.glassElevated
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (speedLimitEnabled) Color(0x6610B981) else colors.glassBorder,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(vertical = 14.dp, horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isAr) "السرعة المحددة" else "TARGET CRUISE SPEED",
                        color = colors.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = formatLocalizedNumber(speedLimitKmh, language),
                            color = if (speedLimitEnabled) Color(0xFF10B981) else colors.textPrimary,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "كم/س" else "km/h",
                            color = colors.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }

                    // Stepper Buttons (-10, -5, +5, +10)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CruiseStepButton(
                            label = "-10",
                            isDecrement = true,
                            onClick = { onSetSpeedLimit(speedLimitEnabled, (speedLimitKmh - 10).coerceIn(80, 260)) },
                            modifier = Modifier.weight(1f)
                        )
                        CruiseStepButton(
                            label = "-5",
                            isDecrement = true,
                            onClick = { onSetSpeedLimit(speedLimitEnabled, (speedLimitKmh - 5).coerceIn(80, 260)) },
                            modifier = Modifier.weight(1f)
                        )
                        CruiseStepButton(
                            label = "+5",
                            isDecrement = false,
                            onClick = { onSetSpeedLimit(speedLimitEnabled, (speedLimitKmh + 5).coerceIn(80, 260)) },
                            modifier = Modifier.weight(1f)
                        )
                        CruiseStepButton(
                            label = "+10",
                            isDecrement = false,
                            onClick = { onSetSpeedLimit(speedLimitEnabled, (speedLimitKmh + 10).coerceIn(80, 260)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Smooth Slider
            Slider(
                value = speedLimitKmh.toFloat(),
                onValueChange = { onSetSpeedLimit(speedLimitEnabled, it.toInt()) },
                valueRange = 80f..260f,
                colors = SliderDefaults.colors(
                    thumbColor = if (speedLimitEnabled) Color(0xFF10B981) else colors.accent,
                    activeTrackColor = if (speedLimitEnabled) Color(0xFF10B981) else colors.accent
                )
            )

            // Primary Activate / Standby Button
            Button(
                onClick = { onSetSpeedLimit(!speedLimitEnabled, speedLimitKmh) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (speedLimitEnabled) Color(0xFFEF4444) else Color(0xFF10B981)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (speedLimitEnabled) {
                        if (isAr) "إيقاف مثبت السرعة" else "Disengage Cruise Control"
                    } else {
                        if (isAr) "تفعيل مثبت السرعة" else "Engage Cruise Control"
                    },
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = colors.subtleDivider)

            // Geofence Radius Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "نطاق الأمان الجغرافي ($geofenceRadiusKm كم)" else "Geofence Radius ($geofenceRadiusKm km)",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Switch(
                    checked = geofenceEnabled,
                    onCheckedChange = { onSetGeofence(it, geofenceRadiusKm) },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent, checkedThumbColor = Color.White)
                )
            }
        }
    }
}

@Composable
private fun CruiseStepButton(
    label: String,
    isDecrement: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.glassSurface)
            .border(1.dp, colors.glassBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isDecrement) Icons.Rounded.Remove else Icons.Rounded.Add,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label.removePrefix("-").removePrefix("+"),
            color = colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
