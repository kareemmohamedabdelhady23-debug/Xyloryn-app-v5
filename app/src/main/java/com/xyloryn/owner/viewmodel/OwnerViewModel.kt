package com.xyloryn.owner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xyloryn.owner.ai.XylorynKnowledgeDb
import com.xyloryn.owner.data.VehicleGatewayRepository
import com.xyloryn.owner.data.preferences.SecurePreferencesStore
import com.xyloryn.owner.data.repository.TripPlannerRepository
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import com.xyloryn.owner.features.ai.AiAssistantCoordinator
import com.xyloryn.owner.features.controls.VehicleControlsCoordinator
import com.xyloryn.owner.features.security.SecurityAccessCoordinator
import com.xyloryn.owner.features.settings.SettingsWallpaperCoordinator
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.model.GloveboxDoc
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.model.LinkedAuthProvider
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.model.SecurityLogEntry
import com.xyloryn.owner.model.ServiceRecord
import com.xyloryn.owner.model.ThemeAppearanceMode
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.TripRecord
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.model.WearItem
import com.xyloryn.owner.notifications.MqttConnState
import com.xyloryn.owner.notifications.XylorynMessageService
import com.xyloryn.owner.notifications.XylorynMessageSync
import com.xyloryn.owner.notifications.XylorynMqttBridge
import com.xyloryn.owner.security.SecurityAuditReport
import com.xyloryn.owner.services.synchronization.CommandManager
import com.xyloryn.owner.services.synchronization.SyncBridgeCoordinator
import com.xyloryn.owner.updates.OtaUpdateInfo
import com.xyloryn.owner.updates.XylorynOtaUpdater
import com.xyloryn.owner.widget.XylorynPhotoWidgetProvider
import com.xyloryn.owner.widget.XylorynWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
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

    private val securityCoordinator = SecurityAccessCoordinator(
        app = application,
        prefs = prefs,
        securePrefs = securePrefs,
        uiState = _uiState,
        nowTime = ::nowTime,
        sendRemote = { cmd, on -> sendRemote(cmd, on = on) },
        syncWidget = { status, sentry -> syncWidgetState(status, sentry) }
    )

    private val controlsCoordinator = VehicleControlsCoordinator(
        app = application,
        prefs = prefs,
        uiState = _uiState,
        scope = viewModelScope,
        nowTime = ::nowTime,
        sendRemote = { cmd, on, temp, index, tire, colorHex ->
            sendRemote(cmd, on = on, temp = temp, index = index, tire = tire, colorHex = colorHex)
        },
        syncWidget = { status -> syncWidgetState(status) },
        appendSecurityLog = { title, isAlert -> securityCoordinator.appendSecurityLog(title, isAlert) }
    )

    private val aiCoordinator = AiAssistantCoordinator(
        knowledgeDb = knowledgeDb,
        uiState = _uiState,
        scope = viewModelScope,
        nowTime = ::nowTime,
        sendRemote = { cmd, on, temp, index, tire, colorHex ->
            sendRemote(cmd, on = on, temp = temp, index = index, tire = tire, colorHex = colorHex)
        },
        syncWidget = { status -> syncWidgetState(status) }
    )

    private val settingsCoordinator = SettingsWallpaperCoordinator(
        app = application,
        prefs = prefs,
        securePrefs = securePrefs,
        uiState = _uiState,
        scope = viewModelScope
    )

    private val syncCoordinator = SyncBridgeCoordinator(
        app = application,
        prefs = prefs,
        uiState = _uiState,
        scope = viewModelScope,
        nowTime = ::nowTime,
        onApplyTireStatus = { pos, psi, fill, punctured, notify ->
            controlsCoordinator.applyTireStatus(pos, psi, fill, punctured, notify)
        }
    )

    init {
        XylorynMessageSync.ensureNotificationChannel(application)
        syncCoordinator.restoreSeenIds()
        syncWidgetState(_uiState.value.vehicleStatus, _uiState.value.sentryMode)
        syncCoordinator.drainPendingBgNotifications()
        controlsCoordinator.drainPendingTireTelemetry()
        securityCoordinator.runSecurityShieldAudit()
        settingsCoordinator.syncAdminWallpapers()
        syncCoordinator.startWebPollingIfEnabled()
        syncCoordinator.startTelemetryPollingIfEnabled()
        if (_uiState.value.webSyncEnabled || _uiState.value.webRemoteEnabled) {
            XylorynMessageService.start(application)
            XylorynMqttBridge.start(_uiState.value.remotePairingCode) { topic, payload ->
                syncCoordinator.handleMqttMessage(topic, payload)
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
            appPasscode = "",
            xylorynPayPoints = payPts,
            linkedAuthProvider = runCatching {
                LinkedAuthProvider.valueOf(prefs.getString("linked_provider", "NONE") ?: "NONE")
            }.getOrDefault(LinkedAuthProvider.NONE),
            linkedAccountEmail = prefs.getString("linked_email", "") ?: "",
            appWallpaperKey = prefs.getString("app_wallpaper_key", "none") ?: "none",
            remoteWallpapers = loadSavedRemoteWallpapersInitial(),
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

    private fun loadSavedRemoteWallpapersInitial(): List<RemoteWallpaper> {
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

    private fun sendRemote(
        cmd: String,
        on: Boolean? = null,
        temp: Int? = null,
        index: Int? = null,
        tire: String? = null,
        colorHex: String? = null
    ) {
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

    // Navigation & UI state
    fun finishSplash() { _uiState.update { it.copy(showSplash = false) } }
    fun unlockApp() { _uiState.update { it.copy(isUnlocked = true) } }
    fun selectTab(tab: BottomTab) { _uiState.update { it.copy(activeTab = tab) } }
    fun markVehicleArrived() { _uiState.update { it.copy(vehicleArrived = true) } }
    fun setPhotoGalleryMode(showPhotos: Boolean) { _uiState.update { it.copy(showPhotoGallery = showPhotos) } }
    fun toggleVideoLoop() { _uiState.update { it.copy(isVideoLooping = !it.isVideoLooping) } }
    fun replayVideo() {
        _uiState.update { it.copy(vehicleArrived = false, videoReplayTrigger = it.videoReplayTrigger + 1) }
    }
    fun dismissWelcomeV661() {
        prefs.edit().putBoolean("seen_welcome_v661", true).apply()
        _uiState.update { it.copy(showWelcomeV661 = false) }
    }
    fun dismissUpdatePopup() { _uiState.update { it.copy(showUpdateAvailablePopup = false) } }

    // Notifications & Pay
    fun deleteNotification(id: String) {
        _uiState.update { state -> state.copy(notifications = state.notifications.filterNot { it.id == id }) }
    }
    fun clearNotifications() { _uiState.update { it.copy(notifications = emptyList()) } }
    fun addXylorynPayPoints(delta: Int) {
        val next = (_uiState.value.xylorynPayPoints + delta).coerceAtLeast(0)
        prefs.edit().putInt("xyloryn_pay_points", next).apply()
        _uiState.update { it.copy(xylorynPayPoints = next) }
    }

    // Trip Planner
    fun saveTripPlan(plan: ScheduledTripPlan) {
        tripRepo.saveTripPlan(plan)
        _uiState.update { it.copy(scheduledTripPlan = plan) }
    }

    // Sync & Bridge
    fun syncWebMessagesNow() = syncCoordinator.syncWebMessagesNow()
    fun setWebSyncConfig(enabled: Boolean, channelId: String) = syncCoordinator.setWebSyncConfig(enabled, channelId)
    fun setWebRemoteConfig(enabled: Boolean, code: String) = syncCoordinator.setWebRemoteConfig(enabled, code)
    fun toggleDemoAlerts(enabled: Boolean) = syncCoordinator.toggleDemoAlerts(enabled)
    fun pingCarBridge() = syncCoordinator.pingCarBridge()

    // Vehicle Controls & TPMS
    fun sendCockpitAngle(index: Int) = sendRemote("ANGLE", index = index)
    fun secureVehicleNow() = controlsCoordinator.secureVehicleNow()
    fun toggleLock() = controlsCoordinator.toggleLock()
    fun toggleAllLights() = controlsCoordinator.toggleAllLights()
    fun setHeadlights(on: Boolean) = controlsCoordinator.setHeadlights(on)
    fun setDrl(on: Boolean) = controlsCoordinator.setDrl(on)
    fun setTaillights(on: Boolean) = controlsCoordinator.setTaillights(on)
    fun setAmbient(on: Boolean) = controlsCoordinator.setAmbient(on)
    fun setAmbientRgbColor(hex: String) = controlsCoordinator.setAmbientRgbColor(hex)
    fun toggleClimate() = controlsCoordinator.toggleClimate()
    fun adjustClimateTemp(delta: Int) = controlsCoordinator.adjustClimateTemp(delta)
    fun toggleTrunk() = controlsCoordinator.toggleTrunk()
    fun refreshDemoTelemetry() = controlsCoordinator.refreshDemoTelemetry()
    fun toggleEngineStart() = controlsCoordinator.toggleEngineStart()
    fun toggleCheckEngineTest() = controlsCoordinator.toggleCheckEngineTest()
    fun triggerAlarmTest() = controlsCoordinator.triggerAlarmTest()
    fun setSpeedLimitConfig(enabled: Boolean, kmh: Int) = controlsCoordinator.setSpeedLimitConfig(enabled, kmh)
    fun setGeofenceConfig(enabled: Boolean, radiusKm: Int) = controlsCoordinator.setGeofenceConfig(enabled, radiusKm)
    fun applyTireStatus(
        position: TirePosition,
        psi: Int,
        fillPercent: Int,
        punctured: Boolean,
        notifySystem: Boolean = true
    ) = controlsCoordinator.applyTireStatus(position, psi, fillPercent, punctured, notifySystem)
    fun reinflateTire(position: TirePosition) = controlsCoordinator.reinflateTire(position)
    fun simulateTirePuncture(position: TirePosition) = controlsCoordinator.simulateTirePuncture(position)

    // Security & Access
    fun toggleSentryMode() = securityCoordinator.toggleSentryMode()
    fun toggleValetMode(passcodeAttempt: String? = null): Boolean = securityCoordinator.toggleValetMode(passcodeAttempt)
    fun generateGuestKey(hours: Int) = securityCoordinator.generateGuestKey(hours)
    fun revokeGuestKey() = securityCoordinator.revokeGuestKey()
    fun updateAppPasscode(newCode: String) = securityCoordinator.updateAppPasscode(newCode)
    fun linkAuthAccount(provider: LinkedAuthProvider, name: String, email: String) =
        securityCoordinator.linkAuthAccount(provider, name, email)
    fun unlinkAuthAccount() = securityCoordinator.unlinkAuthAccount()
    fun runSecurityShieldAudit() = securityCoordinator.runSecurityShieldAudit()

    // AI Assistant
    fun askProactiveMechanic() = aiCoordinator.askProactiveMechanic()
    fun addKnowledgeEntry(title: String, category: String, content: String) =
        aiCoordinator.addKnowledgeEntry(title, category, content)
    fun deleteKnowledgeEntry(id: Long) = aiCoordinator.deleteKnowledgeEntry(id)
    fun sendAiMessage(text: String) = aiCoordinator.sendAiMessage(text)

    // Settings, Theme, Wallpapers & OTA
    fun setBiometricEnabled(enabled: Boolean) = settingsCoordinator.setBiometricEnabled(enabled)
    fun updateOwnerProfile(name: String, email: String) = settingsCoordinator.updateOwnerProfile(name, email)
    fun setLanguage(lang: AppLanguage) = settingsCoordinator.setLanguage(lang)
    fun setThemePalette(palette: AppThemePalette) = settingsCoordinator.setThemePalette(palette)
    fun setAppearanceMode(mode: ThemeAppearanceMode) = settingsCoordinator.setAppearanceMode(mode)
    fun updateGeminiApiKey(apiKey: String) = settingsCoordinator.updateGeminiApiKey(apiKey)
    fun selectAppWallpaper(key: String) = settingsCoordinator.selectAppWallpaper(key)
    fun checkExternalOtaUpdate(manifestUrl: String) = settingsCoordinator.checkExternalOtaUpdate(manifestUrl)
    fun syncAdminWallpapers() = settingsCoordinator.syncAdminWallpapers()

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    override fun onCleared() {
        syncCoordinator.clearJobs()
        controlsCoordinator.clearJobs()
        super.onCleared()
    }
}
