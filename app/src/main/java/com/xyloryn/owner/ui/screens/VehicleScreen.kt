package com.xyloryn.owner.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.ServiceRecord
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.model.WearItem
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import kotlin.math.roundToInt

private enum class VehicleSubTab(val labelEn: String, val labelAr: String) {
    OVERVIEW("Overview", "نظرة عامة"),
    DIAGNOSTICS("Diagnostics", "الفحص"),
    SERVICE("Service", "الصيانة")
}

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
    sentryMode: Boolean = true,
    valetMode: Boolean = false,
    onToggleSentryMode: () -> Unit = {},
    onToggleValetMode: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val isAr = language == AppLanguage.AR
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val bg = Color(0xFF141619)
    val gold = Color(0xFFE6C875)
    val goldBright = Color(0xFFF6DFA0)
    val mutedText = Color(0xFF9EA5B5)
    val okGreen = Color(0xFF10B981)

    var selectedTab by remember { mutableStateOf(VehicleSubTab.OVERVIEW) }
    var gloveboxUnlocked by remember { mutableStateOf(false) }

    val healthPercent = if (status.checkEngineWarning) 82 else 98
    val displayEngineTemp = if (status.engineTempC < 60 && !status.engineRunning) 92 else status.engineTempC
    val turboBar = if (status.engineRunning) "1.4 BAR" else "1.2 BAR"
    val turboProgress = if (status.engineRunning) 0.78f else 0.64f
    val brakeHealth = remember(wearItems) {
        wearItems.firstOrNull {
            it.titleEn.contains("Brake", ignoreCase = true) || it.titleAr.contains("فرامل")
        }?.healthPercent ?: 86
    }
    val nextServiceKm = remember(serviceRecords) {
        serviceRecords.firstOrNull()?.dueKm ?: 4200
    }

    fun shareDigitalKey() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                if (isAr) "مفتاح XYLORYN الرقمي جاهز للمشاركة." else "XYLORYN SUPER EDITION SP Digital Key ready to share."
            )
        }
        runCatching { context.startActivity(Intent.createChooser(shareIntent, if (isAr) "مشاركة المفتاح" else "Share Digital Key")) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Brand Header (XYLORYN V7 | • CONNECTED • ONLINE | Refresh)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "XYLORYN V7",
                    color = gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (status.isConnected) okGreen else Color(0xFFEF4444))
                    )
                    Text(
                        text = if (status.isConnected) {
                            if (isAr) "متصل • أونلاين" else "CONNECTED • ONLINE"
                        } else {
                            if (isAr) "غير متصل" else "OFFLINE"
                        },
                        color = mutedText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E2128))
                    .border(1.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRefreshTelemetry()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    tint = gold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 2. Sub-Tab Pills (Overview | Diagnostics | Service)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VehicleSubTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) gold else Color(0xFF1C1F25))
                        .border(
                            1.dp,
                            if (isSelected) goldBright else Color(0x22FFFFFF),
                            RoundedCornerShape(50)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTab = tab
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAr) tab.labelAr else tab.labelEn,
                        color = if (isSelected) bg else mutedText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        when (selectedTab) {
            VehicleSubTab.OVERVIEW -> {
                // 3. Side-Profile Hero Supercar + Circular Health Ring
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
                            .background(bg)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.car_angle_45_1),
                            contentDescription = "XYLORYN Side Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Edge blending into #141619
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            bg.copy(alpha = 0.55f),
                                            Color.Transparent,
                                            Color.Transparent,
                                            bg.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            bg,
                                            Color.Transparent,
                                            Color.Transparent,
                                            bg
                                        )
                                    )
                                )
                        )

                        // Circular Health Ring Badge (Top-Right)
                        HealthRingBadge(
                            percent = healthPercent,
                            gold = gold,
                            goldBright = goldBright,
                            isWarning = status.checkEngineWarning,
                            isAr = isAr,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 4.dp)
                        )
                    }

                    // Model Title & System Status Row
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "SUPER EDITION SP",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (status.checkEngineWarning) Color(0xFFF59E0B) else okGreen)
                            )
                            Text(
                                text = if (status.checkEngineWarning) {
                                    if (isAr) "تنبيه فحص المحرك نشط" else "CHECK ENGINE ALERT"
                                } else {
                                    if (isAr) "جميع الأنظمة في حالة مثالية" else "ALL SYSTEMS OPTIMAL"
                                },
                                color = if (status.checkEngineWarning) Color(0xFFFCD34D) else mutedText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                // 4. Refined 2x2 Telemetry Grid (ENGINE & OIL | TURBO BOOST | BRAKE PADS | RANGE & FUEL)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VehicleTelemetryTile(
                            icon = Icons.Rounded.DirectionsCar,
                            title = if (isAr) "المحرك والزيت" else "ENGINE & OIL",
                            value = "${formatLocalizedNumber(displayEngineTemp, language)}°C",
                            badge = if (status.checkEngineWarning) "CHECK" else "OPT",
                            progress = (displayEngineTemp / 125f).coerceIn(0.25f, 1f),
                            gold = gold,
                            goldBright = goldBright,
                            modifier = Modifier.weight(1f)
                        )
                        VehicleTelemetryTile(
                            icon = Icons.Rounded.Speed,
                            title = if (isAr) "ضغط التيربو" else "TURBO BOOST",
                            value = turboBar,
                            badge = if (status.engineRunning) "ACTIVE" else "READY",
                            progress = turboProgress,
                            gold = gold,
                            goldBright = goldBright,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VehicleTelemetryTile(
                            icon = Icons.Rounded.DiscFull,
                            title = if (isAr) "تيل الفرامل" else "BRAKE PADS",
                            value = "${formatLocalizedNumber(brakeHealth, language)}%",
                            badge = if (isAr) "العمر" else "LIFE",
                            progress = (brakeHealth / 100f).coerceIn(0.05f, 1f),
                            gold = gold,
                            goldBright = goldBright,
                            modifier = Modifier.weight(1f)
                        )
                        VehicleTelemetryTile(
                            icon = Icons.Rounded.LocalGasStation,
                            title = if (isAr) "المدى والوقود" else "RANGE & FUEL",
                            value = "${formatLocalizedNumber(status.rangeKm, language)} KM",
                            badge = "${status.fuelPercent}%",
                            progress = (status.fuelPercent / 100f).coerceIn(0.05f, 1f),
                            gold = gold,
                            goldBright = goldBright,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 5. SECURITY & ACCESS Card
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightAccent = sentryMode || valetMode,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isAr) "الأمان والوصول" else "SECURITY & ACCESS",
                            color = gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )

                        SecurityToggleRow(
                            icon = Icons.Rounded.Shield,
                            title = if (isAr) "وضع الحراسة (Sentry)" else "Sentry Mode",
                            checked = sentryMode,
                            gold = gold,
                            mutedText = mutedText,
                            isAr = isAr,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleSentryMode()
                            }
                        )
                        HorizontalDivider(color = Color(0x1EFFFFFF))

                        SecurityToggleRow(
                            icon = Icons.Rounded.Key,
                            title = if (isAr) "وضع الفاليه (Valet)" else "Valet Mode",
                            checked = valetMode,
                            gold = gold,
                            mutedText = mutedText,
                            isAr = isAr,
                            onToggle = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleValetMode()
                            }
                        )
                        HorizontalDivider(color = Color(0x1EFFFFFF))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Nfc, null, tint = gold, modifier = Modifier.size(19.dp))
                                Text(
                                    text = if (isAr) "المفتاح الرقمي" else "Digital Key",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isAr) "نشط" else "ACTIVE",
                                    color = gold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(gold.copy(alpha = 0.14f))
                                        .border(1.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                                        .clickable { shareDigitalKey() }
                                        .padding(horizontal = 11.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isAr) "مشاركة" else "Share",
                                        color = goldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Compact Service & Run Scan Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1A1D22))
                        .border(1.dp, gold.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAr) "الصيانة القادمة •" else "Next Service •",
                            color = mutedText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${formatLocalizedNumber(nextServiceKm, language)} km",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.horizontalGradient(listOf(gold, goldBright)))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                selectedTab = VehicleSubTab.DIAGNOSTICS
                                onRefreshTelemetry()
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAr) "فحص سريع" else "Run Scan",
                            color = bg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            VehicleSubTab.DIAGNOSTICS -> {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightAccent = status.checkEngineWarning,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "نتيجة فحص الأنظمة" else "SYSTEM DIAGNOSTICS",
                                color = gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "$healthPercent%",
                                color = if (status.checkEngineWarning) Color(0xFFFCD34D) else okGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        DiagnosticStatusRow(
                            title = if (isAr) "وحدة المحرك (ECU)" else "Engine Control Unit (ECU)",
                            ok = !status.checkEngineWarning,
                            statusText = if (status.checkEngineWarning) (if (isAr) "تحذير" else "CHECK") else (if (isAr) "سليم" else "OPTIMAL"),
                            gold = gold
                        )
                        HorizontalDivider(color = Color(0x1EFFFFFF))
                        DiagnosticStatusRow(
                            title = if (isAr) "منظومة التيربو" else "Twin-Turbo Boost System",
                            ok = true,
                            statusText = turboBar,
                            gold = gold
                        )
                        HorizontalDivider(color = Color(0x1EFFFFFF))
                        DiagnosticStatusRow(
                            title = if (isAr) "الأبواب والزجاج" else "Doors & Cabin Seal",
                            ok = status.doorsLocked && status.windowsSealed,
                            statusText = if (status.doorsLocked) (if (isAr) "مؤمّن" else "SECURED") else (if (isAr) "مفتوح" else "OPEN"),
                            gold = gold
                        )
                        HorizontalDivider(color = Color(0x1EFFFFFF))
                        DiagnosticStatusRow(
                            title = if (isAr) "قراءة العداد" else "Odometer",
                            ok = true,
                            statusText = "${formatLocalizedNumber(status.odometerKm, language)} km",
                            gold = gold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF232730))
                                    .border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { onToggleCheckEngineTest() }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (status.checkEngineWarning) {
                                        if (isAr) "إلغاء التنبيه" else "Clear Test Alert"
                                    } else {
                                        if (isAr) "محاكاة تنبيه" else "Test Alert"
                                    },
                                    color = goldBright,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.horizontalGradient(listOf(gold, goldBright)))
                                    .clickable { onAskAiMechanic() }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = bg, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (isAr) "الميكانيكي الذكي" else "Ask AI Mechanic",
                                        color = bg,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            VehicleSubTab.SERVICE -> {
                // Wear Items Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Build, null, tint = gold, modifier = Modifier.size(17.dp))
                            Text(
                                text = if (isAr) "العمر الافتراضي للقطع" else "WEAR & CONSUMABLES",
                                color = gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp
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
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${item.healthPercent}% • ${item.remainingKm} km",
                                        color = goldBright,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                GoldProgressBar(
                                    progress = (item.healthPercent / 100f).coerceIn(0.05f, 1f),
                                    gold = gold,
                                    goldBright = goldBright
                                )
                            }
                        }
                    }
                }

                // Service Records Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isAr) "جدول الصيانة" else "SERVICE SCHEDULE",
                            color = gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        )
                        serviceRecords.forEachIndexed { idx, rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAr) rec.titleAr else rec.titleEn,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${formatLocalizedNumber(rec.dueKm, language)} km",
                                        color = mutedText,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = if (isAr) rec.statusAr else rec.statusEn,
                                    color = gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (idx < serviceRecords.lastIndex) {
                                HorizontalDivider(color = Color(0x1EFFFFFF))
                            }
                        }
                    }
                }

                // Digital Glovebox Docs Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    if (gloveboxUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    null,
                                    tint = gold,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (isAr) "ملفات الدرج الرقمي" else "DIGITAL GLOVEBOX",
                                    color = gold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp
                                )
                            }
                            Text(
                                text = if (gloveboxUnlocked) (if (isAr) "قفل" else "Lock") else (if (isAr) "فتح" else "Unlock"),
                                color = goldBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { gloveboxUnlocked = !gloveboxUnlocked }
                            )
                        }
                        if (gloveboxUnlocked) {
                            gloveboxDocs.forEach { doc ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Description, null, tint = mutedText, modifier = Modifier.size(16.dp))
                                        Column {
                                            Text(
                                                text = if (isAr) doc.titleAr else doc.titleEn,
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(text = doc.docNumber, color = mutedText, fontSize = 10.5.sp)
                                        }
                                    }
                                    Text(text = doc.expiryLabel, color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = if (isAr) "اضغط فتح لعرض الرخصة والتأمين" else "Tap Unlock to view registration & insurance",
                                color = mutedText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthRingBadge(
    percent: Int,
    gold: Color,
    goldBright: Color,
    isWarning: Boolean,
    isAr: Boolean,
    modifier: Modifier = Modifier
) {
    val ringColor = if (isWarning) Color(0xFFF59E0B) else gold
    Box(
        modifier = modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(Color(0xDC181B21)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            drawArc(
                color = Color(0x33FFFFFF),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(ringColor, goldBright, ringColor)),
                startAngle = -90f,
                sweepAngle = (percent / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (isAr) "الصحة" else "HEALTH",
                color = Color(0xFFBCC3D0),
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun VehicleTelemetryTile(
    icon: ImageVector,
    title: String,
    value: String,
    badge: String,
    progress: Float,
    gold: Color,
    goldBright: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A1D22))
            .border(1.dp, gold.copy(alpha = 0.34f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = gold, modifier = Modifier.size(15.dp))
            Text(
                text = title,
                color = gold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(gold.copy(alpha = 0.12f))
                    .border(1.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    color = goldBright,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        GoldProgressBar(
            progress = progress,
            gold = gold,
            goldBright = goldBright
        )
    }
}

@Composable
private fun GoldProgressBar(
    progress: Float,
    gold: Color,
    goldBright: Color
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF2C3039))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(gold, goldBright)))
        )
    }
}

@Composable
private fun SecurityToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    gold: Color,
    mutedText: Color,
    isAr: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = if (checked) gold else mutedText, modifier = Modifier.size(19.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (checked) (if (isAr) "تشغيل" else "ON") else (if (isAr) "إيقاف" else "OFF"),
                color = if (checked) gold else mutedText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = gold,
                    uncheckedThumbColor = Color(0xFF9EA5B5),
                    uncheckedTrackColor = Color(0xFF2B2F38)
                )
            )
        }
    }
}

@Composable
private fun DiagnosticStatusRow(
    title: String,
    ok: Boolean,
    statusText: String,
    gold: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ok) Color(0xFF10B981) else Color(0xFFF59E0B),
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = statusText,
            color = if (ok) gold else Color(0xFFFCD34D),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
