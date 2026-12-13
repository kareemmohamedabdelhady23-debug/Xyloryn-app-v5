package com.xyloryn.owner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xyloryn.owner.ai.AgentAction
import com.xyloryn.owner.ai.XylorynAgentBridge
import com.xyloryn.owner.ai.XylorynKnowledgeDb
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.data.VehicleGatewayRepository
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.notifications.XylorynMessageService
import com.xyloryn.owner.notifications.XylorynMessageSync
import org.json.JSONArray
import com.xyloryn.owner.widget.XylorynWidgetProvider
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
    val webSyncEnabled: Boolean = true,
    val webChannelId: String = "xyloryn-sp-owner-2026",
    val vehicleStatus: VehicleStatusData = VehicleStatusData(),
    val vehicleArrived: Boolean = false,
    val isVideoLooping: Boolean = false,
    val videoReplayTrigger: Int = 0,
    val showPhotoGallery: Boolean = false,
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
    val aiMessages: List<AiMessage> = emptyList(),
    val geminiApiKey: String = "",
    val isAiThinking: Boolean = false,
    val knowledgeEntries: List<KnowledgeEntry> = emptyList(),
    val appPasscode: String = "2026",
    val xylorynPayPoints: Int = 1250,
    val engineWarmupSeconds: Int = 0
)

class OwnerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = VehicleGatewayRepository()
    private val prefs = application.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
    private val knowledgeDb = XylorynKnowledgeDb(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<OwnerUiState> = _uiState.asStateFlow()

    private var alertJob: Job? = null
    private var webPollJob: Job? = null
    private var engineJob: Job? = null
    private val seenWebIds = mutableSetOf<String>()

    init {
        XylorynMessageSync.ensureNotificationChannel(application)
        val savedSeen = prefs.getStringSet("seen_web_ids", emptySet()) ?: emptySet()
        seenWebIds.addAll(savedSeen)
        syncWidgetState(_uiState.value.vehicleStatus)
        drainPendingBgNotifications()
        startWebPollingIfEnabled()
        if (_uiState.value.webSyncEnabled) XylorynMessageService.start(application)
    }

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
        val webSync = prefs.getBoolean("web_sync_enabled", true)
        val webChannel = prefs.getString("web_channel_id", "xyloryn-sp-owner-2026") ?: "xyloryn-sp-owner-2026"
        val geminiKey = prefs.getString("gemini_api_key", "") ?: ""
        val appPass = prefs.getString("app_passcode", "2026") ?: "2026"
        val payPts = prefs.getInt("xyloryn_pay_points", 1250)

        val welcome = stringsFor(lang).aiWelcome
        return OwnerUiState(
            biometricEnabled = biometric,
            isUnlocked = !biometric,
            language = lang,
            themePalette = palette,
            appearanceMode = appearance,
            ownerName = ownerName,
            ownerEmail = ownerEmail,
            webSyncEnabled = webSync,
            webChannelId = webChannel,
            vehicleStatus = repository.loadDemoStatus(),
            geminiApiKey = geminiKey,
            appPasscode = appPass,
            xylorynPayPoints = payPts,
            knowledgeEntries = knowledgeDb.getAllEntries(),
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

    private fun syncWidgetState(status: VehicleStatusData) {
        prefs.edit()
            .putBoolean("widget_locked", status.doorsLocked)
            .putInt("widget_fuel", status.fuelPercent)
            .putInt("widget_range", status.rangeKm)
            .putInt("widget_battery", status.batteryPercent)
            .apply()
        runCatching {
            XylorynWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    private fun drainPendingBgNotifications() {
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
            _uiState.update { state ->
                val existingIds = state.notifications.map { it.id }.toSet()
                val uniqueNew = extra.filterNot { it.id in existingIds }.reversed()
                state.copy(notifications = (uniqueNew + state.notifications).take(30))
            }
        }
    }

    private fun startWebPollingIfEnabled() {
        webPollJob?.cancel()
        engineJob?.cancel()
        if (!_uiState.value.webSyncEnabled) return
        webPollJob = viewModelScope.launch {
            while (true) {
                fetchWebMessagesInternal(notifySystem = true)
                delay(10_000L)
            }
        }
    }

    fun syncWebMessagesNow() {
        viewModelScope.launch {
            fetchWebMessagesInternal(notifySystem = true)
        }
    }

    private suspend fun fetchWebMessagesInternal(notifySystem: Boolean) {
        val state = _uiState.value
        if (!state.webSyncEnabled) return
        val incoming = XylorynMessageSync.fetchNewMessages(state.webChannelId, seenWebIds)
        if (incoming.isNotEmpty()) {
            prefs.edit().putStringSet("seen_web_ids", seenWebIds.take(100).toSet()).apply()
            _uiState.update { st ->
                st.copy(notifications = (incoming.reversed() + st.notifications).take(20))
            }
            if (notifySystem) {
                val appCtx = getApplication<Application>()
                incoming.forEachIndexed { idx, notif ->
                    XylorynMessageSync.showSystemNotification(
                        context = appCtx,
                        title = "XYLORYN",
                        message = notif.customMessage ?: "",
                        notifId = (System.currentTimeMillis() % 100000).toInt() + idx
                    )
                }
            }
        }
    }

    fun setWebSyncConfig(enabled: Boolean, channelId: String) {
        val cleanChannel = channelId.trim().replace(" ", "-").ifEmpty { "xyloryn-sp-owner-2026" }
        prefs.edit()
            .putBoolean("web_sync_enabled", enabled)
            .putString("web_channel_id", cleanChannel)
            .apply()
        _uiState.update { it.copy(webSyncEnabled = enabled, webChannelId = cleanChannel) }
        startWebPollingIfEnabled()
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

    fun setPhotoGalleryMode(showPhotos: Boolean) {
        _uiState.update { it.copy(showPhotoGallery = showPhotos) }
    }

    fun toggleVideoLoop() {
        _uiState.update { it.copy(isVideoLooping = !it.isVideoLooping) }
    }

    fun replayVideo() {
        _uiState.update {
            it.copy(
                vehicleArrived = false,
                videoReplayTrigger = it.videoReplayTrigger + 1
            )
        }
    }

    fun secureVehicleNow() {
        _uiState.update { state ->
            val updated = state.vehicleStatus.copy(
                doorsLocked = true,
                trunkOpen = false,
                headlightsOn = false,
                drlOn = false,
                taillightsOn = false,
                ambientOn = false
            )
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
        }
    }

    fun toggleLock() {
        _uiState.update { state ->
            val updated = state.vehicleStatus.copy(doorsLocked = !state.vehicleStatus.doorsLocked)
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
        }
    }

    fun toggleAllLights() {
        _uiState.update { state ->
            val anyOn = state.vehicleStatus.headlightsOn || state.vehicleStatus.taillightsOn
            val target = !anyOn
            val updated = state.vehicleStatus.copy(
                headlightsOn = target,
                drlOn = target,
                taillightsOn = target,
                ambientOn = target
            )
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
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
            val updated = state.vehicleStatus.copy(
                fuelPercent = nextFuel,
                rangeKm = nextFuel * 6 + 22
            )
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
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
                        st.copy(notifications = (listOf(newNotif) + st.notifications).take(20))
                    }
                }
            }
        }
    }

    fun toggleEngineStart() {
        val turningOn = !_uiState.value.vehicleStatus.engineRunning
        engineJob?.cancel()
        if (!turningOn) {
            _uiState.update { state ->
                state.copy(
                    engineWarmupSeconds = 0,
                    vehicleStatus = state.vehicleStatus.copy(engineRunning = false, engineTempC = 34)
                )
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                engineWarmupSeconds = 0,
                vehicleStatus = state.vehicleStatus.copy(engineRunning = true, engineTempC = 38)
            )
        }
        engineJob = viewModelScope.launch {
            for (sec in 1..30) {
                delay(1000L)
                if (!_uiState.value.vehicleStatus.engineRunning) break
                val nextTemp = (38 + (sec * 50) / 30).coerceAtMost(88)
                _uiState.update { state ->
                    state.copy(
                        engineWarmupSeconds = sec,
                        vehicleStatus = state.vehicleStatus.copy(engineTempC = nextTemp)
                    )
                }
            }
        }
    }

    fun adjustClimateTemp(delta: Int) {
        _uiState.update { state ->
            val nextTemp = (state.vehicleStatus.climateTempC + delta).coerceIn(16, 28)
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    climateActive = true,
                    climateTempC = nextTemp
                )
            )
        }
    }

    fun toggleCheckEngineTest() {
        val nextWarning = !_uiState.value.vehicleStatus.checkEngineWarning
        _uiState.update { state ->
            val updatedNotifs = if (nextWarning) {
                val testNotif = OwnerNotification(
                    id = "chk_${System.currentTimeMillis()}",
                    messageKey = "check_engine",
                    customMessage = if (state.language == AppLanguage.AR) {
                        "اختبار لمبة Check Engine نشط (Demo) — فحص مستشعرات المحرك"
                    } else {
                        "Check Engine Warning Test Active (Demo) — Powertrain sensor alert"
                    },
                    timestampLabel = nowTime(),
                    severity = NotificationSeverity.PRIORITY
                )
                (listOf(testNotif) + state.notifications).take(30)
            } else {
                state.notifications
            }
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(checkEngineWarning = nextWarning),
                notifications = updatedNotifs
            )
        }
    }

    fun addXylorynPayPoints(delta: Int) {
        val next = (_uiState.value.xylorynPayPoints + delta).coerceAtLeast(0)
        prefs.edit().putInt("xyloryn_pay_points", next).apply()
        _uiState.update { it.copy(xylorynPayPoints = next) }
    }

    fun updateAppPasscode(newCode: String) {
        val clean = newCode.trim()
        if (clean.length < 4) return
        prefs.edit().putString("app_passcode", clean).apply()
        _uiState.update { it.copy(appPasscode = clean) }
    }

    fun deleteNotification(id: String) {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filterNot { it.id == id })
        }
    }

    fun clearNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun updateGeminiApiKey(apiKey: String) {
        val clean = apiKey.trim()
        prefs.edit().putString("gemini_api_key", clean).apply()
        _uiState.update { it.copy(geminiApiKey = clean) }
    }

    fun addKnowledgeEntry(title: String, category: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        knowledgeDb.insertEntry(title, category, content)
        _uiState.update { it.copy(knowledgeEntries = knowledgeDb.getAllEntries()) }
    }

    fun deleteKnowledgeEntry(id: Long) {
        knowledgeDb.deleteEntry(id)
        _uiState.update { it.copy(knowledgeEntries = knowledgeDb.getAllEntries()) }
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
        _uiState.update {
            it.copy(
                aiMessages = it.aiMessages + userMsg,
                isAiThinking = true
            )
        }

        viewModelScope.launch {
            val relevant = knowledgeDb.searchRelevant(trimmed)
            val response = XylorynAgentBridge.askAgent(
                query = trimmed,
                language = current.language,
                ownerName = current.ownerName,
                status = _uiState.value.vehicleStatus,
                notifications = _uiState.value.notifications,
                relevantKnowledge = relevant,
                geminiApiKey = _uiState.value.geminiApiKey
            )
            if (response.actions.isNotEmpty()) {
                applyAgentActions(response.actions)
            }
            val aiMsg = AiMessage(
                id = "a_${System.currentTimeMillis() + 1}",
                isUser = false,
                text = response.replyText,
                timestampLabel = nowTime(),
                actionLabel = response.actionLabel
            )
            _uiState.update {
                it.copy(
                    aiMessages = it.aiMessages + aiMsg,
                    isAiThinking = false
                )
            }
        }
    }

    private fun applyAgentActions(actions: List<AgentAction>) {
        var updated = _uiState.value.vehicleStatus
        actions.forEach { action ->
            updated = when (action) {
                AgentAction.LOCK -> updated.copy(doorsLocked = true, windowsSealed = true)
                AgentAction.UNLOCK -> updated.copy(doorsLocked = false)
                AgentAction.LIGHTS_ON -> updated.copy(headlightsOn = true, drlOn = true, taillightsOn = true, ambientOn = true)
                AgentAction.LIGHTS_OFF -> updated.copy(headlightsOn = false, drlOn = false, taillightsOn = false, ambientOn = false)
                AgentAction.CLIMATE_ON -> updated.copy(climateActive = true)
                AgentAction.CLIMATE_OFF -> updated.copy(climateActive = false)
            }
        }
        _uiState.update { it.copy(vehicleStatus = updated) }
        syncWidgetState(updated)
    }

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    override fun onCleared() {
        alertJob?.cancel()
        webPollJob?.cancel()
        super.onCleared()
    }
}
