package com.fluid.launcher.ui.widgets

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fluid.launcher.data.NothingWidgetAction
import com.fluid.launcher.data.WidgetActionResolver
import com.fluid.launcher.ui.home.InteractiveWidgetTile
import com.fluid.launcher.ui.theme.NothingColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.sin

enum class NothingWidgetId(val title: String, val tag: String) {
    DOT_CLOCK_STACK("Dot Clock Stack", "2x2"),
    RED_REC_PILL("Screen Recorder", "2x1"),
    WORLD_CLOCK_DUAL("Dual World Clock", "2x1"),
    WEATHER_RED_DIAL("Weather Demo", "1x1"),
    PEDOMETER_DOTS("Step Demo", "2x2"),
    BATTERY_SPLIT_PILL("Battery Split", "2x1"),
    QUICK_TOGGLES_ROW("Quick Settings", "4x1"),
    ANALOG_RED_DIAL("Analog Dial", "1x1"),
    CALENDAR_BLOCK("Calendar Date", "1x1"),
    NOTE_CARD("Launcher Note", "2x1")
}

private val defaultNothingWall = NothingWidgetId.entries.toList()

@Composable
fun NothingWidgetWall(
    selectedIds: List<NothingWidgetId> = defaultNothingWall,
    onExpandNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val actionResolver = remember(context) { WidgetActionResolver(context) }
    var batteryPct by remember { mutableIntStateOf(readWallBatteryLevel(context)) }

    LaunchedEffect(context) {
        while (true) {
            batteryPct = readWallBatteryLevel(context)
            delay(60_000L)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (NothingWidgetId.DOT_CLOCK_STACK in selectedIds) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DotClockStackCard(Modifier.weight(1f).height(152.dp))
                Column(
                    Modifier.weight(1.35f).height(152.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InteractiveWidgetTile(
                        action = NothingWidgetAction.RECORDER,
                        resolver = actionResolver,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                    DualWorldClockCard(Modifier.fillMaxWidth().weight(1f))
                }
            }
        }

        if (NothingWidgetId.QUICK_TOGGLES_ROW in selectedIds) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSettingTile(Icons.Outlined.Wifi, "WI-FI", onExpandNotifications, Modifier.weight(1f))
                QuickSettingTile(Icons.Outlined.Bluetooth, "BLUETOOTH", onExpandNotifications, Modifier.weight(1f))
                QuickSettingTile(Icons.Outlined.FlashlightOn, "TORCH", onExpandNotifications, Modifier.weight(1f))
                QuickSettingTile(Icons.Outlined.DoNotDisturbOn, "DND", onExpandNotifications, Modifier.weight(1f), accent = true)
            }
        }

        val dialCount = listOf(
            NothingWidgetId.WEATHER_RED_DIAL,
            NothingWidgetId.ANALOG_RED_DIAL,
            NothingWidgetId.CALENDAR_BLOCK
        ).count { it in selectedIds }
        if (dialCount > 0) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (NothingWidgetId.WEATHER_RED_DIAL in selectedIds) {
                    InteractiveWidgetTile(
                        action = NothingWidgetAction.WEATHER,
                        resolver = actionResolver,
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                    )
                }
                if (NothingWidgetId.ANALOG_RED_DIAL in selectedIds) {
                    NothingAnalogDialCard(Modifier.weight(1f).aspectRatio(1f))
                }
                if (NothingWidgetId.CALENDAR_BLOCK in selectedIds) {
                    CalendarDateCard(Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }

        if (NothingWidgetId.PEDOMETER_DOTS in selectedIds ||
            NothingWidgetId.BATTERY_SPLIT_PILL in selectedIds
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (NothingWidgetId.PEDOMETER_DOTS in selectedIds) {
                    InteractiveWidgetTile(
                        action = NothingWidgetAction.STEPS,
                        resolver = actionResolver,
                        modifier = Modifier.weight(1.15f).height(112.dp)
                    )
                }
                if (NothingWidgetId.BATTERY_SPLIT_PILL in selectedIds) {
                    BatterySplitCard(batteryPct, Modifier.weight(1f).height(112.dp))
                }
            }
        }

        if (NothingWidgetId.NOTE_CARD in selectedIds) {
            NoteCard(
                note = "RADIM LAUNCHER // WIDGET PREVIEW",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DotClockStackCard(modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val hour = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(Date(now)) }
    val minute = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(Date(now)) }
    Column(
        modifier.clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF1B1C1D))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(hour, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 44.sp, color = Color.White)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(minute, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 44.sp, color = NothingColors.Red)
            Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.7f)))
        }
    }
}

