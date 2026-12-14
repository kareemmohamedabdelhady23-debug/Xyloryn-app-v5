package com.xyloryn.owner.ui.screens

import com.xyloryn.owner.features.controls.ui.components.ControlTiresSection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import com.xyloryn.owner.R
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.material3.LinearProgressIndicator
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.SecurityLogEntry
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.TireStatus
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

private enum class ControlsSubTab {
    GENERAL,
    LIGHTING,
    TIRES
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
    ambientRgbHex: String = "#E11D48",
    onSetAmbientRgb: (String) -> Unit = {},
    onSimulateTirePuncture: (TirePosition) -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    var activeSubTab by remember { mutableStateOf(ControlsSubTab.GENERAL) }
    var selectedNotif by remember { mutableStateOf<OwnerNotification?>(null) }
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    var showValetUnlockDialog by remember { mutableStateOf(false) }
    var valetPwdInput by remember { mutableStateOf("") }
    var valetPwdError by remember { mutableStateOf(false) }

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
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.controlsTitle,
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            LiquidGlassPill {
                Text(
                    text = s.demoBadge,
                    color = colors.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Vertical Stacked Tabs (عمودي تحت بعض)
        VerticalSectionTab(
            title = if (isAr) "١. التحكم والأمان والمناخ" else "1. Controls, Security & Climate",
            subtitle = if (isAr) "الأبواب، المحرك، التكييف، الإشعارات، الفاليه" else "Doors, Engine, Climate, Alerts, Valet",
            expanded = activeSubTab == ControlsSubTab.GENERAL,
            badgeText = if (status.doorsLocked) (if (isAr) "مقفول" else "LOCKED") else (if (isAr) "مفتوح" else "OPEN"),
            badgeColor = colors.accent,
            onClick = { activeSubTab = ControlsSubTab.GENERAL }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Security Controls
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.securitySection,
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ControlSwitchRow(
                            label = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                            checked = status.doorsLocked,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleLock()
                            }
                        )
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = if (status.trunkOpen) s.trunkOpenLabel else s.trunkClosedLabel,
                            checked = status.trunkOpen,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleTrunk()
                            }
                        )
                    }
                }

                // Climate Pre-Conditioning & Engine
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AcUnit,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.climateSection,
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${formatLocalizedNumber(status.climateTempC, language)}°C",
                                color = colors.accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ControlSwitchRow(
                            label = s.climatePrecondition,
                            checked = status.climateActive,
                            onCheckedChange = { onToggleClimate() }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "درجة حرارة التكييف" else "Target Temperature",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassPill(onClick = { onAdjustClimateTemp(-1) }) {
                                    Text(" - ", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "${formatLocalizedNumber(status.climateTempC, language)}°C",
                                    color = colors.accent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LiquidGlassPill(onClick = { onAdjustClimateTemp(1) }) {
                                    Text(" + ", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = if (isAr) "تشغيل وتسخين المحرك (Start Engine)" else "Start Engine (Warm-Up)",
                            checked = status.engineRunning,
                            onCheckedChange = { onToggleEngine() }
                        )
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = if (isAr) "اختبار لمبة Check Engine" else "Test Check Engine Light",
                            checked = status.checkEngineWarning,
                            onCheckedChange = { onToggleCheckEngineTest() }
                        )
                    }
                }

                // Notifications Center
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.notificationsTitle,
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LiquidGlassPill(onClick = onCheckWebMessages) {
                                    Text(
                                        text = s.checkMessagesNow,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (notifications.isNotEmpty()) {
                                    LiquidGlassPill(onClick = onClearNotifications) {
                                        Text(
                                            text = s.clearAll,
                                            color = colors.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        ControlSwitchRow(
                            label = s.enableDemoAlerts,
                            checked = demoAlertsEnabled,
                            onCheckedChange = onToggleDemoAlerts
                        )

                        HorizontalDivider(color = colors.subtleDivider)

                        if (notifications.isEmpty()) {
                            Text(
                                text = s.notificationsEmpty,
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            notifications.forEachIndexed { idx, notif ->
                                val msgText = notif.customMessage ?: when (notif.messageKey) {
                                    "maint" -> s.demoAlertMaint
                                    "battery" -> s.demoAlertBattery
                                    else -> s.demoAlertSecurity
                                }
                                val badgeColor = when (notif.severity) {
                                    NotificationSeverity.PRIORITY -> colors.accent
                                    NotificationSeverity.ADVISORY -> Color(0xFFF59E0B)
                                    NotificationSeverity.INFO -> Color(0xFF10B981)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedNotif = notif }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = msgText,
                                            color = colors.textPrimary,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isAr) "اضغط لعرض التفاصيل كاملة" else "Tap to view full message",
                                            color = colors.accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = notif.timestampLabel,
                                        color = badgeColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (idx < notifications.lastIndex) {
                                    HorizontalDivider(color = colors.subtleDivider)
                                }
                            }
                        }
                    }
                }

                // V6 Sentry, Valet Mode & Guest Digital Key
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "الحراسة، الفاليه ومفتاح الضيف" else "Sentry, Valet & Guest Key",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ControlSwitchRow(
                            label = if (isAr) "وضع الحراسة (Sentry Mode • 64 حساس)" else "Sentry Mode (64 Perimeter Sensors)",
                            checked = sentryMode,
                            onCheckedChange = { onToggleSentryMode() }
                        )

                        ControlSwitchRow(
                            label = if (isAr) "وضع الفاليه (قفل XYLORYN PAY و AI)" else "Valet Mode (Lock XYLORYN PAY & AI)",
                            checked = valetMode,
                            onCheckedChange = {
                                if (valetMode) {
                                    valetPwdInput = ""
                                    valetPwdError = false
                                    showValetUnlockDialog = true
                                } else {
                                    onToggleValetMode(null)
                                }
                            }
                        )

                        HorizontalDivider(color = colors.glassBorder)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAr) "مفتاح ضيف مؤقت (Guest Digital Key)" else "Temporary Guest Digital Key",
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (guestKeyCode != null) {
                            val minsLeft = ((guestKeyExpiryMillis - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1L)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = guestKeyCode,
                                        color = colors.accent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAr) "صالح لمدة $minsLeft دقيقة" else "Valid for $minsLeft min",
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LiquidGlassPill(onClick = { clipboard.setText(AnnotatedString(guestKeyCode)) }) {
                                        Text(if (isAr) "نسخ" else "Copy", color = colors.textPrimary, fontSize = 11.sp)
                                    }
                                    LiquidGlassPill(onClick = onRevokeGuestKey) {
                                        Text(if (isAr) "إلغاء" else "Revoke", color = Color(0xFFEF4444), fontSize = 11.sp)
                                    }
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassPill(onClick = { onGenerateGuestKey(2) }) {
                                    Text(
                                        if (isAr) "إنشاء مفتاح (ساعتين)" else "Generate 2h Key",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LiquidGlassPill(onClick = { onGenerateGuestKey(24) }) {
                                    Text(
                                        if (isAr) "إنشاء مفتاح (24 ساعة)" else "Generate 24h Key",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (securityLogs.isNotEmpty()) {
                            HorizontalDivider(color = colors.glassBorder)
                            Text(
                                text = if (isAr) "سجل الأمان الأخير:" else "Recent Security Log:",
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            securityLogs.take(3).forEach { entry ->
                                Text(
                                    text = "• [${entry.timestamp}] ${entry.title}",
                                    color = if (entry.isAlert) Color(0xFFF59E0B) else colors.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        VerticalSectionTab(
            title = if (isAr) "٢. أنظمة الإضاءة والزوايا" else "2. Lighting & Cockpit Angles",
            subtitle = if (isAr) "المصابيح الأمامية، DRL، الخلفية، والإنذار" else "Headlights, DRL, Taillights, Alarm",
            expanded = activeSubTab == ControlsSubTab.LIGHTING,
            badgeText = if (status.headlightsOn || status.taillightsOn) "ON" else "OFF",
            badgeColor = if (status.headlightsOn || status.taillightsOn) Color(0xFF10B981) else colors.textSecondary,
            onClick = { activeSubTab = ControlsSubTab.LIGHTING }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.lightingSection,
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ControlSwitchRow(
                            label = s.headlightsToggle,
                            checked = status.headlightsOn,
                            onCheckedChange = onSetHeadlights
                        )
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = s.drlToggle,
                            checked = status.drlOn,
                            onCheckedChange = onSetDrl
                        )
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = s.taillightsToggle,
                            checked = status.taillightsOn,
                            onCheckedChange = onSetTaillights
                        )
                        HorizontalDivider(color = colors.subtleDivider)
                        ControlSwitchRow(
                            label = s.ambientToggle,
                            checked = status.ambientOn,
                            onCheckedChange = onSetAmbient
                        )
                    }
                }

                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "زوايا موقع اللاب واختبار الإنذار" else "Laptop Cockpit Angles & Alarm",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            LiquidGlassPill(
                                selected = false,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTriggerAlarmTest()
                                }
                            ) {
                                Text(
                                    text = if (isAr) "اختبار الإنذار 🔊" else "Alarm Test 🔊",
                                    color = Color(0xFFEF4444),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        val angleLabels = listOf("Front", "45° #1", "45° #2", "45° #3", "45° #4", "45° #5", "Side", "Rear")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            angleLabels.forEachIndexed { idx, lbl ->
                                LiquidGlassPill(onClick = { onSendCockpitAngle(idx) }) {
                                    Text(
                                        text = lbl,
                                        color = colors.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = colors.subtleDivider)
                        Text(
                            text = if (isAr) "لون الإضاءة المحيطة (Ambient RGB)" else "Live Ambient RGB Studio",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val rgbSwatches = listOf(
                            "#E11D48" to Color(0xFFE11D48),
                            "#06B6D4" to Color(0xFF06B6D4),
                            "#F59E0B" to Color(0xFFF59E0B),
                            "#10B981" to Color(0xFF10B981),
                            "#8B5CF6" to Color(0xFF8B5CF6),
                            "#F8FAFC" to Color(0xFFF8FAFC)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rgbSwatches.forEach { (hex, col) ->
                                val selected = ambientRgbHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSetAmbientRgb(hex)
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }

        VerticalSectionTab(
            title = if (isAr) "٣. الإطارات وضغط الكوتش (Tires TPMS)" else "3. Tires & TPMS Roof View",
            subtitle = if (isAr) "منظور السقف الشفاف ومؤشر الامتلاء الفوري" else "Transparent overhead chassis & live PSI bars",
            expanded = activeSubTab == ControlsSubTab.TIRES,
            badgeText = if (anyTirePunctured) (if (isAr) "ثقب!" else "FLAT!") else "4/4 OK",
            badgeColor = if (anyTirePunctured) Color(0xFFEF4444) else Color(0xFF10B981),
            onClick = { activeSubTab = ControlsSubTab.TIRES }
        ) {
            ControlTiresSection(
                status = status,
                isAr = isAr,
                anyTirePunctured = anyTirePunctured,
                onReinflateTire = onReinflateTire,
                onSimulateTirePuncture = onSimulateTirePuncture
            )
        }

        selectedNotif?.let { notif ->
            val fullMsg = notif.customMessage ?: when (notif.messageKey) {
                "maint" -> s.demoAlertMaint
                "battery" -> s.demoAlertBattery
                else -> s.demoAlertSecurity
            }
            val urlMatch = Regex("https?://\\S+").find(fullMsg)?.value
            AlertDialog(
                onDismissRequest = { selectedNotif = null },
                containerColor = colors.background,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "تفاصيل الإشعار" else "Notification Details",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = notif.timestampLabel,
                            color = colors.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = fullMsg,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                        if (urlMatch != null) {
                            Button(
                                onClick = { runCatching { uriHandler.openUri(urlMatch) } },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isAr) "فتح الرابط / تنزيل الملف" else "Open Link / Download",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { clipboard.setText(AnnotatedString(fullMsg)) }
                        ) {
                            Text(if (isAr) "نسخ" else "Copy", color = colors.textSecondary)
                        }
                        TextButton(
                            onClick = {
                                onDeleteNotification(notif.id)
                                selectedNotif = null
                            }
                        ) {
                            Text(if (isAr) "حذف" else "Delete", color = colors.accent)
                        }
                        TextButton(onClick = { selectedNotif = null }) {
                            Text(if (isAr) "إغلاق" else "Close", color = colors.accent)
                        }
                    }
                }
            )
        }

        if (showValetUnlockDialog) {
            AlertDialog(
                onDismissRequest = { showValetUnlockDialog = false },
                containerColor = colors.glassElevated,
                title = {
                    Text(
                        text = if (isAr) "إلغاء وضع الفاليه" else "Disable Valet Mode",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isAr) "أدخل كلمة مرور التطبيق لإلغاء القفل:" else "Enter App Passcode to unlock Valet Mode:",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = valetPwdInput,
                            onValueChange = { valetPwdInput = it; valetPwdError = false },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (valetPwdError) {
                            Text(
                                text = if (isAr) "كلمة المرور غير صحيحة" else "Incorrect passcode",
                                color = Color(0xFFEF4444),
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (onToggleValetMode(valetPwdInput)) {
                            showValetUnlockDialog = false
                        } else {
                            valetPwdError = true
                        }
                    }) {
                        Text(if (isAr) "تأكيد" else "Unlock", color = colors.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showValetUnlockDialog = false }) {
                        Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                    }
                }
            )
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
private fun VerticalSectionTab(
    title: String,
    subtitle: String,
    expanded: Boolean,
    badgeText: String,
    badgeColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = LocalXylorynColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            contentPadding = 14.dp,
            highlightAccent = expanded
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        color = if (expanded) colors.accent else colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeColor.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(260, easing = FastOutSlowInEasing)) + fadeIn(tween(220)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
        ) {
            content()
        }
    }
}

@Composable
private fun ControlSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.glassSurface
            )
        )
    }
}
