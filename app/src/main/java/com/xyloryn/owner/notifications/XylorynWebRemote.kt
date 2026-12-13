package com.xyloryn.owner.notifications

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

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
        index: Int? = null
    ) {
        if (!enabled) return
        val code = normalizeCode(pairCode)
        val payload = JSONObject().apply {
            put("cmd", cmd)
            if (on != null) put("on", on)
            if (temp != null) put("temp", temp)
            if (index != null) put("index", index)
            put("ts", System.currentTimeMillis())
        }.toString()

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
}
