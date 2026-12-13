package com.xyloryn.owner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.stringsFor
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
        setContent {
            val viewModel: OwnerViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val strings = stringsFor(uiState.language)
            val layoutDirection = if (uiState.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val context = LocalContext.current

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

                            var showXylorynPay by remember { mutableStateOf(false) }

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
                                Crossfade(
                                    targetState = uiState.activeTab,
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
                                            onOpenXylorynPay = { showXylorynPay = true },
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.VEHICLE -> VehicleScreen(
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            onRefreshTelemetry = viewModel::refreshDemoTelemetry,
                                            onToggleLock = viewModel::toggleLock,
                                            onToggleCheckEngineTest = viewModel::toggleCheckEngineTest,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.AI -> AiScreen(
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

                                        BottomTab.CONTROLS -> ControlsScreen(
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            notifications = uiState.notifications,
                                            demoAlertsEnabled = uiState.demoAlertsEnabled,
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
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.SETTINGS -> SettingsScreen(
                                            ownerName = uiState.ownerName,
                                            ownerEmail = uiState.ownerEmail,
                                            webSyncEnabled = uiState.webSyncEnabled,
                                            webChannelId = uiState.webChannelId,
                                            geminiApiKey = uiState.geminiApiKey,
                                            appPasscode = uiState.appPasscode,
                                            appearanceMode = uiState.appearanceMode,
                                            themePalette = uiState.themePalette,
                                            language = uiState.language,
                                            biometricEnabled = uiState.biometricEnabled,
                                            onUpdateProfile = viewModel::updateOwnerProfile,
                                            onUpdateWebSync = viewModel::setWebSyncConfig,
                                            onUpdateGeminiApiKey = viewModel::updateGeminiApiKey,
                                            onUpdateAppPasscode = viewModel::updateAppPasscode,
                                            onOpenXylorynPay = { showXylorynPay = true },
                                            onSelectAppearanceMode = viewModel::setAppearanceMode,
                                            onSelectThemePalette = viewModel::setThemePalette,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onToggleBiometric = viewModel::setBiometricEnabled,
                                            contentPadding = innerPadding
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
