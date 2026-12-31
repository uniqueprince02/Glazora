package com.example.widget

import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.WidgetConfigStore
import com.example.model.ChecklistItem
import com.example.model.WidgetConfig
import com.example.ui.components.GlassPanel
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlazoraAppTheme
import com.example.ui.theme.GlazoraTheme
import kotlinx.coroutines.launch

/**
 * Popup dialog activity launched directly from the Note & Checklist home screen widget.
 * Saves changes straight to DataStore and refreshes the widget immediately.
 */
class NoteEditorPopupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setContent {
            GlazoraAppTheme {
                val store = remember { WidgetConfigStore(applicationContext) }
                val scope = rememberCoroutineScope()
                var loaded by remember { mutableStateOf<WidgetConfig?>(null) }

                LaunchedEffect(appWidgetId) {
                    loaded = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        store.getPinnedConfig(appWidgetId)
                    } else null
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cfg = loaded
                    if (cfg == null) {
                        GlassPanel(cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Widget not found", color = Color.White)
                                TextButton(onClick = { finish() }) { Text("Close") }
                            }
                        }
                    } else {
                        NotePopupEditorContent(
                            config = cfg,
                            onSave = { updated ->
                                scope.launch {
                                    store.saveConfig(updated)
                                    GlazoraWidgetProvider.updateSingleWidget(
                                        applicationContext,
                                        AppWidgetManager.getInstance(applicationContext),
                                        appWidgetId
                                    )
                                    finish()
                                }
                            },
                            onCancel = { finish() }
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_APP_WIDGET_ID = AppWidgetManager.EXTRA_APPWIDGET_ID
    }
}

@Composable
private fun NotePopupEditorContent(
    config: WidgetConfig,
    onSave: (WidgetConfig) -> Unit,
    onCancel: () -> Unit
) {
    val glass = GlazoraTheme.glass
    val isChecklist = config.designId == "note_checklist_card"
    var title by remember { mutableStateOf(config.noteTitle) }
    var body by remember { mutableStateOf(config.noteBody) }
    var tasks by remember { mutableStateOf(config.checklistItems) }
    var newTaskText by remember { mutableStateOf("") }

    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .testTag("note_popup_editor"),
        cornerRadius = 26.dp,
        fillAlphaTop = 0.24f,
        fillAlphaBottom = 0.14f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.bgTop.copy(alpha = 0.94f))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isChecklist) "Edit Checklist" else "Edit Note",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isChecklist) {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Note") },
                    minLines = 3,
                    maxLines = 6,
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
                        label = { Text("Add task") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val trimmed = newTaskText.trim()
                            if (trimmed.isNotEmpty()) {
                                tasks = tasks + ChecklistItem(text = trimmed, done = false)
                                newTaskText = ""
                            }
                        },
                        modifier = Modifier.testTag("popup_add_task_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add task", tint = glass.accent)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(tasks, key = { _, item -> item.id }) { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    tasks = tasks.toMutableList().also {
                                        it[idx] = item.copy(done = !item.done)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (item.done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                    contentDescription = "Toggle task",
                                    tint = if (item.done) GlassEmerald else glass.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = item.text,
                                color = glass.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { tasks = tasks.filterNot { it.id == item.id } }
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Delete task",
                                    tint = glass.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = glass.textSecondary)
                }
                Button(
                    onClick = {
                        onSave(
                            config.copy(
                                noteTitle = title.ifBlank { if (isChecklist) "Checklist" else "Quick Note" },
                                noteBody = body,
                                checklistItems = tasks
                            )
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = glass.accent,
                        contentColor = Color(0xFF060913)
                    ),
                    modifier = Modifier.testTag("popup_save_note_button")
                ) {
                    Text("Save")
                }
            }
        }
    }
}
