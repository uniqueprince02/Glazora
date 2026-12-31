package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.WidgetConfig
import com.example.model.WidgetType
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.util.ClockCalendarHelper
import java.util.TimeZone

@Composable
fun PhaseAEditorControls(
    widgetType: WidgetType,
    config: WidgetConfig,
    onConfigChange: (WidgetConfig) -> Unit
) {
    val glass = GlazoraTheme.glass
    var editingSlot by remember { mutableStateOf<Int?>(null) }

    when (widgetType) {
        WidgetType.WORLD_CLOCK -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "World Clock Time Zones",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textSecondary
                )
                val zones = List(3) { idx ->
                    config.worldClockZones.getOrElse(idx) {
                        listOf(TimeZone.getDefault().id, "Europe/London", "Asia/Tokyo")[idx]
                    }
                }
                zones.forEachIndexed { idx, zoneId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassWhite.copy(alpha = 0.07f))
                            .border(1.dp, GlassWhite.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .clickable { editingSlot = idx }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("world_clock_slot_$idx"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = glass.accent)
                            Column {
                                Text(
                                    text = "City ${idx + 1}: ${ClockCalendarHelper.cityLabelForZone(zoneId)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = "$zoneId · ${ClockCalendarHelper.utcOffsetLabel(zoneId)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textMuted
                                )
                            }
                        }
                        Text("Change", style = MaterialTheme.typography.labelMedium, color = glass.accent)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("24-Hour Clock Format", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                    Switch(
                        checked = config.use24HourClock,
                        onCheckedChange = { onConfigChange(config.copy(use24HourClock = it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = glass.accent)
                    )
                }
            }

            val slot = editingSlot
            if (slot != null) {
                TimeZonePickerDialog(
                    currentZoneId = config.worldClockZones.getOrElse(slot) { TimeZone.getDefault().id },
                    onSelect = { selected ->
                        val updated = MutableList(3) { idx ->
                            config.worldClockZones.getOrElse(idx) {
                                listOf(TimeZone.getDefault().id, "Europe/London", "Asia/Tokyo")[idx]
                            }
                        }
                        updated[slot] = selected
                        onConfigChange(config.copy(worldClockZones = updated))
                        editingSlot = null
                    },
                    onDismiss = { editingSlot = null }
                )
            }
        }

        WidgetType.MONTH_GRID, WidgetType.DATE_CARDS -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Week Starts on Monday", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                    Text(
                        text = "Turn off for Sunday–Saturday layout",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textMuted
                    )
                }
                Switch(
                    checked = config.weekStartsOnMonday,
                    onCheckedChange = { onConfigChange(config.copy(weekStartsOnMonday = it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = glass.accent),
                    modifier = Modifier.testTag("week_starts_monday_switch")
                )
            }
        }

        else -> Unit
    }
}

@Composable
private fun TimeZonePickerDialog(
    currentZoneId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val allZones = remember {
        (ClockCalendarHelper.popularTimeZones + TimeZone.getAvailableIDs().sorted())
            .distinct()
            .filter { it.contains("/") || it == "UTC" }
    }
    val filtered = remember(query, allZones) {
        if (query.isBlank()) allZones.take(40)
        else allZones.filter {
            it.contains(query, ignoreCase = true) ||
                ClockCalendarHelper.cityLabelForZone(it).contains(query, ignoreCase = true)
        }.take(60)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Time Zone") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search city or zone…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it }) { zoneId ->
                        val selected = zoneId == currentZoneId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) GlazoraTheme.glass.accent.copy(alpha = 0.22f)
                                    else GlassWhite.copy(alpha = 0.05f)
                                )
                                .clickable { onSelect(zoneId) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ClockCalendarHelper.cityLabelForZone(zoneId),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = zoneId,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = ClockCalendarHelper.utcOffsetLabel(zoneId),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
