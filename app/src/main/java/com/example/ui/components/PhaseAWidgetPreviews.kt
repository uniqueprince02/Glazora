package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetConfig
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.util.ClockCalendarHelper
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
private fun rememberNowMillis(intervalMs: Long = 15_000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalMs) {
        while (true) {
            delay(intervalMs)
            now = System.currentTimeMillis()
        }
    }
    return now
}

@Composable
fun WorldClockPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val now = rememberNowMillis(10_000L)
    val zones = config?.worldClockZones?.takeIf { it.isNotEmpty() }
        ?: listOf(TimeZone.getDefault().id, "Europe/London", "Asia/Tokyo")
    val use24h = config?.use24HourClock ?: true
    val pattern = if (use24h) "HH:mm" else "h:mm a"

    if (variant == 0) {
        // Dual Horizons (2 cities side-by-side)
        val shown = listOf(
            zones.getOrElse(0) { TimeZone.getDefault().id },
            zones.getOrElse(1) { "Europe/London" }
        )
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shown.forEachIndexed { index, zoneId ->
                val city = ClockCalendarHelper.cityLabelForZone(zoneId)
                val offset = ClockCalendarHelper.utcOffsetLabel(zoneId, now)
                val timeStr = remember(now, zoneId, pattern) {
                    SimpleDateFormat(pattern, Locale.getDefault()).apply {
                        timeZone = TimeZone.getTimeZone(zoneId)
                    }.format(Date(now))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassWhite.copy(alpha = if (index == 0) 0.12f else 0.06f))
                        .border(
                            1.dp,
                            if (index == 0) accent.copy(alpha = 0.55f) else GlassWhite.copy(alpha = 0.14f),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = city.uppercase(),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.6.sp,
                        color = if (index == 0) accent else GlassWhite.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = timeStr,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = GlassWhite,
                        maxLines = 1
                    )
                    Text(
                        text = offset,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 8.sp,
                        color = GlassWhite.copy(alpha = 0.62f),
                        maxLines = 1
                    )
                }
            }
        }
    } else {
        // Atlas Strip (3 cities stacked)
        val shown = listOf(
            zones.getOrElse(0) { TimeZone.getDefault().id },
            zones.getOrElse(1) { "Europe/London" },
            zones.getOrElse(2) { "Asia/Tokyo" }
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            shown.forEachIndexed { idx, zoneId ->
                val city = ClockCalendarHelper.cityLabelForZone(zoneId)
                val offset = ClockCalendarHelper.utcOffsetLabel(zoneId, now)
                val timeStr = remember(now, zoneId, pattern) {
                    SimpleDateFormat(pattern, Locale.getDefault()).apply {
                        timeZone = TimeZone.getTimeZone(zoneId)
                    }.format(Date(now))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (idx == 0) accent else GlassWhite.copy(alpha = 0.4f))
                        )
                        Text(
                            text = city,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = GlassWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = offset,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 8.sp,
                            color = GlassWhite.copy(alpha = 0.52f)
                        )
                    }
                    Text(
                        text = timeStr,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (idx == 0) accent else GlassWhite
                    )
                }
            }
        }
    }
}

@Composable
fun NextAlarmPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val now = rememberNowMillis(30_000L)
    val alarm = remember(now) { ClockCalendarHelper.readNextAlarm(context, now) }
    val currentTime = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)) }

    if (variant == 0) {
        // Alarm Pulse (compact readout)
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (alarm.hasAlarm) 0.24f else 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (alarm.hasAlarm) Icons.Rounded.Alarm else Icons.Rounded.AlarmOff,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = alarm.timeLabel,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GlassWhite,
                    maxLines = 1
                )
                Text(
                    text = if (alarm.hasAlarm) "${alarm.dayLabel} · ${alarm.countdownLabel}" else "Tap to set alarm",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 9.sp,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        // Wake Beacon (alarm + live clock)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NEXT ALARM",
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                color = accent
            )
            Text(
                text = alarm.timeLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = GlassWhite
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GlassWhite.copy(alpha = 0.10f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (alarm.hasAlarm) alarm.countdownLabel else "Now $currentTime · Tap to set",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 8.sp,
                    color = GlassWhite.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MonthGridPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val weekMon = config?.weekStartsOnMonday ?: true
    val now = rememberNowMillis(60_000L)
    val snapshot = remember(weekMon, now) { ClockCalendarHelper.buildMonthGrid(weekMon, now) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = snapshot.monthTitle.uppercase(),
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = accent
            )
            Text(
                text = if (variant == 1) "DAY ${snapshot.dayOfYear}/${snapshot.daysInYear}" else snapshot.year.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 8.sp,
                color = GlassWhite.copy(alpha = 0.72f)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            snapshot.weekdayHeaders.forEach { h ->
                Text(
                    text = h,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.sp,
                    color = GlassWhite.copy(alpha = 0.52f)
                )
            }
        }
        val rows = snapshot.cells.chunked(7).take(6)
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                week.forEach { cell ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(1.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) accent else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cell.dayOfMonth.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 7.5.sp,
                            color = when {
                                cell.isToday -> Color(0xFF060913)
                                !cell.isCurrentMonth -> GlassWhite.copy(alpha = 0.24f)
                                cell.isWeekend && variant == 1 -> accent.copy(alpha = 0.85f)
                                else -> GlassWhite.copy(alpha = 0.9f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DateCardsPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val weekMon = config?.weekStartsOnMonday ?: true
    val now = rememberNowMillis(60_000L)
    val dayNum = remember(now) { SimpleDateFormat("dd", Locale.getDefault()).format(Date(now)) }
    val monthShort = remember(now) { SimpleDateFormat("MMM", Locale.getDefault()).format(Date(now)).uppercase() }
    val weekdayFull = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(now)) }
    val strip = remember(weekMon, now) { ClockCalendarHelper.buildWeekStrip(weekMon, now) }

    if (variant == 0) {
        // Split Folio
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weekdayFull.uppercase(),
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                color = accent
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GlassWhite.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayNum,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = GlassWhite
                )
            }
            Text(
                text = monthShort,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                color = GlassWhite.copy(alpha = 0.78f)
            )
        }
    } else {
        // Week Strip
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(now)).uppercase(),
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
                color = accent
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                strip.forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (item.isToday) accent else GlassWhite.copy(alpha = 0.08f))
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.shortDay,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.sp,
                            color = if (item.isToday) Color(0xFF060913) else GlassWhite.copy(alpha = 0.6f)
                        )
                        Text(
                            text = item.dayOfMonth.toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (item.isToday) Color(0xFF060913) else GlassWhite
                        )
                    }
                }
            }
        }
    }
}
