package com.xyloryn.owner

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.stringsFor
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.ui.components.XylorynBottomBar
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
                            BiometricLockScreen(onUnlocked = viewModel::unlockApp)
                        }

                        else -> {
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
                                            isAutoRotating = uiState.isAutoRotating,
                                            selectedPart = uiState.selected3DPart,
                                            cameraResetTrigger = uiState.cameraResetTrigger,
                                            onArrivalComplete = viewModel::markVehicleArrived,
                                            onPartTapped = viewModel::on3DPartTapped,
                                            onDismissPart = viewModel::dismiss3DPart,
                                            onToggleRotate = viewModel::toggleAutoRotate,
                                            onResetCamera = viewModel::resetCamera,
                                            onToggleLock = viewModel::toggleLock,
                                            onToggleLights = viewModel::toggleAllLights,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.VEHICLE -> VehicleScreen(
                                            status = uiState.vehicleStatus,
                                            language = uiState.language,
                                            onRefreshTelemetry = viewModel::refreshDemoTelemetry,
                                            onToggleLock = viewModel::toggleLock,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.AI -> AiScreen(
                                            messages = uiState.aiMessages,
                                            onSendMessage = viewModel::sendAiMessage,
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
                                            onToggleDemoAlerts = viewModel::toggleDemoAlerts,
                                            onClearNotifications = viewModel::clearNotifications,
                                            contentPadding = innerPadding
                                        )

                                        BottomTab.SETTINGS -> SettingsScreen(
                                            ownerName = uiState.ownerName,
                                            ownerEmail = uiState.ownerEmail,
                                            appearanceMode = uiState.appearanceMode,
                                            themePalette = uiState.themePalette,
                                            language = uiState.language,
                                            biometricEnabled = uiState.biometricEnabled,
                                            onUpdateProfile = viewModel::updateOwnerProfile,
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
