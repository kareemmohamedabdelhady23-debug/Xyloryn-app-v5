package com.xyloryn.owner.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    ownerName: String,
    status: VehicleStatusData,
    language: AppLanguage,
    onSecureNow: () -> Unit,
    onToggleLock: () -> Unit,
    engineWarmupSeconds: Int,
    onToggleLights: () -> Unit,
    onToggleEngine: () -> Unit,
    sentryMode: Boolean = false,
    valetMode: Boolean = false,
    guestKeyCode: String? = null,
    onOpenMap: () -> Unit = {},
    onOpenVehicleHealth: () -> Unit = {},
    onOpenAi: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val haptic = LocalHapticFeedback.current
    val uriHandler = LocalUriHandler.current
    val isAr = language == AppLanguage.AR

    var homeSubTab by remember { mutableIntStateOf(0) } // 0 = My Vehicle, 1 = Controls, 2 = Help Center
    var flashPulse by remember { mutableStateOf(false) }
    LaunchedEffect(flashPulse) {
        if (flashPulse) {
            delay(260)
            flashPulse = false
        }
    }
    val statusTextColor by animateColorAsState(
        targetValue = if (flashPulse) colors.accent else colors.textPrimary,
        label = "pulseColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand & Telemetry Header (Clean MyVehicle style)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                XylorynCompanyLogo(
                    modifier = Modifier.size(38.dp),
                    contentDescription = s.brandName
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = s.brandName,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = s.vehicleModel,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⛽ ${formatLocalizedNumber(status.fuelPercent, language)}%",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("|", color = colors.textSecondary, fontSize = 11.sp)
                        Text(
                            text = "${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Owner Initials Avatar
            val initials = ownerName.trim().split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.take(1).uppercase() }
                .ifEmpty { "XY" }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.glassElevated)
                    .border(1.dp, colors.glassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Seamless XYLORYN Car Image Blended Directly Into App Background (No video/gallery/box)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.car_angle_45_1),
                contentDescription = s.vehicleModel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Radial + Edge Vignette to blend seamlessly into colors.background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.background,
                                Color.Transparent,
                                Color.Transparent,
                                colors.background
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colors.background,
                                Color.Transparent,
                                Color.Transparent,
                                colors.background
                            )
                        )
                    )
            )
        }

        // Sub-navigation Tabs (My Vehicle | Controls | Help Center)
        val subTabs = if (isAr) {
            listOf("سيارتي", "التحكم", "مركز المساعدة")
        } else {
            listOf("My Vehicle", "Controls", "Help Center")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            subTabs.forEachIndexed { idx, label ->
                val selected = homeSubTab == idx
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { homeSubTab = idx }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(if (selected) 52.dp else 0.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.Transparent)
                    )
                }
            }
        }

        if (homeSubTab == 0) {
            // Circular Command Hub (Lock - Large Center Start - Unlock)
            val isLocked = status.doorsLocked
            val engineOn = status.engineRunning
            var holdProgress by remember { mutableFloatStateOf(0f) }
            var isHoldingEngine by remember { mutableStateOf(false) }

            LaunchedEffect(isHoldingEngine) {
                if (isHoldingEngine) {
                    holdProgress = 0f
                    while (isHoldingEngine && holdProgress < 1f) {
                        delay(40)
                        holdProgress = (holdProgress + 0.06f).coerceAtMost(1f)
                        if ((holdProgress * 100).toInt() % 25 == 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    if (holdProgress >= 1f) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        flashPulse = true
                        onToggleEngine()
                        isHoldingEngine = false
                        holdProgress = 0f
                    }
                } else {
                    holdProgress = 0f
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Circle: Lock
                CircularRemoteButton(
                    icon = Icons.Rounded.Lock,
                    label = s.lockAction,
                    active = isLocked,
                    accent = colors.accent,
                    onClick = {
                        if (!isLocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            flashPulse = true
                            onToggleLock()
                        }
                    }
                )

                // Center Large Circle: Engine Start / Stop
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .shadow(
                                elevation = if (engineOn) 18.dp else 8.dp,
                                shape = CircleShape,
                                ambientColor = colors.accent
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (engineOn) {
                                        listOf(colors.accent, colors.accent.copy(alpha = 0.72f))
                                    } else {
                                        listOf(Color(0xFF232732), Color(0xFF13161E))
                                    }
                                )
                            )
                            .border(
                                BorderStroke(
                                    width = if (engineOn) 2.dp else 1.5.dp,
                                    color = if (engineOn) Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.14f)
                                ),
                                shape = CircleShape
                            )
                            .pointerInput(engineOn) {
                                detectTapGestures(
                                    onTap = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        flashPulse = true
                                        onToggleEngine()
                                    },
                                    onPress = {
                                        isHoldingEngine = true
                                        tryAwaitRelease()
                                        isHoldingEngine = false
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (holdProgress > 0f) {
                            CircularProgressIndicator(
                                progress = { holdProgress },
                                modifier = Modifier.fillMaxSize().padding(4.dp),
                                color = Color.White,
                                strokeWidth = 3.dp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (engineOn) (if (isAr) "إيقاف" else "Stop") else (if (isAr) "تشغيل" else "Start"),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (engineOn) {
                        Text(
                            text = if (isAr) "تسخين ${status.engineTempC}°C (${engineWarmupSeconds}ث)"
                            else "Warming ${status.engineTempC}°C (${engineWarmupSeconds}s)",
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Right Circle: Unlock
                CircularRemoteButton(
                    icon = Icons.Rounded.LockOpen,
                    label = s.unlockAction,
                    active = !isLocked,
                    accent = Color(0xFFF59E0B),
                    onClick = {
                        if (isLocked) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            flashPulse = true
                            onToggleLock()
                        }
                    }
                )
            }

            if (sentryMode || valetMode || guestKeyCode != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sentryMode) {
                        LiquidGlassPill(selected = true) {
                            Text(if (isAr) "🛡️ الحراسة نشطة" else "🛡️ Sentry Armed", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (valetMode) {
                        LiquidGlassPill(selected = true) {
                            Text(if (isAr) "🔒 وضع الفاليه" else "🔒 Valet Active", color = Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (guestKeyCode != null) {
                        LiquidGlassPill {
                            Text("🔑 $guestKeyCode", color = colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // "Everything Looks Good" Card (matching reference)
            val needsAttention = !status.doorsLocked || status.headlightsOn || status.checkEngineWarning
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlightAccent = needsAttention || flashPulse,
                contentPadding = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    status.checkEngineWarning -> if (isAr) "تنبيه فحص المحرك" else "Check Engine Alert"
                                    !status.doorsLocked -> if (isAr) "السيارة غير مقفلة" else "Vehicle Unlocked"
                                    else -> if (isAr) "كل شيء على ما يرام" else "Everything Looks Good"
                                },
                                color = statusTextColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    !status.doorsLocked -> s.smartReminderUnlocked
                                    status.headlightsOn -> s.smartReminderLights
                                    else -> if (isAr) "سيارتك XYLORYN مؤمّنة بالكامل ولا توجد أعطال"
                                    else "Your vehicle is secured and has no health issues"
                                },
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        Icon(
                            imageVector = if (needsAttention) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (needsAttention) Color(0xFFF59E0B) else Color(0xFF10B981),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { status.fuelPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color(0xFF60A5FA),
                        trackColor = colors.subtleDivider
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatLocalizedNumber(status.fuelPercent, language)}% ${s.fuelLabel}",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${formatLocalizedNumber(status.batteryPercent, language)}% ${s.batteryLabel}",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }

                    HorizontalDivider(color = colors.subtleDivider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!status.doorsLocked || status.headlightsOn) {
                            LiquidGlassPill(
                                selected = true,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    flashPulse = true
                                    onSecureNow()
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.smartReminderAction, color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1C2331))
                                    .clickable(onClick = onOpenVehicleHealth)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (isAr) "جدول الصيانة" else "Schedule Service",
                                    color = Color(0xFF60A5FA),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onOpenVehicleHealth)
                        ) {
                            Text(
                                text = if (isAr) "حالة المركبة" else "Vehicle Status",
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Location / Map Preview Card — clicking opens the Map screen!
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMap),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAr) "الموقع والخريطة" else "Location",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isAr) "عرض على الخريطة" else "View on Map",
                                color = Color(0xFF60A5FA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp))
                        }
                    }

                    // Mini Dark Map Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0D111A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            for (i in 1..4) {
                                drawLine(Color(0xFF1A2233), Offset(0f, h * i / 5f), Offset(w, h * i / 5f), 2f)
                                drawLine(Color(0xFF1A2233), Offset(w * i / 5f, 0f), Offset(w * i / 5f, h), 2f)
                            }
                            val p = Path().apply {
                                moveTo(w * 0.2f, h * 0.75f)
                                cubicTo(w * 0.4f, h * 0.7f, w * 0.45f, h * 0.3f, w * 0.75f, h * 0.3f)
                            }
                            drawPath(p, Color(0xFF2563EB), style = Stroke(width = 6f, cap = StrokeCap.Round))
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2563EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else if (homeSubTab == 1) {
            // Quick Controls Sub-tab
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleLock()
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status.doorsLocked) colors.accent else colors.glassElevated,
                                contentColor = if (status.doorsLocked) Color.White else colors.textPrimary
                            )
                        ) {
                            Icon(if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (status.doorsLocked) s.unlockAction else s.lockAction, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleLights()
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status.headlightsOn || status.taillightsOn) colors.accent.copy(alpha = 0.2f) else colors.glassElevated,
                                contentColor = if (status.headlightsOn || status.taillightsOn) colors.accent else colors.textPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.lightsAction, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    HorizontalDivider(color = colors.subtleDivider)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (status.doorsLocked) s.lockedLabel else s.unlockedLabel, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (status.headlightsOn || status.taillightsOn) s.lightsOnLabel else s.lightsOffLabel, color = colors.textSecondary, fontSize = 13.sp)
                    }
                }
            }
        } else {
            // Help Center Sub-tab: XYLORYN AI OR Contact Support Email
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isAr) "كيف يمكننا مساعدتك؟" else "How can we help you?",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.glassElevated)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAi)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colors.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "تحدث مع XYLORYN AI" else "Ask XYLORYN AI",
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "مساعدك الذكي الفوري لصيانة وتشغيل السيارة" else "Instant smart assistant for diagnostics & controls",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.textSecondary)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.glassElevated)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                runCatching { uriHandler.openUri("mailto:support@xyloryn.com?subject=XYLORYN%20Owner%20Support") }
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF2563EB).copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "تواصل عبر البريد الإلكتروني" else "Contact Our Email",
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "support@xyloryn.com",
                                    color = Color(0xFF60A5FA),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularRemoteButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val colors = LocalXylorynColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(if (active) accent.copy(alpha = 0.16f) else colors.glassElevated)
                .border(
                    BorderStroke(1.dp, if (active) accent.copy(alpha = 0.55f) else colors.glassBorder),
                    CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else colors.textPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
