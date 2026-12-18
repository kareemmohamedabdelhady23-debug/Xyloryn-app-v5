package com.xyloryn.owner.ui.screens

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.AirlineSeatReclineNormal
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.features.controls.ui.components.ControlTiresSection
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.SecurityLogEntry
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.notifications.ActiveMediaInfo
import com.xyloryn.owner.notifications.XylorynMediaNotificationListener
import com.xyloryn.owner.notifications.XylorynSoundPlayer
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

private enum class ControlSubTab(val titleEn: String, val titleAr: String) {
    CONTROLS("Controls", "التحكم"),
    TIRES("Tires", "الإطارات"),
    LIGHTS("Lights", "الإضاءة")
}

private enum class ThermalMode(val labelEn: String, val labelAr: String) {
    OFF("Off", "إيقاف"),
    COOL("Cool", "تبريد"),
    HEAT("Heat", "تدفئة")
}

@Composable
fun ControlsScreen(
    status: VehicleStatusData,
    language: AppLanguage,
    notifications: List<OwnerNotification>,
    demoAlertsEnabled: Boolean,
    sentryMode: Boolean,
    valetMode: Boolean,
    guestKeyCode: String?,
    guestKeyExpiryMillis: Long,
    securityLogs: List<SecurityLogEntry>,
    onTriggerAlarmTest: () -> Unit,
    onToggleSentryMode: () -> Unit,
    onToggleValetMode: (String?) -> Boolean,
    onGenerateGuestKey: (Int) -> Unit,
    onRevokeGuestKey: () -> Unit,
    onSendCockpitAngle: (Int) -> Unit,
    onToggleLock: () -> Unit,
    onToggleTrunk: () -> Unit,
    onSetHeadlights: (Boolean) -> Unit,
    onSetDrl: (Boolean) -> Unit,
    onSetTaillights: (Boolean) -> Unit,
    onSetAmbient: (Boolean) -> Unit,
    onToggleClimate: () -> Unit,
    onAdjustClimateTemp: (Int) -> Unit,
    onToggleEngine: () -> Unit,
    onToggleCheckEngineTest: () -> Unit,
    onToggleDemoAlerts: (Boolean) -> Unit,
    onCheckWebMessages: () -> Unit,
    onDeleteNotification: (String) -> Unit,
    onClearNotifications: () -> Unit,
    onReinflateTire: (TirePosition) -> Unit,
    ambientRgbHex: String = "#E6C875",
    onSetAmbientRgb: (String) -> Unit = {},
    onSimulateTirePuncture: (TirePosition) -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    val bg = Color(0xFF141619)
    val gold = Color(0xFFE6C875)
    val goldBright = Color(0xFFF6DFA0)
    val mutedText = Color(0xFF9EA5B5)

    var selectedSubTab by remember { mutableStateOf(ControlSubTab.CONTROLS) }
    var isMusicPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }
    var activeMedia by remember { mutableStateOf<ActiveMediaInfo?>(null) }
    var hasMediaPerm by remember { mutableStateOf(XylorynMediaNotificationListener.isNotificationAccessGranted(context)) }

    val maxVol = remember { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }
    var mediaVolume by remember {
        mutableFloatStateOf((audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8).toFloat() / maxVol.toFloat())
    }

    // Climate customization states
    var climateSliderTemp by remember(status.climateTempC) { mutableFloatStateOf(status.climateTempC.toFloat().coerceIn(16f, 28f)) }
    var climateTimerMin by remember { mutableIntStateOf(10) } // 0 = Off, 10, 15, 30
    var driverSeatThermal by remember { mutableStateOf(ThermalMode.HEAT) }
    var wheelThermal by remember { mutableStateOf(ThermalMode.OFF) }
    var passengerSeatThermal by remember { mutableStateOf(ThermalMode.OFF) }

    LaunchedEffect(Unit) {
        while (true) {
            hasMediaPerm = XylorynMediaNotificationListener.isNotificationAccessGranted(context)
            if (hasMediaPerm) {
                val info = XylorynMediaNotificationListener.getActiveMedia(context)
                activeMedia = info
                if (info != null) isMusicPlaying = info.isPlaying
            } else {
                isMusicPlaying = audioManager?.isMusicActive == true
            }
            delay(2000)
        }
    }

    fun dispatchMediaKey(keyCode: Int) {
        audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    fun nextThermal(current: ThermalMode): ThermalMode = when (current) {
        ThermalMode.OFF -> ThermalMode.HEAT
        ThermalMode.HEAT -> ThermalMode.COOL
        ThermalMode.COOL -> ThermalMode.OFF
    }

    val anyTirePunctured = status.tireFL.punctured ||
        status.tireFR.punctured ||
        status.tireRL.punctured ||
        status.tireRR.punctured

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
        // 1. Top Brand Header (XYLORYN V7 | • CONNECTED • ONLINE | Sync)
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
                            .background(Color(0xFF10B981))
                    )
                    Text(
                        text = if (isAr) "متصل • أونلاين" else "CONNECTED • ONLINE",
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
                    .border(1.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCheckWebMessages()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Sync",
                    tint = gold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Subtle Sub-Tab Selector (Controls | Tires | Lights)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ControlSubTab.entries.forEach { tab ->
                val isSelected = tab == selectedSubTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) gold.copy(alpha = 0.20f) else Color(0xFF1C1F25))
                        .border(
                            1.dp,
                            if (isSelected) gold.copy(alpha = 0.72f) else Color(0x22FFFFFF),
                            RoundedCornerShape(50)
                        )
                        .clickable { selectedSubTab = tab }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAr) tab.titleAr else tab.titleEn,
                        color = if (isSelected) gold else mutedText,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        when (selectedSubTab) {
            ControlSubTab.CONTROLS -> {
                // Section Title: CONTROLS
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isAr) "التحكم" else "CONTROLS",
                        color = gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, null, tint = mutedText, modifier = Modifier.size(13.dp))
                        val lockLabel = if (status.doorsLocked) (if (isAr) "مقفل" else "LOCKED") else (if (isAr) "مفتوح" else "UNLOCKED")
                        Text(
                            text = "$lockLabel • ${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm.uppercase()} ${if (isAr) "مدى" else "RANGE"}",
                            color = mutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                // Seamless Side-Profile Supercar Hero
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.car_side_1),
                        contentDescription = "XYLORYN Supercar Side Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        bg.copy(alpha = 0.45f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        bg.copy(alpha = 0.70f)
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
                }

                // 3 Compact Status Chips (DOORS | FUEL | TRUNK)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactStatusChip(
                        icon = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                        label = if (isAr) {
                            if (status.doorsLocked) "الأبواب: مقفلة" else "الأبواب: مفتوحة"
                        } else {
                            if (status.doorsLocked) "DOORS: LOCKED" else "DOORS: OPEN"
                        },
                        gold = gold,
                        highlight = !status.doorsLocked,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleLock()
                        }
                    )
                    CompactStatusChip(
                        icon = Icons.Rounded.PowerSettingsNew,
                        label = if (isAr) "الوقود: ${status.fuelPercent}%" else "FUEL: ${status.fuelPercent}%",
                        gold = gold,
                        highlight = status.engineRunning,
                        modifier = Modifier.weight(0.88f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleEngine()
                        }
                    )
                    CompactStatusChip(
                        icon = Icons.Rounded.Luggage,
                        label = if (isAr) {
                            if (status.trunkOpen) "الشنطة: مفتوحة" else "الشنطة: مغلقة"
                        } else {
                            if (status.trunkOpen) "TRUNK: OPEN" else "TRUNK: CLOSED"
                        },
                        gold = gold,
                        highlight = status.trunkOpen,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTrunk()
                        }
                    )
                }

                // 4 Signature Glowing Circular Remote Buttons (Climate | Trunk | Horn | Lights)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RemoteCircleButton(
                        icon = Icons.Rounded.AcUnit,
                        label = if (isAr) "المكيف" else "Climate",
                        active = status.climateActive,
                        gold = gold,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleClimate()
                        }
                    )
                    RemoteCircleButton(
                        icon = Icons.Rounded.Luggage,
                        label = if (isAr) "الشنطة" else "Trunk",
                        active = status.trunkOpen,
                        gold = gold,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTrunk()
                        }
                    )
                    RemoteCircleButton(
                        icon = Icons.Rounded.Campaign,
                        label = if (isAr) "البوري" else "Horn",
                        active = false,
                        gold = gold,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            XylorynSoundPlayer.playAlertChime(context)
                            onSetHeadlights(true)
                            onTriggerAlarmTest()
                        }
                    )
                    RemoteCircleButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = if (isAr) "الأضواء" else "Lights",
                        active = status.headlightsOn,
                        gold = gold,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSetHeadlights(!status.headlightsOn)
                        }
                    )
                }

                // Signature CLIMATE CONTROL Card with Curved Arc Slider!
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    highlightAccent = status.climateActive,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AcUnit, null, tint = gold, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isAr) "التحكم في المكيف" else "CLIMATE CONTROL",
                                color = gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${formatLocalizedNumber(climateSliderTemp.toInt(), language)}°C",
                                color = goldBright,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                CurvedTempArcSlider(
                                    value = climateSliderTemp,
                                    min = 16f,
                                    max = 28f,
                                    gold = gold,
                                    onValueChange = { newVal ->
                                        val oldInt = climateSliderTemp.toInt()
                                        climateSliderTemp = newVal
                                        val newInt = newVal.toInt()
                                        if (newInt != oldInt) {
                                            onAdjustClimateTemp(newInt - status.climateTempC)
                                        }
                                    }
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("16°C", color = mutedText, fontSize = 11.sp)
                                    Text("28°C", color = mutedText, fontSize = 11.sp)
                                }
                            }
                        }

                        // Timer Selector Pills: Off | 10m | 15m | 30m
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0, 10, 15, 30).forEach { min ->
                                val sel = climateTimerMin == min
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (sel) gold else Color(0xFF282C34))
                                        .border(
                                            1.dp,
                                            if (sel) goldBright else Color(0x28FFFFFF),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            climateTimerMin = min
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (min == 0) (if (isAr) "إيقاف" else "Off") else "${min}m",
                                        color = if (sel) Color(0xFF141619) else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = gold.copy(alpha = 0.22f))

                        // 3-Column Thermal Bar: Driver Heat | Steering | Passenger Heat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ThermalChipCell(
                                icon = if (driverSeatThermal == ThermalMode.COOL) Icons.Rounded.AcUnit else Icons.Rounded.AirlineSeatReclineNormal,
                                label = if (isAr) "مقعد السائق" else "Driver Heat",
                                mode = driverSeatThermal,
                                gold = gold,
                                modifier = Modifier.weight(1f),
                                onClick = { driverSeatThermal = nextThermal(driverSeatThermal) }
                            )
                            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color(0x2EFFFFFF)))
                            ThermalChipCell(
                                icon = Icons.Rounded.Whatshot,
                                label = if (isAr) "المقود" else "Steering",
                                mode = wheelThermal,
                                gold = gold,
                                modifier = Modifier.weight(0.95f),
                                onClick = { wheelThermal = nextThermal(wheelThermal) }
                            )
                            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color(0x2EFFFFFF)))
                            ThermalChipCell(
                                icon = if (passengerSeatThermal == ThermalMode.COOL) Icons.Rounded.AcUnit else Icons.Rounded.AirlineSeatReclineNormal,
                                label = if (isAr) "مقعد الراكب" else "Passenger Heat",
                                mode = passengerSeatThermal,
                                gold = gold,
                                modifier = Modifier.weight(1f),
                                onClick = { passengerSeatThermal = nextThermal(passengerSeatThermal) }
                            )
                        }
                    }
                }

                // Signature NOW PLAYING Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.VolumeUp, null, tint = gold, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isAr) "قيد التشغيل الآن" else "NOW PLAYING",
                                color = gold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val artBmp = activeMedia?.albumArt
                                if (artBmp != null) {
                                    Image(
                                        bitmap = artBmp.asImageBitmap(),
                                        contentDescription = "Album Art",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.xyloryn_company_logo),
                                        contentDescription = "XYLORYN Media",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    )
                                }
                                Column(modifier = Modifier.padding(end = 6.dp)) {
                                    Text(
                                        text = activeMedia?.title ?: (if (isAr) "صوت النظام" else "XYLORYN AUDIO"),
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeMedia?.artist ?: (if (isMusicPlaying) (if (isAr) "يعمل الآن" else "Playing on device") else (if (isAr) "جاهز للتشغيل" else "Standby")),
                                        color = mutedText,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastRewind,
                                    contentDescription = "Previous",
                                    tint = gold,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                                        .padding(3.dp)
                                )
                                Icon(
                                    imageVector = if (isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = goldBright,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(gold.copy(alpha = 0.16f))
                                        .clickable {
                                            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                                            isMusicPlaying = !isMusicPlaying
                                        }
                                        .padding(5.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.FastForward,
                                    contentDescription = "Next",
                                    tint = gold,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }
                                        .padding(3.dp)
                                )
                            }
                        }

                        // Volume Slider styled like the yellow track in mockup
                        Slider(
                            value = mediaVolume,
                            onValueChange = { v ->
                                mediaVolume = v
                                audioManager?.setStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    (v * maxVol).toInt().coerceIn(0, maxVol),
                                    0
                                )
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = goldBright,
                                activeTrackColor = gold,
                                inactiveTrackColor = Color(0xFF343842)
                            ),
                            modifier = Modifier.fillMaxWidth().height(26.dp)
                        )
                    }
                }
            }

            ControlSubTab.TIRES -> {
                ControlTiresSection(
                    status = status,
                    isAr = isAr,
                    anyTirePunctured = anyTirePunctured,
                    onReinflateTire = onReinflateTire,
                    onSimulateTirePuncture = onSimulateTirePuncture
                )
            }

            ControlSubTab.LIGHTS -> {
                LightsStudioSection(
                    status = status,
                    isAr = isAr,
                    bg = bg,
                    gold = gold,
                    goldBright = goldBright,
                    mutedText = mutedText,
                    ambientRgbHex = ambientRgbHex,
                    onSetHeadlights = onSetHeadlights,
                    onSetDrl = onSetDrl,
                    onSetTaillights = onSetTaillights,
                    onSetAmbient = onSetAmbient,
                    onSetAmbientRgb = onSetAmbientRgb
                )
            }
        }
    }
}

