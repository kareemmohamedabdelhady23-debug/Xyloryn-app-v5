package com.xyloryn.owner.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.TripRecord
import com.xyloryn.owner.model.WearItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.features.vehicle.ui.components.TripPlannerMapCard
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.ServiceRecord
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun VehicleScreen(
    status: VehicleStatusData,
    language: AppLanguage,
    onRefreshTelemetry: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleCheckEngineTest: () -> Unit,
    serviceRecords: List<ServiceRecord>,
    onAskAiMechanic: () -> Unit,
    tripHistory: List<TripRecord>,
    wearItems: List<WearItem>,
    gloveboxDocs: List<GloveboxDoc>,
    speedLimitEnabled: Boolean,
    speedLimitKmh: Int,
    geofenceEnabled: Boolean,
    geofenceRadiusKm: Int,
    onSetSpeedLimit: (Boolean, Int) -> Unit,
    onSetGeofence: (Boolean, Int) -> Unit,
    scheduledTripPlan: ScheduledTripPlan = ScheduledTripPlan(),
    tripPresets: List<TripRoutePreset> = emptyList(),
    onSaveTripPlan: (ScheduledTripPlan) -> Unit = {},
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    var gloveboxUnlocked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = s.navVehicle,
                    color = colors.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = s.vehicleModel,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill {
                    Text(
                        text = s.demoBadge,
                        color = colors.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                LiquidGlassPill(onClick = onRefreshTelemetry) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = s.refreshTelemetry,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Vehicle Status Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val chkActive = status.checkEngineWarning
                    val indicatorColor = if (chkActive) Color(0xFFF59E0B) else Color(0xFF10B981)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(indicatorColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (chkActive) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                            contentDescription = "Check Engine",
                            tint = indicatorColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (chkActive) "CHECK ENGINE" else s.vehicleStatusTitle,
                            color = if (chkActive) Color(0xFFF59E0B) else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (chkActive) {
                                if (language == AppLanguage.AR) "تنبيه اختباري نشط (Demo)" else "Diagnostic Warning Test Active (Demo)"
                            } else {
                                s.vehicleStatusHealthy
                            },
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (language == AppLanguage.AR) {
                                "المحرك: ${if (status.engineRunning) "يعمل (${status.engineTempC}°C)" else "متوقف"} • التكييف: ${status.climateTempC}°C"
                            } else {
                                "Engine: ${if (status.engineRunning) "Running (${status.engineTempC}°C)" else "Off"} • Climate: ${status.climateTempC}°C"
                            },
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                LiquidGlassPill(
                    selected = status.checkEngineWarning,
                    onClick = onToggleCheckEngineTest
                ) {
                    Text(
                        text = if (status.checkEngineWarning) {
                            if (language == AppLanguage.AR) "إطفاء" else "Clear"
                        } else {
                            if (language == AppLanguage.AR) "اختبار" else "Test"
                        },
                        color = if (status.checkEngineWarning) Color(0xFFF59E0B) else colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Fuel & Battery Status Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalGasStation,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.fuelLabel,
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.fuelPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { status.fuelPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = colors.accent,
                        trackColor = colors.subtleDivider
                    )
                    Text(
                        text = "${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            LiquidGlassCard(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.batteryLabel,
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.batteryPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = { status.batteryPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFF10B981),
                        trackColor = colors.subtleDivider
                    )
                    Text(
                        text = status.batteryVoltage,
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Door & Lock Status Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.doorLockStatusTitle,
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill(
                        selected = !status.doorsLocked,
                        onClick = onToggleLock
                    ) {
                        Text(
                            text = if (status.doorsLocked) s.unlockAction else s.lockAction,
                            color = if (status.doorsLocked) colors.textPrimary else colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = if (status.doorsLocked) s.doorsAllSecured else s.doorsUnlockedState,
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                HorizontalDivider(color = colors.subtleDivider)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.windowsSealedLabel,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (status.trunkOpen) s.trunkOpenLabel else s.trunkClosedLabel,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Basic Trip Info Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.tripInfoTitle,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                InfoRow(
                    label = s.tripDistanceLabel,
                    value = "${formatLocalizedNumber(status.tripDistanceKm, language)} ${s.rangeUnitKm}"
                )
                InfoRow(
                    label = s.tripDurationLabel,
                    value = "${formatLocalizedNumber(status.tripDurationMin, language)} min"
                )
                InfoRow(
                    label = s.tripAvgSpeedLabel,
                    value = "${formatLocalizedNumber(status.tripAvgSpeedKmh, language)} km/h"
                )
                InfoRow(
                    label = s.odometerLabel,
                    value = "${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}"
                )
            }
        }


        // V6 Proactive AI Mechanic & Service Timeline
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            val isAr = language == AppLanguage.AR
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "جدول الصيانة (خصم 7%)" else "Service Timeline (7% Discount)",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (status.checkEngineWarning) {
                        LiquidGlassPill(selected = true, onClick = onAskAiMechanic) {
                            Text(
                                text = if (isAr) "اسأل الميكانيكي الذكي" else "Ask AI Mechanic",
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                serviceRecords.forEach { rec ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = if (isAr) rec.titleAr else rec.titleEn,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isAr) rec.statusAr else rec.statusEn,
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        LiquidGlassPill {
                            Text(
                                text = "XYLORYN PAY -7%",
                                color = colors.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }


        TripPlannerMapCard(
            language = language,
            plan = scheduledTripPlan,
            presets = tripPresets,
            onSavePlan = onSaveTripPlan
        )

        // Wear & Tear Monitor
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timeline,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "مراقب عمر القطع الاستهلاكية (Wear & Tear)" else "Wear & Tear Component Monitor",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                wearItems.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isAr) item.titleAr else item.titleEn,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${item.healthPercent}% • ${item.remainingKm} km",
                                color = if (item.healthPercent >= 85) Color(0xFF10B981) else Color(0xFFF59E0B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { item.healthPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (item.healthPercent >= 85) Color(0xFF10B981) else Color(0xFFF59E0B),
                            trackColor = colors.glassSurface
                        )
                    }
                }
            }
        }

        // Trip & Performance Log
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "سجل الرحلات وأفضل تسارع (0–100)" else "Trip & 0–100 Performance Log",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                tripHistory.forEachIndexed { idx, trip ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isAr) trip.routeAr else trip.routeEn,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "0–100: ${trip.zeroToHundredSec}s",
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            text = "${trip.dateLabel} • ${trip.distanceKm} km • ${trip.durationMin} min • Max ${trip.maxSpeedKmh} km/h",
                            color = colors.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                    if (idx < tripHistory.lastIndex) HorizontalDivider(color = colors.subtleDivider)
                }
            }
        }

        // Speed Limit & Geofence
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "سقف السرعة ومنطقة الأمان (Geofence)" else "Speed Limit & Geofence",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "تحديد السرعة القصوى ($speedLimitKmh كم/س)" else "Speed Cap ($speedLimitKmh km/h)",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = speedLimitEnabled,
                        onCheckedChange = { onSetSpeedLimit(it, speedLimitKmh) },
                        colors = SwitchDefaults.colors(checkedTrackColor = colors.accent, checkedThumbColor = Color.White)
                    )
                }
                Slider(
                    value = speedLimitKmh.toFloat(),
                    onValueChange = { onSetSpeedLimit(speedLimitEnabled, it.toInt()) },
                    valueRange = 80f..260f,
                    colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                )
                HorizontalDivider(color = colors.subtleDivider)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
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

        // Digital Glovebox
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "صندوق الوثائق الرقمي (Glovebox)" else "Digital Glovebox Vault",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill(onClick = { gloveboxUnlocked = !gloveboxUnlocked }) {
                        Text(
                            text = if (gloveboxUnlocked) (if (isAr) "قفل" else "Lock") else (if (isAr) "فتح الوثائق" else "Unlock"),
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (!gloveboxUnlocked) {
                    Text(
                        text = if (isAr) "الوثائق مشفرة — اضغط «فتح الوثائق» لعرض الرخصة والتأمين والضمان"
                        else "Encrypted vault — tap Unlock to view Registration, Insurance & Warranty",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                } else {
                    gloveboxDocs.forEachIndexed { idx, doc ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) doc.titleAr else doc.titleEn,
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = doc.docNumber,
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = doc.expiryLabel,
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (idx < gloveboxDocs.lastIndex) HorizontalDivider(color = colors.subtleDivider)
                    }
                }
            }
        }

        // Vehicle Specifications Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.vehicleSpecsTitle,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                InfoRow(label = s.specEditionLabel, value = s.specEditionVal)
                InfoRow(label = s.specPowertrainLabel, value = s.specPowertrainVal)
                InfoRow(label = s.specChassisLabel, value = s.specChassisVal)
                InfoRow(label = s.specBrakesLabel, value = s.specBrakesVal)
            }
        }

        Text(
            text = s.demoDisclaimer,
            color = colors.textSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
