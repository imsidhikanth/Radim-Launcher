package com.fluid.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.data.NothingWidgetAction
import com.fluid.launcher.data.WidgetActionResolver
import com.fluid.launcher.ui.library.AppLibraryPage
import com.fluid.launcher.ui.theme.NothingColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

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
    val context = LocalContext.current
    val resolver = remember(context) { WidgetActionResolver(context) }
    val dockApps = remember(apps) { apps.filterNot(AppInfo::isVirtualSettings).take(4) }
    val gridApps = remember(apps, dockApps) {
        apps.filter { it.isVirtualSettings } + apps.filterNot(AppInfo::isVirtualSettings).drop(dockApps.size)
    }
    val capacity = settings.gridColumns.coerceIn(4, 5) * settings.gridRows.coerceIn(5, 6)
    val pageCount = 1 + ((gridApps.size + capacity - 1) / capacity).coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    var showQuickSettings by remember { mutableStateOf(false) }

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
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    NothingWidgetCanvas(
                        resolver = resolver,
                        onExpandNotifications = onExpandNotifications,
                        onOpenSettings = onOpenSettings
                    )
                } else {
                    RadimAppGrid(
                        apps = gridApps.drop((page - 1) * capacity).take(capacity),
                        settings = settings,
                        repository = repository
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
                            .size(if (active) 8.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) NothingColors.Red
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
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
                        showLabel = false,
                        monochrome = settings.monochromeIcons,
                        iconSizeDp = 58.dp,
                        onClick = { repository.launchApp(app) },
                        modifier = Modifier.weight(1f),
                        iconCornerRadiusDp = settings.iconCornerRadiusDp
                    )
                }
                repeat((4 - dockApps.size).coerceAtLeast(0)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    )
                }
            }
        }
    }

    if (showQuickSettings) {
        RadimSettingsSheet(
            isDark = isDarkTheme,
            monochrome = settings.monochromeIcons,
            onToggleTheme = onToggleTheme,
            onToggleMonochrome = onToggleMonochrome,
            onOpenSettings = onOpenSettings,
            onDismiss = { showQuickSettings = false }
        )
    }
}

@Composable
private fun NothingWidgetCanvas(
    resolver: WidgetActionResolver,
    onExpandNotifications: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val hour = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(Date(now)) }
    val minute = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(Date(now)) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(176.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(hour, style = MaterialTheme.typography.displayLarge)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(minute, style = MaterialTheme.typography.displayLarge, color = NothingColors.Red)
                    Box(
                        Modifier.size(10.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1.15f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InteractiveWidgetTile(
                    action = NothingWidgetAction.RECORDER,
                    resolver = resolver,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
                Row(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnalogDial(Modifier.weight(1f).fillMaxHeight())
                    QuickActionCircle(
                        label = "QUICK SETTINGS",
                        icon = Icons.Outlined.DoNotDisturbOn,
                        onClick = onExpandNotifications,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InteractiveWidgetTile(
                action = NothingWidgetAction.WEATHER,
                resolver = resolver,
                modifier = Modifier.weight(1f).aspectRatio(1f)
            )
            QuickActionCircle(
                label = "GLYPH",
                icon = Icons.Outlined.Tune,
                onClick = onExpandNotifications,
                modifier = Modifier.weight(1f).aspectRatio(1f),
                accent = true
            )
            QuickActionCircle(
                label = "RADIM SETTINGS",
                icon = Icons.Outlined.Settings,
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).aspectRatio(1f)
            )
        }
    }
}

@Composable
private fun QuickActionCircle(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(CircleShape)
            .background(if (accent) NothingColors.Red else MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (accent) Color.White else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AnalogDial(modifier: Modifier = Modifier) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            calendar = Calendar.getInstance()
            delay(30_000L)
        }
    }
    val foreground = MaterialTheme.colorScheme.onSurface
    Box(
        modifier.clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            repeat(12) { index ->
                val angle = Math.toRadians((index * 30 - 90).toDouble())
                drawCircle(
                    color = if (index == 0) NothingColors.Red else foreground.copy(alpha = 0.45f),
                    radius = 2.5f,
                    center = Offset(
                        center.x + (radius - 4f) * cos(angle).toFloat(),
                        center.y + (radius - 4f) * sin(angle).toFloat()
                    )
                )
            }
            val hour = Math.toRadians(
                ((calendar.get(Calendar.HOUR) * 30 + calendar.get(Calendar.MINUTE) * 0.5) - 90)
            )
            val minute = Math.toRadians((calendar.get(Calendar.MINUTE) * 6 - 90).toDouble())
            drawLine(
                foreground,
                center,
                Offset(center.x + radius * 0.55f * cos(hour).toFloat(), center.y + radius * 0.55f * sin(hour).toFloat()),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawLine(
                NothingColors.Red,
                center,
                Offset(center.x + radius * 0.72f * cos(minute).toFloat(), center.y + radius * 0.72f * sin(minute).toFloat()),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawCircle(NothingColors.Red, radius = 4.5f, center = center)
        }
    }
}

@Composable
private fun RadimAppGrid(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("RADIM // APPS", style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val rowHeight = maxHeight / settings.gridRows.coerceIn(5, 6)
            val columns = settings.gridColumns.coerceIn(4, 5)
            val iconSize = settings.iconSizeDp.dp.coerceAtMost((rowHeight - 22.dp).coerceAtLeast(24.dp))
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                repeat(settings.gridRows.coerceIn(5, 6)) { rowIndex ->
                    val rowApps = apps.drop(rowIndex * columns).take(columns)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(rowHeight),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                                        Text(
                                            app.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadimSettingsSheet(
    isDark: Boolean,
    monochrome: Boolean,
    onToggleTheme: () -> Unit,
    onToggleMonochrome: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("RADIMOS SETTINGS", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark Mode", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = isDark, onCheckedChange = { onToggleTheme() })
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Monochrome Icons", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = monochrome, onCheckedChange = onToggleMonochrome)
            }
            TextButton(
                onClick = {
                    onDismiss()
                    onOpenSettings()
                }
            ) {
                Text("MORE SETTINGS", color = NothingColors.Red)
            }
        }
    }
}
