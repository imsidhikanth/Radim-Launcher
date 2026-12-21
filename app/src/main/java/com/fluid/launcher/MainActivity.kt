package com.fluid.launcher

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherPreferences
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.data.WidgetSlot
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
            var pendingWidgetSlot by remember { mutableStateOf<WidgetSlot?>(null) }
            var pendingWidgetId by remember {
                mutableIntStateOf(AppWidgetManager.INVALID_APPWIDGET_ID)
            }

            RadimLauncherTheme(darkTheme = isDarkTheme) {
                val settings by preferences.settingsFlow
                    .collectAsStateWithLifecycle(initialValue = LauncherSettings())
                var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
                val showSettings by openSettingsState
                val appWidgetManager = remember {
                    AppWidgetManager.getInstance(applicationContext)
                }

                val finishWidgetSetup: (Boolean) -> Unit = { succeeded ->
                    val slot = pendingWidgetSlot
                    val widgetId = pendingWidgetId
                    if (succeeded && slot != null) {
                        val oldWidgetId = when (slot) {
                            WidgetSlot.WEATHER -> settings.weatherWidgetId
                            WidgetSlot.MUSIC -> settings.musicWidgetId
                        }
                        lifecycleScope.launch { preferences.setWidgetId(slot, widgetId) }
                        if (oldWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            widgetHost.safeDeleteId(oldWidgetId)
                        }
                    } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        widgetHost.safeDeleteId(widgetId)
                    }
                    pendingWidgetSlot = null
                    pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                }

                val configureWidgetLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    finishWidgetSetup(result.resultCode == Activity.RESULT_OK)
                }

                val continueWidgetSetup: (Int) -> Unit = { widgetId ->
                    val provider = appWidgetManager.getAppWidgetInfo(widgetId)
                    val configureActivity = provider?.configure
                    if (configureActivity != null) {
                        configureWidgetLauncher.launch(
                            Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                                .setComponent(configureActivity)
                                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                        )
                    } else {
                        finishWidgetSetup(provider != null)
                    }
                }

                val bindWidgetLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        continueWidgetSetup(pendingWidgetId)
                    } else {
                        finishWidgetSetup(false)
                    }
                }

                val selectWidgetProvider: (WidgetSlot, AppWidgetProviderInfo) -> Unit = { slot, provider ->
                    val widgetId = widgetHost.allocateId()
                    pendingWidgetSlot = slot
                    pendingWidgetId = widgetId
                    if (appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, provider.provider)) {
                        continueWidgetSetup(widgetId)
                    } else {
                        bindWidgetLauncher.launch(
                            Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                                .putExtra(
                                    AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,
                                    provider.provider
                                )
                        )
                    }
                }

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
                        widgetHost = widgetHost,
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
                        onSelectWidgetProvider = selectWidgetProvider,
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
