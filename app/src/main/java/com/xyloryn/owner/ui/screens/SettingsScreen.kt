package com.xyloryn.owner.ui.screens

import android.app.WallpaperManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.notifications.MqttConnState
import com.xyloryn.owner.R
import com.xyloryn.owner.model.LinkedAuthProvider
import com.xyloryn.owner.security.SecurityAuditReport
import com.xyloryn.owner.updates.OtaUpdateInfo
import com.xyloryn.owner.updates.XylorynOtaUpdater
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.BloodRedPrimary
import com.xyloryn.owner.ui.theme.CrimsonRedPrimary
import com.xyloryn.owner.ui.theme.EmeraldPrimary
import com.xyloryn.owner.ui.theme.GraphitePrimary
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import com.xyloryn.owner.ui.theme.SapphireBluePrimary
import com.xyloryn.owner.ui.theme.TitaniumSilverPrimary

@OptIn(ExperimentalLayoutApi::class)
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
    var showEditAccount by remember { mutableStateOf(false) }
    var pendingAuthProvider by remember { mutableStateOf<LinkedAuthProvider?>(null) }
    var otaUrlDraft by remember(otaManifestUrl) { mutableStateOf(otaManifestUrl) }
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
    val context = LocalContext.current
    val isArSettings = language == AppLanguage.AR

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
            .setTitle(if (isArSettings) "حماية الإعدادات المتقدمة" else "Protected Settings")
            .setSubtitle(if (isArSettings) "تحقق بالبصمة لتعديل API والرسائل" else "Verify biometrics to edit API & Messenger")
            .setAllowedAuthenticators(auth)
            .setNegativeButtonText(if (isArSettings) "كلمة مرور التطبيق" else "App Password")
            .build()
        prompt.authenticate(info)
    }
    var vinCopied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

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
        Text(
            text = s.settingsTitle,
            color = colors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        // Owner Account Card (Local Profile)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = true) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ownerName.take(1).uppercase(),
                                color = colors.accent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = s.accountSection,
                                color = colors.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = s.accountEditBtn,
                                tint = colors.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = s.accountEditBtn,
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                // Realistic Owner Profile Metadata
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassSurface)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = editionBadge,
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isArSettings) "رقم الشاسيه: $vinNumber • اللوحة: $plateNumber"
                            else "VIN: $vinNumber • Plate: $plateNumber",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (isArSettings) "الضمان: ساري حتى $warrantyUntil • المركز: $serviceCenter"
                            else "Warranty: Active thru $warrantyUntil • Hub: $serviceCenter",
                            color = colors.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                // Google & Apple Account Linking
                if (linkedAuthProvider != LinkedAuthProvider.NONE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArSettings) "مربوط بحساب ${linkedAuthProvider.label}: $linkedAccountEmail"
                            else "Linked with ${linkedAuthProvider.label}: $linkedAccountEmail",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassPill(onClick = onUnlinkAuthAccount) {
                            Text(if (isArSettings) "فصل" else "Unlink", color = colors.textSecondary, fontSize = 10.sp)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { pendingAuthProvider = LinkedAuthProvider.GOOGLE },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isArSettings) "حساب Google" else "Google Sign-In",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { pendingAuthProvider = LinkedAuthProvider.APPLE },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B0D12)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isArSettings) "حساب Apple" else "Apple Sign-In",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Digital Owner Pass (Demo VIN + Copy)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.ownerPassTitle,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${s.vehicleModel} • $ownerName",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = s.companySlogan,
                    color = colors.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                LiquidGlassPill(
                    selected = true,
                    onClick = onOpenXylorynPay
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isArSettings) "فتح بطاقة XYLORYN PAY (خصم 7%)" else "Open XYLORYN PAY Card (7% OFF)",
                            color = Color(0xFFD4AF37),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${s.vinLabel}: XYL-SP-2026-0001",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    LiquidGlassPill(
                        selected = vinCopied,
                        onClick = {
                            clipboard.setText(AnnotatedString("XYL-SP-2026-0001"))
                            vinCopied = true
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = s.copyVin,
                                tint = colors.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (vinCopied) s.copiedLabel else s.copyVin,
                                color = colors.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Protected Settings: Web-to-Phone & Gemini API (Biometric / App Password Gate)
        if (!sensitiveUnlocked) {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = true) {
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
                            text = if (isArSettings) "إعدادات API والرسائل (محمية)" else "API & Web Messenger Settings (Locked)",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isArSettings) {
                            "هذه الإعدادات مقفولة لحماية مفتاح Gemini وقناة الرسائل. افتحها بالبصمة أو كلمة مرور التطبيق."
                        } else {
                            "Locked to protect your Gemini API key and Web Messenger channel. Unlock via biometrics or App Password."
                        },
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = { unlockSensitiveWithBiometric() },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isArSettings) "فتح بالبصمة / كلمة مرور التطبيق" else "Unlock Protected Settings",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
        // Web-to-Phone Messages Config
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MarkEmailRead,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.webSyncSection,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.webSyncToggle,
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = webSyncEnabled,
                        onCheckedChange = { onUpdateWebSync(it, webChannelId) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.glassSurface
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${s.webChannelLabel}: $webChannelId",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassPill(onClick = { showEditChannel = true }) {
                        Text(
                            text = s.accountEditBtn,
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }



        // Laptop Live Cockpit Pairing (V6)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            val isAr = language == AppLanguage.AR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "ربط موقع اللاب توب (Live Cockpit)" else "Laptop Live Cockpit Pairing",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isAr) "تفعيل التحكم الفوري في الموقع" else "Enable Live Cockpit Remote",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = webRemoteEnabled,
                        onCheckedChange = { onUpdateWebRemote(it, remotePairingCode) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.glassSurface
                        )
                    )
                }
                OutlinedTextField(
                    value = pairCodeDraft,
                    onValueChange = { pairCodeDraft = it.uppercase(); pairCodeSaved = false },
                    label = { Text(if (isAr) "كود الربط المشترك (مثال: XYL-8492)" else "Shared Pairing Code (e.g. XYL-8492)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pairCodeSaved) (if (isAr) "تم حفظ كود الربط ✓" else "Pairing code saved ✓") else "Channel: xyloryn-remote-$remotePairingCode",
                        color = if (pairCodeSaved) colors.accent else colors.textSecondary,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = {
                            onUpdateWebRemote(webRemoteEnabled, pairCodeDraft)
                            pairCodeSaved = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(if (isAr) "حفظ الكود" else "Save Code", color = Color.White, fontSize = 12.sp)
                    }
                }
                val (mqttDotColor, mqttLabel) = when (mqttState) {
                    MqttConnState.CONNECTED -> Color(0xFF22C55E) to (if (isAr) "متصل بـ $mqttBroker ✓" else "Connected: $mqttBroker ✓")
                    MqttConnState.CONNECTING -> Color(0xFFF59E0B) to (if (isAr) "جاري الاتصال بـ $mqttBroker…" else "Connecting to $mqttBroker…")
                    MqttConnState.ERROR -> Color(0xFFEF4444) to (if (isAr) "تعذر الاتصال بـ $mqttBroker" else "Connection error ($mqttBroker)")
                    MqttConnState.DISCONNECTED -> Color(0xFF94A3B8) to (if (isAr) "غير متصل" else "Disconnected")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.glassSurface.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(mqttDotColor)
                        )
                        Column {
                            Text(text = mqttLabel, color = colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            if (lastPingMs != null) {
                                Text(text = "Ping: ${lastPingMs} ms", color = Color(0xFF22C55E), fontSize = 10.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onTestMessageSound) {
                            Text(if (isAr) "🔊 النغمة" else "🔊 Chime", color = colors.accent, fontSize = 11.sp)
                        }
                        TextButton(onClick = onPingCar) {
                            Text(if (isAr) "📡 Ping" else "📡 Ping", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // XYLORYN AI Agent (Gemini API Key)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            val isAr = language == AppLanguage.AR
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "وكيل الذكاء الاصطناعي (Gemini API)" else "XYLORYN AI Agent (Gemini API)",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isAr) {
                        if (geminiApiKey.isNotBlank()) "متصل بـ Gemini AI مع قاعدة المعرفة المحلية." else "اختياري: أضف مفتاح Gemini API لتفعيل الردود السحابية الذكية، أو اتركه فارغاً للعمل بالوكيل المحلي."
                    } else {
                        if (geminiApiKey.isNotBlank()) "Connected to Gemini AI + Local Knowledge DB." else "Optional: Paste your free Gemini API key for cloud intelligence, or leave empty to use the Local Knowledge DB Agent."
                    },
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                OutlinedTextField(
                    value = apiKeyDraft,
                    onValueChange = {
                        apiKeyDraft = it
                        apiKeySaved = false
                    },
                    label = { Text("Gemini API Key", fontSize = 12.sp) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            onUpdateGeminiApiKey(apiKeyDraft)
                            apiKeySaved = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(
                            text = if (apiKeySaved) s.copiedLabel else s.accountSaveBtn,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        }

        if (showSensitivePwdDialog) {
            AlertDialog(
                onDismissRequest = { showSensitivePwdDialog = false },
                containerColor = colors.background,
                title = {
                    Text(
                        text = if (isArSettings) "أدخل كلمة مرور التطبيق" else "Enter App Password",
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
                            label = { Text(if (isArSettings) "كلمة المرور" else "App Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (sensitivePwdErr != null) {
                            Text(sensitivePwdErr!!, color = colors.accent, fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (sensitivePwdInput == appPasscode) {
                                sensitiveUnlocked = true
                                showSensitivePwdDialog = false
                                sensitivePwdInput = ""
                            } else {
                                sensitivePwdErr = if (isArSettings) "كلمة المرور غير صحيحة" else "Incorrect password"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(if (isArSettings) "فتح" else "Unlock", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSensitivePwdDialog = false }) {
                        Text(if (isArSettings) "إلغاء" else "Cancel", color = colors.textSecondary)
                    }
                }
            )
        }

        // Appearance Mode (Light / Dark / System)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.appearanceSection,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ThemeAppearanceMode.LIGHT to s.modeLight,
                        ThemeAppearanceMode.DARK to s.modeDark,
                        ThemeAppearanceMode.SYSTEM to s.modeSystem
                    ).forEach { (mode, label) ->
                        LiquidGlassPill(
                            selected = appearanceMode == mode,
                            onClick = { onSelectAppearanceMode(mode) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                color = if (appearanceMode == mode) colors.accent else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Themes Section (6 Color Themes)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), highlightAccent = true) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.themesSection,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val themeItems = listOf(
                    Triple(AppThemePalette.ORIGINAL_XYLORYN, s.themeOriginal, BloodRedPrimary),
                    Triple(AppThemePalette.RED, s.themeRed, CrimsonRedPrimary),
                    Triple(AppThemePalette.BLUE, s.themeBlue, SapphireBluePrimary),
                    Triple(AppThemePalette.GRAPHITE, s.themeGraphite, GraphitePrimary),
                    Triple(AppThemePalette.SILVER, s.themeSilver, TitaniumSilverPrimary),
                    Triple(AppThemePalette.EMERALD, s.themeEmerald, EmeraldPrimary)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    themeItems.forEach { (palette, label, swatchColor) ->
                        val selected = themePalette == palette
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) colors.accent.copy(alpha = 0.14f) else colors.glassSurface
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (selected) colors.accent else colors.glassBorder
                                    ),
                                    RoundedCornerShape(50)
                                )
                                .clickable { onSelectThemePalette(palette) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = label,
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Instant 7-Language Switcher (with RTL for Arabic)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.languageSection,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        LiquidGlassPill(
                            selected = language == lang,
                            onClick = { onSelectLanguage(lang) }
                        ) {
                            Text(
                                text = lang.nativeLabel,
                                color = if (language == lang) colors.accent else colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (language == lang) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Security: Biometric Launch Lock
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.securitySettingsSection,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.biometricGateToggle,
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = biometricEnabled,
                        onCheckedChange = onToggleBiometric,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.glassSurface
                        )
                    )
                }

                val isArSec = language == AppLanguage.AR
                Text(
                    text = if (isArSec) "كلمة مرور التطبيق المنفصلة (بدلاً من PIN الموبايل)" else "Separate App Password (replaces device PIN)",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = passcodeDraft,
                        onValueChange = {
                            passcodeDraft = it
                            passcodeSaved = false
                        },
                        label = { Text(if (isArSec) "كلمة المرور (4+ أحرف)" else "App Password (4+ chars)", fontSize = 11.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (passcodeDraft.trim().length >= 4) {
                                onUpdateAppPasscode(passcodeDraft)
                                passcodeSaved = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                    ) {
                        Text(
                            text = if (passcodeSaved) s.copiedLabel else s.accountSaveBtn,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }


        // XYLORYN Wallpapers Gallery
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "XYLORYN Wallpapers",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LiquidGlassPill(onClick = onSyncRemoteWallpapers) {
                            Text(
                                text = if (isArSettings) "تحديث المسؤول" else "Sync Admin",
                                color = colors.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (appWallpaperKey != "none") {
                            LiquidGlassPill(onClick = { onSelectAppWallpaper("none") }) {
                                Text(
                                    text = if (isArSettings) "افتراضي" else "Reset",
                                    color = colors.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                val wallpapers = listOf(
                    Triple("wp_alpine_golden", if (isArSettings) "جبال الألب الذهبية" else "Alpine Golden Pass", R.drawable.wp_alpine_golden),
                    Triple("wp_coastal_sunset", if (isArSettings) "طريق الساحل والغروب" else "Coastal Cliff Sunset", R.drawable.wp_coastal_sunset),
                    Triple("wp_forest_mist", if (isArSettings) "غابة الضباب الليلية" else "Misty Pine Forest", R.drawable.wp_forest_mist),
                    Triple("wp_desert_stars", if (isArSettings) "الصحراء تحت النجوم" else "Desert Starlight", R.drawable.wp_desert_stars),
                    Triple("top_transparent", if (isArSettings) "سقف شفاف" else "Transparent Top", R.drawable.car_top_transparent),
                    Triple("front", if (isArSettings) "الواجهة الأمامية" else "Front Hyper", R.drawable.car_front),
                    Triple("angle1", if (isArSettings) "زاوية ٤٥°" else "Studio 45°", R.drawable.car_angle_45_1),
                    Triple("angle3", if (isArSettings) "سباق ليلي" else "Night Track", R.drawable.car_angle_45_3),
                    Triple("side", if (isArSettings) "الجانب الانسيابي" else "Aero Side", R.drawable.car_side_1),
                    Triple("rear", if (isArSettings) "الخلفية الحمراء" else "Rear Wing", R.drawable.car_rear)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    wallpapers.forEach { (key, title, resId) ->
                        val selected = appWallpaperKey == key
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassSurface)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.accent else colors.glassBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Text(
                                text = title,
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            LiquidGlassPill(
                                selected = selected,
                                onClick = { onSelectAppWallpaper(key) }
                            ) {
                                Text(
                                    text = if (selected) (if (isArSettings) "مفعّلة ✓" else "Active ✓")
                                    else (if (isArSettings) "خلفية التطبيق" else "App BG"),
                                    color = if (selected) colors.accent else colors.textPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LiquidGlassPill(
                                onClick = {
                                    val ok = runCatching {
                                        WallpaperManager.getInstance(context).setResource(resId)
                                        true
                                    }.getOrDefault(false)
                                    Toast.makeText(
                                        context,
                                        if (ok) (if (isArSettings) "تم تعيين خلفية الموبايل ✓" else "Phone wallpaper set ✓")
                                        else (if (isArSettings) "تعذر تعيين الخلفية" else "Could not set wallpaper"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Text(
                                    text = if (isArSettings) "خلفية الموبايل" else "Set Phone",
                                    color = colors.accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    remoteWallpapers.forEach { wp ->
                        val bmp = remember(wp.localPath) {
                            runCatching { BitmapFactory.decodeFile(wp.localPath) }.getOrNull()
                        }
                        if (bmp != null) {
                            val rKey = "remote_${wp.id}"
                            val selected = appWallpaperKey == rKey
                            Column(
                                modifier = Modifier
                                    .width(136.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.glassSurface)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colors.accent else colors.glassBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = wp.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(86.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Text(
                                    text = wp.title,
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                LiquidGlassPill(
                                    selected = selected,
                                    onClick = { onSelectAppWallpaper(rKey) }
                                ) {
                                    Text(
                                        text = if (selected) (if (isArSettings) "مفعّلة ✓" else "Active ✓")
                                        else (if (isArSettings) "خلفية التطبيق" else "App BG"),
                                        color = if (selected) colors.accent else colors.textPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LiquidGlassPill(
                                    onClick = {
                                        val ok = runCatching {
                                            WallpaperManager.getInstance(context).setBitmap(bmp)
                                            true
                                        }.getOrDefault(false)
                                        Toast.makeText(
                                            context,
                                            if (ok) (if (isArSettings) "تم تعيين خلفية الموبايل ✓" else "Phone wallpaper set ✓")
                                            else (if (isArSettings) "تعذر تعيين الخلفية" else "Could not set wallpaper"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                ) {
                                    Text(
                                        text = if (isArSettings) "خلفية الموبايل" else "Set Phone",
                                        color = colors.accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // External OTA Update Checker (v6.6.1)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArSettings) "التحديث الخارجي (External OTA)" else "External OTA Updater",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill {
                        Text(
                            text = "v${XylorynOtaUpdater.CURRENT_VERSION}",
                            color = colors.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedTextField(
                    value = otaUrlDraft,
                    onValueChange = { otaUrlDraft = it },
                    label = { Text(if (isArSettings) "رابط ملف التحديث (Manifest URL)" else "OTA Manifest URL", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onCheckExternalOta(otaUrlDraft) },
                    enabled = !isCheckingOta,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isCheckingOta) {
                            if (isArSettings) "جاري فحص التحديثات..." else "Checking for updates..."
                        } else {
                            if (isArSettings) "فحص التحديثات من خارج التطبيق" else "Check External Updates"
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                otaResult?.let { info ->
                    Text(
                        text = if (isArSettings) info.notesAr else info.notesEn,
                        color = if (info.hasUpdate) Color(0xFF10B981) else colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (info.hasUpdate && info.downloadUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                val started = XylorynOtaUpdater.downloadApkExternal(context, info.downloadUrl, info.latestVersion)
                                Toast.makeText(
                                    context,
                                    if (started) (if (isArSettings) "بدأ تحميل التحديث..." else "Downloading update...")
                                    else (if (isArSettings) "تعذر بدء التحميل" else "Download failed"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArSettings) "تحميل وتثبيت v${info.latestVersion}" else "Download v${info.latestVersion} APK",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Security Shield (Anti-Malware & App Integrity)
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
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArSettings) "درع الحماية ومكافحة الفيروسات" else "XYLORYN Security Shield",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill(onClick = onRunSecurityAudit) {
                        Text(
                            text = if (isArSettings) "فحص الآن" else "Scan Now",
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                securityAudit?.let { audit ->
                    Text(
                        text = if (isArSettings) "مستوى الحماية: ${audit.scorePercent}% • آخر فحص: ${audit.scannedAt}"
                        else "Protection Score: ${audit.scorePercent}% • Last Scan: ${audit.scannedAt}",
                        color = if (audit.scorePercent >= 80) Color(0xFF10B981) else Color(0xFFF59E0B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    audit.checks.forEach { chk ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (chk.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (chk.passed) Color(0xFF10B981) else Color(0xFFEF4444),
                                modifier = Modifier.size(16.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArSettings) chk.titleAr else chk.titleEn,
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (isArSettings) chk.detailAr else chk.detailEn,
                                    color = colors.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Company Identity Card (Separate from Vehicle Identity)
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                XylorynCompanyLogo(
                    modifier = Modifier.size(56.dp),
                    contentDescription = s.brandName
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = s.aboutCompanyTitle,
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.companySlogan,
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = s.aboutCompanyDesc,
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Technical & Hardware Notice
        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.techNoticeTitle,
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = s.techNoticeBody,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }

    if (showEditAccount) {
        var draftName by remember(ownerName) { mutableStateOf(ownerName) }
        var draftEmail by remember(ownerEmail) { mutableStateOf(ownerEmail) }
        AlertDialog(
            onDismissRequest = { showEditAccount = false },
            containerColor = colors.glassElevated,
            title = {
                Text(
                    text = s.accountSection,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        label = { Text(s.accountNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftEmail,
                        onValueChange = { draftEmail = it },
                        label = { Text(s.accountEmailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(draftName, draftEmail)
                        showEditAccount = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(s.accountSaveBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAccount = false }) {
                    Text(s.closeLabel, color = colors.textSecondary)
                }
            }
        )
    }

    if (showEditChannel) {
        var draftChannel by remember(webChannelId) { mutableStateOf(webChannelId) }
        AlertDialog(
            onDismissRequest = { showEditChannel = false },
            containerColor = colors.glassElevated,
            title = {
                Text(
                    text = s.webSyncSection,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = draftChannel,
                    onValueChange = { draftChannel = it },
                    label = { Text(s.webChannelLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateWebSync(webSyncEnabled, draftChannel)
                        showEditChannel = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(s.accountSaveBtn, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditChannel = false }) {
                    Text(s.closeLabel, color = colors.textSecondary)
                }
            }
        )
    }
    pendingAuthProvider?.let { provider ->
        var authName by remember(ownerName) { mutableStateOf(ownerName) }
        var authEmail by remember(ownerEmail) {
            mutableStateOf(
                if (provider == LinkedAuthProvider.GOOGLE) "kareem.xyloryn@gmail.com"
                else "kareem.xyloryn@privaterelay.appleid.com"
            )
        }
        AlertDialog(
            onDismissRequest = { pendingAuthProvider = null },
            containerColor = colors.glassElevated,
            title = {
                Text(
                    text = if (isArSettings) "ربط حساب ${provider.label}" else "Link ${provider.label} Account",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isArSettings) "أدخل بيانات حساب ${provider.label} لحفظ ملف السيارة والمفتاح الرقمي:"
                        else "Confirm your ${provider.label} account details to sync your XYLORYN profile:",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = authName,
                        onValueChange = { authName = it },
                        label = { Text(s.accountNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = authEmail,
                        onValueChange = { authEmail = it },
                        label = { Text(s.accountEmailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLinkAuthAccount(provider, authName, authEmail)
                        pendingAuthProvider = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text(if (isArSettings) "ربط الحساب" else "Link Account", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAuthProvider = null }) {
                    Text(s.closeLabel, color = colors.textSecondary)
                }
            }
        )
    }

}