@Composable
private fun ScreenRecorderTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(999.dp))
            .background(NothingColors.Red)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("SCREEN REC", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        Box(Modifier.size(9.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
private fun DualWorldClockCard(modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(30_000L)
        }
    }
    val dubaiTime = remember(now) { formatZoneTime(now, "Asia/Dubai") }
    val londonTime = remember(now) { formatZoneTime(now, "Europe/London") }
    Row(
        modifier.clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1B1C1D))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        CityTime("DXB", dubaiTime)
        Box(Modifier.width(1.dp).height(28.dp).background(Color.White.copy(alpha = 0.14f)))
        CityTime("LDN", londonTime, Alignment.End)
    }
}

@Composable
private fun RowScope.CityTime(city: String, time: String, alignment: Alignment.Horizontal = Alignment.Start) {
    Column(Modifier.weight(1f), horizontalAlignment = alignment) {
        Text(city, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF8A8A8E))
        Text(time, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
    }
}

@Composable
private fun QuickSettingTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    Column(
        modifier = modifier.aspectRatio(1f)
            .clip(CircleShape)
            .background(if (accent) NothingColors.Red else Color(0xFF1B1C1D))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DemoWeatherDial(modifier: Modifier = Modifier) {
    Column(
        modifier.clip(CircleShape).background(NothingColors.Red),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("DEMO", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color.White.copy(alpha = 0.85f))
        Text("--°", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Color.White)
    }
}

@Composable
private fun NothingAnalogDialCard(modifier: Modifier = Modifier) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            calendar = Calendar.getInstance()
            delay(30_000L)
        }
    }
    Box(modifier.clip(CircleShape).background(Color(0xFF1B1C1D)).padding(12.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            for (index in 0 until 12) {
                val angle = Math.toRadians((index * 30 - 90).toDouble())
                val point = Offset(
                    center.x + (radius - 6f) * cos(angle).toFloat(),
                    center.y + (radius - 6f) * sin(angle).toFloat()
                )
                drawCircle(if (index == 0) NothingColors.Red else Color.White.copy(alpha = 0.45f), 3f, point)
            }
            val hour = Math.toRadians(
                ((calendar.get(Calendar.HOUR) * 30 + calendar.get(Calendar.MINUTE) * 0.5) - 90)
            )
            val minute = Math.toRadians((calendar.get(Calendar.MINUTE) * 6 - 90).toDouble())
            drawLine(Color.White, center, pointAt(center, radius * 0.48f, hour), 7f, cap = StrokeCap.Round)
            drawLine(NothingColors.Red, center, pointAt(center, radius * 0.76f, minute), 4f, cap = StrokeCap.Round)
            drawCircle(Color.White, 5f, center)
        }
    }
}

@Composable
private fun CalendarDateCard(modifier: Modifier = Modifier) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L)
        }
    }
    val date = remember(now) { Date(now) }
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(Color.White).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(SimpleDateFormat("MMM", Locale.getDefault()).format(date).uppercase(), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = NothingColors.Red, fontWeight = FontWeight.Bold)
        Text(SimpleDateFormat("dd", Locale.getDefault()).format(date), fontFamily = FontFamily.Monospace, fontSize = 36.sp, color = Color.Black, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StepDemoCard(modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(Color(0xFF1B1C1D)).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("STEP COUNT DEMO", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Color(0xFF8A8A8E))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(10) { index ->
                Box(
                    Modifier.size(7.dp).clip(CircleShape)
                        .background(if (index < 6) Color.White else Color.White.copy(alpha = 0.2f))
                )
            }
        }
        Text("CONNECT A HEALTH APP", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.White)
    }
}

@Composable
private fun BatterySplitCard(percent: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(24.dp)).background(Color(0xFF1B1C1D)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("BAT", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = Color(0xFF8A8A8E))
            Text("$percent%", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = if (percent <= 20) NothingColors.Red else Color.White)
        }
        Box(
            Modifier.width(18.dp).height(64.dp).clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier.fillMaxWidth()
                    .fillMaxHeight((percent / 100f).coerceIn(0.08f, 1f))
                    .background(if (percent <= 20) NothingColors.Red else Color.White)
            )
        }
    }
}

@Composable
private fun NoteCard(note: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF1B1C1D))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(NothingColors.Red))
        Spacer(Modifier.width(10.dp))
        Text(note, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun pointAt(center: Offset, radius: Float, angle: Double) = Offset(
    center.x + radius * cos(angle).toFloat(),
    center.y + radius * sin(angle).toFloat()
)

private fun formatZoneTime(timeMillis: Long, zoneId: String): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone(zoneId)
    }.format(Date(timeMillis))

private fun readWallBatteryLevel(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else 100
}
