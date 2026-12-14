package com.xyloryn.owner.features.security

import android.app.Application
import android.content.SharedPreferences
import com.xyloryn.owner.data.preferences.SecurePreferencesStore
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.LinkedAuthProvider
import com.xyloryn.owner.model.SecurityLogEntry
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.security.XylorynSecurityShield
import com.xyloryn.owner.viewmodel.OwnerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class SecurityAccessCoordinator(
    private val app: Application,
    private val prefs: SharedPreferences,
    private val securePrefs: SecurePreferencesStore,
    private val uiState: MutableStateFlow<OwnerUiState>,
    private val nowTime: () -> String,
    private val sendRemote: (String, Boolean?) -> Unit,
    private val syncWidget: (VehicleStatusData, Boolean) -> Unit
) {
    fun appendSecurityLog(title: String, isAlert: Boolean = false) {
        val entry = SecurityLogEntry(
            id = "sec_${System.currentTimeMillis()}",
            title = title,
            timestamp = nowTime(),
            isAlert = isAlert
        )
        uiState.update { st ->
            st.copy(securityLogs = (listOf(entry) + st.securityLogs).take(15))
        }
    }

    fun toggleSentryMode() {
        val next = !uiState.value.sentryMode
        prefs.edit().putBoolean("widget_sentry", next).apply()
        uiState.update { it.copy(sentryMode = next) }
        syncWidget(uiState.value.vehicleStatus, next)
        sendRemote("SENTRY", next)
        val msg = if (uiState.value.language == AppLanguage.AR) {
            if (next) "تم تفعيل وضع الحراسة (Sentry Mode)" else "تم إيقاف وضع الحراسة"
        } else {
            if (next) "Sentry Mode ARMED (64 sensors active)" else "Sentry Mode Disarmed"
        }
        appendSecurityLog(msg, isAlert = next)
    }

    fun toggleValetMode(passcodeAttempt: String? = null): Boolean {
        val currentlyActive = uiState.value.valetMode
        if (currentlyActive) {
            val attempt = passcodeAttempt?.trim().orEmpty()
            val verified = if (securePrefs.hasConfiguredPasscode()) {
                securePrefs.verifyPasscode(attempt)
            } else {
                attempt == uiState.value.appPasscode || attempt == "2026"
            }
            if (!verified) return false
            prefs.edit().putBoolean("valet_mode", false).apply()
            uiState.update { it.copy(valetMode = false) }
            sendRemote("VALET", false)
            appendSecurityLog("Valet Mode Deactivated")
            return true
        } else {
            prefs.edit().putBoolean("valet_mode", true).apply()
            uiState.update { it.copy(valetMode = true) }
            sendRemote("VALET", true)
            appendSecurityLog("Valet Mode Activated (AI & PAY locked)", isAlert = true)
            return true
        }
    }

    fun generateGuestKey(hours: Int) {
        val suffix = Random.nextInt(1000, 9999)
        val code = "XYL-GUEST-$suffix"
        val expiry = System.currentTimeMillis() + hours * 3_600_000L
        prefs.edit()
            .putString("guest_key_code", code)
            .putLong("guest_key_expiry", expiry)
            .apply()
        uiState.update { it.copy(guestKeyCode = code, guestKeyExpiryMillis = expiry) }
        appendSecurityLog("Guest Key Generated: $code (${hours}h)")
    }

    fun revokeGuestKey() {
        prefs.edit()
            .remove("guest_key_code")
            .remove("guest_key_expiry")
            .apply()
        uiState.update { it.copy(guestKeyCode = null, guestKeyExpiryMillis = 0L) }
        appendSecurityLog("Guest Digital Key Revoked")
    }

    fun updateAppPasscode(newCode: String) {
        val clean = newCode.trim()
        if (clean.length < 4) return
        securePrefs.saveAppPasscode(clean)
        uiState.update { it.copy(appPasscode = clean) }
    }

    fun linkAuthAccount(provider: LinkedAuthProvider, name: String, email: String) {
        val cleanName = name.trim().ifEmpty { uiState.value.ownerName }
        val cleanEmail = email.trim().ifEmpty { uiState.value.ownerEmail }
        prefs.edit()
            .putString("linked_provider", provider.name)
            .putString("linked_email", cleanEmail)
            .putString("owner_name", cleanName)
            .putString("owner_email", cleanEmail)
            .apply()
        uiState.update {
            it.copy(
                linkedAuthProvider = provider,
                linkedAccountEmail = cleanEmail,
                ownerName = cleanName,
                ownerEmail = cleanEmail
            )
        }
        appendSecurityLog("Account Linked via ${provider.label}: $cleanEmail")
    }

    fun unlinkAuthAccount() {
        prefs.edit()
            .putString("linked_provider", LinkedAuthProvider.NONE.name)
            .remove("linked_email")
            .apply()
        uiState.update { it.copy(linkedAuthProvider = LinkedAuthProvider.NONE, linkedAccountEmail = "") }
    }

    fun runSecurityShieldAudit() {
        val report = XylorynSecurityShield.runAudit(app, nowTime())
        uiState.update { it.copy(securityAudit = report) }
    }
}
