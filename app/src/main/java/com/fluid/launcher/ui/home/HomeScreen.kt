package com.fluid.launcher.ui.home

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.ui.library.AppLibraryPage
import com.fluid.launcher.ui.theme.MotionTokens
import com.fluid.launcher.ui.theme.NothingColors
import com.fluid.launcher.ui.widgets.NothingAnalogClockWidget
import com.fluid.launcher.ui.widgets.NothingBatteryWidget
import com.fluid.launcher.ui.widgets.NothingClockWidget
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pageCount by remember { mutableIntStateOf(2) }
    var isEditMode by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount + 1 })
    val scale by animateFloatAsState(
        targetValue = if (isEditMode) 0.84f else 1f,
        animationSpec = MotionTokens.editModeSpring(),
        label = "editModeScale"
    )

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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) { page ->
            if (page == pageCount) {
                AppLibraryPage(apps, repository, settings.monochromeIcons)
            } else {
                HomePageContent(
                    pageIndex = page,
                    apps = apps,
                    settings = settings,
                    repository = repository,
                    isEditMode = isEditMode,
                    onDeletePage = {
                        if (pageCount > 1) {
                            pageCount--
                            scope.launch { pagerState.animateScrollToPage((page - 1).coerceAtLeast(0)) }
                        }
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (isEditMode) 110.dp else 94.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pageCount + 1) { index ->
                val isCurrent = pagerState.currentPage == index
                val isLibrary = index == pageCount
                Box(
                    Modifier
                        .size(if (isCurrent) 8.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> NothingColors.Red
                                isLibrary -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                )
            }
        }

        AnimatedVisibility(
            visible = isEditMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditActionItem(Icons.Outlined.Add, "Add Page") {
                    pageCount++
                    scope.launch { pagerState.animateScrollToPage(pageCount - 1) }
                }
                EditActionItem(
                    if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    if (isDarkTheme) "Light" else "Dark",
                    onToggleTheme
                )
                EditActionItem(Icons.Outlined.Settings, "Settings") {
                    isEditMode = false
                    onOpenSettings()
                }
                EditActionItem(Icons.Outlined.Check, "Done") { isEditMode = false }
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
    onDeletePage: () -> Unit
) {
    val pageApps = remember(apps, pageIndex) { apps.drop(pageIndex * 8).take(8) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .then(
                if (isEditMode) Modifier.padding(8.dp).clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(28.dp))
                else Modifier
            )
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (isEditMode && pageIndex > 0) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        "DELETE PAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingColors.Red,
                        modifier = Modifier.clickable(onClick = onDeletePage).padding(6.dp)
                    )
                }
            }
            if (pageIndex == 0) {
                NothingClockWidget(Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    NothingAnalogClockWidget()
                    NothingBatteryWidget()
                }
            } else {
                Text(
                    "PAGE 0${pageIndex + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            pageApps.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { app ->
                        FluidAppIcon(
                            app = app,
                            repository = repository,
                            showLabel = settings.showHomeLabels,
                            monochrome = settings.monochromeIcons,
                            iconSizeDp = settings.iconSizeDp,
                            onClick = { if (!isEditMode) repository.launchApp(app) }
                        )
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
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
