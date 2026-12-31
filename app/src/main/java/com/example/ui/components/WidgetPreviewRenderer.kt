package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetConfig
import com.example.model.WidgetDesign
import com.example.model.WidgetType
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WidgetPreviewSurface(
    design: WidgetDesign,
    batteryPercent: Int,
    isCharging: Boolean,
    hasFlash: Boolean,
    modifier: Modifier = Modifier,
    config: WidgetConfig? = null
) {
    val accent = Color(design.accentHex)

    GlassPanel(
        modifier = modifier,
        cornerRadius = 22.dp,
        elevation = 8.dp,
        accentTint = accent,
        fillAlphaTop = 0.20f,
        fillAlphaBottom = 0.06f,
        borderAlphaTop = 0.45f,
        borderAlphaBottom = 0.14f
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            when (design.type) {
                WidgetType.DIGITAL_CLOCK -> DigitalClockPreview(design.variantIndex, accent)
                WidgetType.ANALOG_CLOCK -> AnalogClockPreview(design.variantIndex, accent)
                WidgetType.QUICK_TOOLS -> QuickToolsPreview(design.variantIndex, accent, hasFlash)
                WidgetType.SEARCH_BAR -> SearchBarPreview(design.variantIndex, accent)
                WidgetType.MUSIC_PLAYER -> MusicPlayerPreview(design.variantIndex, accent)
                WidgetType.PHOTO -> PhotoWidgetPreview(design.variantIndex, accent)
                WidgetType.NET_SPEED -> NetSpeedPreview(design.variantIndex, accent)
                WidgetType.DATA_USAGE -> DataUsagePreview(design.variantIndex, accent)
                WidgetType.BATTERY -> BatteryPreview(design.variantIndex, accent, batteryPercent, isCharging)
                WidgetType.CALENDAR -> CalendarPreview(design.variantIndex, accent)
                WidgetType.YEAR_PROGRESS -> YearProgressPreview(design.variantIndex, accent)
                WidgetType.DEVICE_INFO -> DeviceInfoPreview(design.variantIndex, accent)
                WidgetType.APP_DOCK -> AppDockPreview(design.variantIndex, accent, config)
                WidgetType.NOTE_CHECKLIST -> NoteChecklistPreview(design.variantIndex, accent, config)
                WidgetType.DAY_COUNTER -> DayCounterPreview(design.variantIndex, accent, config)
                WidgetType.CALCULATOR -> CalculatorPreview(design.variantIndex, accent, config)
                WidgetType.FAV_CONTACTS -> FavContactsPreview(design.variantIndex, accent, config)
                WidgetType.BATTERY_CELLS -> BatteryRingAndCellsPreview(design.variantIndex, accent, batteryPercent, isCharging)
                WidgetType.WORLD_CLOCK -> WorldClockPreview(design.variantIndex, accent, config)
                WidgetType.NEXT_ALARM -> NextAlarmPreview(design.variantIndex, accent)
                WidgetType.MONTH_GRID -> MonthGridPreview(design.variantIndex, accent, config)
                WidgetType.DATE_CARDS -> DateCardsPreview(design.variantIndex, accent, config)
                WidgetType.BATTERY_DOTS -> BatteryDotsPreview(design.variantIndex, accent)
                WidgetType.MEMORY_RAM -> MemoryRamPreview(design.variantIndex, accent)
                WidgetType.STORAGE -> StorageWidgetPreview(design.variantIndex, accent)
                WidgetType.UPTIME -> UptimeWidgetPreview(design.variantIndex, accent)
                WidgetType.SCREEN_TIME -> ScreenTimePreview(design.variantIndex, accent)
                WidgetType.STEP_COUNTER -> StepCounterPreview(design.variantIndex, accent)
                WidgetType.VOLUME_CONTROL -> VolumeControlPreview(design.variantIndex, accent)
                WidgetType.SOUND_MODE -> SoundModePreview(design.variantIndex, accent)
                WidgetType.TORCH_CONTROL -> TorchControlPreview(design.variantIndex, accent)
                WidgetType.WIFI_CONTROL -> WifiControlPreview(design.variantIndex, accent)
                WidgetType.BLUETOOTH_CONTROL -> BluetoothControlPreview(design.variantIndex, accent)
                WidgetType.MOBILE_DATA -> MobileDataPreview(design.variantIndex, accent)
                WidgetType.DARK_MODE -> DarkModePreview(design.variantIndex, accent)
                WidgetType.MUSIC_STUDIO -> MusicStudioPreview(design.variantIndex, accent)
                WidgetType.APP_FOLDER -> AppFolderPreview(design.variantIndex, accent, config)
                WidgetType.AI_SHORTCUTS -> AiShortcutsPreview(design.variantIndex, accent)
                WidgetType.SEARCH_LENS -> SearchLensPreview(design.variantIndex, accent)
            }
        }
    }
}

