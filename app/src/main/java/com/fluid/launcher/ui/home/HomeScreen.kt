package com.fluid.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.data.WidgetActionResolver
import com.fluid.launcher.ui.theme.NothingColors

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    isDarkTheme: Boolean,
    onExpandNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleMonochrome: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val resolver = remember(context) { WidgetActionResolver(context) }
    val dockApps = remember(apps) { apps.filterNot(AppInfo::isVirtualSettings).take(4) }
    val gridApps = remember(apps, dockApps) {
        apps.filter { it.isVirtualSettings } + apps.filterNot(AppInfo::isVirtualSettings).drop(dockApps.size)
    }
    val columns = settings.gridColumns.coerceIn(4, 5)
    val rows = settings.gridRows.coerceIn(5, 6)
    val pageCapacity = columns * rows
    val appPageCount = ((gridApps.size + pageCapacity - 1) / pageCapacity).coerceAtLeast(1)
    val pageCount = appPageCount + 1
    val pagerState = rememberPagerState(pageCount = { pageCount })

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
                        resolver = resolver,
                        isDarkTheme = isDarkTheme,
                        onExpandNotifications = onExpandNotifications,
                        onToggleTheme = onToggleTheme,
                        onOpenSettings = onOpenSettings,
                        onLockScreen = onLockScreen
                    )
                } else {
                    RadimAppGrid(
                        apps = gridApps.drop((page - 1) * pageCapacity).take(pageCapacity),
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
                        iconSizeDp = 56.dp,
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
}

@Composable
private fun RadimAppGrid(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    onToggleMonochrome: (Boolean) -> Unit
) {
    val columns = settings.gridColumns.coerceIn(4, 5)
    val rows = settings.gridRows.coerceIn(5, 6)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                androidx.compose.material3.Text(
                    "APPLICATIONS",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                androidx.compose.material3.Text(
                    "RADIM // ${apps.size} ITEMS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onToggleMonochrome(!settings.monochromeIcons) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Text(
                        if (settings.monochromeIcons) "B/W" else "CLR",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(Modifier.size(7.dp).clip(CircleShape).background(NothingColors.Red))
            }
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val rowHeight = maxHeight / rows
            val labelSpace = if (settings.showDrawerLabels) 22.dp else 8.dp
            val iconSize = settings.iconSizeDp.dp.coerceAtMost(
                (rowHeight - labelSpace - 8.dp).coerceAtLeast(24.dp)
            )
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                repeat(rows) { rowIndex ->
                    val rowApps = apps.drop(rowIndex * columns).take(columns)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(rowHeight),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(columns) { columnIndex ->
                            val app = rowApps.getOrNull(columnIndex)
                            if (app == null) {
                                Spacer(Modifier.weight(1f))
                            } else {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    FluidAppIcon(
                                        app = app,
                                        repository = repository,
                                        showLabel = false,
                                        monochrome = settings.monochromeIcons,
                                        iconSizeDp = iconSize,
                                        onClick = { repository.launchApp(app) },
                                        iconCornerRadiusDp = settings.iconCornerRadiusDp
                                    )
                                    if (settings.showDrawerLabels) {
                                        androidx.compose.material3.Text(
                                            app.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
