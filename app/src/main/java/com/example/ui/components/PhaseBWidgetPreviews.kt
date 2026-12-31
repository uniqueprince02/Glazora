package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.util.DeviceTelemetryHelper
import java.util.Locale

@Composable
fun BatteryDotsPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val bat = remember { DeviceTelemetryHelper.readBattery(context) }
    val activeColor = if (bat.isCharging) GlassEmerald else accent

    if (variant == 0) {
        // Dot Matrix (12 LED dots)
        val totalDots = 12
        val lit = ((bat.percent / 100f) * totalDots).toInt().coerceIn(if (bat.percent > 0) 1 else 0, totalDots)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (bat.isCharging) "CHARGING · ${bat.sourceLabel}" else "BATTERY DOTS",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 0.6.sp,
                    color = activeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${bat.percent}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GlassWhite
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in 0 until totalDots) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (i < lit) activeColor else GlassWhite.copy(alpha = 0.16f))
                    )
                }
            }
        }
    } else {
        // Volt Bars (5 vertical bars + temp)
        val bars = 5
        val litBars = ((bat.percent / 100f) * bars).toInt().coerceIn(if (bat.percent > 0) 1 else 0, bars)
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("VOLT BARS", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = activeColor)
                Text("${bat.percent}%", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GlassWhite)
                Text(
                    text = "${String.format(Locale.US, "%.1f", bat.tempCelsius)}°C · ${bat.sourceLabel}",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 8.sp,
                    color = GlassWhite.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(52.dp)
            ) {
                for (i in 0 until bars) {
                    val hFrac = 0.36f + i * 0.16f
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .fillMaxHeight(hFrac)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i < litBars) activeColor else GlassWhite.copy(alpha = 0.16f))
                    )
                }
            }
        }
    }
}

@Composable
fun MemoryRamPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val mem = remember { DeviceTelemetryHelper.readMemory(context) }
    val pct = (mem.usedFraction * 100).toInt()
    val usedStr = String.format(Locale.US, "%.1f", mem.usedGb)
    val totalStr = String.format(Locale.US, "%.0f GB", mem.totalGb)
    val freeStr = String.format(Locale.US, "%.1f GB free", mem.freeGb)

    if (variant == 0) {
        RingMetricPreview(label = "RAM", value = "$pct%", sub = "$usedStr/$totalStr", fraction = mem.usedFraction, accent = accent)
    } else {
        BarMetricPreview(label = "MEMORY", value = "$usedStr / $totalStr", sub = freeStr, fraction = mem.usedFraction, accent = accent)
    }
}

@Composable
fun StorageWidgetPreview(variant: Int, accent: Color) {
    val disk = remember { DeviceTelemetryHelper.readStorage() }
    val pct = (disk.usedFraction * 100).toInt()
    val freeStr = String.format(Locale.US, "%.0f GB free", disk.freeGb)
    val usedTotal = String.format(Locale.US, "%.0f/%.0f GB", disk.usedGb, disk.totalGb)

    if (variant == 0) {
        RingMetricPreview(label = "DISK", value = "$pct%", sub = freeStr, fraction = disk.usedFraction, accent = accent)
    } else {
        BarMetricPreview(label = "STORAGE", value = usedTotal, sub = freeStr, fraction = disk.usedFraction, accent = accent)
    }
}

@Composable
fun UptimeWidgetPreview(variant: Int, accent: Color) {
    val up = remember { DeviceTelemetryHelper.readUptime() }
    val mainStr = if (up.days > 0) "${up.days}d ${up.hours}h" else "${up.hours}h ${up.minutes}m"

    if (variant == 0) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            Column {
                Text("UPTIME", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
                Text(mainStr, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GlassWhite)
                Text("Since last boot", fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.65f))
            }
        }
    } else {
        RingMetricPreview(
            label = "AWAKE",
            value = mainStr,
            sub = "${up.awakePercent}% active",
            fraction = up.awakePercent / 100f,
            accent = accent
        )
    }
}

@Composable
fun ScreenTimePreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val st = remember { DeviceTelemetryHelper.readScreenTime(context) }

    if (!st.hasPermission) {
        TapToAllowPreview(title = "SCREEN TIME", subtitle = "Tap to allow usage access", accent = accent)
        return
    }
    if (variant == 0) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("SCREEN TIME", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = DeviceTelemetryHelper.formatDuration(st.totalMillis),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = GlassWhite
            )
            Text("Today total", fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.7f))
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TOP APPS", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
                Text(DeviceTelemetryHelper.formatDuration(st.totalMillis), fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = GlassWhite)
            }
            val apps = st.topApps
            if (apps.isEmpty()) {
                Text("No usage recorded yet today", fontFamily = PlusJakartaFontFamily, fontSize = 9.sp, color = GlassWhite.copy(alpha = 0.65f))
            } else {
                val maxMs = apps.maxOf { it.millis }.coerceAtLeast(1L)
                apps.forEach { entry ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(entry.label, fontFamily = PlusJakartaFontFamily, fontSize = 8.5.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(DeviceTelemetryHelper.formatDuration(entry.millis), fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.78f))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(GlassWhite.copy(alpha = 0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((entry.millis.toFloat() / maxMs.toFloat()).coerceIn(0.06f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(accent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepCounterPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val steps = remember { DeviceTelemetryHelper.readStepsToday(context) }

    if (!steps.hasPermission) {
        TapToAllowPreview(title = "STEP COUNTER", subtitle = "Tap to allow activity", accent = accent)
        return
    }
    if (!steps.hasSensor) {
        TapToAllowPreview(title = "STEP COUNTER", subtitle = "No step sensor on device", accent = accent)
        return
    }
    val frac = (steps.todaySteps.toFloat() / steps.dailyGoal.toFloat()).coerceIn(0f, 1f)
    if (variant == 0) {
        RingMetricPreview(
            label = "STEPS",
            value = steps.todaySteps.toString(),
            sub = "Goal ${steps.dailyGoal}",
            fraction = frac,
            accent = accent
        )
    } else {
        BarMetricPreview(
            label = "STEPS TODAY",
            value = "${steps.todaySteps}",
            sub = "${(steps.dailyGoal - steps.todaySteps).coerceAtLeast(0)} left",
            fraction = frac,
            accent = accent
        )
    }
}

@Composable
private fun RingMetricPreview(label: String, value: String, sub: String, fraction: Float, accent: Color) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(64.dp)) {
            val stroke = 7.dp.toPx()
            drawArc(
                color = GlassWhite.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = (fraction.coerceIn(0f, 1f) * 360f).coerceAtLeast(6f),
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GlassWhite)
            Text(label, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 7.sp, color = accent)
        }
        Text(
            text = sub,
            fontFamily = PlusJakartaFontFamily,
            fontSize = 7.sp,
            color = GlassWhite.copy(alpha = 0.65f),
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun BarMetricPreview(label: String, value: String, sub: String, fraction: Float, accent: Color) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GlassWhite)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(GlassWhite.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
        }
        Text(sub, fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.72f))
    }
}

@Composable
private fun TapToAllowPreview(title: String, subtitle: String, accent: Color) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (title.contains("STEP")) Icons.Rounded.DirectionsWalk else Icons.Rounded.Lock,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
        Text(subtitle, fontFamily = PlusJakartaFontFamily, fontSize = 8.5.sp, color = GlassWhite.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
