package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetConfig
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun AppDockPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val count = (config?.dockApps?.size ?: 0).takeIf { it > 0 } ?: 6
    val labels = listOf("1", "2", "3", "4", "5", "6")
    if (variant == 0) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(minOf(count, 6)) { idx ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accent.copy(alpha = if (idx % 2 == 0) 0.28f else 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = GlassWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (r in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassWhite.copy(alpha = 0.08f))
                                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Apps, null, tint = accent, modifier = Modifier.size(13.dp))
                            Text(
                                text = "App ${labels[idx]}",
                                fontSize = 8.sp,
                                fontFamily = PlusJakartaFontFamily,
                                color = GlassWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun NoteChecklistPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val title = config?.noteTitle?.ifBlank { "Quick Note" } ?: if (variant == 0) "Quick Note" else "Today's Tasks"
    val body = config?.noteBody?.ifBlank { "Tap edit in popup…" } ?: "Tap edit to write anything…"
    val items = config?.checklistItems?.take(3)

    if (variant == 0) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaFontFamily,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Rounded.Edit, null, tint = GlassWhite.copy(alpha = 0.7f), modifier = Modifier.size(13.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GlassWhite.copy(alpha = 0.14f))
            )
            Text(
                text = body,
                fontSize = 10.sp,
                fontFamily = PlusJakartaFontFamily,
                color = GlassWhite.copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PlusJakartaFontFamily,
                color = accent,
                maxLines = 1
            )
            val rows = items?.map { it.text to it.done } ?: listOf(
                "Morning walk" to true,
                "Review tasks" to false,
                "Hydrate" to false
            )
            rows.forEach { (text, done) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = if (done) GlassEmerald else GlassWhite.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = text,
                        fontSize = 9.sp,
                        fontFamily = PlusJakartaFontFamily,
                        color = if (done) GlassWhite.copy(alpha = 0.5f) else GlassWhite,
                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

internal fun computeDayDelta(targetMillis: Long): Pair<Int, String> {
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val targetDay = Calendar.getInstance().apply {
        timeInMillis = targetMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val diffDays = ((targetDay - today) / (24L * 60L * 60L * 1000L)).toInt()
    val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(targetDay))
    return diffDays to dateLabel
}

@Composable
internal fun DayCounterPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val title = config?.counterTitle?.ifBlank { "Next Milestone" } ?: "Next Milestone"
    val target = config?.counterTargetMillis ?: WidgetConfig.defaultFutureDateMillis(30)
    val (delta, dateText) = remember(target) { computeDayDelta(target) }
    val numText = if (delta == 0) "0" else "${abs(delta)}"
    val caption = when {
        delta == 0 -> "TODAY"
        delta > 0 -> "DAYS LEFT"
        else -> "DAYS SINCE"
    }

    if (variant == 0) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title.uppercase(),
                fontSize = 9.sp,
                fontFamily = JetBrainsMonoFontFamily,
                color = accent,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = numText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily,
                color = GlassWhite,
                lineHeight = 30.sp
            )
            Text(
                text = "$caption · $dateText",
                fontSize = 9.sp,
                fontFamily = PlusJakartaFontFamily,
                color = GlassWhite.copy(alpha = 0.72f),
                maxLines = 1
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaFontFamily,
                    color = GlassWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateText,
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = GlassWhite.copy(alpha = 0.65f)
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.25f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(numText, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
                    Text(caption.take(4), fontSize = 7.sp, fontFamily = JetBrainsMonoFontFamily, color = accent)
                }
            }
        }
    }
}

@Composable
internal fun CalculatorPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val display = config?.calcDisplay?.ifBlank { "0" } ?: "42.5"
    val keys = if (variant == 0) {
        listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "−"),
            listOf("C", "0", "=", "+")
        )
    } else {
        listOf(
            listOf("7", "8", "9", "+"),
            listOf("4", "5", "6", "−"),
            listOf("C", "0", "=", "×")
        )
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(GlassWhite.copy(alpha = 0.10f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = display,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFontFamily,
                color = GlassWhite,
                maxLines = 1
            )
        }
        keys.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                row.forEach { k ->
                    val isOp = k in listOf("÷", "×", "−", "+", "=")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isOp) accent.copy(alpha = 0.28f) else GlassWhite.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = k,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = GlassWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FavContactsPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val contacts = config?.favContacts?.takeIf { it.isNotEmpty() }?.map { it.name }
        ?: listOf("Alex", "Maya", "Sam", "Leo")

    if (variant == 0) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            contacts.take(4).forEach { name ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.26f))
                            .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.firstOrNull()?.uppercase() ?: "?",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlassWhite
                        )
                    }
                    Text(
                        text = name.substringBefore(" ").take(6),
                        fontSize = 8.sp,
                        fontFamily = PlusJakartaFontFamily,
                        color = GlassWhite.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val padded = contacts.take(4)
            for (r in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until 2) {
                        val idx = r * 2 + c
                        val name = padded.getOrNull(idx)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassWhite.copy(alpha = 0.08f))
                                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (name != null) Icons.Rounded.Call else Icons.Rounded.Person,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = name?.substringBefore(" ")?.take(7) ?: "Add",
                                fontSize = 9.sp,
                                color = GlassWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BatteryRingAndCellsPreview(
    variant: Int,
    accent: Color,
    batteryPercent: Int,
    isCharging: Boolean
) {
    val activeColor = if (isCharging) GlassEmerald else accent
    if (variant == 0) {
        Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = GlassWhite.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(activeColor, GlassWhite.copy(alpha = 0.9f), activeColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * (batteryPercent / 100f),
                    useCenter = false,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isCharging) {
                    Icon(Icons.Rounded.BatteryChargingFull, null, tint = GlassEmerald, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = "$batteryPercent%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = GlassWhite
                )
                Text(
                    text = if (isCharging) "CHG" else "BAT",
                    fontSize = 7.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = activeColor
                )
            }
        }
    } else {
        val totalCells = 10
        val filledCells = ((batteryPercent / 100f) * totalCells).toInt().coerceIn(if (batteryPercent > 0) 1 else 0, totalCells)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isCharging) {
                        Icon(Icons.Rounded.BatteryChargingFull, null, tint = GlassEmerald, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = if (isCharging) "Charging Cells" else "Power Cells",
                        fontSize = 10.sp,
                        fontFamily = PlusJakartaFontFamily,
                        color = GlassWhite.copy(alpha = 0.85f)
                    )
                }
                Text(
                    text = "$batteryPercent%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = activeColor
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(totalCells) { idx ->
                    val lit = idx < filledCells
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (lit) activeColor else GlassWhite.copy(alpha = 0.12f))
                            .border(
                                1.dp,
                                if (lit) GlassWhite.copy(alpha = 0.35f) else GlassWhite.copy(alpha = 0.08f),
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.width(1.dp))
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(GlassWhite.copy(alpha = 0.35f))
                )
            }
        }
    }
}
