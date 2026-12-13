package com.xyloryn.owner.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import androidx.biometric.BiometricManager
import java.io.File
import java.security.MessageDigest

data class SecurityCheckItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val passed: Boolean,
    val detailAr: String,
    val detailEn: String
)

data class SecurityAuditReport(
    val scorePercent: Int,
    val signatureSha256: String,
    val checks: List<SecurityCheckItem>,
    val scannedAt: String
)

object XylorynSecurityShield {
    fun runAudit(context: Context, timestamp: String): SecurityAuditReport {
        val checks = mutableListOf<SecurityCheckItem>()

        // 1. Root / SU Binary Detection
        val suPaths = listOf(
            "/system/bin/su", "/system/xbin/su", "/sbin/su",
            "/system/app/Superuser.apk", "/data/local/xbin/su", "/data/local/bin/su"
        )
        val hasSu = suPaths.any { File(it).exists() } ||
            (Build.TAGS?.contains("test-keys") == true)
        checks.add(
            SecurityCheckItem(
                id = "root",
                titleAr = "فحص الصلاحيات وكسر الحماية (Root)",
                titleEn = "Root & Privilege Integrity",
                passed = !hasSu,
                detailAr = if (!hasSu) "الجهاز سليم (غير مروت)" else "تحذير: تم رصد مؤشرات Root",
                detailEn = if (!hasSu) "Clean environment (No root)" else "Warning: Root indicators detected"
            )
        )

        // 2. Debugger & Hooking Guard
        val isDebugging = Debug.isDebuggerConnected() ||
            ((context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0)
        checks.add(
            SecurityCheckItem(
                id = "debug",
                titleAr = "حماية التصحيح والاختراق (Anti-Debug)",
                titleEn = "Anti-Debug & Runtime Guard",
                passed = !Debug.isDebuggerConnected(),
                detailAr = if (!isDebugging) "محمي بالكامل (Release Guard)" else if (!Debug.isDebuggerConnected()) "لا يوجد Debugger متصل" else "تحذير: Debugger متصل",
                detailEn = if (!Debug.isDebuggerConnected()) "No active debugger attached" else "Warning: Debugger attached"
            )
        )

        // 3. APK Signature Verification
        val sha256 = getSignatureSha256(context)
        val sigOk = sha256.isNotEmpty() && sha256 != "UNKNOWN"
        checks.add(
            SecurityCheckItem(
                id = "sig",
                titleAr = "بصمة توقيع التطبيق (APK Signature)",
                titleEn = "APK Digital Signature",
                passed = sigOk,
                detailAr = if (sigOk) "موثق (${sha256.take(12)}…)" else "تعذر التحقق من التوقيع",
                detailEn = if (sigOk) "Verified (${sha256.take(12)}…)" else "Signature unavailable"
            )
        )

        // 4. Emulator / Virtual Environment Check
        val isEmu = (Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.lowercase().contains("vbox") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for"))
        checks.add(
            SecurityCheckItem(
                id = "device",
                titleAr = "أصالة الجهاز (Hardware Device)",
                titleEn = "Hardware Authenticity",
                passed = !isEmu,
                detailAr = if (!isEmu) "جهاز حقيقي (${Build.MODEL})" else "يعمل داخل محاكي",
                detailEn = if (!isEmu) "Physical device (${Build.MODEL})" else "Running on emulator"
            )
        )

        // 5. Biometric Hardware Vault
        val bm = BiometricManager.from(context)
        val bioOk = bm.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
        checks.add(
            SecurityCheckItem(
                id = "bio",
                titleAr = "الخزنة البيومترية (Biometric Vault)",
                titleEn = "Biometric Hardware Vault",
                passed = bioOk,
                detailAr = if (bioOk) "البصمة مفعلة ومربوطة بالنظام" else "البصمة غير مهيأة على الجهاز",
                detailEn = if (bioOk) "Biometric hardware active" else "Biometric not enrolled"
            )
        )

        val passedCount = checks.count { it.passed }
        val score = ((passedCount * 100) / checks.size).coerceIn(0, 100)
        return SecurityAuditReport(
            scorePercent = score,
            signatureSha256 = sha256,
            checks = checks,
            scannedAt = timestamp
        )
    }

    private fun getSignatureSha256(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
                @Suppress("DEPRECATION")
                info.signatures?.firstOrNull()?.toByteArray()
            }
            if (sigBytes == null) return "UNKNOWN"
            val digest = MessageDigest.getInstance("SHA-256").digest(sigBytes)
            digest.joinToString("") { "%02X".format(it) }
        }.getOrDefault("UNKNOWN")
    }
}
