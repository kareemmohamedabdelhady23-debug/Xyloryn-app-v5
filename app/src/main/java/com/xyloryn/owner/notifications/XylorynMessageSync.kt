package com.xyloryn.owner.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.BitmapFactory
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xyloryn.owner.MainActivity
import com.xyloryn.owner.R
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object XylorynMessageSync {
    private const val CHANNEL_ID = "xyloryn_owner_alerts_v661"
    private const val CHANNEL_NAME = "XYLORYN Messages"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.xyloryn_msg_chime}")
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Messages and alerts from XYLORYN Command Center"
                setSound(soundUri, audioAttrs)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showSystemNotification(
        context: Context,
        title: String,
        message: String,
        notifId: Int,
        isAlert: Boolean = false
    ) {
        if (isAlert) {
            XylorynSoundPlayer.playAlertChime(context)
        } else {
            XylorynSoundPlayer.playMessageChime(context)
        }

        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        ensureNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundRes = if (isAlert) R.raw.xyloryn_alert_chime else R.raw.xyloryn_msg_chime
        val soundUri = Uri.parse("android.resource://${context.packageName}/$soundRes")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_xyloryn)
            .setColor(android.graphics.Color.parseColor("#E6C875"))
            .setLargeIcon(runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.xyloryn_company_logo) }.getOrNull())
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    suspend fun fetchNewMessages(
        topic: String,
        seenIds: MutableSet<String>
    ): List<OwnerNotification> = withContext(Dispatchers.IO) {
        val cleanTopic = topic.trim().replace(" ", "-")
        if (cleanTopic.isEmpty()) return@withContext emptyList()

        val result = mutableListOf<OwnerNotification>()
        runCatching {
            val url = URL("https://ntfy.sh/$cleanTopic/json?poll=1&since=30m")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val trimmed = line.trim()
                        if (trimmed.isNotEmpty()) {
                            val obj = JSONObject(trimmed)
                            if (obj.optString("event") == "message") {
                                val id = obj.optString("id")
                                val rawMsg = obj.optString("message").trim()
                                val clickUrl = obj.optString("click").trim()
                                val attachUrl = obj.optJSONObject("attachment")?.optString("url")?.trim().orEmpty()
                                val linkSuffix = listOf(attachUrl, clickUrl).firstOrNull { it.isNotEmpty() }.orEmpty()
                                val msg = buildString {
                                    if (rawMsg.isNotEmpty()) append(rawMsg)
                                    if (linkSuffix.isNotEmpty() && !rawMsg.contains(linkSuffix)) {
                                        if (isNotEmpty()) append("\n")
                                        append(linkSuffix)
                                    }
                                }.trim()
                                val title = obj.optString("title", "XYLORYN")
                                val prio = obj.optInt("priority", 3)
                                val timeSec = obj.optLong("time", System.currentTimeMillis() / 1000L)
                                if (id.isNotEmpty() && msg.isNotEmpty() && seenIds.add(id)) {
                                    val severity = when {
                                        prio >= 4 -> NotificationSeverity.PRIORITY
                                        prio == 2 -> NotificationSeverity.ADVISORY
                                        else -> NotificationSeverity.INFO
                                    }
                                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault())
                                        .format(Date(timeSec * 1000L))
                                    val fullText = if (title.isNotBlank() && title != cleanTopic) {
                                        "$title: $msg"
                                    } else {
                                        msg
                                    }
                                    result.add(
                                        OwnerNotification(
                                            id = "web_$id",
                                            messageKey = "web",
                                            customMessage = fullText,
                                            timestampLabel = timeStr,
                                            severity = severity
                                        )
                                    )
                                }
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
            conn.disconnect()
        }
        result
    }
}
