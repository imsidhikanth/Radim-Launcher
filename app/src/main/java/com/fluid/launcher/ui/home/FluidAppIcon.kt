package com.fluid.launcher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.fluid.launcher.data.AppInfo
import com.fluid.launcher.data.AppRepository

@Composable
fun FluidAppIcon(
    app: AppInfo,
    repository: AppRepository,
    showLabel: Boolean,
    monochrome: Boolean,
    iconSizeDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(app.packageName, app.icon) {
        app.icon.toBitmap(
            width = (iconSizeDp * context.resources.displayMetrics.density).toInt().coerceAtLeast(1),
            height = (iconSizeDp * context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
        ).asImageBitmap()
    }
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = app.label,
            modifier = Modifier.size(iconSizeDp.dp),
            colorFilter = if (monochrome) {
                ColorFilter.tint(MaterialTheme.colorScheme.onSurface, BlendMode.SrcIn)
            } else {
                null
            }
        )
        if (showLabel) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
