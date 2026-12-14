package com.xyloryn.owner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import java.util.Calendar
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.LinearProgressIndicator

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
        // Header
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
                    modifier = Modifier.size(44.dp),
                    contentDescription = s.brandName
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${s.homeGreeting} • $ownerName",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = s.vehicleModel,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
            val isArBadge = language == AppLanguage.AR
            val weatherLabel = when (hour) {
                in 5..10 -> if (isArBadge) "🌅 إضاءة الشروق" else "🌅 Dawn Light"
                in 11..16 -> if (isArBadge) "☀️ شمس النهار" else "☀️ Daylight"
                in 17..19 -> if (isArBadge) "🌇 ساعة الغروب" else "🌇 Golden Hour"
                else -> if (isArBadge) "🌙 وضع ليلي" else "🌙 Night Stealth"
            }
            LiquidGlassPill {
                Text(
                    text = weatherLabel,
                    color = colors.accent,
                    fontSize = 10.sp,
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
            highlightAccent = true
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
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = if (vehicleArrived && !isVideoLooping) s.vehicleParked else s.vehicleArriving,
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPill(
                            selected = isVideoLooping,
                            onClick = onToggleLoop
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Autorenew,
                                    contentDescription = s.loopVideo,
                                    tint = if (isVideoLooping) colors.accent else colors.textPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.loopVideo,
                                    color = if (isVideoLooping) colors.accent else colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        LiquidGlassPill(onClick = onReplayVideo) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = s.replayVideo,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.replayVideo,
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                                detectTapGestures(
                                    onDoubleTap = { scale = 1f }
                                )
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

                // Bottom-Right Mode Switcher: Video / Photos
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = s.modeVideo,
                                tint = if (!showPhotoGallery) colors.accent else colors.textPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = s.modeVideo,
                                color = if (!showPhotoGallery) colors.accent else colors.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    LiquidGlassPill(
                        selected = showPhotoGallery,
                        onClick = { onSelectPhotoGallery(true) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Collections,
                                contentDescription = s.modePhotos,
                                tint = if (showPhotoGallery) colors.accent else colors.textPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = s.modePhotos,
                                color = if (showPhotoGallery) colors.accent else colors.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Smart Lock & Lights Reminder Banner
        AnimatedVisibility(
            visible = !status.doorsLocked || status.headlightsOn,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlightAccent = true,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!status.doorsLocked) s.smartReminderUnlocked else s.smartReminderLights,
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LiquidGlassPill(
                        selected = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            flashPulse = true
                            onSecureNow()
                        }
                    ) {
                        Text(
                            text = s.smartReminderAction,
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick Ownership Actions with Haptic Digital Key
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isLocked = status.doorsLocked
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    flashPulse = true
                    onToggleLock()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLocked) colors.accent else colors.glassElevated,
                    contentColor = if (isLocked) Color.White else colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLocked) s.unlockAction else s.lockAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val lightsActive = status.headlightsOn || status.taillightsOn
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    flashPulse = true
                    onToggleLights()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (lightsActive) colors.accent.copy(alpha = 0.16f) else colors.glassElevated,
                    contentColor = if (lightsActive) colors.accent else colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.lightsAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }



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
                            text = if (language == AppLanguage.AR) "🛡️ الحراسة نشطة" else "🛡️ Sentry Armed",
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (valetMode) {
                    LiquidGlassPill(selected = true) {
                        Text(
                            text = if (language == AppLanguage.AR) "🔒 وضع الفاليه" else "🔒 Valet Active",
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

        // Remote Start Engine (Warm-Up) + XYLORYN PAY Card
        val isArHome = language == AppLanguage.AR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val engineOn = status.engineRunning
            var holdProgress by remember { mutableStateOf(0f) }
            var isHoldingEngine by remember { mutableStateOf(false) }
            LaunchedEffect(isHoldingEngine) {
                if (isHoldingEngine) {
                    holdProgress = 0f
                    while (isHoldingEngine && holdProgress < 1f) {
                        delay(45)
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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (engineOn) Color(0xFFD91E2A) else colors.glassElevated)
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
                    LinearProgressIndicator(
                        progress = { holdProgress },
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).height(3.dp),
                        color = Color.White,
                        trackColor = Color.Transparent
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        tint = if (engineOn) Color.White else colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (engineOn) {
                                if (isArHome) "إيقاف المحرك" else "STOP ENGINE"
                            } else {
                                if (isArHome) "اضغط مطولاً للتشغيل" else "HOLD TO START"
                            },
                            color = if (engineOn) Color.White else colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (engineOn) {
                            Text(
                                text = if (isArHome) "تسخين ${status.engineTempC}°C (${engineWarmupSeconds}ث)" else "Warming ${status.engineTempC}°C (${engineWarmupSeconds}s)",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            if (false) Button(
                onClick = {},
                modifier = Modifier.size(0.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (engineOn) Color(0xFFD91E2A) else colors.glassElevated,
                    contentColor = if (engineOn) Color.White else colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (engineOn) {
                            if (isArHome) "إيقاف المحرك" else "STOP ENGINE"
                        } else {
                            if (isArHome) "تشغيل وتسخين" else "START ENGINE"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (engineOn) {
                        Text(
                            text = if (isArHome) "تسخين ${status.engineTempC}°C (${engineWarmupSeconds}ث)" else "Warming ${status.engineTempC}°C (${engineWarmupSeconds}s)",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenXylorynPay()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF14161E),
                    contentColor = Color(0xFFF6D365)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = Color(0xFFF6D365),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "XYLORYN PAY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF6D365),
                        maxLines = 1
                    )
                    Text(
                        text = if (isArHome) "خصم 7% • $xylorynPayPoints نقطة" else "7% OFF • $xylorynPayPoints PTS",
                        fontSize = 10.sp,
                        color = Color(0xFFD4AF37),
                        maxLines = 1
                    )
                }
            }
        }

        // Compact Status Summary (Fuel & Battery)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalGasStation,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.fuelLabel,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.fuelPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.batteryLabel,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.batteryPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = status.batteryVoltage,
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Security & Lighting State Readout
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            highlightAccent = flashPulse,
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                    color = statusTextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (status.headlightsOn || status.taillightsOn) s.lightsOnLabel else s.lightsOffLabel,
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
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
