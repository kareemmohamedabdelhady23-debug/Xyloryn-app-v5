package com.xyloryn.owner.services.synchronization

import com.xyloryn.owner.notifications.XylorynWebRemote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class CommandAuditEntry(
    val cmdId: String,
    val cmd: String,
    val status: String,
    val timestampMs: Long
)

object CommandManager {
    private const val DEDUP_WINDOW_MS = 350L
    private var lastSignature: String = ""
    private var lastSentAtMs: Long = 0L

    private val _commandLog = MutableStateFlow<List<CommandAuditEntry>>(emptyList())
    val commandLog: StateFlow<List<CommandAuditEntry>> = _commandLog.asStateFlow()

    fun dispatchCommand(
        enabled: Boolean,
        pairCode: String,
        cmd: String,
        on: Boolean? = null,
        temp: Int? = null,
        index: Int? = null,
        tire: String? = null,
        colorHex: String? = null
    ): Boolean {
        if (!enabled) {
            record(cmd, "DISABLED")
            return false
        }
        val signature = "$cmd|$on|$temp|$index|$tire|$colorHex"
        val now = System.currentTimeMillis()
        if (signature == lastSignature && (now - lastSentAtMs) < DEDUP_WINDOW_MS) {
            record(cmd, "DEDUPED")
            return false
        }
        lastSignature = signature
        lastSentAtMs = now

        XylorynWebRemote.sendCommand(
            enabled = true,
            pairCode = pairCode,
            cmd = cmd,
            on = on,
            temp = temp,
            index = index,
            tire = tire,
            colorHex = colorHex
        )
        record(cmd, "SENT")
        return true
    }

    private fun record(cmd: String, status: String) {
        val entry = CommandAuditEntry(
            cmdId = UUID.randomUUID().toString().take(8),
            cmd = cmd,
            status = status,
            timestampMs = System.currentTimeMillis()
        )
        _commandLog.value = (listOf(entry) + _commandLog.value).take(30)
    }
}
