package com.fluid.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.ui.theme.NothingColors

@Composable
fun AppLibrary(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    onToggleMonochrome: (Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matchingApps = remember(apps, query) { repository.fuzzySearch(apps, query) }
    val categories = remember(matchingApps, query) {
        if (query.isBlank()) {
            matchingApps.groupBy(AppInfo::category).toSortedMap().toList()
        } else {
            emptyList()
        }
    }
    var openedCategory by remember { mutableStateOf<Pair<String, List<AppInfo>>?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "APP LIBRARY",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${apps.size} APPS  /  CATEGORIZED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { onToggleMonochrome(!settings.monochromeIcons) }) {
                Text(
                    if (settings.monochromeIcons) "B/W" else "CLR",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search apps") },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null)
            },
            shape = RoundedCornerShape(16.dp)
        )

        if (query.isBlank()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories, key = { it.first }) { (category, categoryApps) ->
                    CategoryCard(
                        category = category,
                        apps = categoryApps,
                        settings = settings,
                        repository = repository,
                        onOpen = { openedCategory = category to categoryApps }
                    )
                }
            }
        } else {
            if (matchingApps.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "NO MATCHING APPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchingApps, key = AppInfo::packageName) { app ->
                        FluidAppIcon(
                            app = app,
                            repository = repository,
                            showLabel = true,
                            monochrome = settings.monochromeIcons,
                            iconSizeDp = settings.iconSizeDp.dp.coerceAtMost(54.dp),
                            onClick = { repository.launchApp(app) },
                            iconCornerRadiusDp = settings.iconCornerRadiusDp
                        )
                    }
                }
            }
        }
    }

    openedCategory?.let { (category, categoryApps) ->
        AlertDialog(
            onDismissRequest = { openedCategory = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    category.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryApps.chunked(4).forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowApps.forEach { app ->
                                FluidAppIcon(
                                    app = app,
                                    repository = repository,
                                    showLabel = true,
                                    monochrome = settings.monochromeIcons,
                                    iconSizeDp = settings.iconSizeDp.dp.coerceAtMost(52.dp),
                                    onClick = { repository.launchApp(app) },
                                    modifier = Modifier.weight(1f),
                                    iconCornerRadiusDp = settings.iconCornerRadiusDp
                                )
                            }
                            repeat(4 - rowApps.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { openedCategory = null }) {
                    Text("DONE", color = NothingColors.Red)
                }
            }
        )
    }
}

@Composable
private fun CategoryCard(
    category: String,
    apps: List<AppInfo>,
    settings: LauncherSettings,
    repository: AppRepository,
    onOpen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${apps.size} APPS",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpen, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Outlined.FolderOpen,
                    contentDescription = "Open $category",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        apps.take(4).chunked(2).forEach { rowApps ->
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowApps.forEach { app ->
                    FluidAppIcon(
                        app = app,
                        repository = repository,
                        showLabel = true,
                        monochrome = settings.monochromeIcons,
                        iconSizeDp = 34.dp,
                        onClick = { repository.launchApp(app) },
                        modifier = Modifier.weight(1f),
                        iconCornerRadiusDp = settings.iconCornerRadiusDp
                    )
                }
                repeat(2 - rowApps.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
