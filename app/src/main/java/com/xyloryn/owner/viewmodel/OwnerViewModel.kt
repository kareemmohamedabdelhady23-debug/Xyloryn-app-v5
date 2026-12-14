package com.xyloryn.owner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xyloryn.owner.ai.AgentAction
import com.xyloryn.owner.ai.XylorynAgentBridge
import com.xyloryn.owner.ai.XylorynKnowledgeDb
import com.xyloryn.owner.data.VehicleGatewayRepository
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.SecurityLogEntry
import com.xyloryn.owner.model.ServiceRecord
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.TireStatus
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.LinkedAuthProvider
import com.xyloryn.owner.model.TripRecord
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.model.WearItem
import com.xyloryn.owner.security.SecurityAuditReport
import com.xyloryn.owner.security.XylorynSecurityShield
import com.xyloryn.owner.updates.OtaUpdateInfo
import com.xyloryn.owner.updates.XylorynOtaUpdater
import com.xyloryn.owner.notifications.XylorynMessageService
import com.xyloryn.owner.notifications.XylorynMessageSync
import com.xyloryn.owner.notifications.MqttConnState
import com.xyloryn.owner.notifications.XylorynMqttBridge
import com.xyloryn.owner.notifications.XylorynSoundPlayer
import com.xyloryn.owner.data.preferences.SecurePreferencesStore
import com.xyloryn.owner.data.repository.TripPlannerRepository
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.notifications.XylorynWebRemote
import com.xyloryn.owner.services.synchronization.CommandManager
import com.xyloryn.owner.widget.XylorynPhotoWidgetProvider
import com.xyloryn.owner.widget.XylorynWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.xyloryn.owner.model.RemoteWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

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
    val webRemoteEnabled: Boolean = true,
    val remotePairingCode: String = "XYL-8492",
    val vehicleStatus: VehicleStatusData = VehicleStatusData(),
    val vehicleArrived: Boolean = false,
    val isVideoLooping: Boolean = false,
    val videoReplayTrigger: Int = 0,
    val showPhotoGallery: Boolean = false,
    val demoAlertsEnabled: Boolean = false,
    val sentryMode: Boolean = false,
    val valetMode: Boolean = false,
    val guestKeyCode: String? = null,
    val guestKeyExpiryMillis: Long = 0L,
    val securityLogs: List<SecurityLogEntry> = listOf(
        SecurityLogEntry(id = "sec1", title = "Perimeter Sensors Armed • 64 Nodes OK", timestamp = "19:40"),
        SecurityLogEntry(id = "sec2", title = "Laptop Cockpit Bridge Ready", timestamp = "18:20")
    ),
    val serviceRecords: List<ServiceRecord> = listOf(
        ServiceRecord(
            id = "srv1",
            titleAr = "فحص الـ 1,500 كم (Break-In & 64 Sensors)",
            titleEn = "1,500 km Break-In & 64-Sensor Calibration",
            dueKm = 1500,
            statusAr = "قريباً (متبقي 70 كم)",
            statusEn = "Due Soon (70 km left)",
            discountEligible = true
        ),
        ServiceRecord(
            id = "srv2",
            titleAr = "صيانة 5,000 كم (تزييت 3-Rotor + Apex Seals)",
            titleEn = "5,000 km 3-Rotor Lubrication & Apex Seal Check",
            dueKm = 5000,
            statusAr = "مجدولة",
            statusEn = "Scheduled",
            discountEligible = true
        ),
        ServiceRecord(
            id = "srv3",
            titleAr = "صيانة 10,000 كم (سوائل التيربو والفرامل)",
            titleEn = "10,000 km Twin-Turbo & Brake Fluid Service",
            dueKm = 10000,
            statusAr = "مستقبلية",
            statusEn = "Upcoming",
            discountEligible = true
        )
    ),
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
    val engineWarmupSeconds: Int = 0,
    val linkedAuthProvider: LinkedAuthProvider = LinkedAuthProvider.NONE,
    val linkedAccountEmail: String = "",
    val vinNumber: String = "XYL-SP-2026-AE86-0001",
    val plateNumber: String = "XYL 659",
    val editionBadge: String = "SUPER EDITION SP • #001/100",
    val warrantyUntil: String = "Dec 2030",
    val serviceCenter: String = "XYLORYN Cairo Flagship Hub",
    val appWallpaperKey: String = "none",
    val remoteWallpapers: List<RemoteWallpaper> = emptyList(),
    val otaManifestUrl: String = XylorynOtaUpdater.DEFAULT_MANIFEST_URL,
    val otaResult: OtaUpdateInfo? = null,
    val isCheckingOta: Boolean = false,
    val securityAudit: SecurityAuditReport? = null,
    val speedLimitEnabled: Boolean = false,
    val speedLimitKmh: Int = 140,
    val geofenceEnabled: Boolean = true,
    val geofenceRadiusKm: Int = 25,
    val tripHistory: List<TripRecord> = listOf(
        TripRecord("t1", "القاهرة الجديدة → السخنة", "New Cairo → Ain Sokhna", "Today • 14:20", 118.4, 54, 214, 2.7),
        TripRecord("t2", "الشيخ زايد → محور روض الفرج", "Sheikh Zayed → Rod El Farag", "Yesterday • 21:10", 42.6, 38, 168, 2.9),
        TripRecord("t3", "حلبة الاختبار الخاصة", "Private Track Session", "Dec 10 • 09:00", 28.0, 19, 312, 2.5)
    ),
    val wearItems: List<WearItem> = listOf(
        WearItem("w1", "تيل الفرامل السيراميك (Carbon Ceramic)", "Carbon Ceramic Brake Pads", 91, 24500),
        WearItem("w2", "زيت محرك 3-Rotor و Apex Seals", "3-Rotor Oil & Apex Seals", 84, 3570),
        WearItem("w3", "بطارية الطوارئ و 12V", "12V & Rear Emergency Battery", 96, 42000),
        WearItem("w4", "مجموعة الإطارات الرياضية", "Performance Tire Set", 93, 18200)
    ),
    val ambientRgbHex: String = "#E11D48",
    val showUpdateAvailablePopup: Boolean = false,
    val updatePopupInfo: OtaUpdateInfo? = null,
    val showWelcomeV661: Boolean = false,
    val mqttState: MqttConnState = MqttConnState.DISCONNECTED,
    val mqttBroker: String = "broker.hivemq.com",
    val lastPingMs: Int? = null,
    val scheduledTripPlan: ScheduledTripPlan = ScheduledTripPlan(),
    val tripPresets: List<TripRoutePreset> = emptyList(),
    val gloveboxDocs: List<GloveboxDoc> = listOf(
        GloveboxDoc("d1", "رخصة تسيير السيارة", "Vehicle Registration", "EG-XYL-659-2026", "Valid thru 2028"),
        GloveboxDoc("d2", "وثيقة التأمين الشامل", "Comprehensive Insurance", "INS-99402-XYL", "Valid thru Dec 2027"),
        GloveboxDoc("d3", "شهادة ضمان المصنع الرسمية", "Factory Warranty Certificate", "WRN-SP-0001", "Active thru Dec 2030")
    )
)

class OwnerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = VehicleGatewayRepository()
    private val prefs = application.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
    private val securePrefs = SecurePreferencesStore(application)
    private val tripRepo = TripPlannerRepository(application)
    private val knowledgeDb = XylorynKnowledgeDb(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<OwnerUiState> = _uiState.asStateFlow()

    private var alertJob: Job? = null
    private var webPollJob: Job? = null
    private var telemetryPollJob: Job? = null
    private var engineJob: Job? = null
    private val seenWebIds = mutableSetOf<String>()
    private val seenTelemetryIds = mutableSetOf<String>()

    init {
        XylorynMessageSync.ensureNotificationChannel(application)
        val savedSeen = prefs.getStringSet("seen_web_ids", emptySet()) ?: emptySet()
        seenWebIds.addAll(savedSeen)
        val savedTelSeen = prefs.getStringSet("seen_telemetry_ids", emptySet()) ?: emptySet()
        seenTelemetryIds.addAll(savedTelSeen)
        syncWidgetState(_uiState.value.vehicleStatus, _uiState.value.sentryMode)
        drainPendingBgNotifications()
        drainPendingTireTelemetry()
        runSecurityShieldAudit()
        syncAdminWallpapers()
        startWebPollingIfEnabled()
        startTelemetryPollingIfEnabled()
        if (_uiState.value.webSyncEnabled || _uiState.value.webRemoteEnabled) {
            XylorynMessageService.start(application)
            XylorynMqttBridge.start(_uiState.value.remotePairingCode) { topic, payload ->
                handleMqttMessage(topic, payload)
            }
        }
        viewModelScope.launch {
            XylorynMqttBridge.state.collect { st ->
                _uiState.update { it.copy(mqttState = st, mqttBroker = XylorynMqttBridge.brokerHost.value) }
            }
        }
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
        val remoteEnabled = prefs.getBoolean("web_remote_enabled", true)
        val pairCode = prefs.getString("remote_pairing_code", "XYL-8492") ?: "XYL-8492"
        val geminiKey = securePrefs.getGeminiApiKey()
        val appPass = ""
        val payPts = prefs.getInt("xyloryn_pay_points", 1250)
        val sentry = prefs.getBoolean("widget_sentry", false)
        val valet = prefs.getBoolean("valet_mode", false)
        val guestCode = prefs.getString("guest_key_code", null)
        val guestExp = prefs.getLong("guest_key_expiry", 0L)
        val validGuest = if (guestCode != null && guestExp > System.currentTimeMillis()) guestCode else null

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
            webRemoteEnabled = remoteEnabled,
            remotePairingCode = pairCode,
            sentryMode = sentry,
            valetMode = valet,
            guestKeyCode = validGuest,
            guestKeyExpiryMillis = if (validGuest != null) guestExp else 0L,
            vehicleStatus = repository.loadDemoStatus(),
            scheduledTripPlan = tripRepo.loadTripPlan(),
            tripPresets = tripRepo.presets,
            geminiApiKey = geminiKey,
            appPasscode = appPass,
            xylorynPayPoints = payPts,
            linkedAuthProvider = runCatching {
                LinkedAuthProvider.valueOf(prefs.getString("linked_provider", "NONE") ?: "NONE")
            }.getOrDefault(LinkedAuthProvider.NONE),
            linkedAccountEmail = prefs.getString("linked_email", "") ?: "",
            appWallpaperKey = prefs.getString("app_wallpaper_key", "none") ?: "none",
            remoteWallpapers = loadSavedRemoteWallpapers(),
            showWelcomeV661 = !prefs.getBoolean("seen_welcome_v661", false),
            ambientRgbHex = prefs.getString("ambient_rgb_hex", "#E11D48") ?: "#E11D48",
            otaManifestUrl = prefs.getString("ota_manifest_url", XylorynOtaUpdater.DEFAULT_MANIFEST_URL)
                ?: XylorynOtaUpdater.DEFAULT_MANIFEST_URL,
            speedLimitEnabled = prefs.getBoolean("speed_limit_enabled", false),
            speedLimitKmh = prefs.getInt("speed_limit_kmh", 140),
            geofenceEnabled = prefs.getBoolean("geofence_enabled", true),
            geofenceRadiusKm = prefs.getInt("geofence_radius_km", 25),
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

    private fun syncWidgetState(status: VehicleStatusData, sentry: Boolean = _uiState.value.sentryMode) {
        prefs.edit()
            .putBoolean("widget_locked", status.doorsLocked)
            .putBoolean("widget_engine", status.engineRunning)
            .putBoolean("widget_sentry", sentry)
            .putInt("widget_fuel", status.fuelPercent)
            .putInt("widget_range", status.rangeKm)
            .putInt("widget_battery", status.batteryPercent)
            .apply()
        runCatching {
            val ctx = getApplication<Application>()
            XylorynWidgetProvider.updateAllWidgets(ctx)
            XylorynPhotoWidgetProvider.updateAllWidgets(ctx)
        }
    }

    private fun sendRemote(cmd: String, on: Boolean? = null, temp: Int? = null, index: Int? = null, tire: String? = null, colorHex: String? = null, rpm: Int? = null) {
        val st = _uiState.value
        CommandManager.dispatchCommand(
            enabled = st.webRemoteEnabled,
            pairCode = st.remotePairingCode,
            cmd = cmd,
            on = on,
            temp = temp,
            index = index,
            tire = tire,
            colorHex = colorHex
        )
    }

    private fun appendSecurityLog(title: String, isAlert: Boolean = false) {
        val entry = SecurityLogEntry(
            id = "sec_${System.currentTimeMillis()}",
            title = title,
            timestamp = nowTime(),
            isAlert = isAlert
        )
        _uiState.update { st ->
            st.copy(securityLogs = (listOf(entry) + st.securityLogs).take(15))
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

    fun setWebRemoteConfig(enabled: Boolean, code: String) {
        val cleanCode = XylorynWebRemote.normalizeCode(code)
        prefs.edit()
            .putBoolean("web_remote_enabled", enabled)
            .putString("remote_pairing_code", cleanCode)
            .apply()
        _uiState.update { it.copy(webRemoteEnabled = enabled, remotePairingCode = cleanCode) }
        startTelemetryPollingIfEnabled()
        if (enabled) {
            XylorynMqttBridge.start(cleanCode) { topic, payload ->
                handleMqttMessage(topic, payload)
            }
        }
    }

    fun sendCockpitAngle(index: Int) {
        sendRemote("ANGLE", index = index)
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
        sendRemote("LOCK")
        sendRemote("LIGHTS_OFF")
    }

    fun toggleLock() {
        var nowLocked = true
        _uiState.update { state ->
            nowLocked = !state.vehicleStatus.doorsLocked
            val updated = state.vehicleStatus.copy(doorsLocked = nowLocked)
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
        }
        sendRemote(if (nowLocked) "LOCK" else "UNLOCK")
    }

    fun toggleAllLights() {
        var target = true
        _uiState.update { state ->
            val anyOn = state.vehicleStatus.headlightsOn || state.vehicleStatus.taillightsOn
            target = !anyOn
            val updated = state.vehicleStatus.copy(
                headlightsOn = target,
                drlOn = target,
                taillightsOn = target,
                ambientOn = target
            )
            syncWidgetState(updated)
            state.copy(vehicleStatus = updated)
        }
        sendRemote(if (target) "LIGHTS_ON" else "LIGHTS_OFF")
    }

    fun setHeadlights(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = on)) }
        sendRemote("HEADLIGHTS", on = on)
    }

    fun setDrl(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(drlOn = on)) }
        sendRemote("DRL", on = on)
    }

    fun setTaillights(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(taillightsOn = on)) }
        sendRemote("TAILLIGHTS", on = on)
    }

    fun setAmbient(on: Boolean) {
        _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(ambientOn = on)) }
        sendRemote("AMBIENT", on = on)
    }

    fun toggleClimate() {
        var nextOn = false
        var temp = 21
        _uiState.update { state ->
            nextOn = !state.vehicleStatus.climateActive
            temp = state.vehicleStatus.climateTempC
            state.copy(vehicleStatus = state.vehicleStatus.copy(climateActive = nextOn))
        }
        sendRemote("CLIMATE", on = nextOn, temp = temp)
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
                val updated = state.vehicleStatus.copy(engineRunning = false, engineTempC = 34)
                syncWidgetState(updated)
                state.copy(engineWarmupSeconds = 0, vehicleStatus = updated)
            }
            sendRemote("STOP_ENGINE")
            return
        }

        _uiState.update { state ->
            val updated = state.vehicleStatus.copy(engineRunning = true, engineTempC = 38)
            syncWidgetState(updated)
            state.copy(engineWarmupSeconds = 0, vehicleStatus = updated)
        }
        sendRemote("START_ENGINE")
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
        var nextTemp = 21
        _uiState.update { state ->
            nextTemp = (state.vehicleStatus.climateTempC + delta).coerceIn(16, 28)
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    climateActive = true,
                    climateTempC = nextTemp
                )
            )
        }
        sendRemote("CLIMATE", on = true, temp = nextTemp)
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
            val proactiveMsg = if (nextWarning) {
                val diagText = if (state.language == AppLanguage.AR) {
                    "تنبيه الميكانيكي الذكي: تم رصد إشارة Check Engine (وضع الاختبار). التوصية: فحص مستشعرات الـ 3-Rotor وApex Seals عند صيانة 1,500 كم (خصم 7% متاح عبر XYLORYN PAY)."
                } else {
                    "Proactive AI Mechanic Alert: Check Engine test signal detected. Recommendation: Inspect 3-Rotor sensors & Apex Seals at the 1,500 km service (7% XYLORYN PAY discount available)."
                }
                state.aiMessages + AiMessage(
                    id = "ai_diag_${System.currentTimeMillis()}",
                    isUser = false,
                    text = diagText,
                    timestampLabel = nowTime(),
                    actionLabel = "Diagnostic"
                )
            } else {
                state.aiMessages
            }
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(checkEngineWarning = nextWarning),
                notifications = updatedNotifs,
                aiMessages = proactiveMsg
            )
        }
        sendRemote("CHECK_ENGINE", on = nextWarning)
        if (nextWarning) {
            appendSecurityLog("Check Engine Warning Triggered (Test)", isAlert = true)
        }
    }

    fun askProactiveMechanic() {
        _uiState.update { it.copy(activeTab = BottomTab.AI) }
        val query = if (_uiState.value.language == AppLanguage.AR) {
            "افحص حالة لمبة Check Engine وجدول الصيانة القادم"
        } else {
            "Diagnose the Check Engine status and upcoming service schedule"
        }
        sendAiMessage(query)
    }

    fun triggerAlarmTest() {
        sendRemote("ALARM_TEST")
        val msg = if (_uiState.value.language == AppLanguage.AR) {
            "تم تشغيل اختبار الإنذار والكلاكس على اللاب والسيارة"
        } else {
            "Alarm & Horn test triggered on Laptop Cockpit"
        }
        appendSecurityLog(msg, isAlert = true)
        _uiState.update { st ->
            val notif = OwnerNotification(
                id = "alm_${System.currentTimeMillis()}",
                messageKey = "alarm",
                customMessage = msg,
                timestampLabel = nowTime(),
                severity = NotificationSeverity.PRIORITY
            )
            st.copy(notifications = (listOf(notif) + st.notifications).take(30))
        }
    }

    fun toggleSentryMode() {
        val next = !_uiState.value.sentryMode
        prefs.edit().putBoolean("widget_sentry", next).apply()
        _uiState.update { it.copy(sentryMode = next) }
        syncWidgetState(_uiState.value.vehicleStatus, next)
        sendRemote("SENTRY", on = next)
        val msg = if (_uiState.value.language == AppLanguage.AR) {
            if (next) "تم تفعيل وضع الحراسة (Sentry Mode)" else "تم إيقاف وضع الحراسة"
        } else {
            if (next) "Sentry Mode ARMED (64 sensors active)" else "Sentry Mode Disarmed"
        }
        appendSecurityLog(msg, isAlert = next)
    }

    fun toggleValetMode(passcodeAttempt: String? = null): Boolean {
        val currentlyActive = _uiState.value.valetMode
        if (currentlyActive) {
            if (passcodeAttempt != _uiState.value.appPasscode) return false
            prefs.edit().putBoolean("valet_mode", false).apply()
            _uiState.update { it.copy(valetMode = false) }
            sendRemote("VALET", on = false)
            appendSecurityLog("Valet Mode Deactivated")
            return true
        } else {
            prefs.edit().putBoolean("valet_mode", true).apply()
            _uiState.update { it.copy(valetMode = true) }
            sendRemote("VALET", on = true)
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
        _uiState.update { it.copy(guestKeyCode = code, guestKeyExpiryMillis = expiry) }
        appendSecurityLog("Guest Key Generated: $code (${hours}h)")
    }

    fun revokeGuestKey() {
        prefs.edit()
            .remove("guest_key_code")
            .remove("guest_key_expiry")
            .apply()
        _uiState.update { it.copy(guestKeyCode = null, guestKeyExpiryMillis = 0L) }
        appendSecurityLog("Guest Digital Key Revoked")
    }

    fun addXylorynPayPoints(delta: Int) {
        val next = (_uiState.value.xylorynPayPoints + delta).coerceAtLeast(0)
        prefs.edit().putInt("xyloryn_pay_points", next).apply()
        _uiState.update { it.copy(xylorynPayPoints = next) }
    }

    fun updateAppPasscode(newCode: String) {
        val clean = newCode.trim()
        if (clean.length < 4) return
        securePrefs.saveAppPasscode(clean)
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
                AgentAction.LOCK -> {
                    sendRemote("LOCK")
                    updated.copy(doorsLocked = true, windowsSealed = true)
                }
                AgentAction.UNLOCK -> {
                    sendRemote("UNLOCK")
                    updated.copy(doorsLocked = false)
                }
                AgentAction.LIGHTS_ON -> {
                    sendRemote("LIGHTS_ON")
                    updated.copy(headlightsOn = true, drlOn = true, taillightsOn = true, ambientOn = true)
                }
                AgentAction.LIGHTS_OFF -> {
                    sendRemote("LIGHTS_OFF")
                    updated.copy(headlightsOn = false, drlOn = false, taillightsOn = false, ambientOn = false)
                }
                AgentAction.CLIMATE_ON -> {
                    sendRemote("CLIMATE", on = true, temp = updated.climateTempC)
                    updated.copy(climateActive = true)
                }
                AgentAction.CLIMATE_OFF -> {
                    sendRemote("CLIMATE", on = false, temp = updated.climateTempC)
                    updated.copy(climateActive = false)
                }
            }
        }
        _uiState.update { it.copy(vehicleStatus = updated) }
        syncWidgetState(updated)
    }


    private fun drainPendingTireTelemetry() {
        val raw = prefs.getString("pending_tire_json", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        if (arr.length() == 0) return
        prefs.edit().putString("pending_tire_json", "[]").apply()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val pos = TirePosition.entries.firstOrNull { it.code == o.optString("tire") } ?: continue
            applyTireStatus(
                position = pos,
                psi = o.optInt("psi", 35),
                fillPercent = o.optInt("fillPercent", 97),
                punctured = o.optBoolean("punctured", false),
                notifySystem = false
            )
        }
    }

    private fun startTelemetryPollingIfEnabled() {
        telemetryPollJob?.cancel()
        if (!_uiState.value.webRemoteEnabled) return
        telemetryPollJob = viewModelScope.launch {
            while (true) {
                val st = _uiState.value
                if (!st.webRemoteEnabled) break
                val events = XylorynWebRemote.fetchTireTelemetryEvents(st.remotePairingCode, seenTelemetryIds)
                if (events.isNotEmpty()) {
                    prefs.edit().putStringSet("seen_telemetry_ids", seenTelemetryIds.toList().takeLast(120).toSet()).apply()
                    events.forEach { ev ->
                        applyTireStatus(
                            position = ev.position,
                            psi = ev.psi,
                            fillPercent = ev.fillPercent,
                            punctured = ev.punctured,
                            notifySystem = true
                        )
                    }
                }
                delay(3_000L)
            }
        }
    }

    fun applyTireStatus(
        position: TirePosition,
        psi: Int,
        fillPercent: Int,
        punctured: Boolean,
        notifySystem: Boolean = true
    ) {
        val updatedTire = TireStatus(
            position = position,
            psi = psi.coerceIn(0, 60),
            fillPercent = fillPercent.coerceIn(0, 100),
            punctured = punctured
        )
        val isAr = _uiState.value.language == AppLanguage.AR
        val tireLabelAr = when (position) {
            TirePosition.FL -> "الأمامي الشمال (FL)"
            TirePosition.FR -> "الأمامي اليمين (FR)"
            TirePosition.RL -> "الخلفي الشمال (RL)"
            TirePosition.RR -> "الخلفي اليمين (RR)"
        }
        val tireLabelEn = when (position) {
            TirePosition.FL -> "Front Left (FL)"
            TirePosition.FR -> "Front Right (FR)"
            TirePosition.RL -> "Rear Left (RL)"
            TirePosition.RR -> "Rear Right (RR)"
        }

        _uiState.update { state ->
            val vs = state.vehicleStatus
            val newVs = when (position) {
                TirePosition.FL -> vs.copy(tireFL = updatedTire)
                TirePosition.FR -> vs.copy(tireFR = updatedTire)
                TirePosition.RL -> vs.copy(tireRL = updatedTire)
                TirePosition.RR -> vs.copy(tireRR = updatedTire)
            }
            val updatedNotifs = if (punctured) {
                val msg = if (isAr) {
                    "⚠️ تحذير: الكوتش $tireLabelAr اتخرم! الضغط هبط إلى ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                } else {
                    "⚠️ Warning: $tireLabelEn tire punctured! Pressure dropped to ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                }
                val notif = OwnerNotification(
                    id = "tire_${position.code}_${System.currentTimeMillis()}",
                    messageKey = "tire_puncture",
                    customMessage = msg,
                    timestampLabel = nowTime(),
                    severity = NotificationSeverity.PRIORITY
                )
                (listOf(notif) + state.notifications).take(30)
            } else {
                state.notifications
            }
            state.copy(vehicleStatus = newVs, notifications = updatedNotifs)
        }

        if (punctured) {
            val logTitle = if (isAr) {
                "تحذير: الكوتش $tireLabelAr اتخرم (${updatedTire.psi} PSI)"
            } else {
                "Tire Puncture Alert: $tireLabelEn (${updatedTire.psi} PSI)"
            }
            appendSecurityLog(logTitle, isAlert = true)
            if (notifySystem) {
                val title = if (isAr) "⚠️ تحذير: الكوتش اتخرم!" else "⚠️ Tire Puncture Alert!"
                val body = if (isAr) {
                    "الكوتش $tireLabelAr مفسي — الضغط ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                } else {
                    "$tireLabelEn tire punctured — ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                }
                XylorynMessageSync.showSystemNotification(
                    context = getApplication(),
                    title = title,
                    message = body,
                    notifId = ("tire_live_${position.code}").hashCode()
                )
            }
        }
    }

    fun reinflateTire(position: TirePosition) {
        val defaultPsi = if (position == TirePosition.FL || position == TirePosition.FR) 35 else 36
        val defaultFill = if (position == TirePosition.FL || position == TirePosition.FR) 97 else 98
        applyTireStatus(position, defaultPsi, defaultFill, punctured = false, notifySystem = false)
        sendRemote("INFLATE_TIRE", tire = position.code)
        appendSecurityLog("Tire ${position.code} re-inflated to $defaultPsi PSI", isAlert = false)
    }

    fun simulateTirePuncture(position: TirePosition) {
        applyTireStatus(position, psi = 14, fillPercent = 38, punctured = true, notifySystem = true)
    }


    fun linkAuthAccount(provider: LinkedAuthProvider, name: String, email: String) {
        val cleanName = name.trim().ifEmpty { _uiState.value.ownerName }
        val cleanEmail = email.trim().ifEmpty { _uiState.value.ownerEmail }
        prefs.edit()
            .putString("linked_provider", provider.name)
            .putString("linked_email", cleanEmail)
            .putString("owner_name", cleanName)
            .putString("owner_email", cleanEmail)
            .apply()
        _uiState.update {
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
        _uiState.update { it.copy(linkedAuthProvider = LinkedAuthProvider.NONE, linkedAccountEmail = "") }
    }

    fun selectAppWallpaper(key: String) {
        prefs.edit().putString("app_wallpaper_key", key).apply()
        _uiState.update { it.copy(appWallpaperKey = key) }
    }

    fun checkExternalOtaUpdate(manifestUrl: String) {
        val clean = manifestUrl.trim().ifEmpty { XylorynOtaUpdater.DEFAULT_MANIFEST_URL }
        prefs.edit().putString("ota_manifest_url", clean).apply()
        _uiState.update { it.copy(otaManifestUrl = clean, isCheckingOta = true) }
        viewModelScope.launch {
            val res = XylorynOtaUpdater.checkForUpdate(clean)
            val info = res.getOrNull()
            _uiState.update {
                it.copy(
                    isCheckingOta = false,
                    otaResult = info,
                    updatePopupInfo = if (info?.hasUpdate == true) info else it.updatePopupInfo,
                    showUpdateAvailablePopup = if (info?.hasUpdate == true) true else it.showUpdateAvailablePopup
                )
            }
        }
    }

    fun runSecurityShieldAudit() {
        val report = XylorynSecurityShield.runAudit(getApplication(), nowTime())
        _uiState.update { it.copy(securityAudit = report) }
    }

    fun setSpeedLimitConfig(enabled: Boolean, kmh: Int) {
        val clamped = kmh.coerceIn(80, 260)
        prefs.edit()
            .putBoolean("speed_limit_enabled", enabled)
            .putInt("speed_limit_kmh", clamped)
            .apply()
        _uiState.update { it.copy(speedLimitEnabled = enabled, speedLimitKmh = clamped) }
        sendRemote("SPEED_LIMIT", on = enabled, temp = clamped)
    }

    fun setGeofenceConfig(enabled: Boolean, radiusKm: Int) {
        val clamped = radiusKm.coerceIn(5, 100)
        prefs.edit()
            .putBoolean("geofence_enabled", enabled)
            .putInt("geofence_radius_km", clamped)
            .apply()
        _uiState.update { it.copy(geofenceEnabled = enabled, geofenceRadiusKm = clamped) }
    }


    private fun loadSavedRemoteWallpapers(): List<RemoteWallpaper> {
        val raw = prefs.getString("remote_wallpapers_json", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val list = mutableListOf<RemoteWallpaper>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val localPath = o.optString("localPath")
            if (localPath.isNotEmpty() && File(localPath).exists()) {
                list.add(
                    RemoteWallpaper(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        localPath = localPath,
                        sourceUrl = o.optString("sourceUrl")
                    )
                )
            }
        }
        return list
    }

    fun syncAdminWallpapers() {
        viewModelScope.launch {
            val code = XylorynWebRemote.normalizeCode(_uiState.value.remotePairingCode)
            val newItems = withContext(Dispatchers.IO) {
                val existing = loadSavedRemoteWallpapers().toMutableList()
                val existingIds = existing.map { it.id }.toMutableSet()
                val wpDir = File(getApplication<Application>().filesDir, "wallpapers").apply { mkdirs() }
                runCatching {
                    val url = URL("https://ntfy.sh/xyloryn-wallpapers-$code/json?poll=1&since=72h")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 6000
                        readTimeout = 6000
                    }
                    if (conn.responseCode in 200..299) {
                        val lines = conn.inputStream.bufferedReader().readLines()
                        for (line in lines) {
                            if (line.isBlank()) continue
                            val env = runCatching { JSONObject(line) }.getOrNull() ?: continue
                            if (env.optString("event") != "message") continue
                            val id = env.optString("id")
                            if (id.isEmpty() || id in existingIds) continue

                            val msg = env.optString("message").trim()
                            var wpTitle = env.optString("title", "Admin Wallpaper").ifBlank { "Admin Wallpaper" }
                            var imgUrl = env.optJSONObject("attachment")?.optString("url")?.trim().orEmpty()
                            if (imgUrl.isEmpty() && msg.startsWith("{")) {
                                val obj = runCatching { JSONObject(msg) }.getOrNull()
                                if (obj != null && obj.optString("eventType") == "WALLPAPER_ADD") {
                                    wpTitle = obj.optString("title", wpTitle).ifBlank { wpTitle }
                                    imgUrl = obj.optString("url", "").trim()
                                }
                            } else if (imgUrl.isEmpty() && msg.startsWith("http")) {
                                imgUrl = msg.lines().first().trim()
                            }

                            if (imgUrl.startsWith("http")) {
                                val targetFile = File(wpDir, "$id.jpg")
                                val dlOk = runCatching {
                                    val imgConn = (URL(imgUrl).openConnection() as HttpURLConnection).apply {
                                        connectTimeout = 8000
                                        readTimeout = 10000
                                    }
                                    if (imgConn.responseCode in 200..299) {
                                        imgConn.inputStream.use { inp ->
                                            targetFile.outputStream().use { out -> inp.copyTo(out) }
                                        }
                                        imgConn.disconnect()
                                        targetFile.length() > 100
                                    } else {
                                        imgConn.disconnect()
                                        false
                                    }
                                }.getOrDefault(false)

                                if (dlOk) {
                                    existingIds.add(id)
                                    existing.add(
                                        0,
                                        RemoteWallpaper(
                                            id = id,
                                            title = wpTitle,
                                            localPath = targetFile.absolutePath,
                                            sourceUrl = imgUrl
                                        )
                                    )
                                }
                            }
                        }
                    }
                    conn.disconnect()
                }
                val savedArr = JSONArray()
                existing.take(20).forEach { wp ->
                    savedArr.put(
                        JSONObject().apply {
                            put("id", wp.id)
                            put("title", wp.title)
                            put("localPath", wp.localPath)
                            put("sourceUrl", wp.sourceUrl)
                        }
                    )
                }
                prefs.edit().putString("remote_wallpapers_json", savedArr.toString()).apply()
                existing.take(20)
            }
            _uiState.update { it.copy(remoteWallpapers = newItems) }
        }
    }

    fun dismissWelcomeV661() {
        prefs.edit().putBoolean("seen_welcome_v661", true).apply()
        _uiState.update { it.copy(showWelcomeV661 = false) }
    }

    fun dismissUpdatePopup() {
        _uiState.update { it.copy(showUpdateAvailablePopup = false) }
    }

    fun setAmbientRgbColor(hex: String) {
        val clean = hex.trim().uppercase()
        prefs.edit().putString("ambient_rgb_hex", clean).apply()
        _uiState.update { st ->
            st.copy(
                ambientRgbHex = clean,
                vehicleStatus = st.vehicleStatus.copy(ambientOn = true)
            )
        }
        sendRemote("AMBIENT_RGB", on = true, colorHex = clean)
    }

    fun saveTripPlan(plan: ScheduledTripPlan) {
        tripRepo.saveTripPlan(plan)
        _uiState.update { it.copy(scheduledTripPlan = plan) }
    }

    fun pingCarBridge() {
        val code = XylorynWebRemote.normalizeCode(_uiState.value.remotePairingCode)
        val payload = JSONObject().apply {
            put("cmd", "PING")
            put("source", "APP")
            put("ts", System.currentTimeMillis())
        }.toString()
        XylorynMqttBridge.publishAsync("xyloryn/v6/$code/cmd", payload)
        XylorynWebRemote.sendCommand(_uiState.value.webRemoteEnabled, code, "PING")
    }

    private fun handleMqttMessage(topic: String, payload: String) {
        viewModelScope.launch {
            runCatching {
                val clean = payload.trim()
                if (clean.isEmpty()) return@launch
                when {
                    topic.endsWith("/cmd") -> {
                        val j = JSONObject(clean)
                        val cmd = j.optString("cmd").uppercase()
                        if (cmd == "PING") {
                            val ts = j.optLong("ts", System.currentTimeMillis())
                            val code = XylorynWebRemote.normalizeCode(_uiState.value.remotePairingCode)
                            XylorynMqttBridge.publishAsync(
                                "xyloryn/v6/$code/ping_res",
                                JSONObject().apply { put("ts", ts); put("from", "APP") }.toString()
                            )
                            return@launch
                        }
                        if (j.optString("source") == "APP") return@launch
                        when (cmd) {
                            "LOCK" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(doorsLocked = true)) }
                            "UNLOCK" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(doorsLocked = false)) }
                            "START_ENGINE" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(engineRunning = true)) }
                            "STOP_ENGINE" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(engineRunning = false)) }
                            "LIGHTS_ON" -> _uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = true, drlOn = true, taillightsOn = true, ambientOn = true))
                            }
                            "LIGHTS_OFF" -> _uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = false, drlOn = false, taillightsOn = false, ambientOn = false))
                            }
                            "HEADLIGHTS" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = j.optBoolean("on", true))) }
                            "DRL" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(drlOn = j.optBoolean("on", true))) }
                            "TAILLIGHTS" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(taillightsOn = j.optBoolean("on", true))) }
                            "AMBIENT" -> _uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(ambientOn = j.optBoolean("on", true))) }
                            "AMBIENT_RGB" -> {
                                val hex = j.optString("color", "#E11D48")
                                prefs.edit().putString("ambient_rgb_hex", hex).apply()
                                _uiState.update { it.copy(ambientRgbHex = hex, vehicleStatus = it.vehicleStatus.copy(ambientOn = true)) }
                            }
                            "SENTRY" -> _uiState.update { it.copy(sentryMode = j.optBoolean("on", true)) }
                            "VALET" -> _uiState.update { it.copy(valetMode = j.optBoolean("on", true)) }
                            "CLIMATE" -> _uiState.update {
                                it.copy(vehicleStatus = it.vehicleStatus.copy(climateActive = j.optBoolean("on", true), climateTempC = j.optInt("temp", 21)))
                            }
                        }
                    }
                    topic.endsWith("/telemetry") -> {
                        val j = JSONObject(clean)
                        if (j.optString("eventType") == "TIRE_STATUS") {
                            val tireCode = j.optString("tire").uppercase()
                            val pos = TirePosition.entries.firstOrNull { it.code == tireCode } ?: return@launch
                            applyTireStatus(
                                position = pos,
                                psi = j.optInt("psi", 35),
                                fillPercent = j.optInt("fillPercent", 97),
                                punctured = j.optBoolean("punctured", false),
                                notifySystem = true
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
                            _uiState.update { st -> st.copy(notifications = (listOf(n) + st.notifications).take(30)) }
                            XylorynMessageSync.showSystemNotification(
                                context = getApplication(),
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
                                val wpDir = File(getApplication<Application>().filesDir, "wallpapers").apply { mkdirs() }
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
                                    _uiState.update { st -> st.copy(remoteWallpapers = (listOf(newWp) + st.remoteWallpapers).take(20)) }
                                    XylorynSoundPlayer.playMessageChime(getApplication())
                                }
                            }
                        }
                    }
                    topic == "xyloryn/v6/ota" -> {
                        val info = XylorynOtaUpdater.parseOtaJson(clean) ?: return@launch
                        if (info.hasUpdate) {
                            _uiState.update { it.copy(otaResult = info, updatePopupInfo = info, showUpdateAvailablePopup = true) }
                            XylorynSoundPlayer.playMessageChime(getApplication())
                        }
                    }
                    topic.endsWith("/ping_res") -> {
                        val j = JSONObject(clean)
                        val ts = j.optLong("ts", 0L)
                        if (ts > 0L) {
                            val ms = (System.currentTimeMillis() - ts).toInt().coerceIn(1, 9999)
                            _uiState.update { it.copy(lastPingMs = ms) }
                        }
                    }
                }
            }
        }
    }

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    override fun onCleared() {
        alertJob?.cancel()
        webPollJob?.cancel()
        telemetryPollJob?.cancel()
        engineJob?.cancel()
        super.onCleared()
    }
}
