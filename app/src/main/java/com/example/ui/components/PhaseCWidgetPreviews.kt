package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.util.DeviceControlsHelper

@Composable
fun VolumeControlPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val vol = remember { DeviceControlsHelper.readVolume(context) }

    if (variant == 0) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("VOLUME", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
                Text("${vol.mediaPercent}%", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GlassWhite)
            }
            ControlBarRow("Media", vol.mediaPercent, accent)
            ControlBarRow("Ring", vol.ringPercent, GlassWhite.copy(alpha = 0.8f))
            ControlBarRow("Alarm", vol.alarmPercent, GlassEmerald)
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.26f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (vol.isMediaMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = GlassWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("MEDIA", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
                    Text("${vol.mediaPercent}%", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GlassWhite)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GlassWhite.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((vol.mediaPercent / 100f).coerceIn(0.05f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }
            }
        }
    }
}

@Composable
fun SoundModePreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val mode = remember { DeviceControlsHelper.readSoundMode(context) }
    val modeIcon = when (mode.label) {
        "Silent" -> Icons.Rounded.NotificationsOff
        "Vibrate" -> Icons.Rounded.Vibration
        else -> Icons.Rounded.VolumeUp
    }

    if (variant == 0) {
        ControlBadgeTile(
            icon = modeIcon,
            title = "SOUND MODE",
            status = mode.label,
            hint = if (mode.hasDndAccess) "Tap to cycle" else "DND needed for Silent",
            active = true,
            accent = accent
        )
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoundChip(Icons.Rounded.VolumeUp, "Sound", mode.label == "Sound", accent, Modifier.weight(1f))
            SoundChip(Icons.Rounded.Vibration, "Vib", mode.label == "Vibrate", accent, Modifier.weight(1f))
            SoundChip(
                Icons.Rounded.NotificationsOff,
                if (mode.hasDndAccess) "Silent" else "Allow",
                mode.label == "Silent",
                accent,
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TorchControlPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val torch = remember { DeviceControlsHelper.readTorch(context) }
    val icon = if (torch.isEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
    val status = when {
        !torch.hasFlash -> "No flash"
        torch.isEnabled -> "ON"
        else -> "OFF"
    }

    if (variant == 0) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (torch.isEnabled) accent.copy(alpha = 0.34f) else GlassWhite.copy(alpha = 0.12f))
                    .border(
                        1.dp,
                        if (torch.isEnabled) accent else GlassWhite.copy(alpha = 0.28f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(status, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = if (torch.isEnabled) accent else GlassWhite.copy(alpha = 0.72f))
        }
    } else {
        ControlBadgeTile(
            icon = icon,
            title = "TORCH",
            status = status,
            hint = if (torch.hasFlash) "Tap to toggle" else "Hardware missing",
            active = torch.isEnabled,
            accent = accent
        )
    }
}

@Composable
fun WifiControlPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val wifi = remember { DeviceControlsHelper.readWifi(context) }
    val icon = if (wifi.isEnabled || wifi.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff

    if (variant == 0) {
        ControlBadgeTile(
            icon = icon,
            title = "WI-FI",
            status = wifi.label,
            hint = "Tap for panel",
            active = wifi.isEnabled || wifi.isConnected,
            accent = accent
        )
    } else {
        ControlCenterCard(
            icon = icon,
            title = "WI-FI",
            status = wifi.label,
            hint = "Internet panel",
            active = wifi.isEnabled || wifi.isConnected,
            accent = accent
        )
    }
}

@Composable
fun BluetoothControlPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val bt = remember { DeviceControlsHelper.readBluetooth(context) }

    if (variant == 0) {
        ControlBadgeTile(
            icon = Icons.Rounded.Bluetooth,
            title = "BLUETOOTH",
            status = bt.label,
            hint = if (bt.hasPermission) "Tap for devices" else "Permission optional",
            active = bt.isEnabled,
            accent = accent
        )
    } else {
        ControlCenterCard(
            icon = Icons.Rounded.Bluetooth,
            title = "BLUETOOTH",
            status = bt.label,
            hint = if (bt.hasPermission) "Paired devices" else "Tap to allow",
            active = bt.isEnabled,
            accent = accent
        )
    }
}

@Composable
fun MobileDataPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val data = remember { DeviceControlsHelper.readMobileData(context) }

    if (variant == 0) {
        ControlBadgeTile(
            icon = Icons.Rounded.SignalCellularAlt,
            title = data.carrierLabel.uppercase().take(12),
            status = if (data.isConnected) "Active" else "Standby",
            hint = "Tap for panel",
            active = data.isConnected,
            accent = accent
        )
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (data.isConnected) accent.copy(alpha = 0.28f) else GlassWhite.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(data.carrierLabel, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(data.statusLabel, fontFamily = PlusJakartaFontFamily, fontSize = 9.sp, color = if (data.isConnected) GlassEmerald else GlassWhite.copy(alpha = 0.70f))
                }
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (data.isConnected) GlassEmerald else GlassWhite.copy(alpha = 0.28f))
            )
        }
    }
}

@Composable
fun DarkModePreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val dm = remember { DeviceControlsHelper.readDarkMode(context) }
    val icon = if (dm.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode

    if (variant == 0) {
        ControlBadgeTile(
            icon = icon,
            title = "DISPLAY",
            status = dm.label,
            hint = "Tap for settings",
            active = dm.isDarkMode,
            accent = accent
        )
    } else {
        ControlCenterCard(
            icon = icon,
            title = "THEME",
            status = "${dm.label} Mode",
            hint = "Display settings",
            active = dm.isDarkMode,
            accent = accent
        )
    }
}

@Composable
private fun ControlBarRow(label: String, pct: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.76f))
            Text("$pct%", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = GlassWhite)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(GlassWhite.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((pct / 100f).coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

@Composable
private fun SoundChip(icon: ImageVector, label: String, active: Boolean, accent: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) accent.copy(alpha = 0.28f) else GlassWhite.copy(alpha = 0.08f))
            .border(1.dp, if (active) accent else GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) GlassWhite else GlassWhite.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
        Text(label, fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = if (active) GlassWhite else GlassWhite.copy(alpha = 0.65f), maxLines = 1)
    }
}

@Composable
private fun ControlBadgeTile(
    icon: ImageVector,
    title: String,
    status: String,
    hint: String,
    active: Boolean,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (active) accent.copy(alpha = 0.28f) else GlassWhite.copy(alpha = 0.10f))
                .border(1.dp, if (active) accent else GlassWhite.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 7.5.sp, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(status, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(hint, fontFamily = PlusJakartaFontFamily, fontSize = 7.5.sp, color = GlassWhite.copy(alpha = 0.65f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ControlCenterCard(
    icon: ImageVector,
    title: String,
    status: String,
    hint: String,
    active: Boolean,
    accent: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) accent.copy(alpha = 0.30f) else GlassWhite.copy(alpha = 0.10f))
                .border(1.dp, if (active) accent else GlassWhite.copy(alpha = 0.24f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(title, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
        Text(status, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(hint, fontFamily = PlusJakartaFontFamily, fontSize = 7.5.sp, color = GlassWhite.copy(alpha = 0.65f), maxLines = 1)
    }
}