@Composable
private fun DigitalClockPreview(variant: Int, accent: Color) {
    val now = remember { Date() }
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val hourText = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(now) }
    val minText = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(now) }
    val dayText = remember(now) { SimpleDateFormat("EEE", Locale.getDefault()).format(now).uppercase() }
    val dateText = remember(now) { SimpleDateFormat("dd MMM", Locale.getDefault()).format(now) }

    when (variant) {
        0 -> Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = GlassWhite
            )
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.24f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = dayText,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accent
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateText,
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 11.sp,
                    color = GlassWhite.copy(alpha = 0.80f)
                )
            }
        }
        1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = hourText,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = GlassWhite,
                lineHeight = 26.sp
            )
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Text(
                text = minText,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                color = accent.copy(alpha = 0.92f),
                lineHeight = 24.sp
            )
        }
        else -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(GlassWhite.copy(alpha = 0.10f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dayText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = accent
            )
            Text(
                text = timeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = GlassWhite
            )
            Text(
                text = dateText,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 10.sp,
                color = GlassWhite.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun AnalogClockPreview(variant: Int, accent: Color) {
    val cal = remember { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            val r = size.minDimension / 2f
            val c = center

            if (variant == 2) {
                drawRoundRect(
                    color = GlassWhite.copy(alpha = 0.08f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.55f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f),
                    style = Stroke(width = 2.5f)
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlassWhite.copy(alpha = 0.14f), GlassWhite.copy(alpha = 0.02f)),
                        center = c,
                        radius = r
                    ),
                    radius = r
                )
                drawCircle(
                    color = if (variant == 1) accent.copy(alpha = 0.85f) else GlassWhite.copy(alpha = 0.45f),
                    radius = r,
                    style = Stroke(width = if (variant == 1) 3f else 2f)
                )
            }

            // Hour ticks
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val isMajor = i % 3 == 0
                val inner = r * (if (isMajor) 0.72f else 0.82f)
                val outer = r * 0.90f
                drawLine(
                    color = if (isMajor) accent else GlassWhite.copy(alpha = 0.55f),
                    start = Offset((c.x + inner * cos(angle)).toFloat(), (c.y + inner * sin(angle)).toFloat()),
                    end = Offset((c.x + outer * cos(angle)).toFloat(), (c.y + outer * sin(angle)).toFloat()),
                    strokeWidth = if (isMajor) 3.2f else 1.8f,
                    cap = StrokeCap.Round
                )
            }

            val hourAngle = ((hour + minute / 60.0) * 30.0 - 90.0) * PI / 180.0
            val minAngle = (minute * 6.0 - 90.0) * PI / 180.0
            val secAngle = (second * 6.0 - 90.0) * PI / 180.0

            // Hour hand
            drawLine(
                color = GlassWhite,
                start = c,
                end = Offset((c.x + r * 0.48f * cos(hourAngle)).toFloat(), (c.y + r * 0.48f * sin(hourAngle)).toFloat()),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            // Minute hand
            drawLine(
                color = GlassWhite.copy(alpha = 0.9f),
                start = c,
                end = Offset((c.x + r * 0.68f * cos(minAngle)).toFloat(), (c.y + r * 0.68f * sin(minAngle)).toFloat()),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Second hand
            drawLine(
                color = accent,
                start = c,
                end = Offset((c.x + r * 0.76f * cos(secAngle)).toFloat(), (c.y + r * 0.76f * sin(secAngle)).toFloat()),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )
            drawCircle(color = accent, radius = 4f, center = c)
        }
    }
}

