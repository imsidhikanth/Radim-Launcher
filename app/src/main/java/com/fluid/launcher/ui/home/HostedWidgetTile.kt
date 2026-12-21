package com.fluid.launcher.ui.home

import android.appwidget.AppWidgetManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.fluid.launcher.data.WidgetSlot
import com.fluid.launcher.widgets.RadimWidgetHost

@Composable
fun HostedWidgetTile(
    slot: WidgetSlot,
    widgetId: Int,
    host: RadimWidgetHost,
    onAddWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val provider = remember(widgetId) {
        widgetId.takeIf { it != AppWidgetManager.INVALID_APPWIDGET_ID }
            ?.let(manager::getAppWidgetInfo)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
    ) {
        if (provider == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onAddWidget)
                    .padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    slot.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "TAP TO ADD WIDGET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            AndroidView(
                factory = { viewContext ->
                    host.createView(viewContext, widgetId, provider).apply {
                        setAppWidget(widgetId, provider)
                        host.updateSize(this, 160, 160)
                    }
                },
                modifier = Modifier.fillMaxSize().padding(4.dp),
                update = { view -> view.setAppWidget(widgetId, provider) }
            )
        }
    }
}
