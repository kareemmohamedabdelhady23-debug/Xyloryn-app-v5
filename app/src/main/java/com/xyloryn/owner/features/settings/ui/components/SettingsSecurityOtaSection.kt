package com.xyloryn.owner.features.settings.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.security.SecurityAuditReport
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import com.xyloryn.owner.updates.OtaUpdateInfo
import com.xyloryn.owner.updates.XylorynOtaUpdater

@Composable
fun SettingsSecurityOtaSection(
    isAr: Boolean,
    otaManifestUrl: String,
    otaResult: OtaUpdateInfo?,
    isCheckingOta: Boolean,
    securityAudit: SecurityAuditReport?,
    onCheckExternalOta: (String) -> Unit,
    onRunSecurityAudit: () -> Unit
) {
    val colors = LocalXylorynColors.current
    val context = LocalContext.current
    var otaUrlDraft by remember(otaManifestUrl) { mutableStateOf(otaManifestUrl) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // External OTA Update Checker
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
                            text = if (isAr) "التحديث الخارجي (External OTA)" else "External OTA Updater",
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
                    label = { Text(if (isAr) "رابط ملف التحديث (Manifest URL)" else "OTA Manifest URL", fontSize = 11.sp) },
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
                            if (isAr) "جاري فحص التحديثات..." else "Checking for updates..."
                        } else {
                            if (isAr) "فحص التحديثات من خارج التطبيق" else "Check External Updates"
                        },
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                otaResult?.let { info ->
                    Text(
                        text = if (isAr) info.notesAr else info.notesEn,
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
                                    if (started) (if (isAr) "بدأ تحميل التحديث..." else "Downloading update...")
                                    else (if (isAr) "رابط التحديث غير موثوق أو تعذر التحميل" else "Untrusted or failed OTA URL"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isAr) "تحميل وتثبيت v${info.latestVersion}" else "Download v${info.latestVersion} APK",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Security Shield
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
                            text = if (isAr) "درع الحماية ومكافحة الفيروسات" else "XYLORYN Security Shield",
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

                securityAudit?.let { audit ->
                    Text(
                        text = if (isAr) "مستوى الحماية: ${audit.scorePercent}% • آخر فحص: ${audit.scannedAt}"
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
                }
            }
        }
    }
}