@Composable
private fun QuickToolsPreview(variant: Int, accent: Color, hasFlash: Boolean) {
    when (variant) {
        0 -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasFlash) ToolDot(Icons.Rounded.FlashlightOn, accent, active = true)
            ToolDot(Icons.Rounded.Wifi, accent, active = true)
            ToolDot(Icons.Rounded.Bluetooth, accent, active = false)
            ToolDot(Icons.Rounded.SignalCellularAlt, accent, active = false)
            ToolDot(Icons.Rounded.AirplanemodeActive, accent, active = false)
        }
        1 -> Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniTile(Icons.Rounded.Wifi, "Wi-Fi", accent, active = true)
                MiniTile(Icons.Rounded.Bluetooth, "BT", accent, active = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniTile(
                    if (hasFlash) Icons.Rounded.FlashlightOn else Icons.Rounded.SignalCellularAlt,
                    if (hasFlash) "Torch" else "Data",
                    accent,
                    active = true
                )
                MiniTile(Icons.Rounded.AirplanemodeActive, "Flight", accent, active = false)
            }
        }
        else -> Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(accent.copy(alpha = 0.28f))
                .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (hasFlash) Icons.Rounded.FlashlightOn else Icons.Rounded.Wifi,
                contentDescription = null,
                tint = GlassWhite,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun ToolDot(icon: ImageVector, accent: Color, active: Boolean) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) accent.copy(alpha = 0.28f) else GlassWhite.copy(alpha = 0.08f))
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.72f) else GlassWhite.copy(alpha = 0.2f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) GlassWhite else GlassWhite.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun MiniTile(icon: ImageVector, label: String, accent: Color, active: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) accent.copy(alpha = 0.24f) else GlassWhite.copy(alpha = 0.08f))
            .border(
                1.dp,
                if (active) accent.copy(alpha = 0.6f) else GlassWhite.copy(alpha = 0.16f),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(14.dp))
        Text(label, fontSize = 10.sp, fontFamily = PlusJakartaFontFamily, color = GlassWhite)
    }
}

