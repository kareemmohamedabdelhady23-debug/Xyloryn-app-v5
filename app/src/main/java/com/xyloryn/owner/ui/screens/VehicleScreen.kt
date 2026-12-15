package com.xyloryn.owner.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.ServiceRecord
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
                    text = s.vehicleModel,
                    color = colors.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAr) "هوية وصحة المركبة" else "Car ID & Overall Health",
                    color = colors.textSecondary,
                    fontSize = 12.sp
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

        // Car ID Card (inspired by reference: Connected dot, model, fuel bar, car photo on right)
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = if (isAr) "متصل" else "Connected",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "XYLORYN SUPER EDITION",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${formatLocalizedNumber(status.fuelPercent, language)}%",
                                color = colors.accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• ${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { status.fuelPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = colors.accent,
                            trackColor = colors.subtleDivider
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onToggleLock)
                    ) {
                        Icon(
                            imageVector = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (status.doorsLocked) Color(0xFF10B981) else Color(0xFFF59E0B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Our Car Photo blended seamlessly on the right
                Box(
                    modifier = Modifier
                        .width(136.dp)
                        .height(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.car_angle_45_1),
                        contentDescription = s.vehicleModel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(colors.glassSurface, Color.Transparent)
                                )
                            )
                    )
                }
            }
        }

        // "Overall car health" Section (inspired by reference)
        val hasFault = status.checkEngineWarning
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            highlightAccent = hasFault,
            contentPadding = 16.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isAr) "الحالة العامة للسيارة" else "Overall car health",
                            color = colors.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (hasFault) Color(0xFFEF4444) else Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasFault) (if (isAr) "يحتاج فحص" else "Attention") else (if (isAr) "ممتاز" else "Healthy"),
                                color = if (hasFault) Color(0xFFEF4444) else Color(0xFF10B981),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (hasFault) {
                                if (isAr) "تم رصد تنبيه في نظام المحرك" else "1 diagnostic alert detected"
                            } else {
                                if (isAr) "لم يتم العثور على أي أعطال" else "0 faults were found"
                            },
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }

                    LiquidGlassPill(
                        selected = hasFault,
                        onClick = onToggleCheckEngineTest
                    ) {
                        Text(
                            text = if (hasFault) (if (isAr) "إلغاء الاختبار" else "Clear Test") else (if (isAr) "اختبار عطل" else "Test Fault"),
                            color = if (hasFault) Color(0xFFEF4444) else colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Diagnostic Detail Card (inspired by P0671 card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF121620))
                        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hasFault) "P0671" else "SYS-OK",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (hasFault) Color(0xFFEF4444) else Color(0xFF10B981))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (hasFault) (if (isAr) "حرج" else "critical") else (if (isAr) "سليم" else "optimal"),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = if (hasFault) {
                            if (isAr) "تنبيه اختباري في دائرة الإشعال / المحرك" else "Diagnostic Test Alert — Powertrain Sensor Circuit"
                        } else {
                            if (isAr) "جميع الأنظمة الميكانيكية والإلكترونية تعمل بكفاءة" else "All powertrain, battery & chassis systems nominal"
                        },
                        color = Color(0xFFD1D5DB),
                        fontSize = 12.sp
                    )

                    Text(
                        text = if (isAr) "آخر قراءة عند: ${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}"
                        else "Last occurred at ${formatLocalizedNumber(status.odometerKm, language)} ${s.rangeUnitKm}",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onRefreshTelemetry)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isAr) "البيانات الحية" else "Fault Live Data", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onAskAiMechanic)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isAr) "اسأل الميكانيكي الذكي" else "Search for more with AI", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 2-Column Status & Stats (inspired by reference)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "الحالة" else "Status", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    InfoRow(if (isAr) "المحرك" else "Engine", if (status.engineRunning) "${status.engineTempC}°C" else (if (isAr) "إيقاف" else "Off"))
                    InfoRow(if (isAr) "البطارية" else "Battery", status.batteryVoltage)
                    InfoRow(if (isAr) "التكييف" else "Climate", "${status.climateTempC}°C")
                }
            }

            LiquidGlassCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Route, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "الإحصائيات" else "Stats", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    InfoRow(if (isAr) "الرحلة" else "Trip", "${formatLocalizedNumber(status.tripDistanceKm, language)} km")
                    InfoRow(if (isAr) "السرعة" else "Avg", "${formatLocalizedNumber(status.tripAvgSpeedKmh, language)} km/h")
                    InfoRow(if (isAr) "العداد" else "Odo", "${formatLocalizedNumber(status.odometerKm, language)} km")
                }
            }
        }

        // Service Timeline (without XYLORYN PAY)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "جدول الصيانة" else "Service Timeline",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                serviceRecords.forEach { rec ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) rec.titleAr else rec.titleEn, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (isAr) rec.statusAr else rec.statusEn, color = colors.textSecondary, fontSize = 11.sp)
                        }
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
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
