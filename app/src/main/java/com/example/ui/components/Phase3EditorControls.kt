package com.example.ui.components

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.example.model.ChecklistItem
import com.example.model.FavContact
import com.example.model.WidgetConfig
import com.example.model.WidgetType
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.util.LaunchableApp
import com.example.util.TapActionHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun Phase3EditorControls(
    widgetType: WidgetType,
    config: WidgetConfig,
    onConfigChange: (WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    val glass = GlazoraTheme.glass
    var showDockPicker by remember { mutableStateOf(false) }

    // Zero-permission system contact picker (only reads the single picked row URI)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@rememberLauncherForActivityResult
            runCatching {
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name = cursor.getString(0)?.trim().orEmpty()
                        val phone = cursor.getString(1)?.trim().orEmpty()
                        if (phone.isNotBlank() && config.favContacts.size < 4) {
                            val contact = FavContact(name = name.ifEmpty { phone }, phone = phone)
                            val deduped = config.favContacts.filterNot { it.phone == phone } + contact
                            onConfigChange(config.copy(favContacts = deduped.take(4)))
                        }
                    }
                }
            }
        }
    }

    when (widgetType) {
        WidgetType.APP_DOCK -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Shortcut Dock Apps (${config.dockApps.size}/6)",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textSecondary
                )
                OutlinedButton(
                    onClick = { showDockPicker = true },
                    modifier = Modifier.fillMaxWidth().testTag("editor_pick_dock_apps_button")
                ) {
                    Icon(Icons.Rounded.Apps, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose Apps (${config.dockApps.size}/6)")
                }
                config.dockApps.forEach { pkg ->
                    val label = remember(pkg) { TapActionHelper.resolveInstalledAppLabel(context, pkg) ?: pkg }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassWhite.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onConfigChange(config.copy(dockApps = config.dockApps - pkg)) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove app", tint = glass.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        WidgetType.NOTE_CHECKLIST -> {
            val isChecklist = config.designId == "note_checklist_card"
            var newTaskText by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = config.noteTitle,
                    onValueChange = { onConfigChange(config.copy(noteTitle = it)) },
                    label = { Text(if (isChecklist) "Checklist Title" else "Note Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isChecklist) {
                    OutlinedTextField(
                        value = config.noteBody,
                        onValueChange = { onConfigChange(config.copy(noteBody = it)) },
                        label = { Text("Note Content") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            label = { Text("Add checklist item") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val t = newTaskText.trim()
                                if (t.isNotEmpty()) {
                                    onConfigChange(config.copy(checklistItems = config.checklistItems + ChecklistItem(text = t)))
                                    newTaskText = ""
                                }
                            },
                            modifier = Modifier.testTag("editor_add_task_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add task", tint = glass.accent)
                        }
                    }
                    config.checklistItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassWhite.copy(alpha = 0.06f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    onConfigChange(
                                        config.copy(
                                            checklistItems = config.checklistItems.map {
                                                if (it.id == item.id) it.copy(done = !it.done) else it
                                            }
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    if (item.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                    contentDescription = "Toggle task",
                                    tint = if (item.done) GlassEmerald else glass.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(item.text, color = glass.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            IconButton(onClick = { onConfigChange(config.copy(checklistItems = config.checklistItems.filterNot { it.id == item.id })) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete task", tint = glass.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        WidgetType.DAY_COUNTER -> {
            val formattedDate = remember(config.counterTargetMillis) {
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(config.counterTargetMillis))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = config.counterTitle,
                    onValueChange = { onConfigChange(config.copy(counterTitle = it)) },
                    label = { Text("Event or Milestone Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = config.counterTargetMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply {
                                    set(y, m, d, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                onConfigChange(config.copy(counterTargetMillis = picked))
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("editor_pick_date_button")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Target Date: $formattedDate")
                }
            }
        }

        WidgetType.FAV_CONTACTS -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Favourite Contacts (${config.favContacts.size}/4) · Opens Dialer Only",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textSecondary
                )
                OutlinedButton(
                    onClick = {
                        if (config.favContacts.size < 4) {
                            val pickIntent = Intent(
                                Intent.ACTION_PICK,
                                ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                            )
                            runCatching { contactPickerLauncher.launch(pickIntent) }
                        }
                    },
                    enabled = config.favContacts.size < 4,
                    modifier = Modifier.fillMaxWidth().testTag("editor_pick_contact_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (config.favContacts.size < 4) "Add from Contact Picker" else "4 Contacts Added (Max)")
                }
                config.favContacts.forEach { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassWhite.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(contact.phone, style = MaterialTheme.typography.labelSmall, color = glass.textMuted)
                        }
                        IconButton(
                            onClick = {
                                onConfigChange(config.copy(favContacts = config.favContacts.filterNot { it.phone == contact.phone }))
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove contact", tint = glass.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        WidgetType.CALCULATOR -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Every keypad button works directly on your home screen. Resize anytime to fit your layout.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
                OutlinedButton(
                    onClick = { onConfigChange(config.copy(calcExpression = "", calcDisplay = "0")) },
                    modifier = Modifier.fillMaxWidth().testTag("editor_reset_calc_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Calculator Display to 0")
                }
            }
        }

        else -> Unit
    }

    if (showDockPicker) {
        DockMultiAppPickerDialog(
            selectedPackages = config.dockApps,
            onTogglePackage = { pkg ->
                val updated = if (config.dockApps.contains(pkg)) {
                    config.dockApps - pkg
                } else if (config.dockApps.size < 6) {
                    config.dockApps + pkg
                } else {
                    config.dockApps
                }
                onConfigChange(config.copy(dockApps = updated))
            },
            onDismiss = { showDockPicker = false }
        )
    }
}

@Composable
private fun DockMultiAppPickerDialog(
    selectedPackages: List<String>,
    onTogglePackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val glass = GlazoraTheme.glass
    var search by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<LaunchableApp>?>(null) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            TapActionHelper.loadLaunchableApps(context.applicationContext)
        }
    }

    val filtered = remember(apps, search) {
        val list = apps ?: return@remember emptyList()
        if (search.isBlank()) list
        else list.filter {
            it.label.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 560.dp),
            cornerRadius = 26.dp,
            fillAlphaTop = 0.24f,
            fillAlphaBottom = 0.14f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glass.bgTop.copy(alpha = 0.92f))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pick Dock Apps (${selectedPackages.size}/6)", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = glass.textSecondary)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassWhite.copy(alpha = 0.08f))
                        .border(1.dp, GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                ) {
                    TextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search installed apps…", color = glass.textMuted) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = glass.accent) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = glass.textPrimary,
                            unfocusedTextColor = glass.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (apps == null) {
                    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = glass.accent)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            val selected = selectedPackages.contains(app.packageName)
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(88, 88)?.asImageBitmap() }.getOrNull()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) glass.accent.copy(alpha = 0.20f) else GlassWhite.copy(alpha = 0.04f))
                                    .clickable { onTogglePackage(app.packageName) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (bmp != null) {
                                    Image(bmp, contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)))
                                }
                                Text(app.label, color = glass.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = GlassEmerald, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Done", color = glass.accent) }
                }
            }
        }
    }
}
