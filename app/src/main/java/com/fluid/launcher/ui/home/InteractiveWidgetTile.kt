package com.fluid.launcher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluid.launcher.data.NothingWidgetAction
import com.fluid.launcher.data.ResolvedAppTarget
import com.fluid.launcher.data.WidgetActionResolver
import com.fluid.launcher.ui.theme.NothingColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InteractiveWidgetTile(
    action: NothingWidgetAction,
    resolver: WidgetActionResolver,
    modifier: Modifier = Modifier
) {
    var boundTarget by remember(action.id) { mutableStateOf<ResolvedAppTarget?>(null) }
    var showMissingDialog by remember { mutableStateOf(false) }
    var chooserCandidates by remember { mutableStateOf<List<ResolvedAppTarget>?>(null) }
    var launchFailed by remember { mutableStateOf(false) }

    fun resolve(forceChooser: Boolean) {
        if (!forceChooser && boundTarget != null) {
            launchFailed = !resolver.launchTarget(boundTarget!!)
            showMissingDialog = launchFailed
            return
        }
        val matches = resolver.findMatchingApps(action)
        when (matches.size) {
            0 -> showMissingDialog = true
            1 -> {
                boundTarget = matches.single()
                launchFailed = !resolver.launchTarget(matches.single())
                showMissingDialog = launchFailed
            }
            else -> chooserCandidates = matches
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(NothingColors.Red)
            .combinedClickable(
                onClick = { resolve(forceChooser = false) },
                onLongClick = { resolve(forceChooser = true) }
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(Color.White))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    action.title.uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Text(
                    boundTarget?.label ?: "Tap to link · Hold to change",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }

    if (showMissingDialog) {
        AlertDialog(
            onDismissRequest = { showMissingDialog = false },
            containerColor = Color(0xFF0D0D0D),
            title = {
                Text(
                    if (launchFailed) "${action.title} unavailable" else "${action.title} not found",
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Text(
                    if (launchFailed) "The selected app could not be opened. You can hold the tile to choose another app."
                    else action.missingMessage,
                    color = Color(0xFFB1B3B3)
                )
            },
            confirmButton = {
                TextButton(onClick = { showMissingDialog = false }) {
                    Text("OK", color = NothingColors.Red)
                }
            }
        )
    }

    chooserCandidates?.let { candidates ->
        AlertDialog(
            onDismissRequest = { chooserCandidates = null },
            containerColor = Color(0xFF0D0D0D),
            title = {
                Text("Choose ${action.title} app", color = Color.White, fontFamily = FontFamily.Monospace)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    candidates.forEach { target ->
                        TextButton(
                            onClick = {
                                boundTarget = target
                                chooserCandidates = null
                                launchFailed = !resolver.launchTarget(target)
                                showMissingDialog = launchFailed
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(target.label, color = Color.White, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { chooserCandidates = null }) {
                    Text("CANCEL", color = NothingColors.Red)
                }
            }
        )
    }
}
