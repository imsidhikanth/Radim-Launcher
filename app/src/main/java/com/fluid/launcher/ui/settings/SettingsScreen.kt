package com.fluid.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fluid.launcher.data.LauncherPreferences
import com.fluid.launcher.data.LauncherSettings
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    preferences: LauncherPreferences,
    onClearCache: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("BACK", color = MaterialTheme.colorScheme.primary)
            }
            Text("SETTINGS", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(24.dp))
        SettingToggle(
            title = "Home screen labels",
            checked = settings.showHomeLabels,
            onCheckedChange = { value -> scope.launch { preferences.setShowHomeLabels(value) } }
        )
        SettingToggle(
            title = "Monochrome icons",
            checked = settings.monochromeIcons,
            onCheckedChange = { value -> scope.launch { preferences.setMonochromeIcons(value) } }
        )
        Spacer(Modifier.height(24.dp))
        Text("ICON SIZE · ${settings.iconSizeDp} DP", style = MaterialTheme.typography.labelSmall)
        Slider(
            value = settings.iconSizeDp.toFloat(),
            onValueChange = { value ->
                scope.launch { preferences.setIconSize(value.toInt()) }
            },
            valueRange = 40f..80f
        )
        TextButton(onClick = onClearCache) {
            Text("CLEAR ICON CACHE", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SettingToggle(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
