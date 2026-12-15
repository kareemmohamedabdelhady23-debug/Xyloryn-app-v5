package com.xyloryn.owner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.xyloryn.owner.ui.components.XylorynVideoShowroom
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    ownerName: String,
    status: VehicleStatusData,
    language: AppLanguage,
    vehicleArrived: Boolean,
    isVideoLooping: Boolean,
    videoReplayTrigger: Int,
    showPhotoGallery: Boolean,
    onPlaybackCompleted: () -> Unit,
    onToggleLoop: () -> Unit,
    onReplayVideo: () -> Unit,
    onSelectPhotoGallery: (Boolean) -> Unit,
    onSecureNow: () -> Unit,
    onToggleLock: () -> Unit,
    xylorynPayPoints: Int,
    engineWarmupSeconds: Int,
    onToggleLights: () -> Unit,
    onToggleEngine: () -> Unit,
    sentryMode: Boolean = false,
    valetMode: Boolean = false,
    guestKeyCode: String? = null,
    onOpenXylorynPay: () -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val haptic = LocalHapticFeedback.current
    val isAr = language == AppLanguage.AR

    var homeSubTab by remember { mutableIntStateOf(0) } // 0 = My Vehicle, 1 = Quick Controls, 2 = XYLORYN Pay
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    modifier = Modifier.size(40.dp),
                    contentDescription = s.brandName
                )
                Spacer(modifier = Modifier.width(12.dp))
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
                            text = "🔋 ${formatLocalizedNumber(status.batteryPercent, language)}%",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "•",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.glassElevated)
                    .border(1.dp, colors.glassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Video / Multi-Angle Photo Showroom Card
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            contentPadding = 0.dp,
            highlightAccent = false
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!showPhotoGallery) {
                    XylorynVideoShowroom(
                        modifier = Modifier.fillMaxSize(),
                        isLooping = isVideoLooping,
                        replayTrigger = videoReplayTrigger,
                        onPlaybackCompleted = onPlaybackCompleted
                    )

                    LiquidGlassPill(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (vehicleArrived) Color(0xFF10B981) else colors.accent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (vehicleArrived && !isVideoLooping) s.vehicleParked else s.vehicleArriving,
                                color = colors.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiquidGlassPill(selected = isVideoLooping, onClick = onToggleLoop) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = s.loopVideo,
                                tint = if (isVideoLooping) colors.accent else colors.textPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        LiquidGlassPill(onClick = onReplayVideo) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = s.replayVideo,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    val angles = remember {
                        listOf(
                            R.drawable.car_angle_45_1 to "45° 1",
                            R.drawable.car_front to "Front",
                            R.drawable.car_angle_45_2 to "45° 2",
                            R.drawable.car_side_1 to "Side L",
                            R.drawable.car_side_2 to "Side R",
                            R.drawable.car_rear to "Rear",
                            R.drawable.car_angle_45_3 to "45° 3",
                            R.drawable.car_angle_45_4 to "45° 4",
                            R.drawable.car_angle_45_5 to "45° 5"
                        )
                    }
                    var selectedIdx by remember { mutableIntStateOf(0) }
                    var scale by remember { mutableFloatStateOf(1f) }

                    Image(
                        painter = painterResource(id = angles[selectedIdx].first),
                        contentDescription = s.vehicleModel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                            .pointerInput(selectedIdx) {
                                detectTransformGestures { _, _, zoom, _ ->
                                    scale = (scale * zoom).coerceIn(1f, 3f)
                                }
                            }
                            .pointerInput(selectedIdx) {
                                detectTapGestures(onDoubleTap = { scale = 1f })
                            }
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        angles.forEachIndexed { idx, (_, label) ->
                            LiquidGlassPill(
                                selected = selectedIdx == idx,
                                onClick = {
                                    selectedIdx = idx
                                    scale = 1f
                                }
                            ) {
                                Text(
                                    text = label,
                                    color = if (selectedIdx == idx) colors.accent else colors.textPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Video / Photos Toggle
                Row(
                    modifier = Modifier
                        .align(if (showPhotoGallery) Alignment.TopEnd else Alignment.BottomEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiquidGlassPill(
                        selected = !showPhotoGallery,
                        onClick = { onSelectPhotoGallery(false) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = s.modeVideo,
                            tint = if (!showPhotoGallery) colors.accent else colors.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    LiquidGlassPill(
                        selected = showPhotoGallery,
                        onClick = { onSelectPhotoGallery(true) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = s.modePhotos,
                            tint = if (showPhotoGallery) colors.accent else colors.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Sub-navigation Tabs (My Vehicle | Controls | XYLORYN Pay)
        val subTabs = if (isAr) {
            listOf("سيارتي", "تحكم سريع", "XYLORYN PAY")
        } else {
            listOf("My Vehicle", "Controls", "XYLORYN Pay")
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
                            .width(if (selected) 46.dp else 0.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.accent else Color.Transparent)
                    )
                }
            }
        }

        if (homeSubTab == 0) {
            // Circular Command Hub (Lock - Large Center Start - Lights/Unlock)
            val isLocked = status.doorsLocked
            val engineOn = status.engineRunning
            val lightsActive = status.headlightsOn || status.taillightsOn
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
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Circle: Lock / Unlock
                CircularRemoteButton(
                    icon = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    label = if (isLocked) (if (isAr) "مقفول" else "Locked") else (if (isAr) "مفتوح" else "Unlocked"),
                    active = isLocked,
                    accent = colors.accent,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        flashPulse = true
                        onToggleLock()
                    }
                )

                // Center Large Circle: Engine Start / Stop
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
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
                                        listOf(colors.glassElevated, colors.glassSurface)
                                    }
                                )
                            )
                            .border(
                                BorderStroke(
                                    width = if (engineOn) 2.dp else 1.5.dp,
                                    color = if (engineOn) Color.White.copy(alpha = 0.5f) else colors.glassBorder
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
                                tint = if (engineOn) Color.White else colors.textPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (engineOn) {
                                    if (isAr) "إيقاف" else "Stop"
                                } else {
                                    if (isAr) "تشغيل" else "Start"
                                },
                                color = if (engineOn) Color.White else colors.textPrimary,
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

                // Right Circle: Lights
                CircularRemoteButton(
                    icon = Icons.Rounded.Lightbulb,
                    label = s.lightsAction,
                    active = lightsActive,
                    accent = colors.accent,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        flashPulse = true
                        onToggleLights()
                    }
                )
            }

            // Active Modes Badges (only when active)
            if (sentryMode || valetMode || guestKeyCode != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sentryMode) {
                        LiquidGlassPill(selected = true) {
                            Text(
                                text = if (isAr) "🛡️ الحراسة نشطة" else "🛡️ Sentry Armed",
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (valetMode) {
                        LiquidGlassPill(selected = true) {
                            Text(
                                text = if (isAr) "🔒 وضع الفاليه" else "🔒 Valet Active",
                                color = Color(0xFFF59E0B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (guestKeyCode != null) {
                        LiquidGlassPill {
                            Text(
                                text = "🔑 $guestKeyCode",
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // "Everything Looks Good" Vehicle Health & Fuel/Battery Card (inspired by reference)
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
                                    else "Your XYLORYN is secured and has no health issues"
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
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Fuel & Range Bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { status.fuelPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF10B981),
                            trackColor = colors.subtleDivider
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatLocalizedNumber(status.fuelPercent, language)}% ${s.fuelLabel} • ${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${formatLocalizedNumber(status.batteryPercent, language)}% (${status.batteryVoltage})",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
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
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = s.smartReminderAction,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = if (status.climateActive) {
                                    if (isAr) "المناخ نشط • ${status.climateTempC}°C" else "Climate Active • ${status.climateTempC}°C"
                                } else {
                                    if (isAr) "جاهز للانطلاق" else "Ready to Drive"
                                },
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        LiquidGlassPill(onClick = onOpenXylorynPay) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFF6D365),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "XYLORYN PAY • $xylorynPayPoints",
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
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
                            Icon(
                                imageVector = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (status.doorsLocked) s.unlockAction else s.lockAction,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (status.headlightsOn || status.taillightsOn) s.lightsOnLabel else s.lightsOffLabel,
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            // XYLORYN Pay VIP Card Sub-tab
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlightAccent = true,
                contentPadding = 18.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFF6D365),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "XYLORYN PAY",
                                    color = Color(0xFFF6D365),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isAr) "خصم 7% في مراكز XYLORYN الرسمية" else "7% Instant Discount at Official Centers",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = "$xylorynPayPoints PTS",
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenXylorynPay()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF14161E),
                            contentColor = Color(0xFFF6D365)
                        )
                    ) {
                        Text(
                            text = if (isAr) "فتح بطاقة XYLORYN PAY" else "Open XYLORYN PAY Pass",
                            fontWeight = FontWeight.Bold
                        )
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