@Composable
private fun CompactStatusChip(
    icon: ImageVector,
    label: String,
    gold: Color,
    highlight: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlight) gold.copy(alpha = 0.16f) else Color(0xFF1E2128))
            .border(
                1.dp,
                if (highlight) gold.copy(alpha = 0.60f) else Color(0x28FFFFFF),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = if (highlight) gold else Color(0xFF9EA5B5), modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = if (highlight) gold else Color(0xFFD5DAE6),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RemoteCircleButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    gold: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(
                    elevation = if (active) 16.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = gold,
                    spotColor = gold
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (active) {
                            listOf(gold.copy(alpha = 0.35f), Color(0xFF1B1E24))
                        } else {
                            listOf(Color(0xFF282B33), Color(0xFF17191E))
                        }
                    )
                )
                .border(
                    BorderStroke(
                        if (active) 1.5.dp else 1.dp,
                        if (active) gold else Color(0x4DE6C875)
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFFF6DFA0) else gold,
                modifier = Modifier.size(25.dp)
            )
        }
        Text(
            text = label,
            color = if (active) gold else Color(0xFFD5DAE6),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CurvedTempArcSlider(
    value: Float,
    min: Float,
    max: Float,
    gold: Color,
    onValueChange: (Float) -> Unit
) {
    val fraction = ((value - min) / (max - min)).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .pointerInput(min, max) {
                detectTapGestures { offset ->
                    val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(min + f * (max - min))
                }
            }
            .pointerInput(min, max) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val f = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(min + f * (max - min))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pad = 16.dp.toPx()
            val startX = pad
            val endX = w - pad
            val baseY = h * 0.72f
            val peakY = h * 0.16f

            // Quadratic Bezier curve helper
            fun quadPoint(t: Float): Offset {
                val inv = 1f - t
                val x = inv * inv * startX + 2f * inv * t * (w / 2f) + t * t * endX
                val y = inv * inv * baseY + 2f * inv * t * peakY + t * t * baseY
                return Offset(x, y)
            }

            // Full track path
            val trackPath = Path().apply {
                moveTo(startX, baseY)
                quadraticTo(w / 2f, peakY, endX, baseY)
            }
            drawPath(
                path = trackPath,
                color = Color(0xFF343842),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )

            // Active cool-to-gold gradient curve up to thumb
            val activePath = Path()
            val steps = 32
            for (i in 0..steps) {
                val t = (i.toFloat() / steps.toFloat()) * fraction
                val pt = quadPoint(t)
                if (i == 0) activePath.moveTo(pt.x, pt.y) else activePath.lineTo(pt.x, pt.y)
            }
            drawPath(
                path = activePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF60A5FA), gold, Color(0xFFF6DFA0)),
                    startX = startX,
                    endX = endX
                ),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )

            // Glowing thumb knob
            val thumbPt = quadPoint(fraction)
            drawCircle(
                color = gold.copy(alpha = 0.28f),
                radius = 15.dp.toPx(),
                center = thumbPt
            )
            drawCircle(
                color = Color(0xFFF6DFA0),
                radius = 9.dp.toPx(),
                center = thumbPt
            )
            drawCircle(
                color = gold,
                radius = 7.dp.toPx(),
                center = thumbPt
            )
        }
    }
}

