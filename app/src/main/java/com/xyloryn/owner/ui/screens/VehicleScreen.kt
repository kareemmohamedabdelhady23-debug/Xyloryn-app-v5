package com.xyloryn.owner.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.features.vehicle.ui.components.CruiseControlCard
import com.xyloryn.owner.features.vehicle.ui.components.TripPlannerMapCard
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.ServiceRecord
import com.xyloryn.owner.model.TireStatus
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.model.WearItem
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
    var statusSubTab by remember { mutableIntStateOf(0) } // 0 = Vehicle Status, 1 = TPMS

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
                    text = s.vehicleStatusTitle,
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

            LiquidGlassPill(onClick = onRefreshTelemetry) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = s.refreshTelemetry,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Segmented Toggle (Vehicle Status | TPMS) — inspired by reference
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.glassSurface)
                .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                0 to (if (isAr) "حالة المركبة" else "Vehicle Status"),
                1 to (if (isAr) "ضغط الإطارات TPMS" else "Tire Pressure")
            ).forEach { (idx, label) ->
                val selected = statusSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.accent else Color.Transparent)
                        .clickable { statusSubTab = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (idx == 0) Icons.Rounded.DirectionsCar else Icons.Rounded.TireRepair,
                            contentDescription = null,
                            tint = if (selected) Color.White else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = label,
                            color = if (selected) Color.White else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (statusSubTab == 0) {
            // Top-Down Interactive Vehicle Status Diagram (inspired by reference)
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A0D13)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.car_top_transparent),
                            contentDescription = "XYLORYN Top-Down Diagram",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 40.dp, vertical = 8.dp)
                        )

                        // Left Callout: Door / Lock State
                        StatusCalloutBadge(
                            text = if (status.doorsLocked) {
                                if (isAr) "الأبواب مقفلة" else "Doors locked"
                            } else {
                                if (isAr) "الباب مفتوح" else "Door unlocked"
                            },
                            isAlert = !status.doorsLocked,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 10.dp)
                        )

                        // Right Callout: Trunk State
                        StatusCalloutBadge(
                            text = if (status.trunkOpen) {
                                if (isAr) "الشنطة مفتوحة" else "Trunk open"
                            } else {
                                if (isAr) "الشنطة مغلقة" else "Trunk closed"
                            },
                            isAlert = status.trunkOpen,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 26.dp)
                        )
                    }

                    // Quick Status Pills (Vehicle Lock + Climate)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.glassElevated)
                                .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleLock)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = if (status.doorsLocked) Color(0xFF10B981) else Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.glassElevated)
                                .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = if (status.climateActive) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (status.climateActive) {
                                    if (isAr) "المناخ يعمل ${status.climateTempC}°" else "Climate on ${status.climateTempC}°"
                                } else {
                                    if (isAr) "المناخ متوقف" else "Climate off"
                                },
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = onRefreshTelemetry,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isAr) "تحديث حالة السيارة الآن" else "Refresh Full Status",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // TPMS Tab inside Vehicle Status
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A0D13)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.car_top_transparent),
                            contentDescription = "XYLORYN TPMS View",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 44.dp, vertical = 8.dp)
                        )
                        TireBadgeOverlay(status.tireFL, if (isAr) "أمامي شمال" else "FL", Modifier.align(Alignment.TopStart).padding(12.dp))
                        TireBadgeOverlay(status.tireFR, if (isAr) "أمامي يمين" else "FR", Modifier.align(Alignment.TopEnd).padding(12.dp))
                        TireBadgeOverlay(status.tireRL, if (isAr) "خلفي شمال" else "RL", Modifier.align(Alignment.BottomStart).padding(12.dp))
                        TireBadgeOverlay(status.tireRR, if (isAr) "خلفي يمين" else "RR", Modifier.align(Alignment.BottomEnd).padding(12.dp))
                    }
                    Text(
                        text = if (isAr) "لضبط أو اختبار الإطارات، افتح تبويب التحكم" else "Manage tire inflation & puncture tests from the Controls tab.",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Diagnostics Banner
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = status.checkEngineWarning) {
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
                            .size(40.dp)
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
                            text = if (chkActive) "CHECK ENGINE" else s.vehicleStatusHealthy,
                            color = if (chkActive) Color(0xFFF59E0B) else colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "المحرك: ${if (status.engineRunning) "يعمل (${status.engineTempC}°C)" else "متوقف"} • العداد: ${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}"
                            } else {
                                "Engine: ${if (status.engineRunning) "Running (${status.engineTempC}°C)" else "Off"} • Odo: ${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}"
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
                        text = if (status.checkEngineWarning) (if (isAr) "إطفاء" else "Clear") else (if (isAr) "اختبار" else "Test"),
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
                        Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.fuelLabel, color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("${formatLocalizedNumber(status.fuelPercent, language)}%", color = colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { status.fuelPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        color = colors.accent,
                        trackColor = colors.subtleDivider
                    )
                    Text("${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}", color = colors.textSecondary, fontSize = 11.sp)
                }
            }

            LiquidGlassCard(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.batteryLabel, color = colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("${formatLocalizedNumber(status.batteryPercent, language)}%", color = colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { status.batteryPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        color = Color(0xFF10B981),
                        trackColor = colors.subtleDivider
                    )
                    Text(status.batteryVoltage, color = colors.textSecondary, fontSize = 11.sp)
                }
            }
        }

        // Embedded Google Maps Navigation & Trip Planner
        TripPlannerMapCard(
            language = language,
            plan = scheduledTripPlan,
            presets = tripPresets,
            onSavePlan = onSaveTripPlan
        )

        // Cruise Control & Geofence
        CruiseControlCard(
            language = language,
            speedLimitEnabled = speedLimitEnabled,
            speedLimitKmh = speedLimitKmh,
            geofenceEnabled = geofenceEnabled,
            geofenceRadiusKm = geofenceRadiusKm,
            onSetSpeedLimit = onSetSpeedLimit,
            onSetGeofence = onSetGeofence
        )

        // Trip Telemetry Summary
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Route, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.tripInfoTitle, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                InfoRow(s.tripDistanceLabel, "${formatLocalizedNumber(status.tripDistanceKm, language)} ${s.rangeUnitKm}")
                InfoRow(s.tripDurationLabel, "${formatLocalizedNumber(status.tripDurationMin, language)} min")
                InfoRow(s.tripAvgSpeedLabel, "${formatLocalizedNumber(status.tripAvgSpeedKmh, language)} km/h")
                InfoRow(s.odometerLabel, "${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}")
            }
        }

        // Service Timeline (7% XYLORYN PAY)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Build, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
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
                            Text(if (isAr) rec.titleAr else rec.titleEn, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (isAr) rec.statusAr else rec.statusEn, color = colors.textSecondary, fontSize = 11.sp)
                        }
                        LiquidGlassPill {
                            Text("XYLORYN PAY -7%", color = colors.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Wear & Tear Monitor
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timeline, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "مراقب عمر القطع الاستهلاكية" else "Wear & Tear Monitor",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                wearItems.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isAr) item.titleAr else item.titleEn, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(
                                text = "${item.healthPercent}% • ${item.remainingKm} km",
                                color = if (item.healthPercent >= 85) Color(0xFF10B981) else Color(0xFFF59E0B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { item.healthPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (item.healthPercent >= 85) Color(0xFF10B981) else Color(0xFFF59E0B),
                            trackColor = colors.glassSurface
                        )
                    }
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
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "صندوق الوثائق الرقمي" else "Digital Glovebox Vault",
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
                                Text(if (isAr) doc.titleAr else doc.titleEn, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(doc.docNumber, color = colors.textSecondary, fontSize = 11.sp)
                            }
                            Text(doc.expiryLabel, color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (idx < gloveboxDocs.lastIndex) HorizontalDivider(color = colors.subtleDivider)
                    }
                }
            }
        }

        // Vehicle Specifications
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.vehicleSpecsTitle, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                InfoRow(s.specEditionLabel, s.specEditionVal)
                InfoRow(s.specPowertrainLabel, s.specPowertrainVal)
                InfoRow(s.specChassisLabel, s.specChassisVal)
                InfoRow(s.specBrakesLabel, s.specBrakesVal)
            }
        }
    }
}

@Composable
private fun StatusCalloutBadge(
    text: String,
    isAlert: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isAlert) Color(0xCCF59E0B) else Color(0xCC181C26)
    val border = if (isAlert) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.25f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(BorderStroke(1.dp, border), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TireBadgeOverlay(
    tire: TireStatus,
    posLabel: String,
    modifier: Modifier = Modifier
) {
    val color = if (tire.punctured) Color(0xFFEF4444) else Color(0xFF10B981)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC141822))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(posLabel, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Text("${tire.psi} PSI", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
        Text(label, color = colors.textSecondary, fontSize = 12.sp)
        Text(value, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
