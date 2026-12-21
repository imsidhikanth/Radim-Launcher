package com.fluid.launcher.ui.home

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.data.WidgetSlot
import com.fluid.launcher.ui.theme.NothingColors
import com.fluid.launcher.widgets.RadimWidgetHost

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    widgetHost: RadimWidgetHost,
    isDarkTheme: Boolean,
    onExpandNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleMonochrome: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit,
    onSelectWidgetProvider: (WidgetSlot, AppWidgetProviderInfo) -> Unit
) {
    val context = LocalContext.current
    val dockApps = remember(apps) { apps.filterNot(AppInfo::isVirtualSettings).take(4) }
    val gridApps = remember(apps, dockApps) {
        apps.filter { it.isVirtualSettings } + apps.filterNot(AppInfo::isVirtualSettings).drop(dockApps.size)
    }
    val pageCount = 2
    val pagerState = rememberPagerState(pageCount = { pageCount })
    var widgetPickerSlot by remember { mutableStateOf<WidgetSlot?>(null) }
    val appWidgetManager = remember(context) { AppWidgetManager.getInstance(context) }
    val availableProviders = remember(context) {
        appWidgetManager.installedProviders.filterNot { it.provider.packageName == context.packageName }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    RadimHomeDashboard(
                        widgetHost = widgetHost,
                        weatherWidgetId = settings.weatherWidgetId,
                        musicWidgetId = settings.musicWidgetId,
                        isDarkTheme = isDarkTheme,
                        onExpandNotifications = onExpandNotifications,
                        onToggleTheme = onToggleTheme,
                        onOpenSettings = onOpenSettings,
                        onLockScreen = onLockScreen,
                        onAddWidget = { widgetPickerSlot = it }
                    )
                } else {
                    AppLibrary(
                        apps = gridApps,
                        settings = settings,
                        repository = repository,
                        onToggleMonochrome = onToggleMonochrome
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 7.dp else 4.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) NothingColors.Red
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.26f)
                            )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.forEach { app ->
                    FluidAppIcon(
                        app = app,
                        repository = repository,
                        showLabel = settings.showHomeLabels,
                        monochrome = settings.monochromeIcons,
                        iconSizeDp = settings.iconSizeDp.dp.coerceAtMost(58.dp),
                        onClick = { repository.launchApp(app) },
                        modifier = Modifier.weight(1f),
                        iconCornerRadiusDp = settings.iconCornerRadiusDp
                    )
                }
                repeat((4 - dockApps.size).coerceAtLeast(0)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    )
                }
            }
        }
    }

    widgetPickerSlot?.let { slot ->
        val matchingProviders = remember(availableProviders, slot) {
            availableProviders.filter { provider ->
                val metadata = listOf(
                    provider.loadLabel(context.packageManager).toString(),
                    provider.provider.packageName
                ).joinToString(" ").lowercase()
                slot.keywords.any(metadata::contains)
            }.ifEmpty { availableProviders }
        }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { widgetPickerSlot = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    "ADD ${slot.title.uppercase()} WIDGET",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (matchingProviders.isEmpty()) {
                        Text(
                            "No installed apps provide widgets. Install a ${slot.title.lowercase()} app with a home-screen widget first.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        matchingProviders.forEach { provider ->
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    onSelectWidgetProvider(slot, provider)
                                    widgetPickerSlot = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(
                                        provider.loadLabel(context.packageManager).toString(),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        provider.provider.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { widgetPickerSlot = null }) {
                    Text("CANCEL", color = NothingColors.Red)
                }
            }
        )
    }
}