@Composable
private fun SearchBarPreview(variant: Int, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (variant == 2) 12.dp else 50.dp))
            .background(if (variant == 2) Color.Transparent else GlassWhite.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = if (variant == 1) accent.copy(alpha = 0.7f) else GlassWhite.copy(alpha = 0.35f),
                shape = RoundedCornerShape(if (variant == 2) 12.dp else 50.dp)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = when (variant) {
                0 -> "Search web…"
                1 -> "Ask or type URL"
                else -> "Search…"
            },
            fontFamily = PlusJakartaFontFamily,
            fontSize = 12.sp,
            color = GlassWhite.copy(alpha = 0.76f),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (variant == 1) accent.copy(alpha = 0.35f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Mic, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun MusicPlayerPreview(variant: Int, accent: Color) {
    when (variant) {
        0 -> Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.75f), Color(0xFF312E81)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Starlight Drift",
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = GlassWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Now Playing",
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 10.sp,
                    color = GlassWhite.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = GlassWhite, modifier = Modifier.size(16.dp))
                    Icon(Icons.Rounded.Pause, null, tint = accent, modifier = Modifier.size(18.dp))
                    Icon(Icons.Rounded.SkipNext, null, tint = GlassWhite, modifier = Modifier.size(16.dp))
                }
            }
        }
        1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.8f), Color(0xFF0F172A))))
                    .border(2.dp, GlassWhite.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(0xFF090F1E)))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Midnight Echo", fontSize = 10.sp, fontFamily = PlusJakartaFontFamily, color = GlassWhite)
        }
        else -> Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(Icons.Rounded.GraphicEq, null, tint = accent, modifier = Modifier.size(22.dp))
            Text("Ambient Flow", fontSize = 11.sp, fontFamily = PlusJakartaFontFamily, color = GlassWhite)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Pause, null, tint = GlassWhite, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun PhotoWidgetPreview(variant: Int, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(if (variant == 1) 18.dp else 14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.55f),
                        Color(0xFF1E1B4B).copy(alpha = 0.9f),
                        Color(0xFF0F172A)
                    )
                )
            )
            .border(
                width = if (variant == 0) 3.dp else 1.dp,
                color = GlassWhite.copy(alpha = 0.35f),
                shape = RoundedCornerShape(if (variant == 1) 18.dp else 14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Image,
            contentDescription = null,
            tint = GlassWhite.copy(alpha = 0.78f),
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = when (variant) {
                0 -> "Frame"
                1 -> "Full Lens"
                else -> "Slideshow"
            },
            fontFamily = PlusJakartaFontFamily,
            fontSize = 10.sp,
            color = GlassWhite.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        )
    }
}

