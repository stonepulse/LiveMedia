package com.ross.livemedia

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import com.ross.livemedia.allowed_apps.AllowedAppsViewModel
import com.ross.livemedia.permission.PermissionViewModel
import com.ross.livemedia.storage.StorageHelper
import com.ross.livemedia.ui.screen.AppSelectionScreen
import com.ross.livemedia.ui.screen.PermissionScreen
import com.ross.livemedia.ui.screen.SettingsScreen
import com.ross.livemedia.ui.theme.LiveMediaTheme
import com.ross.livemedia.ui.theme.shouldUseDarkTheme

class MainActivity : ComponentActivity() {

    private val permissionViewModel: PermissionViewModel by viewModels()
    private val allowedAppsViewModel: AllowedAppsViewModel by viewModels()
    private lateinit var storageHelper: StorageHelper
    private var requestedPostNotificationsOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storageHelper = StorageHelper(this)

        setContent {
            var appThemeMode by remember { mutableStateOf(storageHelper.appThemeMode) }
            val darkTheme = shouldUseDarkTheme(appThemeMode)

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            LiveMediaTheme(themeMode = appThemeMode) {
                val uiState by permissionViewModel.uiState.collectAsState()

                val requestPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted: Boolean ->
                    if (isGranted) {
                        permissionViewModel.onPostNotificationPermissionGranted()
                    } else if (!ActivityCompat.shouldShowRequestPermissionRationale(
                            this,
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    ) {
                        openAppNotificationSettings()
                    }
                }

                if (uiState.shouldShowPermissions) {
                    PermissionScreen(
                        hasNotificationListenerPermission = uiState.hasNotificationListenerPermission,
                        hasPostNotificationPermission = uiState.hasPostNotificationPermission,
                        hasPromotedNotificationPermission = uiState.hasPromotedNotificationPermission,
                        hasAccessibilityPermission = uiState.hasAccessibilityPermission,
                        onGrantNotificationListenerPermissionClick = {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        onGrantPostNotificationPermissionClick = {
                            if (requestedPostNotificationsOnce &&
                                !ActivityCompat.shouldShowRequestPermissionRationale(
                                    this,
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            ) {
                                openAppNotificationSettings()
                            } else {
                                requestedPostNotificationsOnce = true
                                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onGrantPromotedNotificationPermissionClick = {
                            openPromotedNotificationsSettings()
                        },
                        onGrantAccessibilityPermissionClick = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        onSkipAccessibilityPermissionClick = {
                            permissionViewModel.skipAccessibilityPermission()
                        }
                    )
                } else {
                    var currentScreen by rememberSaveable { mutableStateOf("settings") }

                    when (currentScreen) {
                        "settings" -> SettingsScreen(
                            storageHelper = storageHelper,
                            hasPromotedNotificationPermission = uiState.hasPromotedNotificationPermission,
                            hasAccessibilityPermission = uiState.hasAccessibilityPermission,
                            appThemeMode = appThemeMode,
                            onAppThemeModeChange = { newMode ->
                                storageHelper.appThemeMode = newMode
                                appThemeMode = newMode
                            },
                            onOpenPromotedSettings = { openPromotedNotificationsSettings() },
                            onRequestAccessibilityPermission = {
                                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            },
                            onNavigateToAppSelection = {
                                currentScreen = "app_selection"
                            }
                        )

                        "app_selection" -> AppSelectionScreen(
                            viewModel = allowedAppsViewModel,
                            onBack = { currentScreen = "settings" }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionViewModel.checkPermissions()
    }

    private fun openPromotedNotificationsSettings() {
        val promotedIntent = Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        runCatching {
            startActivity(promotedIntent)
        }.onFailure {
            openAppNotificationSettings()
        }
    }

    private fun openAppNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        startActivity(intent)
    }
}
