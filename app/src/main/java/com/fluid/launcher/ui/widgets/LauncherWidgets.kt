package com.fluid.launcher.ui.widgets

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fluid.launcher.ui.theme.NothingColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NothingClockWidget(modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)) }
    val dateText = remember(now) {
        SimpleDateFormat("EEE // dd MMM", Locale.getDefault()).format(Date(now)).uppercase()
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(NothingColors.Red))
            Spacer(Modifier.width(8.dp))
            Text(dateText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        Text(timeText, style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun NothingBatteryWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var batteryPct by remember { mutableIntStateOf(readBatteryLevel(context)) }
    LaunchedEffect(context) {
        while (true) {
            batteryPct = readBatteryLevel(context)
            delay(60_000L)
        }
    }
    val ringColor = if (batteryPct <= 20) NothingColors.Red else MaterialTheme.colorScheme.onSurface
    val trackColor = MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = (batteryPct / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round),
                size = Size(size.width, size.height)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$batteryPct%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("PWR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun NothingAnalogClockWidget(modifier: Modifier = Modifier) {
    var cal by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            cal = Calendar.getInstance()
            delay(30_000L)
        }
    }
    val handColor = MaterialTheme.colorScheme.onSurface
    val dotColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize().padding(12.dp)) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val x = center.x + (r - 6f) * cos(angle).toFloat()
                val y = center.y + (r - 6f) * sin(angle).toFloat()
                drawCircle(
                    color = if (i % 3 == 0) NothingColors.Red else dotColor,
                    radius = if (i % 3 == 0) 4.5f else 2.5f,
                    center = Offset(x, y)
                )
            }
            val hourAngle = Math.toRadians(
                ((cal.get(Calendar.HOUR) * 30 + cal.get(Calendar.MINUTE) * 0.5) - 90)
            )
            val minAngle = Math.toRadians((cal.get(Calendar.MINUTE) * 6 - 90).toDouble())
            drawLine(
                handColor,
                center,
                Offset(center.x + (r * 0.5f) * cos(hourAngle).toFloat(), center.y + (r * 0.5f) * sin(hourAngle).toFloat()),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawLine(
                handColor,
                center,
                Offset(center.x + (r * 0.75f) * cos(minAngle).toFloat(), center.y + (r * 0.75f) * sin(minAngle).toFloat()),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawCircle(NothingColors.Red, radius = 6f, center = center)
        }
    }
}

private fun readBatteryLevel(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else 100
}
