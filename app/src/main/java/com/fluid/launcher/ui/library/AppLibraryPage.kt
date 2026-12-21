package com.fluid.launcher.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository
import com.fluid.launcher.ui.home.FluidAppIcon

@Composable
fun AppLibraryPage(
    apps: List<AppInfo>,
    repository: AppRepository,
    monochrome: Boolean,
    showLabels: Boolean,
    iconCornerRadiusDp: Int
) {
    var query by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf<String?>(null) }

    val categories = remember(apps, query) {
        groupIntoCategories(repository.fuzzySearch(apps, query))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("APP LIBRARY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BasicTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        expandedCategory = null
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        if (expandedCategory != null) {
            val categoryApps = categories[expandedCategory].orEmpty()
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expandedCategory = null }.padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(expandedCategory!!.uppercase(), style = MaterialTheme.typography.titleLarge)
                Text("CLOSE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoryApps, key = { it.packageName }) { app ->
                    FluidAppIcon(
                        app,
                        repository,
                        showLabels,
                        monochrome,
                        50.dp,
                        { repository.launchApp(app) },
                        iconCornerRadiusDp = iconCornerRadiusDp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(categories.entries.toList(), key = { it.key }) { (name, itemsInCat) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                                .clickable { expandedCategory = name }
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (rowIndex in 0..1) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for (columnIndex in 0..1) {
                                            val index = rowIndex * 2 + columnIndex
                                            val app = itemsInCat.getOrNull(index)
                                            Box(
                                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (app != null) {
                                                    FluidAppIcon(
                                                        app,
                                                        repository,
                                                        false,
                                                        monochrome,
                                                        44.dp,
                                                        { repository.launchApp(app) },
                                                        iconCornerRadiusDp = iconCornerRadiusDp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(name.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun groupIntoCategories(apps: List<AppInfo>): Map<String, List<AppInfo>> {
    val categories = linkedMapOf(
        "Social" to mutableListOf<AppInfo>(),
        "Media" to mutableListOf(),
        "Tools" to mutableListOf(),
        "Other" to mutableListOf()
    )
    for (app in apps) {
        val key = app.sortKey
        when {
            listOf("whats", "insta", "tele", "snap", "discord", "x ").any(key::contains) ->
                categories.getValue("Social").add(app)
            listOf("you", "spot", "cam", "gal", "music", "netflix").any(key::contains) ->
                categories.getValue("Media").add(app)
            listOf("calc", "clock", "set", "file", "note", "chrome").any(key::contains) ->
                categories.getValue("Tools").add(app)
            else -> categories.getValue("Other").add(app)
        }
    }
    return categories.filterValues { it.isNotEmpty() }
}