@Composable
private fun ThermalChipCell(
    icon: ImageVector,
    label: String,
    mode: ThermalMode,
    gold: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val activeColor = when (mode) {
        ThermalMode.HEAT -> gold
        ThermalMode.COOL -> Color(0xFF60A5FA)
        ThermalMode.OFF -> Color(0xFF9EA5B5)
    }
    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = activeColor, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = if (mode == ThermalMode.OFF) Color(0xFFB5BAC6) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LightToggleRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF141619),
                checkedTrackColor = colors.accent
            )
        )
    }
}

private enum class LightingMood(
    val labelEn: String,
    val labelAr: String
) {
    SHOWROOM("Showroom", "صالة عرض"),
    TRACK("Track", "حلبة"),
    LOUNGE("Lounge", "لاونج"),
    STEALTH("Stealth", "تخفي")
}

private data class AmbientSwatch(
    val hex: String,
    val color: Color,
    val nameEn: String,
    val nameAr: String
)

private fun parseSafeHexColor(hex: String, fallback: Color = Color(0xFFE6C875)): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(if (hex.startsWith("#")) hex else "#$hex"))
    }.getOrDefault(fallback)
}

private fun colorToHexRgb(r: Int, g: Int, b: Int): String {
    return String.format("#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
}

@Composable
private fun LightsStudioSection(
    status: VehicleStatusData,
    isAr: Boolean,
    bg: Color,
    gold: Color,
    goldBright: Color,
    mutedText: Color,
    ambientRgbHex: String,
    onSetHeadlights: (Boolean) -> Unit,
    onSetDrl: (Boolean) -> Unit,
    onSetTaillights: (Boolean) -> Unit,
    onSetAmbient: (Boolean) -> Unit,
    onSetAmbientRgb: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val swatches = remember {
        listOf(
            AmbientSwatch("#E6C875", Color(0xFFE6C875), "Warm Gold", "ذهبي دافئ"),
            AmbientSwatch("#E53935", Color(0xFFE53935), "Blood Red", "أحمر قاني"),
            AmbientSwatch("#1E6BFF", Color(0xFF1E6BFF), "Sapphire Blue", "أزرق ياقوتي"),
            AmbientSwatch("#F8FAFC", Color(0xFFF8FAFC), "Arctic White", "أبيض ثلجي"),
            AmbientSwatch("#10B981", Color(0xFF10B981), "Emerald Green", "أخضر زمردي"),
            AmbientSwatch("#8B5CF6", Color(0xFF8B5CF6), "Violet", "بنفسجي")
        )
    }

    var selectedMood by remember { mutableStateOf<LightingMood?>(LightingMood.SHOWROOM) }
    var welcomeSequenceEnabled by remember { mutableStateOf(true) }
    var followMeHomeSec by remember { mutableIntStateOf(30) } // 0 = Off, 15, 30, 60
    var ambientBrightness by remember { mutableFloatStateOf(0.90f) }
    var showCustomColorDialog by remember { mutableStateOf(false) }

    val activeAmbientColor = remember(ambientRgbHex) { parseSafeHexColor(ambientRgbHex, gold) }
    val welcomePulse = remember { Animatable(0f) }

    val isCustomHex = remember(ambientRgbHex) {
        swatches.none { it.hex.equals(ambientRgbHex, ignoreCase = true) }
    }

    fun triggerWelcomeTest() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            welcomePulse.snapTo(0f)
            welcomePulse.animateTo(1f, animationSpec = tween(durationMillis = 360))
            welcomePulse.animateTo(0.25f, animationSpec = tween(durationMillis = 220))
            welcomePulse.animateTo(1f, animationSpec = tween(durationMillis = 340))
            welcomePulse.animateTo(0f, animationSpec = tween(durationMillis = 520))
        }
    }

    fun applyMood(mood: LightingMood) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        selectedMood = mood
        when (mood) {
            LightingMood.SHOWROOM -> {
                onSetHeadlights(true)
                onSetDrl(true)
                onSetTaillights(true)
                onSetAmbient(true)
                onSetAmbientRgb("#E6C875")
                ambientBrightness = 1.0f
                welcomeSequenceEnabled = true
            }
            LightingMood.TRACK -> {
                onSetHeadlights(true)
                onSetDrl(true)
                onSetTaillights(true)
                onSetAmbient(true)
                onSetAmbientRgb("#E53935")
                ambientBrightness = 0.90f
                welcomeSequenceEnabled = true
            }
            LightingMood.LOUNGE -> {
                onSetHeadlights(false)
                onSetDrl(true)
                onSetTaillights(true)
                onSetAmbient(true)
                onSetAmbientRgb("#E6C875")
                ambientBrightness = 0.40f
            }
            LightingMood.STEALTH -> {
                onSetHeadlights(false)
                onSetDrl(false)
                onSetTaillights(false)
                onSetAmbient(false)
                welcomeSequenceEnabled = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Supercar Preview with Live Ambient Floor Underglow & Callouts
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bg)
        ) {
            // Dynamic floor underglow + top subtle aura responding to selected ambient color & brightness
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseIntensity = if (status.ambientOn) ambientBrightness.coerceIn(0f, 1f) else 0f
                val pulseBoost = welcomePulse.value * 0.45f
                val effectiveAlpha = (baseIntensity * 0.62f + pulseBoost).coerceIn(0f, 0.92f)
                val glowColor = if (welcomePulse.value > 0.05f && !status.ambientOn) gold else activeAmbientColor

                if (effectiveAlpha > 0.01f) {
                    // Wide atmospheric tint behind car
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = (effectiveAlpha * 0.34f).coerceIn(0f, 0.45f)),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.46f, size.height * 0.56f),
                            radius = size.width * 0.52f
                        ),
                        center = Offset(size.width * 0.46f, size.height * 0.56f),
                        radius = size.width * 0.52f
                    )
                }

                // Subtle bottom reflection glow under tires & splitter
                if (effectiveAlpha > 0.01f) {
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = effectiveAlpha),
                                glowColor.copy(alpha = effectiveAlpha * 0.38f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.45f, size.height * 0.78f),
                            radius = size.width * 0.44f
                        ),
                        topLeft = Offset(size.width * 0.02f, size.height * 0.63f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.32f)
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.car_angle_45_1),
                contentDescription = "XYLORYN Lighting Studio Preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
            )

            // Seamless obsidian edge blending into #141619
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bg.copy(alpha = 0.65f),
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
                            colors = listOf(
                                bg.copy(alpha = 0.85f),
                                Color.Transparent,
                                Color.Transparent,
                                bg.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Second crisp under-chassis neon strip drawn right over the floor reflection
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseIntensity = if (status.ambientOn) ambientBrightness.coerceIn(0f, 1f) else 0f
                val pulseBoost = welcomePulse.value * 0.65f
                val floorAlpha = (baseIntensity * 0.58f + pulseBoost).coerceIn(0f, 0.90f)
                val glowColor = if (welcomePulse.value > 0.05f && !status.ambientOn) gold else activeAmbientColor

                if (floorAlpha > 0.01f) {
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = floorAlpha),
                                glowColor.copy(alpha = floorAlpha * 0.32f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.44f, size.height * 0.79f),
                            radius = size.width * 0.36f
                        ),
                        topLeft = Offset(size.width * 0.08f, size.height * 0.69f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.72f, size.height * 0.19f)
                    )
                }

                // Subtle headlight pulse flash on Welcome Test
                if (welcomePulse.value > 0.04f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = welcomePulse.value * 0.65f),
                                goldBright.copy(alpha = welcomePulse.value * 0.30f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.43f, size.height * 0.49f),
                            radius = size.width * 0.14f
                        ),
                        center = Offset(size.width * 0.43f, size.height * 0.49f),
                        radius = size.width * 0.14f
                    )
                }

                // Thin gold leader line to headlight callout
                val lineColor = if (status.headlightsOn || welcomePulse.value > 0.1f) gold.copy(alpha = 0.85f) else Color(0x44FFFFFF)
                drawLine(
                    color = lineColor,
                    start = Offset(size.width * 0.32f, size.height * 0.14f),
                    end = Offset(size.width * 0.37f, size.height * 0.14f),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    color = lineColor,
                    start = Offset(size.width * 0.37f, size.height * 0.14f),
                    end = Offset(size.width * 0.42f, size.height * 0.46f),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawCircle(
                    color = lineColor,
                    radius = 2.6.dp.toPx(),
                    center = Offset(size.width * 0.42f, size.height * 0.46f)
                )

                // Thin gold leader line to welcome / DRL callout
                val drlLineColor = if (status.drlOn || welcomeSequenceEnabled) gold.copy(alpha = 0.8f) else Color(0x44FFFFFF)
                drawLine(
                    color = drlLineColor,
                    start = Offset(size.width * 0.42f, size.height * 0.51f),
                    end = Offset(size.width * 0.57f, size.height * 0.84f),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    color = drlLineColor,
                    start = Offset(size.width * 0.57f, size.height * 0.84f),
                    end = Offset(size.width * 0.67f, size.height * 0.84f),
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            // Callout Pill 1 (Top-Left): LED HEADLIGHTS ON/OFF
            LightCalloutPill(
                text = if (isAr) {
                    if (status.headlightsOn) "المصابيح الأمامية: تعمل" else "المصابيح الأمامية: مطفأة"
                } else {
                    if (status.headlightsOn) "LED HEADLIGHTS ON" else "LED HEADLIGHTS OFF"
                },
                dotColor = if (status.headlightsOn) gold else mutedText,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 12.dp)
            )

            // Callout Pill 2 (Bottom-Right): WELCOME READY / DRL ACTIVE
            LightCalloutPill(
                text = if (isAr) {
                    when {
                        welcomeSequenceEnabled -> "الترحيب جاهز"
                        status.drlOn -> "الإضاءة النهارية تعمل"
                        else -> "وضع الاستعداد"
                    }
                } else {
                    when {
                        welcomeSequenceEnabled -> "WELCOME READY"
                        status.drlOn -> "DRL ACTIVE"
                        else -> "STANDBY"
                    }
                },
                dotColor = if (welcomeSequenceEnabled || status.drlOn) gold else mutedText,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 18.dp)
            )
        }

        // 2. Four Lighting Moods / Scenes Row: Showroom | Track | Lounge | Stealth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LightingMood.entries.forEach { mood ->
                val isSelected = selectedMood == mood
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSelected) Color(0xFF282419) else Color(0xFF1B1E24)
                        )
                        .border(
                            width = if (isSelected) 1.4.dp else 1.dp,
                            color = if (isSelected) gold else Color(0x28FFFFFF),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { applyMood(mood) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAr) mood.labelAr else mood.labelEn,
                        color = if (isSelected) goldBright else Color(0xFFD0D5E0),
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. EXTERIOR LIGHTING Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            highlightAccent = status.headlightsOn || status.drlOn || status.taillightsOn,
            contentPadding = 16.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = gold, modifier = Modifier.size(17.dp))
                    Text(
                        text = if (isAr) "الإضاءة الخارجية" else "EXTERIOR LIGHTING",
                        color = gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }

                ExteriorLightRow(
                    icon = Icons.Rounded.Flare,
                    title = if (isAr) "المصابيح الأمامية" else "Headlights",
                    checked = status.headlightsOn,
                    gold = gold,
                    mutedText = mutedText,
                    isAr = isAr,
                    onToggle = {
                        selectedMood = null
                        onSetHeadlights(!status.headlightsOn)
                    }
                )
                HorizontalDivider(color = Color(0x1EFFFFFF))

                ExteriorLightRow(
                    icon = Icons.Rounded.WbSunny,
                    title = if (isAr) "الإضاءة النهارية" else "Daytime Running Lights",
                    checked = status.drlOn,
                    gold = gold,
                    mutedText = mutedText,
                    isAr = isAr,
                    onToggle = {
                        selectedMood = null
                        onSetDrl(!status.drlOn)
                    }
                )
                HorizontalDivider(color = Color(0x1EFFFFFF))

                ExteriorLightRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = if (isAr) "المصابيح الخلفية" else "Taillights",
                    checked = status.taillightsOn,
                    gold = gold,
                    mutedText = mutedText,
                    isAr = isAr,
                    onToggle = {
                        selectedMood = null
                        onSetTaillights(!status.taillightsOn)
                    }
                )
                HorizontalDivider(color = Color(0x1EFFFFFF))

                // Welcome Sequence + Test button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = gold, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isAr) "تسلسل الترحيب" else "Welcome Sequence",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(gold.copy(alpha = 0.14f))
                                .border(1.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                                .clickable { triggerWelcomeTest() }
                                .padding(horizontal = 9.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isAr) "تجربة" else "Test",
                                color = goldBright,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (welcomeSequenceEnabled) (if (isAr) "تشغيل" else "ON") else (if (isAr) "إيقاف" else "OFF"),
                            color = if (welcomeSequenceEnabled) gold else mutedText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = welcomeSequenceEnabled,
                            onCheckedChange = {
                                selectedMood = null
                                welcomeSequenceEnabled = it
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFFFFFFF),
                                checkedTrackColor = gold,
                                uncheckedThumbColor = Color(0xFF9EA5B5),
                                uncheckedTrackColor = Color(0xFF2B2F38)
                            )
                        )
                    }
                }
                HorizontalDivider(color = Color(0x1EFFFFFF))

                // Follow Me Home timer row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, null, tint = gold, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isAr) "مرافقة للمنزل" else "Follow Me Home",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(0, 15, 30, 60).forEach { sec ->
                            val sel = followMeHomeSec == sec
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (sel) gold else Color(0xFF22262E))
                                    .border(
                                        1.dp,
                                        if (sel) goldBright else Color(0x28FFFFFF),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        followMeHomeSec = sec
                                    }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (sec == 0) (if (isAr) "إيقاف" else "Off") else "${sec}s",
                                    color = if (sel) Color(0xFF141619) else Color(0xFFD0D5E0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. AMBIENT CABIN GLOW Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            highlightAccent = status.ambientOn,
            contentPadding = 16.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WbSunny, null, tint = gold, modifier = Modifier.size(17.dp))
                        Text(
                            text = if (isAr) "الإضاءة المحيطية للمقصورة" else "AMBIENT CABIN GLOW",
                            color = gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (status.ambientOn) (if (isAr) "تشغيل" else "ON") else (if (isAr) "إيقاف" else "OFF"),
                            color = if (status.ambientOn) gold else mutedText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = status.ambientOn,
                            onCheckedChange = {
                                selectedMood = null
                                onSetAmbient(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFFFFFFF),
                                checkedTrackColor = gold,
                                uncheckedThumbColor = Color(0xFF9EA5B5),
                                uncheckedTrackColor = Color(0xFF2B2F38)
                            )
                        )
                    }
                }

                // 6 Glowing Circular Color Swatches + Custom (+) Picker Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    swatches.forEach { swatch ->
                        val isSelected = ambientRgbHex.equals(swatch.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(
                                    elevation = if (isSelected) 12.dp else 4.dp,
                                    shape = CircleShape,
                                    ambientColor = swatch.color,
                                    spotColor = swatch.color
                                )
                                .clip(CircleShape)
                                .background(swatch.color.copy(alpha = if (status.ambientOn) 1f else 0.45f))
                                .border(
                                    width = if (isSelected) 2.2.dp else 1.2.dp,
                                    color = if (isSelected) Color.White else swatch.color.copy(alpha = 0.65f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedMood = null
                                    if (!status.ambientOn) onSetAmbient(true)
                                    onSetAmbientRgb(swatch.hex)
                                }
                        )
                    }

                    // Custom RGB Color Picker (+) Button
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isCustomHex) activeAmbientColor.copy(alpha = 0.35f) else Color(0xFF20242C))
                            .border(
                                width = if (isCustomHex) 2.dp else 1.2.dp,
                                color = if (isCustomHex) activeAmbientColor else Color(0x45FFFFFF),
                                shape = CircleShape
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showCustomColorDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = if (isAr) "لون مخصص" else "Custom Color",
                            tint = if (isCustomHex) Color.White else Color(0xFFD5DAE6),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Brightness Slider (0% - 100%)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isAr) "السطوع" else "Brightness",
                        color = Color(0xFFD0D5E0),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = ambientBrightness,
                        onValueChange = { ambientBrightness = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = goldBright,
                            activeTrackColor = gold,
                            inactiveTrackColor = Color(0xFF343842)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp)
                    )
                    Text(
                        text = "${(ambientBrightness * 100).toInt()}%",
                        color = goldBright,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showCustomColorDialog) {
        CustomAmbientRgbDialog(
            initialHex = ambientRgbHex,
            isAr = isAr,
            gold = gold,
            onDismiss = { showCustomColorDialog = false },
            onApply = { newHex ->
                selectedMood = null
                if (!status.ambientOn) onSetAmbient(true)
                onSetAmbientRgb(newHex)
                showCustomColorDialog = false
            }
        )
    }
}