@Composable
private fun NetSpeedPreview(variant: Int, accent: Color) {
    when (variant) {
        0 -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("↓ DOWN", fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, color = accent)
                Text("14.8", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
                Text("MB/s", fontSize = 9.sp, color = GlassWhite.copy(alpha = 0.65f))
            }
            Box(modifier = Modifier.width(1.dp).height(34.dp).background(GlassWhite.copy(alpha = 0.2f)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("↑ UP", fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite.copy(alpha = 0.72f))
                Text("3.2", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
                Text("MB/s", fontSize = 9.sp, color = GlassWhite.copy(alpha = 0.65f))
            }
        }
        1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(GlassEmerald))
            Spacer(modifier = Modifier.height(4.dp))
            Text("14.8", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
            Text("MB/s", fontSize = 10.sp, color = accent)
        }
        else -> Canvas(modifier = Modifier.fillMaxSize()) {
            val points = listOf(0.75f, 0.55f, 0.65f, 0.30f, 0.42f, 0.18f, 0.35f)
            val path = Path()
            val step = size.width / (points.size - 1)
            points.forEachIndexed { idx, ratio ->
                val x = idx * step
                val y = size.height * ratio
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = accent, style = Stroke(width = 4f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun DataUsagePreview(variant: Int, accent: Color) {
    when (variant) {
        0 -> Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            UsageRing(0.45f, "1.2 GB", "Today", accent)
            UsageRing(0.72f, "18.4 GB", "Month", GlassWhite.copy(alpha = 0.75f))
        }
        1 -> Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            UsageBar("Today", "1.2 GB", 0.42f, accent)
            UsageBar("Month", "18.4 GB", 0.74f, GlassWhite.copy(alpha = 0.8f))
        }
        else -> Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("DATA LEDGER", fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, color = accent)
            Text("18.4 GB", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
            Text("Today: 1.2 GB · Wi-Fi: 62%", fontSize = 10.sp, color = GlassWhite.copy(alpha = 0.72f))
        }
    }
}

@Composable
private fun UsageRing(progress: Float, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = GlassWhite.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }
            Text(label.take(1), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassWhite)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
    }
}

@Composable
private fun UsageBar(label: String, value: String, fraction: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 10.sp, color = GlassWhite.copy(alpha = 0.75f))
            Text(value, fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(GlassWhite.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
private fun BatteryPreview(variant: Int, accent: Color, percent: Int, isCharging: Boolean) {
    when (variant) {
        0 -> Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.BatteryChargingFull, null, tint = if (isCharging) GlassEmerald else accent, modifier = Modifier.size(16.dp))
                    Text(if (isCharging) "Charging" else "Battery", fontSize = 11.sp, color = GlassWhite.copy(alpha = 0.8f))
                }
                Text("$percent%", fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GlassWhite.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((percent / 100f).coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(accent, GlassEmerald)))
                )
            }
        }
        1 -> Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = GlassWhite.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (isCharging) GlassEmerald else accent,
                    startAngle = -90f,
                    sweepAngle = 360f * (percent / 100f),
                    useCenter = false,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
            }
            Text("$percent%", fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
        }
        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent", fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite)
            Text(if (isCharging) "CHARGE" else "POWER", fontSize = 9.sp, color = accent, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun CalendarPreview(variant: Int, accent: Color) {
    val now = remember { Date() }
    val dayNum = remember(now) { SimpleDateFormat("dd", Locale.getDefault()).format(now) }
    val month = remember(now) { SimpleDateFormat("MMMM", Locale.getDefault()).format(now).uppercase() }
    val weekday = remember(now) { SimpleDateFormat("EEEE", Locale.getDefault()).format(now) }

    when (variant) {
        0 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(month.take(3), fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = accent, letterSpacing = 2.sp)
            Text(dayNum, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = CinzelFontFamily, color = GlassWhite, lineHeight = 32.sp)
            Text(weekday, fontSize = 10.sp, color = GlassWhite.copy(alpha = 0.72f))
        }
        1 -> Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(month, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent, letterSpacing = 1.sp)
            val days = listOf("M", "T", "W", "T", "F", "S", "S")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { Text(it, fontSize = 9.sp, color = GlassWhite.copy(alpha = 0.55f)) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("22", "23", "24", "25", "26", dayNum, "28").forEachIndexed { idx, d ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (idx == 5) accent else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            d,
                            fontSize = 9.sp,
                            fontWeight = if (idx == 5) FontWeight.Bold else FontWeight.Normal,
                            color = if (idx == 5) Color(0xFF060913) else GlassWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        else -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { idx, letter ->
                val isToday = idx == 4
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isToday) accent.copy(alpha = 0.30f) else Color.Transparent)
                        .border(if (isToday) 1.dp else 0.dp, if (isToday) accent else Color.Transparent, RoundedCornerShape(10.dp))
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(letter, fontSize = 9.sp, color = if (isToday) accent else GlassWhite.copy(alpha = 0.6f))
                    Text("${20 + idx}", fontSize = 10.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal, color = GlassWhite)
                }
            }
        }
    }
}

private data class RealYearStats(
    val year: Int,
    val dayOfYear: Int,
    val totalDays: Int,
    val daysRemaining: Int,
    val fraction: Float
)

private fun readRealYearStats(): RealYearStats {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
    val remaining = (totalDays - dayOfYear).coerceAtLeast(0)
    val fraction = (dayOfYear.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    return RealYearStats(year, dayOfYear, totalDays, remaining, fraction)
}

@Composable
private fun YearProgressPreview(variant: Int, accent: Color) {
    val stats = remember { readRealYearStats() }
    val percentText = remember(stats) { String.format(Locale.US, "%.1f%%", stats.fraction * 100f) }

    when (variant) {
        0 -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${stats.year}",
                        fontSize = 10.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = percentText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = GlassWhite,
                        lineHeight = 24.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Day ${stats.dayOfYear}/${stats.totalDays}",
                        fontSize = 10.sp,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = GlassWhite.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "${stats.daysRemaining}d left",
                        fontSize = 9.sp,
                        fontFamily = PlusJakartaFontFamily,
                        color = GlassWhite.copy(alpha = 0.65f)
                    )
                }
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
                        .fillMaxWidth(stats.fraction.coerceAtLeast(0.03f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(accent, GlassEmerald)))
                )
            }
        }
        1 -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${stats.year}", fontSize = 10.sp, fontFamily = JetBrainsMonoFontFamily, color = accent, fontWeight = FontWeight.Bold)
                Text(percentText, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily, color = GlassWhite, fontWeight = FontWeight.Bold)
            }
            val totalDots = 52
            val filledDots = (stats.fraction * totalDots).toInt().coerceIn(0, totalDots)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                for (row in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0 until 13) {
                            val idx = row * 13 + col
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx < filledDots) accent
                                        else GlassWhite.copy(alpha = 0.16f)
                                    )
                            )
                        }
                    }
                }
            }
        }
        else -> Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = GlassWhite.copy(alpha = 0.14f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * stats.fraction,
                    useCenter = false,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(stats.fraction * 100).toInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = GlassWhite
                )
                Text(
                    text = "${stats.daysRemaining}d",
                    fontSize = 8.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accent
                )
            }
        }
    }
}

