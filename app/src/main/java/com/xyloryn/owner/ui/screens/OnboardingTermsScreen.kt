package com.xyloryn.owner.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun OnboardingTermsScreen(
    language: AppLanguage,
    onAcceptAndContinue: () -> Unit
) {
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR
    var agreed by remember { mutableStateOf(false) }

    val permsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onAcceptAndContinue()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        XylorynCompanyLogo(modifier = Modifier.size(72.dp))
        Text(
            text = "XYLORYN V7",
            color = colors.accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Text(
            text = if (isAr) "شروط الاستخدام والأذونات المطلوبة" else "Terms of Use & App Permissions",
            color = colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        // Terms of Use Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Gavel, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "شروط الاستخدام" else "Terms of Use",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = colors.glassBorder)
                Text(
                    text = if (isAr) {
                        "• يُستخدم تطبيق XYLORYN V7 للتحكم الذكي في سيارتك ومراقبة حالتها عن بُعد.\n" +
                            "• تأكد دائماً من سلامة محيط السيارة قبل تشغيل المحرك أو فتح الأبواب عن بُعد.\n" +
                            "• تُحفظ بيانات الحساب والموقع محلياً أو عبر قنواتك المشفرة فقط."
                    } else {
                        "• XYLORYN V7 is designed for smart supercar telemetry and remote vehicle control.\n" +
                            "• Always verify vehicle surroundings before remote engine start or door actuation.\n" +
                            "• Your account, location, and pairing keys remain encrypted on your device."
                    },
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Permissions Overview Card
        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAr) "الأذونات التي يحتاجها التطبيق" else "Requested Permissions",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                PermissionRow(
                    icon = Icons.Rounded.LocationOn,
                    title = if (isAr) "الموقع الجغرافي (GPS)" else "Live Location (GPS)",
                    desc = if (isAr) "لعرض موقعك وموقع سيارتك على الخريطة الحقيقية" else "Shows your live location & car on the interactive map"
                )
                PermissionRow(
                    icon = Icons.Rounded.Notifications,
                    title = if (isAr) "الإشعارات والوسائط" else "Notifications & Media",
                    desc = if (isAr) "لتنبيهات الأمان وقراءة الأغنية الحالية في شاشة التحكم" else "For security alerts and reading now-playing track info"
                )
                PermissionRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = if (isAr) "قفل البصمة" else "Biometric Lock",
                    desc = if (isAr) "يُفعّل لحماية الدخول بعد موافقتك على الشروط" else "Activates after you accept these terms to protect access"
                )
            }
        }

        // Agreement Checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colors.glassSurface)
                .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = { agreed = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.accent,
                    checkmarkColor = Color(0xFF1A1D24)
                )
            )
            Text(
                text = if (isAr) "أوافق على شروط الاستخدام ومنح الأذونات" else "I agree to the Terms of Use & Permissions",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = {
                val perms = mutableListOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
                if (Build.VERSION.SDK_INT >= 33) {
                    perms.add(Manifest.permission.POST_NOTIFICATIONS)
                }
                permsLauncher.launch(perms.toTypedArray())
            },
            enabled = agreed,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                disabledContainerColor = colors.glassElevated
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (agreed) Color(0xFF1A1D24) else colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isAr) "موافقة والمتابعة" else "Accept & Continue",
                color = if (agreed) Color(0xFF1A1D24) else colors.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    val colors = LocalXylorynColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = colors.accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = desc, color = colors.textSecondary, fontSize = 11.sp)
        }
    }
}
