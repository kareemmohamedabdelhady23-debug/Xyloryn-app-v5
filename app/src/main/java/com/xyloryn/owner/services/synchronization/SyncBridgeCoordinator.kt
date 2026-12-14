package com.xyloryn.owner.services.synchronization

import android.app.Application
import android.content.SharedPreferences
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.notifications.XylorynMessageSync
import com.xyloryn.owner.notifications.XylorynMqttBridge
import com.xyloryn.owner.notifications.XylorynSoundPlayer
import com.xyloryn.owner.notifications.XylorynWebRemote
import com.xyloryn.owner.updates.XylorynOtaUpdater
import com.xyloryn.owner.viewmodel.OwnerUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class SyncBridgeCoordinator(
    private val app: Application,
    private val prefs: SharedPreferences,
    private val uiState: MutableStateFlow<OwnerUiState>,
    private val scope: CoroutineScope,
    private val nowTime: () -> String,
    private val onApplyTireStatus: (TirePosition, Int, Int, Boolean, Boolean) -> Unit
) {
    private var alertJob: Job? = null
    private var webPollJob: Job? = null
    private var telemetryPollJob: Job? = null
    private val seenWebIds = mutableSetOf<String>()
    private val seenTelemetryIds = mutableSetOf<String>()

    fun restoreSeenIds() {
        seenWebIds.addAll(prefs.getStringSet("seen_web_ids", emptySet()) ?: emptySet())
        seenTelemetryIds.addAll(prefs.getStringSet("seen_telemetry_ids", emptySet()) ?: emptySet())
    }

    fun drainPendingBgNotifications() {
        val raw = prefs.getString("pending_web_json", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        if (arr.length() == 0) return
        val extra = mutableListOf<OwnerNotification>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val prio = o.optInt("prio", 3)
            val sev = when {
                prio >= 4 -> NotificationSeverity.PRIORITY
                prio == 2 -> NotificationSeverity.ADVISORY
                else -> NotificationSeverity.INFO
            }
            extra.add(
                OwnerNotification(
                    id = o.optString("id"),
                    messageKey = "web",
                    customMessage = o.optString("text"),
                    timestampLabel = o.optString("time"),
                    severity = sev
                )
            )
        }
        prefs.edit().putString("pending_web_json", "[]").apply()
        if (extra.isNotEmpty()) {
            uiState.update { state ->
                val existingIds = state.notifications.map { it.id }.toSet()
                val uniqueNew = extra.filterNot { it.id in existingIds }.reversed()
                state.copy(notifications = (uniqueNew + state.notifications).take(30))
            }
        }
    }

    fun startWebPollingIfEnabled() {
        webPollJob?.cancel()
        if (!uiState.value.webSyncEnabled) return
        webPollJob = scope.launch {
            while (true) {
                fetchWebMessagesInternal(notifySystem = true)
                delay(10_000L)
            }
        }
    }

    fun syncWebMessagesNow() {
        scope.launch {
            fetchWebMessagesInternal(notifySystem = true)
        }
    }

    private suspend fun fetchWebMessagesInternal(notifySystem: Boolean) {
        val state = uiState.value
        if (!state.webSyncEnabled) return
        val incoming = XylorynMessageSync.fetchNewMessages(state.webChannelId, seenWebIds)
        if (incoming.isNotEmpty()) {
            prefs.edit().putStringSet("seen_web_ids", seenWebIds.take(100).toSet()).apply()
            uiState.update { st ->
                st.copy(notifications = (incoming.reversed() + st.notifications).take(20))
            }
            if (notifySystem) {
                incoming.forEachIndexed { idx, notif ->
                    XylorynMessageSync.showSystemNotification(
                        context = app,
                        title = "XYLORYN",
                        message = notif.customMessage ?: "",
                        notifId = (System.currentTimeMillis() % 100000).toInt() + idx
                    )
                }
            }
        }
    }

    fun startTelemetryPollingIfEnabled() {
        telemetryPollJob?.cancel()
        if (!uiState.value.webRemoteEnabled) return
        telemetryPollJob = scope.launch {
            while (true) {
                val st = uiState.value
                if (!st.webRemoteEnabled) break
                val events = XylorynWebRemote.fetchTireTelemetryEvents(st.remotePairingCode, seenTelemetryIds)
                if (events.isNotEmpty()) {
                    prefs.edit().putStringSet("seen_telemetry_ids", seenTelemetryIds.toList().takeLast(120).toSet()).apply()
                    events.forEach { ev ->
                        onApplyTireStatus(ev.position, ev.psi, ev.fillPercent, ev.punctured, true)
                    }
                }
                delay(3_000L)
            }
        }
    }

    fun setWebSyncConfig(enabled: Boolean, channelId: String) {
        val cleanChannel = channelId.trim().replace(" ", "-").ifEmpty { "xyloryn-sp-owner-2026" }
        prefs.edit()
            .putBoolean("web_sync_enabled", enabled)
            .putString("web_channel_id", cleanChannel)
            .apply()
        uiState.update { it.copy(webSyncEnabled = enabled, webChannelId = cleanChannel) }
        startWebPollingIfEnabled()
    }

    fun setWebRemoteConfig(enabled: Boolean, code: String) {
        val cleanCode = XylorynWebRemote.normalizeCode(code)
        prefs.edit()
            .putBoolean("web_remote_enabled", enabled)
            .putString("remote_pairing_code", cleanCode)
            .apply()
        uiState.update { it.copy(webRemoteEnabled = enabled, remotePairingCode = cleanCode) }
        startTelemetryPollingIfEnabled()
        if (enabled) {
            XylorynMqttBridge.start(cleanCode) { topic, payload ->
                handleMqttMessage(topic, payload)
            }
        }
    }

    fun toggleDemoAlerts(enabled: Boolean) {
        uiState.update { it.copy(demoAlertsEnabled = enabled) }
        alertJob?.cancel()
        if (enabled) {
            alertJob = scope.launch {
                val keys = listOf("maint", "battery", "security")
                var idx = 0
                while (true) {
                    delay(45_000L)
                    val key = keys[idx % keys.size]
                    idx++
                    val newNotif = OwnerNotification(
                        id = "sim_${System.currentTimeMillis()}",
                        messageKey = key,
                        timestampLabel = nowTime(),
                        severity = if (key == "maint") NotificationSeverity.ADVISORY else NotificationSeverity.INFO
                    )
                    uiState.update { st ->
                        st.copy(notifications = (listOf(newNotif) + st.notifications).take(20))
                    }
                }
            }
        }
    }

    fun pingCarBridge() {
        val code = XylorynWebRemote.normalizeCode(uiState.value.remotePairingCode)
        val payload = JSONObject().apply {
            put("cmd", "PING")
            put("source", "APP")
            put("ts", System.currentTimeMillis())
        }.toString()
        XylorynMqttBridge.publishAsync("xyloryn/v6/$code/cmd", payload)
        XylorynWebRemote.sendCommand(uiState.value.webRemoteEnabled, code, "PING")
    }

    fun handleMqttMessage(topic: String, payload: String) {
        scope.launch {
            runCatching {
                val clean = payload.trim()
                if (clean.isEmpty()) return@launch
                when {
                    topic.endsWith("/cmd") -> {
                        val j = JSONObject(clean)
                        val cmd = j.optString("cmd").uppercase()
                        if (cmd == "PING") {
                            val ts = j.optLong("ts", System.currentTimeMillis())
                            val code = XylorynWebRemote.normalizeCode(uiState.value.remotePairingCode)
                            XylorynMqttBridge.publishAsync(
                                "xyloryn/v6/$code/ping_res",
                                JSONObject().apply { put("ts", ts); put("from", "APP") }.toString()
                            )
                            return@launch
                        }
                        if (j.optString("source") == "APP") return@launch
                        when (cmd) {
                            "LOCK" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(doorsLocked = true)) }
                            "UNLOCK" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(doorsLocked = false)) }
                            "START_ENGINE" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(engineRunning = true)) }
                            "STOP_ENGINE" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(engineRunning = false)) }
                            "LIGHTS_ON" -> uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = true, drlOn = true, taillightsOn = true, ambientOn = true))
                            }
                            "LIGHTS_OFF" -> uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = false, drlOn = false, taillightsOn = false, ambientOn = false))
                            }
                            "HEADLIGHTS" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = j.optBoolean("on", true))) }
                            "DRL" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(drlOn = j.optBoolean("on", true))) }
                            "TAILLIGHTS" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(taillightsOn = j.optBoolean("on", true))) }
                            "AMBIENT" -> uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(ambientOn = j.optBoolean("on", true))) }
                            "AMBIENT_RGB" -> {
                                val hex = j.optString("color", "#E11D48")
                                prefs.edit().putString("ambient_rgb_hex", hex).apply()
                                uiState.update { it.copy(ambientRgbHex = hex, vehicleStatus = it.vehicleStatus.copy(ambientOn = true)) }
                            }
                            "SENTRY" -> uiState.update { it.copy(sentryMode = j.optBoolean("on", true)) }
                            "VALET" -> uiState.update { it.copy(valetMode = j.optBoolean("on", true)) }
                            "CLIMATE" -> uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(climateActive = j.optBoolean("on", true), climateTempC = j.optInt("temp", 21)))
                            }
                        }
                    }
                    topic.endsWith("/telemetry") -> {
                        val j = JSONObject(clean)
                        if (j.optString("eventType") == "TIRE_STATUS") {
                            val tireCode = j.optString("tire").uppercase()
                            val pos = TirePosition.entries.firstOrNull { it.code == tireCode } ?: return@launch
                            onApplyTireStatus(
                                pos,
                                j.optInt("psi", 35),
                                j.optInt("fillPercent", 97),
                                j.optBoolean("punctured", false),
                                true
                            )
                        }
                    }
                    topic.endsWith("/messages") -> {
                        val j = JSONObject(clean)
                        val title = j.optString("title", "XYLORYN").ifBlank { "XYLORYN" }
                        val msg = j.optString("message", "").trim()
                        val prio = j.optInt("priority", 3)
                        if (msg.isNotEmpty()) {
                            val n = OwnerNotification(
                                id = "mqtt_${System.currentTimeMillis()}",
                                messageKey = "web",
                                customMessage = "$title: $msg",
                                timestampLabel = nowTime(),
                                severity = if (prio >= 4) NotificationSeverity.PRIORITY else NotificationSeverity.INFO
                            )
                            uiState.update { st -> st.copy(notifications = (listOf(n) + st.notifications).take(30)) }
                            XylorynMessageSync.showSystemNotification(
                                context = app,
                                title = title,
                                message = msg,
                                notifId = n.id.hashCode(),
                                isAlert = prio >= 5
                            )
                        }
                    }
                    topic.endsWith("/wallpapers") -> {
                        val j = JSONObject(clean)
                        if (j.optString("eventType") == "WALLPAPER_ADD") {
                            val wpTitle = j.optString("title", "Admin Wallpaper")
                            val imgUrl = j.optString("url", "").trim()
                            if (imgUrl.startsWith("http")) {
                                val id = "mqtt_wp_${System.currentTimeMillis()}"
                                val wpDir = File(app.filesDir, "wallpapers").apply { mkdirs() }
                                val targetFile = File(wpDir, "$id.jpg")
                                val ok = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val c = (URL(imgUrl).openConnection() as HttpURLConnection).apply {
                                            connectTimeout = 8000; readTimeout = 10000
                                        }
                                        if (c.responseCode in 200..299) {
                                            c.inputStream.use { inp -> targetFile.outputStream().use { out -> inp.copyTo(out) } }
                                            c.disconnect()
                                            targetFile.length() > 100
                                        } else { c.disconnect(); false }
                                    }.getOrDefault(false)
                                }
                                if (ok) {
                                    val newWp = RemoteWallpaper(id, wpTitle, targetFile.absolutePath, imgUrl)
                                    uiState.update { st -> st.copy(remoteWallpapers = (listOf(newWp) + st.remoteWallpapers).take(20)) }
                                    XylorynSoundPlayer.playMessageChime(app)
                                }
                            }
                        }
                    }
                    topic == "xyloryn/v6/ota" -> {
                        val info = XylorynOtaUpdater.parseOtaJson(clean) ?: return@launch
                        if (info.hasUpdate) {
                            uiState.update { it.copy(otaResult = info, updatePopupInfo = info, showUpdateAvailablePopup = true) }
                            XylorynSoundPlayer.playMessageChime(app)
                        }
                    }
                    topic.endsWith("/ping_res") -> {
                        val j = JSONObject(clean)
                        val ts = j.optLong("ts", 0L)
                        if (ts > 0L) {
                            val ms = (System.currentTimeMillis() - ts).toInt().coerceIn(1, 9999)
                            uiState.update { it.copy(lastPingMs = ms) }
                        }
                    }
                }
            }
        }
    }

    fun clearJobs() {
        alertJob?.cancel()
        webPollJob?.cancel()
        telemetryPollJob?.cancel()
    }
}
