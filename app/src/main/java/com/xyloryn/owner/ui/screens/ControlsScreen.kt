package com.xyloryn.owner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun ControlsScreen(
    status: VehicleStatusData,
    language: AppLanguage,
    notifications: List<OwnerNotification>,
    demoAlertsEnabled: Boolean,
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
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    var selectedNotif by remember { mutableStateOf<OwnerNotification?>(null) }
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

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
                    onCheckedChange = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onToggleLock() }
                )
                HorizontalDivider(color = colors.subtleDivider)
                ControlSwitchRow(
                    label = if (status.trunkOpen) s.trunkOpenLabel else s.trunkClosedLabel,
                    checked = status.trunkOpen,
                    onCheckedChange = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onToggleTrunk() }
                )
            }
        }

        // Lighting Controls (Live-linked to 3D GLB model)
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

        // Climate Pre-Conditioning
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
                        onClick = {
                            clipboard.setText(AnnotatedString(fullMsg))
                        }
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
