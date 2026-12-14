package com.xyloryn.owner.notifications

import com.xyloryn.owner.model.TirePosition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class TelemetryTireEvent(
    val id: String,
    val position: TirePosition,
    val psi: Int,
    val fillPercent: Int,
    val punctured: Boolean,
    val timeSec: Long
)

object XylorynWebRemote {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun normalizeCode(raw: String): String {
        val cleaned = raw.trim().uppercase().replace(Regex("[^A-Z0-9-]"), "")
        return cleaned.ifEmpty { "XYL-8492" }
    }

    fun sendCommand(
        enabled: Boolean,
        pairCode: String,
        cmd: String,
        on: Boolean? = null,
        temp: Int? = null,
        index: Int? = null,
        tire: String? = null,
        colorHex: String? = null,
        rpm: Int? = null
    ) {
        if (!enabled) return
        val code = normalizeCode(pairCode)
        val payload = JSONObject().apply {
            put("cmd", cmd)
            put("source", "APP")
            if (on != null) put("on", on)
            if (temp != null) put("temp", temp)
            if (index != null) put("index", index)
            if (tire != null) put("tire", tire)
            if (colorHex != null) put("color", colorHex)
            if (rpm != null) put("rpm", rpm)
            put("ts", System.currentTimeMillis())
        }.toString()

        // 1. Primary instant MQTT over TLS relay
        XylorynMqttBridge.publishAsync("xyloryn/v6/$code/cmd", payload)

        // 2. Secondary ntfy.sh HTTP fallback
        scope.launch {
            runCatching {
                val url = URL("https://ntfy.sh/xyloryn-remote-$code")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 5000
                    doOutput = true
                    setRequestProperty("Content-Type", "text/plain; charset=utf-8")
                    setRequestProperty("Title", "XYLORYN_CMD")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload)
                    writer.flush()
                }
                conn.responseCode
                conn.disconnect()
            }
        }
    }

    suspend fun fetchTireTelemetryEvents(
        pairCode: String,
        seenIds: MutableSet<String>
    ): List<TelemetryTireEvent> = withContext(Dispatchers.IO) {
        val code = normalizeCode(pairCode)
        val result = mutableListOf<TelemetryTireEvent>()
        runCatching {
            val url = URL("https://ntfy.sh/xyloryn-telemetry-$code/json?poll=1&since=15m")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val trimmed = line.trim()
                        if (trimmed.isNotEmpty()) {
                            runCatching {
                                val envelope = JSONObject(trimmed)
                                if (envelope.optString("event") == "message") {
                                    val id = envelope.optString("id")
                                    val rawMsg = envelope.optString("message").trim()
                                    if (id.isNotEmpty() && rawMsg.startsWith("{") && seenIds.add(id)) {
                                        val payload = JSONObject(rawMsg)
                                        if (payload.optString("eventType") == "TIRE_STATUS") {
                                            val tireCode = payload.optString("tire").uppercase()
                                            val pos = TirePosition.entries.firstOrNull { it.code == tireCode }
                                            if (pos != null) {
                                                val psi = payload.optInt("psi", 35).coerceIn(0, 60)
                                                val fill = payload.optInt("fillPercent", ((psi * 100) / 36).coerceIn(0, 100))
                                                    .coerceIn(0, 100)
                                                val punctured = payload.optBoolean("punctured", psi < 24)
                                                val timeSec = envelope.optLong("time", System.currentTimeMillis() / 1000L)
                                                result.add(
                                                    TelemetryTireEvent(
                                                        id = id,
                                                        position = pos,
                                                        psi = psi,
                                                        fillPercent = fill,
                                                        punctured = punctured,
                                                        timeSec = timeSec
                                                    )
                                                )
                                            }
                                        }
                                    }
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