private data class RealDeviceStats(
    val model: String,
    val androidVersion: String,
    val ramUsedFraction: Float,
    val ramSummary: String,
    val ramFreeGb: String,
    val storageUsedFraction: Float,
    val storageSummary: String
)

private fun readRealDeviceStats(context: Context): RealDeviceStats {
    val rawModel = Build.MODEL.orEmpty().trim()
    val model = rawModel.ifEmpty { Build.DEVICE.orEmpty().ifEmpty { "Android" } }
    val androidVer = Build.VERSION.RELEASE.orEmpty().ifEmpty { "${Build.VERSION.SDK_INT}" }

    val ramPair = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val totalGb = info.totalMem / (1024f * 1024f * 1024f)
        val availGb = info.availMem / (1024f * 1024f * 1024f)
        val usedGb = (totalGb - availGb).coerceAtLeast(0f)
        val frac = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
        Triple(
            frac,
            String.format(Locale.US, "%.1f/%.0f GB", usedGb, totalGb),
            String.format(Locale.US, "%.1f GB free", availGb)
        )
    }.getOrDefault(Triple(0f, "—", "—"))

    val storagePair = runCatching {
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalGb = stat.totalBytes / (1024f * 1024f * 1024f)
        val availGb = stat.availableBytes / (1024f * 1024f * 1024f)
        val usedGb = (totalGb - availGb).coerceAtLeast(0f)
        val frac = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
        Pair(frac, String.format(Locale.US, "%.0f/%.0f GB", usedGb, totalGb))
    }.getOrDefault(Pair(0f, "—"))

    return RealDeviceStats(
        model = model,
        androidVersion = "Android $androidVer",
        ramUsedFraction = ramPair.first,
        ramSummary = ramPair.second,
        ramFreeGb = ramPair.third,
        storageUsedFraction = storagePair.first,
        storageSummary = storagePair.second
    )
}

@Composable
private fun DeviceInfoPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val stats = remember { readRealDeviceStats(context) }

    when (variant) {
        0 -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stats.model,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaFontFamily,
                    color = GlassWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stats.androidVersion,
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accent
                )
            }
            UsageBar("RAM", stats.ramSummary, stats.ramUsedFraction.coerceAtLeast(0.04f), accent)
            UsageBar("Disk", stats.storageSummary, stats.storageUsedFraction.coerceAtLeast(0.04f), GlassWhite.copy(alpha = 0.85f))
        }
        1 -> Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UsageBar("RAM", stats.ramSummary, stats.ramUsedFraction.coerceAtLeast(0.04f), accent)
            UsageBar("Storage", stats.storageSummary, stats.storageUsedFraction.coerceAtLeast(0.04f), GlassEmerald)
        }
        else -> Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stats.model,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaFontFamily,
                    color = GlassWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stats.androidVersion,
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stats.ramFreeGb,
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = GlassWhite
                )
            }
        }
    }
}
