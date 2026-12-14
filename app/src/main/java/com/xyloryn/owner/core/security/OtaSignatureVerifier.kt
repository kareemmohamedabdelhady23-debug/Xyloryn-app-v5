package com.xyloryn.owner.core.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.security.MessageDigest

object OtaSignatureVerifier {
    fun isTrustedDownloadUrl(url: String): Boolean {
        val clean = url.trim().lowercase()
        return clean.startsWith("https://")
    }

    fun verifyFileSha256(file: File, expectedSha256: String?): Boolean {
        if (expectedSha256.isNullOrBlank()) return true
        if (!file.exists()) return false
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { inp ->
                val buf = ByteArray(8192)
                var read = inp.read(buf)
                while (read != -1) {
                    md.update(buf, 0, read)
                    read = inp.read(buf)
                }
            }
            val actual = md.digest().joinToString("") { "%02x".format(it) }
            actual.equals(expectedSha256.trim(), ignoreCase = true)
        }.getOrDefault(false)
    }

    fun verifyApkMatchesCurrentSigner(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return runCatching {
            val pm = context.packageManager
            val currentSig = getCurrentAppSha256(context)
            if (currentSig.isEmpty()) return false
            val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
            } ?: return false
            val bytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                archiveInfo.signatures?.firstOrNull()?.toByteArray()
            } ?: return false
            val archiveSha = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02X".format(it) }
            archiveSha.equals(currentSig, ignoreCase = true)
        }.getOrDefault(false)
    }

    private fun getCurrentAppSha256(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val bytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                    .signatures?.firstOrNull()?.toByteArray()
            } ?: return ""
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02X".format(it) }
        }.getOrDefault("")
    }
}
