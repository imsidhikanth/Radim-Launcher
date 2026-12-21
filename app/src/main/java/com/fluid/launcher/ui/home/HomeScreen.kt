package com.fluid.launcher.ui.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.ui.library.AppLibraryPage
import com.fluid.launcher.ui.theme.MotionTokens
import com.fluid.launcher.ui.theme.NothingColors
import com.fluid.launcher.ui.widgets.NothingWidgetWall
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    isDarkTheme: Boolean,
    onExpandNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pageCount by remember { mutableIntStateOf(2) }
    var isEditMode by remember { mutableStateOf(false) }
    var contextMenuApp by remember { mutableStateOf<AppInfo?>(null) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount + 1 })
    val scale by animateFloatAsState(
        targetValue = if (isEditMode) 0.86f else 1f,
        animationSpec = MotionTokens.editModeSpring(),
        label = "editModeScale"
    )
    val dockApps = remember(apps) { apps.filterNot { it.isVirtualSettings }.take(4) }
    val gridApps = remember(apps, dockApps) {
        apps.filter { it.isVirtualSettings } +
            apps.filterNot { it.isVirtualSettings }.drop(dockApps.size)
    }
    LaunchedEffect(gridApps.size, settings.gridColumns, settings.gridRows) {
        val capacity = settings.gridColumns * settings.gridRows
        val requiredPages = ((gridApps.size + capacity - 1) / capacity).coerceAtLeast(1)
        pageCount = maxOf(pageCount, requiredPages)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        if (pagerState.currentPage < pageCount) isEditMode = !isEditMode
                    },
                    onDoubleTap = {
                        if (!isEditMode) onLockScreen()
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            ) { page ->
                if (page == pageCount) {
                    AppLibraryPage(
                        apps = apps,
                        repository = repository,
                        monochrome = settings.monochromeIcons,
                        showLabels = settings.showDrawerLabels,
                        iconCornerRadiusDp = settings.iconCornerRadiusDp
                    )
                } else {
                    HomePageContent(
                        pageIndex = page,
                        apps = gridApps,
                        settings = settings,
                        repository = repository,
                        isEditMode = isEditMode,
                        onExpandNotifications = onExpandNotifications,
                        onAppLongPress = { contextMenuApp = it },
                        onDeletePage = {
                            if (pageCount > 1) {
                                pageCount--
                                scope.launch {
                                    pagerState.animateScrollToPage((page - 1).coerceAtLeast(0))
                                }
                            }
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount + 1) { index ->
                    val isCurrent = pagerState.currentPage == index
                    Box(
                        Modifier
                            .size(if (isCurrent) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrent) MaterialTheme.colorScheme.onBackground
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.28f)
                            )
                    )
                }
            }

            if (!isEditMode && pagerState.currentPage < pageCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dockApps.forEach { app ->
                        FluidAppIcon(
                            app = app,
                            repository = repository,
                            showLabel = false,
                            monochrome = settings.monochromeIcons,
                            iconSizeDp = settings.iconSizeDp.dp,
                            onClick = { repository.launchApp(app) },
                            onLongClick = { contextMenuApp = app },
                            modifier = Modifier.weight(1f),
                            iconCornerRadiusDp = settings.iconCornerRadiusDp
                        )
                    }
                }
            } else if (isEditMode) {
                Spacer(Modifier.height(76.dp))
            }
        }

        AnimatedVisibility(
            visible = isEditMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditActionItem(Icons.Outlined.Add, "ADD PAGE") {
                    pageCount++
                    scope.launch { pagerState.animateScrollToPage(pageCount - 1) }
                }
                EditActionItem(
                    if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    if (isDarkTheme) "LIGHT" else "DARK",
                    onToggleTheme
                )
                EditActionItem(Icons.Outlined.Settings, "SETTINGS") {
                    isEditMode = false
                    onOpenSettings()
                }
                EditActionItem(Icons.Outlined.Check, "DONE") { isEditMode = false }
            }
        }

        contextMenuApp?.let { app ->
            ModalBottomSheet(
                onDismissRequest = { contextMenuApp = null },
                containerColor = if (isDarkTheme) Color(0xFF0D0D0D) else Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                        .navigationBarsPadding()
                ) {
                    Text(
                        text = app.label.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                    if (app.isVirtualSettings) {
                        ContextSheetItem("Open Settings") {
                            contextMenuApp = null
                            onOpenSettings()
                        }
                    } else {
                        ContextSheetItem("App Info") {
                            contextMenuApp = null
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${app.packageName}")
                                }
                            )
                        }
                        ContextSheetItem("Uninstall", isDestructive = true) {
                            contextMenuApp = null
                            context.startActivity(
                                Intent(Intent.ACTION_DELETE).apply {
                                    data = Uri.parse("package:${app.packageName}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePageContent(
    pageIndex: Int,
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    isEditMode: Boolean,
    onExpandNotifications: () -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    onDeletePage: () -> Unit
) {
    val pageCapacity = settings.gridColumns * settings.gridRows
    val pageApps = remember(apps, pageIndex, pageCapacity) {
        apps.drop(pageIndex * pageCapacity).take(pageCapacity)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isEditMode) Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                else Modifier
            )
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isEditMode && pageIndex > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "REMOVE PAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingColors.Red,
                        modifier = Modifier
                            .clickable(onClick = onDeletePage)
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    )
                }
            }
            if (pageIndex == 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    NothingWidgetWall(
                        onExpandNotifications = onExpandNotifications,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = "PAGE 0${pageIndex + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val rowHeight = maxHeight / settings.gridRows
            val labelSpace = if (settings.showHomeLabels) 28.dp else 8.dp
            val iconSize = settings.iconSizeDp.dp.coerceAtMost((rowHeight - labelSpace).coerceAtLeast(24.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(settings.gridRows) { rowIndex ->
                    val rowApps = pageApps.drop(rowIndex * settings.gridColumns).take(settings.gridColumns)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(rowHeight),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (column in 0 until settings.gridColumns) {
                            val app = rowApps.getOrNull(column)
                            if (app != null) {
                                FluidAppIcon(
                                    app = app,
                                    repository = repository,
                                    showLabel = settings.showHomeLabels,
                                    monochrome = settings.monochromeIcons,
                                    iconSizeDp = iconSize,
                                    onClick = { if (!isEditMode) repository.launchApp(app) },
                                    onLongClick = { onAppLongPress(app) },
                                    modifier = Modifier.weight(1f),
                                    iconCornerRadiusDp = settings.iconCornerRadiusDp
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ContextSheetItem(title: String, isDestructive: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDestructive) NothingColors.Red else MaterialTheme.colorScheme.onBackground
        )
    }
}
