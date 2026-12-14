package com.xyloryn.owner.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.xyloryn.owner.core.security.KeystoreCryptoManager

class SecurePreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)

    fun saveGeminiApiKey(plainKey: String) {
        val clean = plainKey.trim()
        val encrypted = if (clean.isNotEmpty()) KeystoreCryptoManager.encrypt(clean) else ""
        prefs.edit()
            .putString("gemini_api_key_enc", encrypted)
            .remove("gemini_api_key")
            .apply()
    }

    fun getGeminiApiKey(): String {
        val enc = prefs.getString("gemini_api_key_enc", "") ?: ""
        if (enc.isNotEmpty()) {
            val dec = KeystoreCryptoManager.decrypt(enc)
            if (dec.isNotEmpty()) return dec
        }
        // Migrate legacy plaintext key if present
        val legacy = prefs.getString("gemini_api_key", "") ?: ""
        if (legacy.isNotEmpty()) {
            saveGeminiApiKey(legacy)
            return legacy
        }
        return ""
    }

    fun saveAppPasscode(pin: String) {
        val clean = pin.trim()
        if (clean.length < 4) return
        val hashed = KeystoreCryptoManager.hashPin(clean)
        prefs.edit()
            .putString("app_passcode_hash", hashed)
            .remove("app_passcode")
            .apply()
    }

    fun hasConfiguredPasscode(): Boolean {
        return !prefs.getString("app_passcode_hash", null).isNullOrBlank()
    }

    fun verifyPasscode(candidate: String): Boolean {
        val storedHash = prefs.getString("app_passcode_hash", null) ?: return false
        return KeystoreCryptoManager.hashPin(candidate.trim()) == storedHash
    }
}
