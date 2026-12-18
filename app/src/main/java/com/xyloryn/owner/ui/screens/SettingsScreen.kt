package com.xyloryn.owner.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.xyloryn.owner.R
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.LinkedAuthProvider
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.notifications.MqttConnState
import com.xyloryn.owner.security.SecurityAuditReport
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.EmeraldPrimary
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import com.xyloryn.owner.updates.OtaUpdateInfo

private enum class SettingsTab(
    val titleEn: String,
    val titleAr: String,
    val icon: ImageVector
) {
    ACCOUNT_API("Account & API", "الحساب و API", Icons.Rounded.Person),
    LANGUAGE("Language", "اللغة", Icons.Rounded.Language),
    SECURITY("Security", "الأمان", Icons.Rounded.Security),
    NOTIFICATIONS("Notifications", "الإشعارات", Icons.Rounded.Notifications),
    ABOUT_US("About Us", "عن XYLORYN", Icons.Rounded.Info),
    CONTACT_US("Contact Us", "تواصل معنا", Icons.Rounded.SupportAgent)
}

@Composable
fun SettingsScreen(
    ownerName: String,
    ownerEmail: String,
    webSyncEnabled: Boolean,
    webChannelId: String,
    webRemoteEnabled: Boolean,
    remotePairingCode: String,
    geminiApiKey: String,
    appPasscode: String,
    appearanceMode: ThemeAppearanceMode,
    themePalette: AppThemePalette,
    language: AppLanguage,
    biometricEnabled: Boolean,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateWebSync: (Boolean, String) -> Unit,
    onUpdateWebRemote: (Boolean, String) -> Unit,
    onUpdateGeminiApiKey: (String) -> Unit,
    onUpdateAppPasscode: (String) -> Unit,
    onOpenXylorynPay: () -> Unit,
    onSelectAppearanceMode: (ThemeAppearanceMode) -> Unit,
    onSelectThemePalette: (AppThemePalette) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    linkedAuthProvider: LinkedAuthProvider,
    linkedAccountEmail: String,
    vinNumber: String,
    plateNumber: String,
    editionBadge: String,
    warrantyUntil: String,
    serviceCenter: String,
    appWallpaperKey: String,
    remoteWallpapers: List<RemoteWallpaper>,
    otaManifestUrl: String,
    otaResult: OtaUpdateInfo?,
    isCheckingOta: Boolean,
    securityAudit: SecurityAuditReport?,
    onLinkAuthAccount: (LinkedAuthProvider, String, String) -> Unit,
    onUnlinkAuthAccount: () -> Unit,
    onSelectAppWallpaper: (String) -> Unit,
    onSyncRemoteWallpapers: () -> Unit,
    onCheckExternalOta: (String) -> Unit,
    mqttState: MqttConnState = MqttConnState.DISCONNECTED,
    mqttBroker: String = "broker.hivemq.com",
    lastPingMs: Int? = null,
    onPingCar: () -> Unit = {},
    onTestMessageSound: () -> Unit = {},
    onRunSecurityAudit: () -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isAr = language == AppLanguage.AR

    var selectedTabIndex by remember { mutableStateOf<Int?>(null) }
    var settingsSearch by remember { mutableStateOf("") }

    var showEditAccount by remember { mutableStateOf(false) }
    var pendingAuthProvider by remember { mutableStateOf<LinkedAuthProvider?>(null) }
    var showEditChannel by remember { mutableStateOf(false) }
    var pairCodeDraft by remember(remotePairingCode) { mutableStateOf(remotePairingCode) }
    var pairCodeSaved by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var apiKeySaved by remember { mutableStateOf(false) }
    var passcodeDraft by remember(appPasscode) { mutableStateOf(appPasscode) }
    var passcodeSaved by remember { mutableStateOf(false) }
    var sensitiveUnlocked by remember { mutableStateOf(false) }
    var showSensitivePwdDialog by remember { mutableStateOf(false) }
    var sensitivePwdInput by remember { mutableStateOf("") }
    var sensitivePwdErr by remember { mutableStateOf<String?>(null) }
    var vinCopied by remember { mutableStateOf(false) }

    fun unlockSensitiveWithBiometric() {
        val activity = context as? FragmentActivity ?: run {
            showSensitivePwdDialog = true
            return
        }
        val manager = BiometricManager.from(context)
        val auth = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        if (manager.canAuthenticate(auth) != BiometricManager.BIOMETRIC_SUCCESS) {
            showSensitivePwdDialog = true
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    sensitiveUnlocked = true
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    showSensitivePwdDialog = true
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(if (isAr) "حماية الإعدادات المتقدمة" else "Protected Settings")
            .setSubtitle(if (isAr) "تحقق بالبصمة لتعديل مفتاح API" else "Verify biometrics to edit API Key")
            .setAllowedAuthenticators(auth)
            .setNegativeButtonText(if (isAr) "كلمة مرور التطبيق" else "App Password")
            .build()
        prompt.authenticate(info)
    }

    val tabs = SettingsTab.entries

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
        // Brand Header (XYLORYN V7) matching reference
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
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
                        .clickable { selectedTabIndex = SettingsTab.ACCOUNT_API.ordinal }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "XYLORYN",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE6C875))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "V7",
                            color = Color(0xFF141619),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Notifications",
                    tint = Color(0xFFB5BAC6),
                    modifier = Modifier
                        .size(25.dp)
                        .clip(CircleShape)
                        .clickable { selectedTabIndex = SettingsTab.NOTIFICATIONS.ordinal }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0x66E6C875), Color.Transparent)
                        )
                    )
            )
        }

        // Section Title
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (isAr) "الإعدادات" else "SETTINGS",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = if (isAr) "تفضيلات المركبة والتطبيق" else "VEHICLE & APP PREFERENCES",
                color = Color(0xFF9EA5B5),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )
        }

        // Grouped Obsidian-Gold Overview OR Selected Section Detail
        if (selectedTabIndex == null) {
            val gold = Color(0xFFE6C875)
            val muted = Color(0xFF9EA5B5)

            // Card 1: Owner Account Banner
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTabIndex = SettingsTab.ACCOUNT_API.ordinal },
                highlightAccent = true,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    XylorynCompanyLogo(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, gold.copy(alpha = 0.65f), CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "حساب المالك" else "OWNER ACCOUNT",
                            color = gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "XYLORYN SUPER EDITION SP",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (vinNumber.isNotBlank()) "VIN • $vinNumber" else "CHASSIS #001",
                            color = muted,
                            fontSize = 11.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(gold.copy(alpha = 0.16f))
                            .border(1.dp, gold.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = gold, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (isAr) "موثّق" else "VERIFIED",
                            color = gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Card 2: CONNECTION & SYNC
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Wifi, null, tint = gold, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isAr) "الاتصال والمزامنة" else "CONNECTION & SYNC",
                            color = gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "التحكم عبر الويب (Web Remote)" else "Web Remote", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (isAr) "ربط فوري مع موقع السيارة" else "Live sync with remote web channel", color = muted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = webRemoteEnabled,
                            onCheckedChange = { onUpdateWebRemote(it, remotePairingCode) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = gold,
                                uncheckedThumbColor = Color(0xFFB5BAC6),
                                uncheckedTrackColor = Color(0xFF2B2F38)
                            )
                        )
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.ACCOUNT_API.ordinal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "الحساب ومفتاح Gemini API" else "Account & Gemini API", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.NOTIFICATIONS.ordinal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "الإشعارات والنغمات" else "Notifications & Chimes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Card 3: APPEARANCE & SYSTEM
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Language, null, tint = gold, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isAr) "المظهر والنظام" else "APPEARANCE & SYSTEM",
                            color = gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.LANGUAGE.ordinal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "المظهر" else "Theme", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isAr) "ذهبي داكن" else "Obsidian Gold", color = gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.LANGUAGE.ordinal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "اللغة" else "Language", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(language.nativeLabel, color = gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.LANGUAGE.ordinal }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "الخلفيات" else "Wallpapers", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.car_angle_45_1),
                                contentDescription = "Wallpaper",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            )
                            Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Card 4: SECURITY & UPDATES
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Security, null, tint = gold, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isAr) "الأمان والتحديثات" else "SECURITY & UPDATES",
                            color = gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "قفل البصمة" else "Biometric Lock", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = biometricEnabled,
                            onCheckedChange = onToggleBiometric,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = gold,
                                uncheckedThumbColor = Color(0xFFB5BAC6),
                                uncheckedTrackColor = Color(0xFF2B2F38)
                            )
                        )
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.SECURITY.ordinal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(if (isAr) "إصدار البرنامج" else "Software Version", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(if (isAr) "التطبيق محدّث لآخر نسخة" else "Up to date", color = muted, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("V7.0.0", color = gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.ABOUT_US.ordinal }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "عن XYLORYN" else "About Us", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Rounded.ChevronRight, null, tint = muted, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = gold.copy(alpha = 0.16f), modifier = Modifier.padding(vertical = 6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTabIndex = SettingsTab.CONTACT_US.ordinal }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(if (isAr) "تواصل معنا" else "Contact Us", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("support@xyloryn.com", color = gold, fontSize = 11.sp)
                    }
                }
            }
        } else {
            val activeTab = tabs[selectedTabIndex!!]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.glassSurface)
                    .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                    .clickable { selectedTabIndex = null }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAr) "الإعدادات / ${activeTab.titleAr}" else "Settings / ${activeTab.titleEn}",
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        // Active Tab Content
        when (activeTab) {
            SettingsTab.ACCOUNT_API -> {
                // Owner Profile Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(colors.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = ownerName,
                                        color = colors.textPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = ownerEmail,
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            LiquidGlassPill(onClick = { showEditAccount = true }) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isAr) "تعديل" else "Edit",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        // Linked Accounts
                        Text(
                            text = if (isAr) "الحسابات المرتبطة" else "Linked Accounts",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (linkedAuthProvider != LinkedAuthProvider.NONE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${linkedAuthProvider.name} • $linkedAccountEmail",
                                    color = EmeraldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(onClick = onUnlinkAuthAccount) {
                                    Text(
                                        text = if (isAr) "إلغاء الربط" else "Unlink",
                                        color = Color(0xFFEF4444),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { pendingAuthProvider = LinkedAuthProvider.GOOGLE },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.glassBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Google", color = colors.textPrimary, fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { pendingAuthProvider = LinkedAuthProvider.APPLE },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.glassBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Apple ID", color = colors.textPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Gemini API Key Card
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) "مفتاح Gemini AI API" else "Gemini AI API Key",
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!sensitiveUnlocked) {
                                LiquidGlassPill(onClick = { unlockSensitiveWithBiometric() }) {
                                    Text(
                                        text = if (isAr) "فتح" else "Unlock",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (sensitiveUnlocked) {
                            OutlinedTextField(
                                value = apiKeyDraft,
                                onValueChange = {
                                    apiKeyDraft = it
                                    apiKeySaved = false
                                },
                                label = { Text("API Key", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateGeminiApiKey(apiKeyDraft.trim())
                                    apiKeySaved = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (apiKeySaved) (if (isAr) "تم الحفظ ✓" else "Saved ✓")
                                    else (if (isAr) "حفظ مفتاح API" else "Save API Key"),
                                    color = Color(0xFF1A1D24),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = if (isAr) "مقفول لحماية المفتاح. اضغط فتح للتحقق بالبصمة أو كلمة المرور."
                                else "Locked for key protection. Tap Unlock to verify with Biometrics or Passcode.",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            SettingsTab.LANGUAGE -> {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = s.languageSection,
                                    color = colors.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "اختر لغة التطبيق (عرض عمودي)" else "Select app language (vertical list)",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        // Vertical Language Selector
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = lang == language
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) colors.accent.copy(alpha = 0.16f) else colors.background.copy(alpha = 0.55f))
                                        .border(
                                            1.dp,
                                            if (selected) colors.accent else colors.glassBorder,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectLanguage(lang) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = lang.nativeLabel,
                                            color = if (selected) colors.accent else colors.textPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        Text(
                                            text = lang.code.uppercase() + if (lang.isRtl) " • RTL" else " • LTR",
                                            color = colors.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) colors.accent else colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SettingsTab.SECURITY -> {
                // Security Shield (NO External OTA)
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) "درع الحماية (Security Shield)" else "XYLORYN Security Shield",
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LiquidGlassPill(onClick = onRunSecurityAudit) {
                                Text(
                                    text = if (isAr) "فحص الآن" else "Scan Now",
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (securityAudit != null) {
                            Text(
                                text = if (isAr) "مستوى الحماية: ${securityAudit.scorePercent}% • ${securityAudit.scannedAt}"
                                else "Protection Score: ${securityAudit.scorePercent}% • ${securityAudit.scannedAt}",
                                color = if (securityAudit.scorePercent >= 80) EmeraldPrimary else colors.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            securityAudit.checks.forEach { chk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (chk.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = if (chk.passed) EmeraldPrimary else Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAr) chk.titleAr else chk.titleEn,
                                            color = colors.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (isAr) chk.detailAr else chk.detailEn,
                                            color = colors.textSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (isAr) "اضغط فحص الآن للتحقق من سلامة الجلسة وتشفير الاتصال."
                                else "Tap Scan Now to verify device integrity, TLS bridge, and biometric lock.",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Biometric Launch + App Passcode
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isAr) "الدخول بالبصمة (Biometric Launch)" else "Biometric Launch",
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAr) "طلب البصمة أو الوجه عند فتح التطبيق" else "Require fingerprint or face unlock on app launch",
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Switch(
                                checked = biometricEnabled,
                                onCheckedChange = onToggleBiometric,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF1A1D24),
                                    checkedTrackColor = colors.accent
                                )
                            )
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "رمز مرور التطبيق" else "App Passcode",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = passcodeDraft,
                            onValueChange = {
                                passcodeDraft = it
                                passcodeSaved = false
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text(if (isAr) "كلمة المرور الاحتياطية" else "Fallback Passcode", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onUpdateAppPasscode(passcodeDraft)
                                passcodeSaved = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (passcodeSaved) (if (isAr) "تم تحديث الرمز ✓" else "Passcode Updated ✓")
                                else (if (isAr) "حفظ الرمز" else "Save Passcode"),
                                color = Color(0xFF1A1D24),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            SettingsTab.NOTIFICATIONS -> {
                // Web Sync & Alerts
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    imageVector = Icons.Rounded.MarkEmailRead,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isAr) "إشعارات المزامنة السحابية" else "Cloud Sync Notifications",
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAr) "القناة: $webChannelId" else "Channel: $webChannelId",
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Switch(
                                checked = webSyncEnabled,
                                onCheckedChange = { onUpdateWebSync(it, webChannelId) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF1A1D24),
                                    checkedTrackColor = colors.accent
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassPill(onClick = { showEditChannel = true }) {
                                Text(
                                    text = if (isAr) "تعديل القناة" else "Edit Channel",
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LiquidGlassPill(onClick = onTestMessageSound) {
                                Text(
                                    text = if (isAr) "اختبار صوت الإشعار" else "Test Chime",
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        // Web Remote Bridge & MQTT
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
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = if (mqttState == MqttConnState.CONNECTED) EmeraldPrimary else colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isAr) "التحكم عن بُعد عبر الويب (Web Remote)" else "Web Remote & MQTT Bridge",
                                        color = colors.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${mqttState.name} • $mqttBroker" + (lastPingMs?.let { " • ${it}ms" } ?: ""),
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Switch(
                                checked = webRemoteEnabled,
                                onCheckedChange = { onUpdateWebRemote(it, pairCodeDraft) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF1A1D24),
                                    checkedTrackColor = colors.accent
                                )
                            )
                        }

                        OutlinedTextField(
                            value = pairCodeDraft,
                            onValueChange = {
                                pairCodeDraft = it
                                pairCodeSaved = false
                            },
                            label = { Text(if (isAr) "رمز الاقتران للويب (Pairing Code)" else "Web Remote Pairing Code", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onUpdateWebRemote(webRemoteEnabled, pairCodeDraft.trim())
                                    pairCodeSaved = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (pairCodeSaved) (if (isAr) "تم الحفظ ✓" else "Saved ✓")
                                    else (if (isAr) "حفظ الرمز" else "Save Code"),
                                    color = Color(0xFF1A1D24),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Button(
                                onClick = onPingCar,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.glassBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isAr) "فحص الاتصال (Ping)" else "Ping Car",
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            SettingsTab.ABOUT_US -> {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        XylorynCompanyLogo(modifier = Modifier.size(86.dp))
                        Text(
                            text = "XYLORYN",
                            color = colors.accent,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "XYLORYN SUPER EDITION SP • V7",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isAr) {
                                "منصة التحكم الذكي لسيارات XYLORYN الخارقة — دقة قياس لحظية، أمان متقدم، وتواصل سحابي متكامل."
                            } else {
                                "Flagship owner command platform for XYLORYN Supercars — real-time telemetry, precision control, and encrypted cloud connectivity."
                            },
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )

                        HorizontalDivider(color = colors.glassBorder)

                        // Vehicle Identification Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "VIN: $vinNumber",
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            LiquidGlassPill(
                                onClick = {
                                    clipboard.setText(AnnotatedString(vinNumber))
                                    vinCopied = true
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (vinCopied) (if (isAr) "تم النسخ" else "Copied") else (if (isAr) "نسخ" else "Copy"),
                                        color = colors.accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isAr) "اللوحة: $plateNumber" else "Plate: $plateNumber",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (isAr) "الضمان حتى: $warrantyUntil" else "Warranty: $warrantyUntil",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            SettingsTab.CONTACT_US -> {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SupportAgent,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "فريق دعم XYLORYN" else "XYLORYN Owner Concierge",
                                    color = colors.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "متاح على مدار الساعة لخدمة الملاك" else "24/7 Priority Supercar Support",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        Text(
                            text = "support@xyloryn.com",
                            color = colors.accent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "مركز الخدمة المعتمد: $serviceCenter" else "Authorized Hub: $serviceCenter",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:support@xyloryn.com")
                                        putExtra(Intent.EXTRA_SUBJECT, "XYLORYN Owner Support ($vinNumber)")
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = Color(0xFF1A1D24),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "إرسال بريد" else "Email Us",
                                    color = Color(0xFF1A1D24),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString("support@xyloryn.com"))
                                    Toast.makeText(
                                        context,
                                        if (isAr) "تم نسخ البريد الإلكتروني" else "Email copied",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.glassBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "نسخ البريد" else "Copy Email",
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    // Dialog: Unlock Sensitive Settings
    if (showSensitivePwdDialog) {
        AlertDialog(
            onDismissRequest = { showSensitivePwdDialog = false },
            containerColor = colors.glassSurface,
            title = {
                Text(
                    text = if (isAr) "تأكيد كلمة المرور" else "Verify App Passcode",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sensitivePwdInput,
                        onValueChange = {
                            sensitivePwdInput = it
                            sensitivePwdErr = null
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(if (isAr) "أدخل الرمز" else "Enter Passcode") },
                        singleLine = true
                    )
                    sensitivePwdErr?.let { err ->
                        Text(text = err, color = Color(0xFFEF4444), fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (sensitivePwdInput == appPasscode) {
                            sensitiveUnlocked = true
                            sensitivePwdInput = ""
                            showSensitivePwdDialog = false
                        } else {
                            sensitivePwdErr = if (isAr) "رمز غير صحيح" else "Incorrect passcode"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isAr) "تأكيد" else "Unlock", color = Color(0xFF1A1D24))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSensitivePwdDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    // Dialog: Edit Account
    if (showEditAccount) {
        var nameDraft by remember(ownerName) { mutableStateOf(ownerName) }
        var emailDraft by remember(ownerEmail) { mutableStateOf(ownerEmail) }
        AlertDialog(
            onDismissRequest = { showEditAccount = false },
            containerColor = colors.glassSurface,
            title = {
                Text(
                    text = if (isAr) "تعديل حساب المالك" else "Edit Owner Profile",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text(if (isAr) "الاسم" else "Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailDraft,
                        onValueChange = { emailDraft = it },
                        label = { Text(if (isAr) "البريد الإلكتروني" else "Email") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameDraft.trim(), emailDraft.trim())
                        showEditAccount = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isAr) "حفظ" else "Save", color = Color(0xFF1A1D24))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAccount = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    // Dialog: Edit Cloud Channel
    if (showEditChannel) {
        var chDraft by remember(webChannelId) { mutableStateOf(webChannelId) }
        AlertDialog(
            onDismissRequest = { showEditChannel = false },
            containerColor = colors.glassSurface,
            title = {
                Text(
                    text = if (isAr) "قناة المزامنة السحابية" else "Cloud Sync Channel",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = chDraft,
                    onValueChange = { chDraft = it },
                    label = { Text(if (isAr) "معرّف القناة" else "Channel ID") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateWebSync(webSyncEnabled, chDraft.trim())
                        showEditChannel = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isAr) "حفظ" else "Save", color = Color(0xFF1A1D24))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditChannel = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    // Dialog: Link Google / Apple Account
    pendingAuthProvider?.let { provider ->
        var linkEmail by remember { mutableStateOf(ownerEmail) }
        var linkName by remember { mutableStateOf(ownerName) }
        AlertDialog(
            onDismissRequest = { pendingAuthProvider = null },
            containerColor = colors.glassSurface,
            title = {
                Text(
                    text = if (isAr) "ربط حساب ${provider.name}" else "Link ${provider.name} Account",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = linkName,
                        onValueChange = { linkName = it },
                        label = { Text(if (isAr) "الاسم" else "Display Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = linkEmail,
                        onValueChange = { linkEmail = it },
                        label = { Text(if (isAr) "البريد الإلكتروني" else "Email") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLinkAuthAccount(provider, linkEmail.trim(), linkName.trim())
                        pendingAuthProvider = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isAr) "ربط" else "Link", color = Color(0xFF1A1D24))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAuthProvider = null }) {
                    Text(if (isAr) "إلغاء" else "Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