@Composable
private fun LightCalloutPill(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xD81B1E24))
            .border(1.dp, Color(0x40E6C875), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = text,
            color = Color(0xFFE8ECF4),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun ExteriorLightRow(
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, null, tint = if (checked) gold else mutedText, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
                    checkedThumbColor = Color(0xFFFFFFFF),
                    checkedTrackColor = gold,
                    uncheckedThumbColor = Color(0xFF9EA5B5),
                    uncheckedTrackColor = Color(0xFF2B2F38)
                )
            )
        }
    }
}

@Composable
private fun CustomAmbientRgbDialog(
    initialHex: String,
    isAr: Boolean,
    gold: Color,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val startColor = remember(initialHex) {
        runCatching { android.graphics.Color.parseColor(if (initialHex.startsWith("#")) initialHex else "#$initialHex") }
            .getOrDefault(android.graphics.Color.parseColor("#E6C875"))
    }
    var red by remember { mutableFloatStateOf(android.graphics.Color.red(startColor).toFloat()) }
    var green by remember { mutableFloatStateOf(android.graphics.Color.green(startColor).toFloat()) }
    var blue by remember { mutableFloatStateOf(android.graphics.Color.blue(startColor).toFloat()) }

    val previewHex = colorToHexRgb(red.toInt(), green.toInt(), blue.toInt())
    val previewColor = Color(red.toInt(), green.toInt(), blue.toInt())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D22),
        titleContentColor = gold,
        title = {
            Text(
                text = if (isAr) "لون محيطي مخصص (RGB)" else "Custom Ambient Color (RGB)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(10.dp, CircleShape, ambientColor = previewColor, spotColor = previewColor)
                            .clip(CircleShape)
                            .background(previewColor)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                    Text(
                        text = previewHex,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Text("R: ${red.toInt()}", color = Color(0xFFFF6B6B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = red,
                    onValueChange = { red = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFF6B6B),
                        activeTrackColor = Color(0xFFE53935),
                        inactiveTrackColor = Color(0xFF2D313A)
                    )
                )

                Text("G: ${green.toInt()}", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = green,
                    onValueChange = { green = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF34D399),
                        activeTrackColor = Color(0xFF10B981),
                        inactiveTrackColor = Color(0xFF2D313A)
                    )
                )

                Text("B: ${blue.toInt()}", color = Color(0xFF60A5FA), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = blue,
                    onValueChange = { blue = it },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF60A5FA),
                        activeTrackColor = Color(0xFF2563EB),
                        inactiveTrackColor = Color(0xFF2D313A)
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إلغاء" else "Cancel", color = Color(0xFF9EA5B5))
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(previewHex) }) {
                Text(if (isAr) "تطبيق" else "Apply", color = gold, fontWeight = FontWeight.Bold)
            }
        }
    )
}
