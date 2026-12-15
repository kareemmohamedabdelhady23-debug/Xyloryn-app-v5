package com.xyloryn.owner.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import android.view.KeyEvent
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import kotlinx.coroutines.delay

private enum class ControlSubTab(val titleEn: String, val titleAr: String) {
    DOORS("Doors", "الأبواب"),
    TIRES("Tires", "الإطارات"),
    CLIMATE("Climate", "التكييف"),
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

    var selectedSubTab by remember { mutableStateOf(ControlSubTab.DOORS) }
    var isMusicPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }
    var activeMedia by remember { mutableStateOf<ActiveMediaInfo?>(null) }
    var hasMediaPerm by remember { mutableStateOf(XylorynMediaNotificationListener.isNotificationAccessGranted(context)) }

    val maxVol = remember { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }
    var mediaVolume by remember {
        mutableFloatStateOf((audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8).toFloat() / maxVol.toFloat())
    }

    // Climate customization states
    var climateSliderTemp by remember(status.climateTempC) { mutableFloatStateOf(status.climateTempC.toFloat()) }
    var climateTimerMin by remember { mutableIntStateOf(0) } // 0 = Off, 10, 15, 30, 45
    var driverSeatThermal by remember { mutableStateOf(ThermalMode.OFF) }
    var passengerSeatThermal by remember { mutableStateOf(ThermalMode.OFF) }
    var wheelThermal by remember { mutableStateOf(ThermalMode.OFF) }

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

    val anyTirePunctured = status.tireFL.punctured ||
        status.tireFR.punctured ||
        status.tireRL.punctured ||
        status.tireRR.punctured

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
        // Top Sub-Tabs: Doors | Tires | Climate | Lights
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ControlSubTab.entries.forEach { tab ->
                val isSelected = tab == selectedSubTab
                Column(
                    modifier = Modifier
                        .clickable { selectedSubTab = tab }
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isAr) tab.titleAr else tab.titleEn,
                        color = if (isSelected) colors.accent else colors.textSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) colors.accent else Color.Transparent)
                    )
                }
            }
        }

        when (selectedSubTab) {
            ControlSubTab.DOORS -> {
                // Hero Car + Fuel Percentage Header + Status Pill
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.vehicleModel,
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isAr) "الوقود: ${status.fuelPercent}%" else "Fuel: ${status.fuelPercent}%",
                        color = Color(0xFF10B981),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                            .clip(RoundedCornerShape(18.dp)),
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
                                            colors.background.copy(alpha = 0.55f),
                                            Color.Transparent,
                                            colors.background
                                        )
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.glassSurface)
                            .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val doorTxt = if (status.doorsLocked) (if (isAr) "الأبواب مقفولة" else "Doors Locked") else (if (isAr) "الأبواب مفتوحة" else "Doors Open")
                        val winTxt = if (status.windowsSealed) (if (isAr) "النوافذ مغلقة" else "Windows Closed") else (if (isAr) "نافذة مفتوحة" else "Window Open")
                        val trunkTxt = if (status.trunkOpen) (if (isAr) "الشنطة مفتوحة" else "Trunk Open") else (if (isAr) "الشنطة مغلقة" else "Trunk Closed")
                        Text(
                            text = "$doorTxt  •  $winTxt  •  $trunkTxt",
                            color = if (status.doorsLocked && status.windowsSealed && !status.trunkOpen) colors.textSecondary else colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Segmented Fuel Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isAr) "الوقود" else "Fuel",
                                    color = colors.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "${status.rangeKm} كم متبقي" else "${status.rangeKm} km remaining",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${status.fuelPercent}%",
                                    color = colors.accent,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isAr) "خزان السوبر كار" else "Super Tank",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        val filledBars = ((status.fuelPercent / 100f) * 10).toInt().coerceIn(0, 10)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (i in 0 until 10) {
                                val isFilled = i < filledBars
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isFilled) colors.accent else colors.glassElevated)
                                )
                            }
                        }
                    }
                }

                // Remote Card: Power + Lock Pills & 4 Labeled Circular Buttons (with Luggage Trunk Icon!)
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "التحكم عن بُعد" else "Remote",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (status.engineRunning) (if (isAr) "المحرك يعمل" else "Engine ON")
                                else (if (isAr) "متوقف" else "Standby"),
                                color = if (status.engineRunning) Color(0xFF10B981) else colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(if (status.engineRunning) Color(0xFFEF4444) else Color(0xFFE05252))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleEngine()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PowerSettingsNew,
                                    contentDescription = "Engine Start/Stop",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(colors.glassElevated)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(28.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleLock()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (status.doorsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = "Lock/Unlock",
                                    tint = if (status.doorsLocked) colors.accent else colors.textPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RemoteCircleButton(
                                icon = Icons.Rounded.AcUnit,
                                label = if (isAr) "التكييف" else "Climate",
                                active = status.climateActive,
                                onClick = onToggleClimate
                            )
                            RemoteCircleButton(
                                icon = Icons.Rounded.Luggage,
                                label = if (isAr) "الشنطة" else "Trunk",
                                active = status.trunkOpen,
                                onClick = onToggleTrunk
                            )
                            RemoteCircleButton(
                                icon = Icons.Rounded.Campaign,
                                label = if (isAr) "البوري" else "Horn",
                                active = false,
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
                                onClick = { onSetHeadlights(!status.headlightsOn) }
                            )
                        }
                    }
                }

                // Real Now-Playing Music Bar with Album Art & Volume Slider
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "الموسيقى" else "Music",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!hasMediaPerm) {
                                LiquidGlassPill(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                                        }
                                    }
                                ) {
                                    Text(
                                        text = if (isAr) "ربط اسم الأغنية" else "Link Track Info",
                                        color = colors.accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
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
                                        contentDescription = "Now Playing Album Art",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.xyloryn_company_logo),
                                        contentDescription = "Default Album Art",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                Column(modifier = Modifier.padding(end = 6.dp)) {
                                    Text(
                                        text = activeMedia?.title ?: (if (isAr) "صوت النظام" else "System Media"),
                                        color = colors.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = activeMedia?.artist ?: (if (isMusicPlaying) (if (isAr) "يشتغل الآن" else "Playing on device") else (if (isAr) "متوقف" else "Standby")),
                                        color = colors.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.glassElevated)
                                        .clickable { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.FastRewind, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent)
                                        .clickable {
                                            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                                            isMusicPlaying = !isMusicPlaying
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color(0xFF1A1D24),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colors.glassElevated)
                                        .clickable { dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.FastForward, null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Volume",
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp)
                            )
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
                                    thumbColor = colors.accent,
                                    activeTrackColor = colors.accent,
                                    inactiveTrackColor = colors.glassElevated
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Compact Recent Activity Card
                if (securityLogs.isNotEmpty()) {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isAr) "النشاط الأخير" else "Recent Activity",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            securityLogs.take(3).forEachIndexed { idx, log ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${log.title}",
                                        color = if (log.isAlert) colors.accent else colors.textSecondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = log.timestamp,
                                        color = colors.textSecondary.copy(alpha = 0.7f),
                                        fontSize = 10.sp
                                    )
                                }
                                if (idx < securityLogs.take(3).lastIndex) {
                                    HorizontalDivider(color = colors.glassBorder)
                                }
                            }
                        }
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

            ControlSubTab.CLIMATE -> {
                // Smooth Slider Climate + Timer + Seat/Steering Wheel Heating & Cooling
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = status.climateActive) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "التحكم بالمناخ" else "Cabin Climate Studio",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Switch(
                                checked = status.climateActive,
                                onCheckedChange = { onToggleClimate() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF1A1D24),
                                    checkedTrackColor = colors.accent
                                )
                            )
                        }

                        Text(
                            text = "${formatLocalizedNumber(climateSliderTemp.toInt(), language)}°C",
                            color = colors.accent,
                            fontSize = 46.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        // Smooth Draggable Temperature Slider (no +/- tap buttons)
                        Slider(
                            value = climateSliderTemp,
                            onValueChange = { newVal ->
                                val oldInt = climateSliderTemp.toInt()
                                climateSliderTemp = newVal
                                val newInt = newVal.toInt()
                                if (newInt != oldInt) {
                                    onAdjustClimateTemp(newInt - status.climateTempC)
                                }
                            },
                            valueRange = 16f..30f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.glassElevated
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("16°C", color = colors.textSecondary, fontSize = 11.sp)
                            Text("23°C", color = colors.textSecondary, fontSize = 11.sp)
                            Text("30°C", color = colors.textSecondary, fontSize = 11.sp)
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        // Climate Schedule / Timer Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Schedule, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "مؤقت التشغيل" else "Climate Timer",
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0, 10, 15, 30).forEach { min ->
                                    val sel = climateTimerMin == min
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) colors.accent else colors.glassElevated)
                                            .clickable { climateTimerMin = min }
                                            .padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = if (min == 0) (if (isAr) "إيقاف" else "Off") else "${min}m",
                                            color = if (sel) Color(0xFF1A1D24) else colors.textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        // Seat & Steering Wheel Heating / Cooling Customization
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isAr) "تخصيص المقاعد والمقود" else "Seats & Steering Thermal",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            ThermalSelectorRow(
                                label = if (isAr) "مقعد السائق" else "Driver Seat",
                                current = driverSeatThermal,
                                isAr = isAr,
                                onSelect = { driverSeatThermal = it }
                            )
                            ThermalSelectorRow(
                                label = if (isAr) "مقعد الراكب" else "Passenger Seat",
                                current = passengerSeatThermal,
                                isAr = isAr,
                                onSelect = { passengerSeatThermal = it }
                            )
                            ThermalSelectorRow(
                                label = if (isAr) "تدفئة/تبريد المقود" else "Steering Wheel",
                                current = wheelThermal,
                                isAr = isAr,
                                onSelect = { wheelThermal = it }
                            )
                        }
                    }
                }
            }

            ControlSubTab.LIGHTS -> {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (isAr) "إضاءة السوبر كار" else "Supercar Lighting Studio",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LightToggleRow(
                            title = if (isAr) "المصابيح الأمامية" else "Headlights",
                            checked = status.headlightsOn,
                            onToggle = { onSetHeadlights(!status.headlightsOn) }
                        )
                        HorizontalDivider(color = colors.glassBorder)
                        LightToggleRow(
                            title = if (isAr) "الإضاءة النهارية (DRL)" else "Daytime Running Lights",
                            checked = status.drlOn,
                            onToggle = { onSetDrl(!status.drlOn) }
                        )
                        HorizontalDivider(color = colors.glassBorder)
                        LightToggleRow(
                            title = if (isAr) "المصابيح الخلفية" else "Taillights",
                            checked = status.taillightsOn,
                            onToggle = { onSetTaillights(!status.taillightsOn) }
                        )
                        HorizontalDivider(color = colors.glassBorder)
                        LightToggleRow(
                            title = if (isAr) "الإضاءة المحيطية (Ambient)" else "Ambient Cabin Glow",
                            checked = status.ambientOn,
                            onToggle = { onSetAmbient(!status.ambientOn) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteCircleButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalXylorynColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (active) colors.accent else colors.glassElevated)
                .border(
                    1.dp,
                    if (active) colors.accent else colors.glassBorder,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF1A1D24) else colors.textPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            color = if (active) colors.accent else colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ThermalSelectorRow(
    label: String,
    current: ThermalMode,
    isAr: Boolean,
    onSelect: (ThermalMode) -> Unit
) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ThermalMode.entries.forEach { mode ->
                val sel = current == mode
                val bg = when {
                    sel && mode == ThermalMode.COOL -> Color(0xFF38BDF8)
                    sel && mode == ThermalMode.HEAT -> Color(0xFFFB7185)
                    sel -> colors.accent
                    else -> colors.glassElevated
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .clickable { onSelect(mode) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (mode == ThermalMode.COOL) {
                        Icon(Icons.Rounded.AcUnit, null, tint = if (sel) Color(0xFF1A1D24) else Color(0xFF38BDF8), modifier = Modifier.size(12.dp))
                    } else if (mode == ThermalMode.HEAT) {
                        Icon(Icons.Rounded.Whatshot, null, tint = if (sel) Color(0xFF1A1D24) else Color(0xFFFB7185), modifier = Modifier.size(12.dp))
                    }
                    Text(
                        text = if (isAr) mode.labelAr else mode.labelEn,
                        color = if (sel) Color(0xFF1A1D24) else colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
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
                checkedThumbColor = Color(0xFF1A1D24),
                checkedTrackColor = colors.accent
            )
        )
    }
}
