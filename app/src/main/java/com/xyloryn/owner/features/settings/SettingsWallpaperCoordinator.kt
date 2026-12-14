package com.xyloryn.owner.features.settings

import android.app.Application
import android.content.SharedPreferences
import com.xyloryn.owner.data.preferences.SecurePreferencesStore
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.notifications.XylorynWebRemote
import com.xyloryn.owner.updates.XylorynOtaUpdater
import com.xyloryn.owner.viewmodel.OwnerUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class SettingsWallpaperCoordinator(
    private val app: Application,
    private val prefs: SharedPreferences,
    private val securePrefs: SecurePreferencesStore,
    private val uiState: MutableStateFlow<OwnerUiState>,
    private val scope: CoroutineScope
) {
    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
        uiState.update { it.copy(biometricEnabled = enabled, isUnlocked = true) }
    }

    fun updateOwnerProfile(name: String, email: String) {
        val cleanName = name.trim().ifEmpty { "Kareem" }
        val cleanEmail = email.trim().ifEmpty { "owner@xyloryn.com" }
        prefs.edit()
            .putString("owner_name", cleanName)
            .putString("owner_email", cleanEmail)
            .apply()
        uiState.update { it.copy(ownerName = cleanName, ownerEmail = cleanEmail) }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("language", lang.code).apply()
        uiState.update { state ->
            val updatedMessages = if (state.aiMessages.size == 1 && state.aiMessages.first().id == "ai_welcome") {
                listOf(state.aiMessages.first().copy(text = stringsFor(lang).aiWelcome))
            } else {
                state.aiMessages
            }
            state.copy(language = lang, aiMessages = updatedMessages)
        }
    }

    fun setThemePalette(palette: AppThemePalette) {
        prefs.edit().putString("theme_palette", palette.id).apply()
        uiState.update { it.copy(themePalette = palette) }
    }

    fun setAppearanceMode(mode: ThemeAppearanceMode) {
        prefs.edit().putString("appearance_mode", mode.name).apply()
        uiState.update { it.copy(appearanceMode = mode) }
    }

    fun updateGeminiApiKey(apiKey: String) {
        val clean = apiKey.trim()
        securePrefs.saveGeminiApiKey(clean)
        uiState.update { it.copy(geminiApiKey = clean) }
    }

    fun selectAppWallpaper(key: String) {
        prefs.edit().putString("app_wallpaper_key", key).apply()
        uiState.update { it.copy(appWallpaperKey = key) }
    }

    fun checkExternalOtaUpdate(manifestUrl: String) {
        val clean = manifestUrl.trim().ifEmpty { XylorynOtaUpdater.DEFAULT_MANIFEST_URL }
        prefs.edit().putString("ota_manifest_url", clean).apply()
        uiState.update { it.copy(otaManifestUrl = clean, isCheckingOta = true) }
        scope.launch {
            val res = XylorynOtaUpdater.checkForUpdate(clean)
            val info = res.getOrNull()
            uiState.update {
                it.copy(
                    isCheckingOta = false,
                    otaResult = info,
                    updatePopupInfo = if (info?.hasUpdate == true) info else it.updatePopupInfo,
                    showUpdateAvailablePopup = if (info?.hasUpdate == true) true else it.showUpdateAvailablePopup
                )
            }
        }
    }

    fun loadSavedRemoteWallpapers(): List<RemoteWallpaper> {
        val raw = prefs.getString("remote_wallpapers_json", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val list = mutableListOf<RemoteWallpaper>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val localPath = o.optString("localPath")
            if (localPath.isNotEmpty() && File(localPath).exists()) {
                list.add(
                    RemoteWallpaper(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        localPath = localPath,
                        sourceUrl = o.optString("sourceUrl")
                    )
                )
            }
        }
        return list
    }

    fun syncAdminWallpapers() {
        scope.launch {
            val code = XylorynWebRemote.normalizeCode(uiState.value.remotePairingCode)
            val newItems = withContext(Dispatchers.IO) {
                val existing = loadSavedRemoteWallpapers().toMutableList()
                val existingIds = existing.map { it.id }.toMutableSet()
                val wpDir = File(app.filesDir, "wallpapers").apply { mkdirs() }
                runCatching {
                    val url = URL("https://ntfy.sh/xyloryn-wallpapers-$code/json?poll=1&since=72h")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 6000
                        readTimeout = 6000
                    }
                    if (conn.responseCode in 200..299) {
                        val lines = conn.inputStream.bufferedReader().readLines()
                        for (line in lines) {
                            if (line.isBlank()) continue
                            val env = runCatching { JSONObject(line) }.getOrNull() ?: continue
                            if (env.optString("event") != "message") continue
                            val id = env.optString("id")
                            if (id.isEmpty() || id in existingIds) continue

                            val msg = env.optString("message").trim()
                            var wpTitle = env.optString("title", "Admin Wallpaper").ifBlank { "Admin Wallpaper" }
                            var imgUrl = env.optJSONObject("attachment")?.optString("url")?.trim().orEmpty()
                            if (imgUrl.isEmpty() && msg.startsWith("{")) {
                                val obj = runCatching { JSONObject(msg) }.getOrNull()
                                if (obj != null && obj.optString("eventType") == "WALLPAPER_ADD") {
                                    wpTitle = obj.optString("title", wpTitle).ifBlank { wpTitle }
                                    imgUrl = obj.optString("url", "").trim()
                                }
                            } else if (imgUrl.isEmpty() && msg.startsWith("http")) {
                                imgUrl = msg.lines().first().trim()
                            }

                            if (imgUrl.startsWith("http")) {
                                val targetFile = File(wpDir, "$id.jpg")
                                val dlOk = runCatching {
                                    val imgConn = (URL(imgUrl).openConnection() as HttpURLConnection).apply {
                                        connectTimeout = 8000
                                        readTimeout = 10000
                                    }
                                    if (imgConn.responseCode in 200..299) {
                                        imgConn.inputStream.use { inp ->
                                            targetFile.outputStream().use { out -> inp.copyTo(out) }
                                        }
                                        imgConn.disconnect()
                                        targetFile.length() > 100
                                    } else {
                                        imgConn.disconnect()
                                        false
                                    }
                                }.getOrDefault(false)

                                if (dlOk) {
                                    existingIds.add(id)
                                    existing.add(
                                        0,
                                        RemoteWallpaper(
                                            id = id,
                                            title = wpTitle,
                                            localPath = targetFile.absolutePath,
                                            sourceUrl = imgUrl
                                        )
                                    )
                                }
                            }
                        }
                    }
                    conn.disconnect()
                }
                val savedArr = JSONArray()
                existing.take(20).forEach { wp ->
                    savedArr.put(
                        JSONObject().apply {
                            put("id", wp.id)
                            put("title", wp.title)
                            put("localPath", wp.localPath)
                            put("sourceUrl", wp.sourceUrl)
                        }
                    )
                }
                prefs.edit().putString("remote_wallpapers_json", savedArr.toString()).apply()
                existing.take(20)
            }
            uiState.update { it.copy(remoteWallpapers = newItems) }
        }
    }
}
