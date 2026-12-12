package com.xyloryn.owner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xyloryn.owner.ai.XylorynAgentBridge
import com.xyloryn.owner.data.VehicleGatewayRepository
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.model.Vehicle3DPart
import com.xyloryn.owner.model.VehicleStatusData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OwnerUiState(
    val showSplash: Boolean = true,
    val biometricEnabled: Boolean = true,
    val isUnlocked: Boolean = false,
    val activeTab: BottomTab = BottomTab.HOME,
    val language: AppLanguage = AppLanguage.EN,
    val themePalette: AppThemePalette = AppThemePalette.ORIGINAL_XYLORYN,
    val appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.LIGHT,
    val ownerName: String = "Kareem",
    val ownerEmail: String = "owner@xyloryn.com",
    val vehicleStatus: VehicleStatusData = VehicleStatusData(),
    val vehicleArrived: Boolean = false,
    val isAutoRotating: Boolean = false,
    val selected3DPart: Vehicle3DPart = Vehicle3DPart.NONE,
    val cameraResetTrigger: Int = 0,
    val demoAlertsEnabled: Boolean = false,
    val notifications: List<OwnerNotification> = listOf(
        OwnerNotification(
            id = "n1",
            messageKey = "security",
            timestampLabel = "19:40",
            severity = NotificationSeverity.INFO
        ),
        OwnerNotification(
            id = "n2",
            messageKey = "battery",
            timestampLabel = "18:15",
            severity = NotificationSeverity.INFO
        )
    ),
    val aiMessages: List<AiMessage> = emptyList()
)

class OwnerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = VehicleGatewayRepository()
    private val prefs = application.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<OwnerUiState> = _uiState.asStateFlow()

    private var alertJob: Job? = null

    private fun loadInitialState(): OwnerUiState {
        val langCode = prefs.getString("language", AppLanguage.EN.code)
        val lang = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.EN

        val themeId = prefs.getString("theme_palette", AppThemePalette.ORIGINAL_XYLORYN.id)
        val palette = AppThemePalette.entries.firstOrNull { it.id == themeId } ?: AppThemePalette.ORIGINAL_XYLORYN

        val modeName = prefs.getString("appearance_mode", ThemeAppearanceMode.LIGHT.name)
        val appearance = runCatching { ThemeAppearanceMode.valueOf(modeName ?: "LIGHT") }
            .getOrDefault(ThemeAppearanceMode.LIGHT)

        val biometric = prefs.getBoolean("biometric_enabled", true)
        val ownerName = prefs.getString("owner_name", "Kareem") ?: "Kareem"
        val ownerEmail = prefs.getString("owner_email", "owner@xyloryn.com") ?: "owner@xyloryn.com"

        val welcome = stringsFor(lang).aiWelcome
        return OwnerUiState(
            biometricEnabled = biometric,
            isUnlocked = !biometric,
            language = lang,
            themePalette = palette,
            appearanceMode = appearance,
            ownerName = ownerName,
            ownerEmail = ownerEmail,
            vehicleStatus = repository.loadDemoStatus(),
            aiMessages = listOf(
                AiMessage(
                    id = "ai_welcome",
                    isUser = false,
                    text = welcome,
                    timestampLabel = nowTime()
                )
            )
        )
    }

    fun finishSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun unlockApp() {
        _uiState.update { it.copy(isUnlocked = true) }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
        _uiState.update { it.copy(biometricEnabled = enabled, isUnlocked = true) }
    }

    fun updateOwnerProfile(name: String, email: String) {
        val cleanName = name.trim().ifEmpty { "Kareem" }
        val cleanEmail = email.trim().ifEmpty { "owner@xyloryn.com" }
        prefs.edit()
            .putString("owner_name", cleanName)
            .putString("owner_email", cleanEmail)
            .apply()
        _uiState.update { it.copy(ownerName = cleanName, ownerEmail = cleanEmail) }
    }

    fun selectTab(tab: BottomTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("language", lang.code).apply()
        _uiState.update { state ->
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
        _uiState.update { it.copy(themePalette = palette) }
    }

    fun setAppearanceMode(mode: ThemeAppearanceMode) {
        prefs.edit().putString("appearance_mode", mode.name).apply()
        _uiState.update { it.copy(appearanceMode = mode) }
    }

    fun markVehicleArrived() {
        _uiState.update { it.copy(vehicleArrived = true) }
    }

    fun toggleAutoRotate() {
        _uiState.update { it.copy(isAutoRotating = !it.isAutoRotating) }
    }

    fun resetCamera() {
        _uiState.update {
            it.copy(
                isAutoRotating = false,
                cameraResetTrigger = it.cameraResetTrigger + 1
            )
        }
    }

    fun on3DPartTapped(part: Vehicle3DPart) {
        _uiState.update { state ->
            val updatedStatus = if (part == Vehicle3DPart.HEADLIGHTS) {
                val next = !state.vehicleStatus.headlightsOn
                state.vehicleStatus.copy(headlightsOn = next, drlOn = next || state.vehicleStatus.drlOn)
            } else {
                state.vehicleStatus
            }
            state.copy(selected3DPart = part, vehicleStatus = updatedStatus)
        }
    }

    fun dismiss3DPart() {
        _uiState.update { it.copy(selected3DPart = Vehicle3DPart.NONE) }
    }

    fun toggleLock() {
        _uiState.update {
            it.copy(vehicleStatus = it.vehicleStatus.copy(doorsLocked = !it.vehicleStatus.doorsLocked))
        }
    }

    fun toggleAllLights() {
        _uiState.update { state ->
            val anyOn = state.vehicleStatus.headlightsOn || state.vehicleStatus.taillightsOn
            val target = !anyOn
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    headlightsOn = target,
                    drlOn = target,
                    taillightsOn = target,
                    ambientOn = target
                )
            )
        }
    }

    fun setHeadlights(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = on)) }
    }

    fun setDrl(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(drlOn = on)) }
    }

    fun setTaillights(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(taillightsOn = on)) }
    }

    fun setAmbient(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(ambientOn = on)) }
    }

    fun toggleClimate() {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(climateActive = !it.vehicleStatus.climateActive)) }
    }

    fun toggleTrunk() {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(trunkOpen = !it.vehicleStatus.trunkOpen)) }
    }

    fun refreshDemoTelemetry() {
        _uiState.update { state ->
            val nextFuel = if (state.vehicleStatus.fuelPercent > 75) 76 else 78
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    fuelPercent = nextFuel,
                    rangeKm = nextFuel * 6 + 22
                )
            )
        }
    }

    fun toggleDemoAlerts(enabled: Boolean) {
        _uiState.update { it.copy(demoAlertsEnabled = enabled) }
        alertJob?.cancel()
        if (enabled) {
            alertJob = viewModelScope.launch {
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
                    _uiState.update { st ->
                        st.copy(notifications = (listOf(newNotif) + st.notifications).take(10))
                    }
                }
            }
        }
    }

    fun clearNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun sendAiMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = _uiState.value
        val userMsg = AiMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            timestampLabel = nowTime()
        )
        val replyText = XylorynAgentBridge.generateReply(
            query = trimmed,
            language = current.language,
            status = current.vehicleStatus,
            notifications = current.notifications
        )
        val aiMsg = AiMessage(
            id = "a_${System.currentTimeMillis() + 1}",
            isUser = false,
            text = replyText,
            timestampLabel = nowTime()
        )
        _uiState.update { it.copy(aiMessages = it.aiMessages + userMsg + aiMsg) }
    }

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    override fun onCleared() {
        alertJob?.cancel()
        super.onCleared()
    }
}
