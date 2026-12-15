package com.xyloryn.owner.updates

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import com.xyloryn.owner.core.security.OtaSignatureVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class OtaUpdateInfo(
    val latestVersion: String,
    val buildCode: Int,
    val downloadUrl: String,
    val notesAr: String,
    val notesEn: String,
    val hasUpdate: Boolean
)

object XylorynOtaUpdater {
    const val CURRENT_VERSION = "6.6.9"
    const val CURRENT_CODE = 669
    const val DEFAULT_MANIFEST_URL = "https://ntfy.sh/xyloryn-ota-v6/json?poll=1&since=24h"


    fun parseOtaJson(rawJson: String): OtaUpdateInfo? {
        return runCatching {
            val j = JSONObject(rawJson.trim())
            val ver = j.optString("version", CURRENT_VERSION)
            val bCode = j.optInt("buildCode", CURRENT_CODE)
            val dl = j.optString("apkUrl", "")
            val notesAr = j.optString("notesAr", "تحديث جديد متاح: v$ver")
            val notesEn = j.optString("notesEn", "New update available: v$ver")
            val forceShow = j.optBoolean("forcePopup", false)
            OtaUpdateInfo(
                latestVersion = ver,
                buildCode = bCode,
                downloadUrl = dl,
                notesAr = notesAr,
                notesEn = notesEn,
                hasUpdate = forceShow || (bCode > CURRENT_CODE)
            )
        }.getOrNull()
    }

    suspend fun checkForUpdate(manifestUrl: String): Result<OtaUpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = manifestUrl.trim().ifEmpty { DEFAULT_MANIFEST_URL }
            val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@runCatching OtaUpdateInfo(
                    latestVersion = CURRENT_VERSION,
                    buildCode = CURRENT_CODE,
                    downloadUrl = "",
                    notesAr = "أنت تستخدم أحدث نسخة رسمية (v$CURRENT_VERSION)",
                    notesEn = "You are on the latest release (v$CURRENT_VERSION)",
                    hasUpdate = false
                )
            }

            val rawBody = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }.trim()
            conn.disconnect()

            var latestJson: JSONObject? = null
            if (rawBody.startsWith("{")) {
                val obj = JSONObject(rawBody)
                latestJson = if (obj.has("version")) obj else runCatching {
                    JSONObject(obj.optString("message", "{}"))
                }.getOrNull()
            } else {
                // ntfy NDJSON lines: take newest valid JSON message
                val lines = rawBody.lines().filter { it.isNotBlank() }.reversed()
                for (line in lines) {
                    val env = runCatching { JSONObject(line) }.getOrNull() ?: continue
                    val msg = env.optString("message", "").trim()
                    if (msg.startsWith("{")) {
                        val parsed = runCatching { JSONObject(msg) }.getOrNull()
                        if (parsed != null && (parsed.has("version") || parsed.has("buildCode"))) {
                            latestJson = parsed
                            break
                        }
                    }
                }
            }

            if (latestJson == null || !latestJson.has("version")) {
                OtaUpdateInfo(
                    latestVersion = CURRENT_VERSION,
                    buildCode = CURRENT_CODE,
                    downloadUrl = "",
                    notesAr = "لا توجد تحديثات خارجية متاحة حالياً (v$CURRENT_VERSION)",
                    notesEn = "No external OTA updates available right now (v$CURRENT_VERSION)",
                    hasUpdate = false
                )
            } else {
                val ver = latestJson.optString("version", CURRENT_VERSION)
                val bCode = latestJson.optInt("buildCode", CURRENT_CODE)
                val dl = latestJson.optString("apkUrl", "")
                val notesAr = latestJson.optString("notesAr", "تحديث جديد متاح: v$ver")
                val notesEn = latestJson.optString("notesEn", "New update available: v$ver")
                OtaUpdateInfo(
                    latestVersion = ver,
                    buildCode = bCode,
                    downloadUrl = dl,
                    notesAr = notesAr,
                    notesEn = notesEn,
                    hasUpdate = bCode > CURRENT_CODE
                )
            }
        }
    }

    fun downloadApkExternal(context: Context, apkUrl: String, version: String): Boolean {
        if (apkUrl.isBlank() || !OtaSignatureVerifier.isTrustedDownloadUrl(apkUrl)) return false
        return runCatching {
            val uri = Uri.parse(apkUrl)
            if (apkUrl.endsWith(".apk", ignoreCase = true)) {
                val req = DownloadManager.Request(uri)
                    .setTitle("XYLORYN Owner App v$version")
                    .setDescription("Downloading external OTA update")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        "XylorynOwner_v$version.apk"
                    )
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                dm.enqueue(req)
            } else {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
            true
        }.getOrDefault(false)
    }
}
