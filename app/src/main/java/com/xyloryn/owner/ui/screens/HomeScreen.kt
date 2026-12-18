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
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.VehicleStatusData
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
    onToggleTrunk: () -> Unit = {},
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
    val isAr = language == AppLanguage.AR

    val bg = Color(0xFF141619)
    val gold = Color(0xFFE6C875)
    val goldBright = Color(0xFFF6DFA0)
    val mutedText = Color(0xFF9EA5B5)

    var flashPulse by remember { mutableStateOf(false) }
    LaunchedEffect(flashPulse) {
        if (flashPulse) {
            delay(260)
            flashPulse = false
        }
    }

    var holdProgress by remember { mutableFloatStateOf(0f) }
    var isHoldingEngine by remember { mutableStateOf(false) }

    LaunchedEffect(isHoldingEngine) {
        if (isHoldingEngine) {
            holdProgress = 0f
            while (isHoldingEngine && holdProgress < 1f) {
                delay(35)
                holdProgress = (holdProgress + 0.055f).coerceAtMost(1f)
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

    val statusColor by animateColorAsState(
        targetValue = if (flashPulse) goldBright else gold,
        label = "homePulseColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Header Bar (Profile | XYLORYN V7 | Bell)
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = ownerName,
                    tint = Color(0xFFB5BAC6),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onOpenVehicleHealth() }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "XYLORYN",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(gold)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "V7",
                            color = Color(0xFF141619),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Alerts",
                    tint = Color(0xFFB5BAC6),
                    modifier = Modifier
                        .size(25.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (!status.doorsLocked || status.headlightsOn) {
                                onSecureNow()
                            } else {
                                onOpenAi()
                            }
                        }
                )
            }
            // Subtle warm gold glowing hairline divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                gold.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Welcome & Hero Title
        Text(
            text = if (isAr) "أهلاً بعودتك، السائق" else "WELCOME BACK, DRIVER",
            color = mutedText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "XYLORYN V7",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isAr) "إصدار الكربون • سوبركار" else "SUPER EDITION SP • CARBON",
            color = mutedText.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.6.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 3. Seamless Studio Car Hero (blends cleanly into #141619)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.car_angle_45_1),
                contentDescription = s.vehicleModel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft top/bottom fade to guarantee zero seam against #141619
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bg,
                                Color.Transparent,
                                Color.Transparent,
                                bg.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Dual Gold-Bordered Capsule Telemetry Cards (Fuel/Charge % | Range km)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeroStatCapsule(
                icon = Icons.Rounded.BatteryChargingFull,
                value = "${formatLocalizedNumber(status.fuelPercent, language)}%",
                label = if (isAr) "الوقود / الطاقة" else "FUEL ${status.fuelPercent}%",
                gold = gold,
                modifier = Modifier.weight(1f)
            )
            HeroStatCapsule(
                icon = Icons.Rounded.Route,
                value = "${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                label = if (isAr) "المدى المتبقي" else "RANGE",
                gold = gold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Status Chip with Flanking Lines (• CONNECTED • READY)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, gold.copy(alpha = 0.35f))
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1D2027))
                    .border(1.dp, gold.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (status.engineRunning) Color(0xFF10B981) else statusColor)
                    )
                    Text(
                        text = when {
                            status.engineRunning -> if (isAr) "المحرك يعمل • جاهز" else "ENGINE ON • READY"
                            !status.doorsLocked -> if (isAr) "متصل • غير مقفل" else "CONNECTED • UNLOCKED"
                            else -> if (isAr) "متصل • جاهز" else "CONNECTED • READY"
                        },
                        color = Color(0xFFD5DAE6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(gold.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 6. Signature Command Cluster: 4 Flanking Buttons + Large Central Hold-To-Start Engine Button
        val engineOn = status.engineRunning
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Column (Lock / Map)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlankCommandButton(
                    icon = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    label = if (status.doorsLocked) (if (isAr) "مقفل / فتح" else "LOCK / UNLOCK") else (if (isAr) "مفتوح / قفل" else "UNLOCK / LOCK"),
                    active = !status.doorsLocked,
                    gold = gold,
                    isLeft = true,
                    isTop = true,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        flashPulse = true
                        onToggleLock()
                    }
                )
                FlankCommandButton(
                    icon = Icons.Rounded.Luggage,
                    label = if (status.trunkOpen) (if (isAr) "الشنطة مفتوحة" else "TRUNK OPEN") else (if (isAr) "الشنطة" else "TRUNK"),
                    active = status.trunkOpen,
                    gold = gold,
                    isLeft = true,
                    isTop = false,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        flashPulse = true
                        onToggleTrunk()
                    }
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Centerpiece: Large Brushed-Metal Hold-to-Start Engine Button with Glowing White-Gold Ring
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .pointerInput(engineOn) {
                        detectTapGestures(
                            onPress = {
                                isHoldingEngine = true
                                tryAwaitRelease()
                                isHoldingEngine = false
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Outer glowing halo + track + hold progress arc
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 7.dp.toPx()
                    val inset = strokeW / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)

                    // Subtle dark ring track
                    drawArc(
                        color = Color(0xFF282C35),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW)
                    )

                    // Passive warm white-gold glow ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                gold.copy(alpha = 0.25f),
                                Color.White.copy(alpha = if (engineOn) 0.85f else 0.55f),
                                goldBright.copy(alpha = 0.70f),
                                gold.copy(alpha = 0.25f)
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = if (engineOn) 360f else 240f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                    )

                    // Active Hold-to-Start bright white ring progress
                    if (holdProgress > 0f) {
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = holdProgress * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW + 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Brushed Dark Metal Inner Circle
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .shadow(
                            elevation = if (engineOn || isHoldingEngine) 22.dp else 10.dp,
                            shape = CircleShape,
                            ambientColor = gold,
                            spotColor = gold
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = if (engineOn) {
                                    listOf(Color(0xFF2E2A1E), Color(0xFF17191E))
                                } else {
                                    listOf(Color(0xFF2B2F38), Color(0xFF181A20))
                                }
                            )
                        )
                        .border(
                            BorderStroke(1.dp, gold.copy(alpha = if (engineOn || isHoldingEngine) 0.75f else 0.30f)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Hold to start engine",
                            tint = if (engineOn || isHoldingEngine) goldBright else gold,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (engineOn) {
                                if (isAr) "إيقاف" else "HOLD TO STOP"
                            } else {
                                if (isAr) "اضغط مطولاً" else "HOLD TO START"
                            },
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (engineOn && engineWarmupSeconds > 0) {
                                "${status.engineTempC}°C"
                            } else {
                                if (isAr) "المحرك" else "ENGINE"
                            },
                            color = mutedText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Column (Lights / Status)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlankCommandButton(
                    icon = Icons.Rounded.Lightbulb,
                    label = if (status.headlightsOn || status.taillightsOn) {
                        if (isAr) "الأضواء تعمل" else "LIGHTS ON"
                    } else {
                        if (isAr) "الأضواء" else "LIGHTS"
                    },
                    active = status.headlightsOn || status.taillightsOn,
                    gold = gold,
                    isLeft = false,
                    isTop = true,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleLights()
                    }
                )
                FlankCommandButton(
                    icon = Icons.Rounded.DirectionsCar,
                    label = if (isAr) "حالة المركبة" else "VEHICLE",
                    active = false,
                    gold = gold,
                    isLeft = false,
                    isTop = false,
                    onClick = onOpenVehicleHealth
                )
            }
        }

        // Active Mode Chips (Sentry / Valet / Guest Key) if enabled
        if (sentryMode || valetMode || guestKeyCode != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sentryMode) {
                    LiquidGlassPill(selected = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Shield, null, tint = gold, modifier = Modifier.size(13.dp))
                            Text(if (isAr) "الحراسة نشطة" else "Sentry Active", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (valetMode) {
                    LiquidGlassPill(selected = true) {
                        Text(if (isAr) "وضع الفاليه" else "Valet Active", color = Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (guestKeyCode != null) {
                    LiquidGlassPill {
                        Text("KEY $guestKeyCode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Compact Secure/AI Quick Action Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1C1F26))
                    .border(1.dp, gold.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenAi)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "مساعد XYLORYN" else "XYLORYN AI",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!status.doorsLocked || status.headlightsOn) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(gold.copy(alpha = 0.18f))
                        .border(1.dp, gold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            flashPulse = true
                            onSecureNow()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Shield, null, tint = goldBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.smartReminderAction,
                            color = goldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun HeroStatCapsule(
    icon: ImageVector,
    value: String,
    label: String,
    gold: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF23262E), Color(0xFF191C22))
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(gold.copy(alpha = 0.72f), gold.copy(alpha = 0.22f))
                    )
                ),
                RoundedCornerShape(50)
            )
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = gold,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = label,
                color = Color(0xFF9EA5B5),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private class WingButtonShape(
    private val isLeft: Boolean,
    private val isTop: Boolean
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val r = 14f * density.density
        val curve = 16f * density.density
        val path = Path().apply {
            if (isLeft && isTop) {
                moveTo(r, 0f)
                lineTo(w, 0f)
                quadraticTo(w - curve, h * 0.50f, w - curve * 0.45f, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
            } else if (isLeft && !isTop) {
                moveTo(r, 0f)
                lineTo(w - curve * 0.45f, 0f)
                quadraticTo(w - curve, h * 0.50f, w, h)
                lineTo(r, h)
                quadraticTo(0f, h, 0f, h - r)
                lineTo(0f, r)
                quadraticTo(0f, 0f, r, 0f)
            } else if (!isLeft && isTop) {
                moveTo(0f, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(curve * 0.45f, h)
                quadraticTo(curve, h * 0.50f, 0f, 0f)
            } else {
                moveTo(curve * 0.45f, 0f)
                lineTo(w - r, 0f)
                quadraticTo(w, 0f, w, r)
                lineTo(w, h - r)
                quadraticTo(w, h, w - r, h)
                lineTo(0f, h)
                quadraticTo(curve, h * 0.50f, curve * 0.45f, 0f)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
private fun FlankCommandButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    gold: Color,
    isLeft: Boolean = true,
    isTop: Boolean = true,
    onClick: () -> Unit
) {
    val shape = remember(isLeft, isTop) { WingButtonShape(isLeft = isLeft, isTop = isTop) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (active) listOf(gold.copy(alpha = 0.22f), gold.copy(alpha = 0.12f))
                    else listOf(Color(0xFF242830), Color(0xFF1B1E24))
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (active) gold.copy(alpha = 0.78f) else Color(0x2EFFFFFF)
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(
                start = if (isLeft) 8.dp else 14.dp,
                end = if (isLeft) 14.dp else 8.dp,
                top = 8.dp,
                bottom = 8.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) gold else Color(0xFFD5DAE6),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) gold else Color(0xFFB8BFCE),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 2,
            lineHeight = 11.sp,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}
