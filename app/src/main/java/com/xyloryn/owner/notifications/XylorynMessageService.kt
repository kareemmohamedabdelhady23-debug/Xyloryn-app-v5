package com.xyloryn.owner.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.xyloryn.owner.MainActivity
import com.xyloryn.owner.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class XylorynMessageService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var streamJob: Job? = null
    private var telemetryJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureServiceChannel()
        startForeground(SERVICE_NOTIF_ID, buildStatusNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("web_sync_enabled", true)
        val remoteEnabled = prefs.getBoolean("web_remote_enabled", true)
        if (!enabled && !remoteEnabled) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (enabled) startListeningLoop()
        if (remoteEnabled) startTelemetryLoop()
        return START_STICKY
    }

    private fun startListeningLoop() {
        if (streamJob?.isActive == true) return
        streamJob = serviceScope.launch {
            while (isActive) {
                val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
                val enabled = prefs.getBoolean("web_sync_enabled", true)
                val channel = prefs.getString("web_channel_id", "xyloryn-sp-owner-2026")
                    ?.trim()
                    ?.replace(" ", "-")
                    .orEmpty()
                if (!enabled || channel.isEmpty()) {
                    delay(5000)
                    continue
                }

                runCatching {
                    val url = URL("https://ntfy.sh/$channel/json?since=10m")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 10000
                        readTimeout = 65000
                    }
                    if (conn.responseCode in 200..299) {
                        BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                            var line = reader.readLine()
                            while (line != null && isActive) {
                                val trimmed = line.trim()
                                if (trimmed.isNotEmpty()) {
                                    handleStreamLine(trimmed, channel)
                                }
                                line = reader.readLine()
                            }
                        }
                    }
                    conn.disconnect()
                }
                delay(4000)
            }
        }
    }

    private fun startTelemetryLoop() {
        if (telemetryJob?.isActive == true) return
        telemetryJob = serviceScope.launch {
            while (isActive) {
                val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
                val remoteEnabled = prefs.getBoolean("web_remote_enabled", true)
                val pairCode = XylorynWebRemote.normalizeCode(
                    prefs.getString("remote_pairing_code", "XYL-8492") ?: "XYL-8492"
                )
                if (!remoteEnabled) {
                    delay(5000)
                    continue
                }

                runCatching {
                    val topic = "xyloryn-telemetry-$pairCode"
                    val url = URL("https://ntfy.sh/$topic/json?since=10m")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 10000
                        readTimeout = 65000
                    }
                    if (conn.responseCode in 200..299) {
                        BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                            var line = reader.readLine()
                            while (line != null && isActive) {
                                val trimmed = line.trim()
                                if (trimmed.isNotEmpty()) {
                                    handleTelemetryLine(trimmed)
                                }
                                line = reader.readLine()
                            }
                        }
                    }
                    conn.disconnect()
                }
                delay(3500)
            }
        }
    }

    private fun handleTelemetryLine(jsonLine: String) {
        runCatching {
            val obj = JSONObject(jsonLine)
            if (obj.optString("event") != "message") return
            val id = obj.optString("id")
            if (id.isEmpty()) return

            val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
            val seen = (prefs.getStringSet("seen_telemetry_ids", emptySet()) ?: emptySet()).toMutableSet()
            if (!seen.add(id)) return

            val rawMsg = obj.optString("message").trim()
            if (!rawMsg.startsWith("{")) return
            val payload = JSONObject(rawMsg)
            if (payload.optString("eventType") != "TIRE_STATUS") return

            val tireCode = payload.optString("tire").uppercase()
            if (tireCode !in listOf("FL", "FR", "RL", "RR")) return
            val psi = payload.optInt("psi", 35).coerceIn(0, 60)
            val fill = payload.optInt("fillPercent", ((psi * 100) / 36).coerceIn(0, 100)).coerceIn(0, 100)
            val punctured = payload.optBoolean("punctured", psi < 24)
            val timeSec = obj.optLong("time", System.currentTimeMillis() / 1000L)
            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeSec * 1000L))

            val pendingRaw = prefs.getString("pending_tire_json", "[]") ?: "[]"
            val pendingArr = runCatching { JSONArray(pendingRaw) }.getOrDefault(JSONArray())
            pendingArr.put(
                JSONObject().apply {
                    put("id", id)
                    put("tire", tireCode)
                    put("psi", psi)
                    put("fillPercent", fill)
                    put("punctured", punctured)
                    put("time", timeStr)
                }
            )
            prefs.edit()
                .putStringSet("seen_telemetry_ids", seen.toList().takeLast(120).toSet())
                .putString("pending_tire_json", pendingArr.toString())
                .apply()

            if (punctured) {
                val lang = prefs.getString("language", "en") ?: "en"
                val tireLabelAr = when (tireCode) {
                    "FL" -> "الأمامي الشمال (FL)"
                    "FR" -> "الأمامي اليمين (FR)"
                    "RL" -> "الخلفي الشمال (RL)"
                    else -> "الخلفي اليمين (RR)"
                }
                val title = if (lang == "ar") "⚠️ تحذير: الكوتش اتخرم!" else "⚠️ Tire Puncture Alert!"
                val body = if (lang == "ar") {
                    "الكوتش $tireLabelAr مفسي/مخروم — الضغط هبط إلى $psi PSI ($fill%)"
                } else {
                    "Tire $tireCode punctured! Pressure dropped to $psi PSI ($fill%)"
                }
                XylorynMessageSync.showSystemNotification(
                    context = this,
                    title = title,
                    message = body,
                    notifId = ("tire_$id").hashCode()
                )
            }
        }
    }

    private fun handleStreamLine(jsonLine: String, cleanTopic: String) {
        runCatching {
            val obj = JSONObject(jsonLine)
            if (obj.optString("event") != "message") return
            val id = obj.optString("id")
            if (id.isEmpty()) return

            val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
            val seen = (prefs.getStringSet("seen_web_ids", emptySet()) ?: emptySet()).toMutableSet()
            if (!seen.add(id)) return

            val msg = obj.optString("message").trim()
            val title = obj.optString("title", "XYLORYN").ifBlank { "XYLORYN" }
            val clickUrl = obj.optString("click").trim()
            val attachUrl = obj.optJSONObject("attachment")?.optString("url")?.trim().orEmpty()
            val linkSuffix = listOf(attachUrl, clickUrl).firstOrNull { it.isNotEmpty() }.orEmpty()

            val fullMsg = buildString {
                if (msg.isNotEmpty()) append(msg)
                if (linkSuffix.isNotEmpty() && !msg.contains(linkSuffix)) {
                    if (isNotEmpty()) append("\n")
                    append(linkSuffix)
                }
            }.trim()
            if (fullMsg.isEmpty()) return

            val prio = obj.optInt("priority", 3)
            val timeSec = obj.optLong("time", System.currentTimeMillis() / 1000L)
            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeSec * 1000L))
            val displayTitle = if (title != cleanTopic) title else "XYLORYN"
            val combinedText = if (displayTitle != "XYLORYN") "$displayTitle: $fullMsg" else fullMsg

            val pendingRaw = prefs.getString("pending_web_json", "[]") ?: "[]"
            val pendingArr = runCatching { JSONArray(pendingRaw) }.getOrDefault(JSONArray())
            pendingArr.put(
                JSONObject().apply {
                    put("id", "web_$id")
                    put("text", combinedText)
                    put("time", timeStr)
                    put("prio", prio)
                }
            )
            prefs.edit()
                .putStringSet("seen_web_ids", seen.toList().takeLast(120).toSet())
                .putString("pending_web_json", pendingArr.toString())
                .apply()

            XylorynMessageSync.showSystemNotification(
                context = this,
                title = displayTitle,
                message = fullMsg,
                notifId = id.hashCode()
            )
        }
    }

    private fun ensureServiceChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                BG_CHANNEL_ID,
                "XYLORYN Background Sync",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps XYLORYN connected for instant web-to-phone notifications"
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildStatusNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, BG_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_xyloryn)
            .setColor(android.graphics.Color.parseColor("#E6C875"))
            .setLargeIcon(runCatching { BitmapFactory.decodeResource(resources, R.drawable.xyloryn_company_logo) }.getOrNull())
            .setContentTitle("XYLORYN")
            .setContentText("Connected • Listening for alerts & telemetry")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(pi)
            .build()
    }

    override fun onDestroy() {
        streamJob?.cancel()
        telemetryJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val BG_CHANNEL_ID = "xyloryn_bg_sync"
        private const val SERVICE_NOTIF_ID = 5501

        fun start(context: Context) {
            val intent = Intent(context, XylorynMessageService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, XylorynMessageService::class.java))
            }
        }
    }
}
