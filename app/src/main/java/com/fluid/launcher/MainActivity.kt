package com.fluid.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherPreferences
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.service.GestureAccessibilityService
import com.fluid.launcher.ui.home.HomeScreen
import com.fluid.launcher.ui.settings.SettingsScreen
import com.fluid.launcher.ui.theme.RadimLauncherTheme
import com.fluid.launcher.widgets.RadimWidgetHost
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val openSettingsState = mutableStateOf(false)
    private lateinit var widgetHost: RadimWidgetHost

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openSettingsState.value = intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)
        widgetHost = RadimWidgetHost(applicationContext)

        val repository = AppRepository(applicationContext)
        val preferences = LauncherPreferences(applicationContext)

        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }

            RadimLauncherTheme(darkTheme = isDarkTheme) {
                val settings by preferences.settingsFlow
                    .collectAsStateWithLifecycle(initialValue = LauncherSettings())
                var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
                val showSettings by openSettingsState

                LaunchedEffect(Unit) {
                    apps = repository.loadInstalledApps()
                }

                if (showSettings) {
                    SettingsScreen(
                        settings = settings,
                        preferences = preferences,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                        onClearCache = {
                            repository.clearIconCache()
                            apps = repository.loadInstalledApps()
                        },
                        onBack = { openSettingsState.value = false }
                    )
                } else {
                    HomeScreen(
                        apps = apps,
                        settings = settings,
                        repository = repository,
                        isDarkTheme = isDarkTheme,
                        onExpandNotifications = {
                            if (!GestureAccessibilityService.performExpandNotifications()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Enable Radim's Accessibility service to open quick settings",
                                    Toast.LENGTH_SHORT
                                ).show()
                                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }
                        },
                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                        onToggleMonochrome = { enabled ->
                            lifecycleScope.launch { preferences.setMonochromeIcons(enabled) }
                        },
                        onOpenSettings = { openSettingsState.value = true },
                        onLockScreen = {
                            if (!GestureAccessibilityService.performLockScreen()) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Enable Radim screen lock in Accessibility settings first",
                                    Toast.LENGTH_LONG
                                ).show()
                                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { widgetHost.startListening() }
            .onFailure { android.util.Log.e(TAG, "Unable to start app widget host", it) }
    }

    override fun onStop() {
        runCatching { widgetHost.stopListening() }
            .onFailure { android.util.Log.e(TAG, "Unable to stop app widget host", it) }
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)) {
            openSettingsState.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_SETTINGS = "com.fluid.launcher.OPEN_SETTINGS"
        private const val TAG = "MainActivity"
    }
}
