package com.xyloryn.owner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.ContentScale
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.ui.components.XylorynBottomBar
import com.xyloryn.owner.ui.components.XylorynPayOverlay
import com.xyloryn.owner.ui.screens.AiScreen
import com.xyloryn.owner.ui.screens.BiometricLockScreen
import com.xyloryn.owner.ui.screens.ControlsScreen
import com.xyloryn.owner.ui.screens.HomeScreen
import com.xyloryn.owner.ui.screens.SettingsScreen
import com.xyloryn.owner.ui.screens.SplashScreen
import com.xyloryn.owner.ui.screens.VehicleScreen
import com.xyloryn.owner.ui.theme.LocalXylorynColors
import com.xyloryn.owner.ui.theme.XylorynOwnerTheme
import com.xyloryn.owner.viewmodel.OwnerViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialShortcut = intent?.getStringExtra("shortcut_action")
        setContent {
            val viewModel: OwnerViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val strings = stringsFor(uiState.language)
            val layoutDirection = if (uiState.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val context = LocalContext.current
            var shortcutHandled by remember { mutableStateOf(false) }

            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { }
            )

            XylorynOwnerTheme(
                palette = uiState.themePalette,
                appearanceMode = uiState.appearanceMode
            ) {
                CompositionLocalProvider(
                    LocalStrings provides strings,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    val colors = LocalXylorynColors.current

                    when {
                        uiState.showSplash -> {
                            SplashScreen(onFinished = viewModel::finishSplash)
                        }

                        uiState.biometricEnabled && !uiState.isUnlocked -> {
                            BiometricLockScreen(
                                language = uiState.language,
                                appPasscode = uiState.appPasscode,
                                onUnlocked = viewModel::unlockApp
                            )
                        }

                        else -> {
                            LaunchedEffect(Unit) {
                                if (Build.VERSION.SDK_INT >= 33) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                            }

                            LaunchedEffect(initialShortcut) {
                                if (!shortcutHandled && initialShortcut != null) {
                                    shortcutHandled = true
                                    when (initialShortcut) {
                                        "lock_toggle" -> viewModel.toggleLock()
                                        "engine_toggle" -> viewModel.toggleEngineStart()
                                        "open_ai" -> viewModel.selectTab(BottomTab.AI)
                                    }
                                }
                            }

                            var showXylorynPay by remember { mutableStateOf(false) }
                            val isAr = uiState.language == AppLanguage.AR

                            val openPayGuarded: () -> Unit = {
                                if (uiState.valetMode) {
                                    Toast.makeText(
                                        context,
                                        if (isAr) "وضع الفاليه نشط — قم بإلغائه من التحكم أولاً" else "Valet Mode Active — Unlock in Controls first",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    showXylorynPay = true
                                }
                            }

                            if (showXylorynPay) {
                                XylorynPayOverlay(
                                    ownerName = uiState.ownerName,
                                    points = uiState.xylorynPayPoints,
                                    language = uiState.language,
                                    onSimulateServicePoints = { viewModel.addXylorynPayPoints(250) },
                                    onDismiss = { showXylorynPay = false }
                                )
                            }

                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = colors.background,
                                bottomBar = {
                                    XylorynBottomBar(
                                        activeTab = uiState.activeTab,
                                        onSelectTab = viewModel::selectTab
                                    )
                                }
                            ) { innerPadding ->
                                val wallpaperRes = when (uiState.appWallpaperKey) {
                                    "top_transparent" -> R.drawable.car_top_transparent
                                    "front" -> R.drawable.car_front
                                    "angle1" -> R.drawable.car_angle_45_1
                                    "angle3" -> R.drawable.car_angle_45_3
                                    "side" -> R.drawable.car_side_1
                                    "rear" -> R.drawable.car_rear
                                    else -> null
                                }
                                Box(modifier = Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = uiState.activeTab,
                                    transitionSpec = {
                                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240)))
                                            .togetherWith(fadeOut(tween(180)))
                                    },
                                    label = "tabTransition"
                                ) { tab ->
                                    when (tab) {
                                        BottomTab.HOME -> HomeScreen(
                                            ownerName = uiState.ownerName,
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            vehicleArrived = uiState.vehicleArrived,
                                            isVideoLooping = uiState.isVideoLooping,
                                            videoReplayTrigger = uiState.videoReplayTrigger,
                                            showPhotoGallery = uiState.showPhotoGallery,
                                            onPlaybackCompleted = viewModel::markVehicleArrived,
                                            onToggleLoop = viewModel::toggleVideoLoop,
                                            onReplayVideo = viewModel::replayVideo,
                                            onSelectPhotoGallery = viewModel::setPhotoGalleryMode,
                                            onSecureNow = viewModel::secureVehicleNow,
                                            onToggleLock = viewModel::toggleLock,
                                            xylorynPayPoints = uiState.xylorynPayPoints,
                                            engineWarmupSeconds = uiState.engineWarmupSeconds,
                                            onToggleLights = viewModel::toggleAllLights,
                                            onToggleEngine = viewModel::toggleEngineStart,
                                            sentryMode = uiState.sentryMode,
                                            valetMode = uiState.valetMode,
                                            guestKeyCode = uiState.guestKeyCode,
                                            onOpenXylorynPay = openPayGuarded,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.VEHICLE -> VehicleScreen(
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            onRefreshTelemetry = viewModel::refreshDemoTelemetry,
                                            onToggleLock = viewModel::toggleLock,
                                            onToggleCheckEngineTest = viewModel::toggleCheckEngineTest,
                                            serviceRecords = uiState.serviceRecords,
                                            onAskAiMechanic = viewModel::askProactiveMechanic,
                                            tripHistory = uiState.tripHistory,
                                            wearItems = uiState.wearItems,
                                            gloveboxDocs = uiState.gloveboxDocs,
                                            speedLimitEnabled = uiState.speedLimitEnabled,
                                            speedLimitKmh = uiState.speedLimitKmh,
                                            geofenceEnabled = uiState.geofenceEnabled,
                                            geofenceRadiusKm = uiState.geofenceRadiusKm,
                                            onSetSpeedLimit = viewModel::setSpeedLimitConfig,
                                            onSetGeofence = viewModel::setGeofenceConfig,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.AI -> {
                                            if (uiState.valetMode) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(innerPadding)
                                                        .padding(24.dp),
                                                    verticalArrangement = Arrangement.Center,
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = if (isAr) "وضع الفاليه نشط 🔒" else "Valet Mode Active 🔒",
                                                        color = colors.textPrimary,
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = if (isAr) "تم قفل مساعد XYLORYN AI لحماية بيانات المالك." else "XYLORYN AI is locked to protect owner data.",
                                                        color = colors.textSecondary,
                                                        fontSize = 13.sp,
                                                        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                                                    )
                                                    Button(
                                                        onClick = { viewModel.selectTab(BottomTab.CONTROLS) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                                                    ) {
                                                        Text(
                                                            text = if (isAr) "إلغاء القفل من التحكم" else "Unlock in Controls",
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            } else {
                                                AiScreen(
                                                    language = uiState.language,
                                                    messages = uiState.aiMessages,
                                                    isThinking = uiState.isAiThinking,
                                                    hasCloudKey = uiState.geminiApiKey.isNotBlank(),
                                                    knowledgeEntries = uiState.knowledgeEntries,
                                                    onSendMessage = viewModel::sendAiMessage,
                                                    onAddKnowledge = viewModel::addKnowledgeEntry,
                                                    onDeleteKnowledge = viewModel::deleteKnowledgeEntry,
                                                    contentPadding = innerPadding
                                                )
                                            }
                                        }

                                        BottomTab.CONTROLS -> ControlsScreen(
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            notifications = uiState.notifications,
                                            demoAlertsEnabled = uiState.demoAlertsEnabled,
                                            sentryMode = uiState.sentryMode,
                                            valetMode = uiState.valetMode,
                                            guestKeyCode = uiState.guestKeyCode,
                                            guestKeyExpiryMillis = uiState.guestKeyExpiryMillis,
                                            securityLogs = uiState.securityLogs,
                                            onTriggerAlarmTest = viewModel::triggerAlarmTest,
                                            onToggleSentryMode = viewModel::toggleSentryMode,
                                            onToggleValetMode = viewModel::toggleValetMode,
                                            onGenerateGuestKey = viewModel::generateGuestKey,
                                            onRevokeGuestKey = viewModel::revokeGuestKey,
                                            onSendCockpitAngle = viewModel::sendCockpitAngle,
                                            onToggleLock = viewModel::toggleLock,
                                            onToggleTrunk = viewModel::toggleTrunk,
                                            onSetHeadlights = viewModel::setHeadlights,
                                            onSetDrl = viewModel::setDrl,
                                            onSetTaillights = viewModel::setTaillights,
                                            onSetAmbient = viewModel::setAmbient,
                                            onToggleClimate = viewModel::toggleClimate,
                                            onAdjustClimateTemp = viewModel::adjustClimateTemp,
                                            onToggleEngine = viewModel::toggleEngineStart,
                                            onToggleCheckEngineTest = viewModel::toggleCheckEngineTest,
                                            onToggleDemoAlerts = viewModel::toggleDemoAlerts,
                                            onCheckWebMessages = viewModel::syncWebMessagesNow,
                                            onDeleteNotification = viewModel::deleteNotification,
                                            onClearNotifications = viewModel::clearNotifications,
                                            onReinflateTire = viewModel::reinflateTire,
                                            onSimulateTirePuncture = viewModel::simulateTirePuncture,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.SETTINGS -> SettingsScreen(
                                            ownerName = uiState.ownerName,
                                            ownerEmail = uiState.ownerEmail,
                                            webSyncEnabled = uiState.webSyncEnabled,
                                            webChannelId = uiState.webChannelId,
                                            webRemoteEnabled = uiState.webRemoteEnabled,
                                            remotePairingCode = uiState.remotePairingCode,
                                            geminiApiKey = uiState.geminiApiKey,
                                            appPasscode = uiState.appPasscode,
                                            appearanceMode = uiState.appearanceMode,
                                            themePalette = uiState.themePalette,
                                            language = uiState.language,
                                            biometricEnabled = uiState.biometricEnabled,
                                            onUpdateProfile = viewModel::updateOwnerProfile,
                                            onUpdateWebSync = viewModel::setWebSyncConfig,
                                            onUpdateWebRemote = viewModel::setWebRemoteConfig,
                                            onUpdateGeminiApiKey = viewModel::updateGeminiApiKey,
                                            onUpdateAppPasscode = viewModel::updateAppPasscode,
                                            onOpenXylorynPay = openPayGuarded,
                                            onSelectAppearanceMode = viewModel::setAppearanceMode,
                                            onSelectThemePalette = viewModel::setThemePalette,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onToggleBiometric = viewModel::setBiometricEnabled,
                                            linkedAuthProvider = uiState.linkedAuthProvider,
                                            linkedAccountEmail = uiState.linkedAccountEmail,
                                            vinNumber = uiState.vinNumber,
                                            plateNumber = uiState.plateNumber,
                                            editionBadge = uiState.editionBadge,
                                            warrantyUntil = uiState.warrantyUntil,
                                            serviceCenter = uiState.serviceCenter,
                                            appWallpaperKey = uiState.appWallpaperKey,
                                            remoteWallpapers = uiState.remoteWallpapers,
                                            otaManifestUrl = uiState.otaManifestUrl,
                                            otaResult = uiState.otaResult,
                                            isCheckingOta = uiState.isCheckingOta,
                                            securityAudit = uiState.securityAudit,
                                            onLinkAuthAccount = viewModel::linkAuthAccount,
                                            onUnlinkAuthAccount = viewModel::unlinkAuthAccount,
                                            onSelectAppWallpaper = viewModel::selectAppWallpaper,
                                            onSyncRemoteWallpapers = viewModel::syncAdminWallpapers,
                                            onCheckExternalOta = viewModel::checkExternalOtaUpdate,
                                            onRunSecurityAudit = viewModel::runSecurityShieldAudit,
                                            contentPadding = innerPadding
                                        )
                                    }
                                }
                                val remoteWp = if (uiState.appWallpaperKey.startsWith("remote_")) {
                                    val targetId = uiState.appWallpaperKey.removePrefix("remote_")
                                    uiState.remoteWallpapers.firstOrNull { it.id == targetId }
                                } else null
                                val remoteBmp = remember(remoteWp?.localPath) {
                                    remoteWp?.let { runCatching { BitmapFactory.decodeFile(it.localPath) }.getOrNull() }
                                }
                                if (remoteBmp != null) {
                                    Image(
                                        bitmap = remoteBmp.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        alpha = if (colors.isDark) 0.14f else 0.09f,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (wallpaperRes != null) {
                                    Image(
                                        painter = painterResource(id = wallpaperRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        alpha = if (colors.isDark) 0.14f else 0.09f,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
