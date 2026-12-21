package com.fluid.launcher.ui.home

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import com.fluid.launcher.data.WidgetSlot
import com.fluid.launcher.ui.theme.NothingColors
import com.fluid.launcher.widgets.RadimWidgetHost
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun RadimHomeDashboard(
    widgetHost: RadimWidgetHost,
    weatherWidgetId: Int,
    musicWidgetId: Int,
    isDarkTheme: Boolean,
    onExpandNotifications: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockScreen: () -> Unit,
    onAddWidget: (WidgetSlot) -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val dateLabel = remember(now) {
        SimpleDateFormat("EEEE // dd MMM", Locale.getDefault()).format(Date(now)).uppercase()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(34.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(NothingColors.Red))
            Spacer(Modifier.width(9.dp))
            Text(
                dateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onExpandNotifications, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Outlined.Tune,
                    contentDescription = "Open quick settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onToggleTheme, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Open Radim settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        DotMatrixClockPanel(
            timeMillis = now,
            onLockScreen = onLockScreen,
            modifier = Modifier.fillMaxWidth().height(166.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HostedWidgetTile(
                slot = WidgetSlot.MUSIC,
                widgetId = musicWidgetId,
                host = widgetHost,
                onAddWidget = { onAddWidget(WidgetSlot.MUSIC) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            AnalogClockTile(
                timeMillis = now,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HostedWidgetTile(
                slot = WidgetSlot.WEATHER,
                widgetId = weatherWidgetId,
                host = widgetHost,
                onAddWidget = { onAddWidget(WidgetSlot.WEATHER) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            BatteryStatusTile(
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Text(
            "DOUBLE TAP CLOCK TO LOCK  ·  SWIPE LEFT FOR APP LIBRARY",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun DotMatrixClockPanel(
    timeMillis: Long,
    onLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val time = remember(timeMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeMillis))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .pointerInput(onLockScreen) {
                detectTapGestures(onDoubleTap = { onLockScreen() })
            }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "LOCAL TIME",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "24H  /  DOT MATRIX",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
        DotMatrixTime(time, Modifier.fillMaxWidth().weight(1f))
    }
}

@Composable
private fun DotMatrixTime(time: String, modifier: Modifier = Modifier) {
    val rowsByCharacter = remember {
        mapOf(
            '0' to listOf("111", "101", "101", "101", "111"),
            '1' to listOf("010", "110", "010", "010", "111"),
            '2' to listOf("111", "001", "111", "100", "111"),
            '3' to listOf("111", "001", "111", "001", "111"),
            '4' to listOf("101", "101", "111", "001", "001"),
            '5' to listOf("111", "100", "111", "001", "111"),
            '6' to listOf("111", "100", "111", "101", "111"),
            '7' to listOf("111", "001", "010", "010", "010"),
            '8' to listOf("111", "101", "111", "101", "111"),
            '9' to listOf("111", "101", "111", "001", "111"),
            ':' to listOf("000", "010", "000", "010", "000")
        )
    }
    val activeColor = MaterialTheme.colorScheme.onSurface

    Canvas(modifier) {
        val columns = time.length * 4 - 1
        val cell = min(size.width / (columns + 2f), size.height / 7f)
        val radius = cell * 0.28f
        val totalWidth = (columns - 1) * cell
        val totalHeight = 4 * cell
        val startX = (size.width - totalWidth) / 2f
        val startY = (size.height - totalHeight) / 2f

        time.forEachIndexed { characterIndex, character ->
            val pattern = rowsByCharacter[character] ?: return@forEachIndexed
            pattern.forEachIndexed { rowIndex, row ->
                row.forEachIndexed { columnIndex, pixel ->
                    val center = Offset(
                        x = startX + (characterIndex * 4 + columnIndex) * cell,
                        y = startY + rowIndex * cell
                    )
                    drawCircle(
                        color = if (pixel == '1') activeColor
                        else activeColor.copy(alpha = 0.09f),
                        radius = radius,
                        center = center
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalogClockTile(timeMillis: Long, modifier: Modifier = Modifier) {
    val calendar = remember(timeMillis) {
        Calendar.getInstance().apply { timeInMillis = timeMillis }
    }
    val onSurface = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "ANALOG",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(Modifier.size(6.dp).clip(CircleShape).background(NothingColors.Red))
        }
        Canvas(Modifier.sizeIn(maxWidth = 100.dp, maxHeight = 100.dp).fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            repeat(12) { index ->
                val angle = Math.toRadians((index * 30 - 90).toDouble())
                drawCircle(
                    color = if (index % 3 == 0) NothingColors.Red else onSurface.copy(alpha = 0.48f),
                    radius = if (index % 3 == 0) 3.2f else 2f,
                    center = Offset(
                        center.x + (radius - 5f) * cos(angle).toFloat(),
                        center.y + (radius - 5f) * sin(angle).toFloat()
                    )
                )
            }
            val hour = Math.toRadians(
                ((calendar.get(Calendar.HOUR) * 30 + calendar.get(Calendar.MINUTE) * 0.5) - 90)
            )
            val minute = Math.toRadians((calendar.get(Calendar.MINUTE) * 6 - 90).toDouble())
            drawLine(
                onSurface,
                center,
                pointOnClock(center, radius * 0.48f, hour),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                onSurface,
                center,
                pointOnClock(center, radius * 0.72f, minute),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawCircle(NothingColors.Red, radius = 4f, center = center)
        }
        Text(
            "GLYPH DIAL",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun BatteryStatusTile(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var percent by remember { mutableIntStateOf(readBatteryPercent(context)) }
    LaunchedEffect(context) {
        while (true) {
            percent = readBatteryPercent(context)
            delay(60_000L)
        }
    }
    val valueColor = if (percent <= 20) NothingColors.Red else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "POWER",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "NOW",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
        Text(
            "$percent%",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
            color = valueColor
        )
        BatteryMeter(percent = percent, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun BatteryMeter(percent: Int, modifier: Modifier = Modifier) {
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val fillColor = if (percent <= 20) NothingColors.Red else MaterialTheme.colorScheme.onSurface
    Canvas(modifier.height(5.dp)) {
        val radius = size.height / 2f
        drawLine(
            trackColor,
            Offset(radius, size.height / 2f),
            Offset(size.width - radius, size.height / 2f),
            strokeWidth = size.height,
            cap = StrokeCap.Round
        )
        if (percent > 0) {
            val endX = radius + (size.width - 2f * radius) * (percent.coerceIn(0, 100) / 100f)
            drawLine(
                fillColor,
                Offset(radius, size.height / 2f),
                Offset(endX, size.height / 2f),
                strokeWidth = size.height,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun pointOnClock(center: Offset, radius: Float, angle: Double) = Offset(
    center.x + radius * cos(angle).toFloat(),
    center.y + radius * sin(angle).toFloat()
)

private fun readBatteryPercent(context: Context): Int {
    val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 0
}
