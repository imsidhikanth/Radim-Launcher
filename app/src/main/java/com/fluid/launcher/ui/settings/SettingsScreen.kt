package com.fluid.launcher.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fluid.launcher.data.LauncherPreferences
import com.fluid.launcher.data.LauncherSettings
import com.fluid.launcher.ui.theme.NothingColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    preferences: LauncherPreferences,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onClearCache: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            SectionHeader("APPEARANCE")
            SettingsCard {
                ToggleSetting(
                    title = "Dark Mode (Nothing OLED)",
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ToggleSetting(
                    title = "Monochrome Circular Icons",
                    checked = settings.monochromeIcons,
                    onCheckedChange = { scope.launch { preferences.toggleMonochrome(it) } }
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("HOME & GRID")
            SettingsCard {
                SliderSetting(
                    title = "Icon Size",
                    value = settings.iconSizeDp.toFloat(),
                    range = 40f..76f,
                    valueLabel = "${settings.iconSizeDp}dp",
                    onValueChange = { scope.launch { preferences.updateIconSize(it.toInt()) } }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ChoiceSetting(
                    title = "Icon Corner Radius",
                    options = listOf(0 to "Sharp", 16 to "Squircle", 999 to "Circle"),
                    selected = settings.iconCornerRadiusDp,
                    onSelect = { scope.launch { preferences.setIconCornerRadius(it) } }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ChoiceSetting(
                    title = "Grid Columns",
                    options = listOf(4 to "4", 5 to "5"),
                    selected = settings.gridColumns,
                    onSelect = { scope.launch { preferences.setGridColumns(it) } }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ChoiceSetting(
                    title = "Grid Rows",
                    options = listOf(5 to "5", 6 to "6"),
                    selected = settings.gridRows,
                    onSelect = { scope.launch { preferences.setGridRows(it) } }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ToggleSetting(
                    title = "Show Home Screen Labels",
                    checked = settings.showHomeLabels,
                    onCheckedChange = { scope.launch { preferences.toggleHomeLabels(it) } }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ToggleSetting(
                    title = "Show App Library Labels",
                    checked = settings.showDrawerLabels,
                    onCheckedChange = { scope.launch { preferences.toggleDrawerLabels(it) } }
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("SYSTEM SETTINGS")
            SettingsCard {
                ActionSetting(
                    title = "Accessibility Settings",
                    subtitle = "Enable Radim's optional screen-lock gesture",
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                ActionSetting(
                    title = "Battery Optimization",
                    subtitle = "Manage background battery restrictions",
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("PERFORMANCE")
            SettingsCard {
                ActionSetting(
                    title = "Clear Icon Cache",
                    subtitle = "Reload cached app icons",
                    onClick = onClearCache
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun ToggleSetting(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = NothingColors.Red,
                checkedThumbColor = NothingColors.White
            )
        )
    }
}

@Composable
private fun SliderSetting(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(valueLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NothingColors.Red,
                activeTrackColor = NothingColors.Red
            )
        )
    }
}

@Composable
private fun ChoiceSetting(
    title: String,
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (value, label) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(label) }
                )
            }
        }
    }
}

@Composable
private fun ActionSetting(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
