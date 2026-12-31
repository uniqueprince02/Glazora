package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.drawable.toBitmap
import com.example.MainActivity
import com.example.R
import com.example.data.WidgetConfigStore
import com.example.model.WidgetConfig
import com.example.util.CalculatorEvaluator
import com.example.util.TapActionHelper
import kotlinx.coroutines.runBlocking

object Phase3WidgetBinder {
    const val ACTION_TOGGLE_TASK = "com.example.glazora.ACTION_TOGGLE_TASK"
    const val ACTION_CALC_KEY = "com.example.glazora.ACTION_CALC_KEY"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_CALC_KEY = "extra_calc_key"

    private val dockSlotIds = intArrayOf(
        R.id.dock_slot_0, R.id.dock_slot_1, R.id.dock_slot_2,
        R.id.dock_slot_3, R.id.dock_slot_4, R.id.dock_slot_5
    )
    private val dockIconIds = intArrayOf(
        R.id.dock_icon_0, R.id.dock_icon_1, R.id.dock_icon_2,
        R.id.dock_icon_3, R.id.dock_icon_4, R.id.dock_icon_5
    )
    private val dockLabelIds = intArrayOf(
        R.id.dock_label_0, R.id.dock_label_1, R.id.dock_label_2,
        R.id.dock_label_3, R.id.dock_label_4, R.id.dock_label_5
    )

    private val taskRowIds = intArrayOf(R.id.task_row_0, R.id.task_row_1, R.id.task_row_2, R.id.task_row_3)
    private val taskCheckIds = intArrayOf(R.id.task_check_0, R.id.task_check_1, R.id.task_check_2, R.id.task_check_3)
    private val taskTextIds = intArrayOf(R.id.task_text_0, R.id.task_text_1, R.id.task_text_2, R.id.task_text_3)

    private val contactSlotIds = intArrayOf(R.id.contact_slot_0, R.id.contact_slot_1, R.id.contact_slot_2, R.id.contact_slot_3)
    private val contactAvatarIds = intArrayOf(R.id.contact_avatar_0, R.id.contact_avatar_1, R.id.contact_avatar_2, R.id.contact_avatar_3)
    private val contactNameIds = intArrayOf(R.id.contact_name_0, R.id.contact_name_1, R.id.contact_name_2, R.id.contact_name_3)

    private val calcKeyMap = listOf(
        R.id.btn_calc_0 to "0",
        R.id.btn_calc_1 to "1",
        R.id.btn_calc_2 to "2",
        R.id.btn_calc_3 to "3",
        R.id.btn_calc_4 to "4",
        R.id.btn_calc_5 to "5",
        R.id.btn_calc_6 to "6",
        R.id.btn_calc_7 to "7",
        R.id.btn_calc_8 to "8",
        R.id.btn_calc_9 to "9",
        R.id.btn_calc_add to "+",
        R.id.btn_calc_sub to "−",
        R.id.btn_calc_mul to "×",
        R.id.btn_calc_div to "÷",
        R.id.btn_calc_clr to "C",
        R.id.btn_calc_back to "B",
        R.id.btn_calc_eq to "="
    )

    fun bindAppDock(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        views.setViewVisibility(R.id.widget_dock_container, View.VISIBLE)
        val pm = context.packageManager
        val apps = config.dockApps.filter { pkg ->
            runCatching { pm.getLaunchIntentForPackage(pkg) != null }.getOrDefault(false)
        }.take(6)

        if (apps.isEmpty()) {
            // Show friendly prompt slot opening Glazora
            dockSlotIds.forEachIndexed { idx, slotId ->
                views.setViewVisibility(slotId, if (idx == 0) View.VISIBLE else View.GONE)
            }
            views.setImageViewBitmap(
                dockIconIds[0],
                GlassWidgetRenderer.renderMonogramAvatarBitmap("+", config.primaryColorHex.toInt(), 84)
            )
            views.setTextViewText(dockLabelIds[0], "Pick apps")
            val pi = PendingIntent.getActivity(
                context, appWidgetId + 200,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(dockSlotIds[0], pi)
            return
        }

        dockSlotIds.forEachIndexed { idx, slotId ->
            val pkg = apps.getOrNull(idx)
            val launch = pkg?.let { runCatching { pm.getLaunchIntentForPackage(it) }.getOrNull() }
            if (pkg == null || launch == null) {
                views.setViewVisibility(slotId, View.GONE)
            } else {
                views.setViewVisibility(slotId, View.VISIBLE)
                val label = TapActionHelper.resolveInstalledAppLabel(context, pkg) ?: pkg.substringAfterLast(".")
                val iconBmp = runCatching { pm.getApplicationIcon(pkg).toBitmap(96, 96) }.getOrNull()
                if (iconBmp != null) {
                    views.setImageViewBitmap(dockIconIds[idx], iconBmp)
                } else {
                    views.setImageViewBitmap(
                        dockIconIds[idx],
                        GlassWidgetRenderer.renderMonogramAvatarBitmap(label, config.primaryColorHex.toInt(), 84)
                    )
                }
                views.setTextViewText(dockLabelIds[idx], label.take(8))
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val pi = PendingIntent.getActivity(
                    context, appWidgetId * 10 + idx + 2000, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(slotId, pi)
            }
        }
    }

    fun bindNoteChecklist(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        views.setViewVisibility(R.id.widget_note_container, View.VISIBLE)
        val isChecklist = config.designId == "note_checklist_card"
        views.setTextViewText(R.id.widget_note_title, config.noteTitle.ifBlank { if (isChecklist) "Checklist" else "Quick Note" })
        views.setTextColor(R.id.widget_note_title, config.primaryColorHex.toInt())

        val editPopup = PendingIntent.getActivity(
            context,
            appWidgetId + 3000,
            Intent(context, NoteEditorPopupActivity::class.java).apply {
                putExtra(NoteEditorPopupActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_note_edit, editPopup)
        views.setOnClickPendingIntent(R.id.widget_note_title, editPopup)

        if (!isChecklist) {
            views.setViewVisibility(R.id.widget_note_body, View.VISIBLE)
            views.setViewVisibility(R.id.widget_tasks_container, View.GONE)
            views.setTextViewText(R.id.widget_note_body, config.noteBody.ifBlank { "Tap edit to write a note…" })
            views.setOnClickPendingIntent(R.id.widget_note_body, editPopup)
        } else {
            views.setViewVisibility(R.id.widget_note_body, View.GONE)
            views.setViewVisibility(R.id.widget_tasks_container, View.VISIBLE)
            val items = config.checklistItems.take(4)
            taskRowIds.forEachIndexed { idx, rowId ->
                val item = items.getOrNull(idx)
                if (item == null) {
                    views.setViewVisibility(rowId, View.GONE)
                } else {
                    views.setViewVisibility(rowId, View.VISIBLE)
                    views.setTextViewText(taskCheckIds[idx], if (item.done) "✓" else "○")
                    views.setTextColor(taskCheckIds[idx], if (item.done) Color.rgb(52, 211, 153) else Color.WHITE)
                    views.setTextViewText(taskTextIds[idx], item.text)
                    views.setTextColor(
                        taskTextIds[idx],
                        if (item.done) Color.argb(140, 255, 255, 255) else Color.WHITE
                    )
                    views.setInt(
                        taskTextIds[idx],
                        "setPaintFlags",
                        if (item.done) Paint.ANTI_ALIAS_FLAG or Paint.STRIKE_THRU_TEXT_FLAG else Paint.ANTI_ALIAS_FLAG
                    )
                    val toggleIntent = Intent(context, GlazoraWidgetProvider::class.java).apply {
                        action = ACTION_TOGGLE_TASK
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        putExtra(EXTRA_TASK_ID, item.id)
                    }
                    val pi = PendingIntent.getBroadcast(
                        context, appWidgetId * 10 + idx + 4000, toggleIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(rowId, pi)
                }
            }
        }
    }

    fun bindCalculator(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        views.setViewVisibility(R.id.widget_calc_container, View.VISIBLE)
        val shown = config.calcExpression.ifBlank { config.calcDisplay }.ifBlank { "0" }
        views.setTextViewText(R.id.calc_display, shown)
        val accent = config.primaryColorHex.toInt()
        listOf(R.id.btn_calc_add, R.id.btn_calc_sub, R.id.btn_calc_mul, R.id.btn_calc_div).forEach { opId ->
            views.setTextColor(opId, accent)
        }
        calcKeyMap.forEachIndexed { idx, (viewId, key) ->
            val intent = Intent(context, GlazoraWidgetProvider::class.java).apply {
                action = ACTION_CALC_KEY
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(EXTRA_CALC_KEY, key)
            }
            val pi = PendingIntent.getBroadcast(
                context, appWidgetId * 25 + idx + 5000, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(viewId, pi)
        }
    }

    fun bindFavContacts(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        views.setViewVisibility(R.id.widget_contacts_container, View.VISIBLE)
        val accent = config.primaryColorHex.toInt()
        val contacts = config.favContacts.take(4)

        if (contacts.isEmpty()) {
            contactSlotIds.forEachIndexed { idx, slotId ->
                views.setViewVisibility(slotId, if (idx == 0) View.VISIBLE else View.GONE)
            }
            views.setImageViewBitmap(
                contactAvatarIds[0],
                GlassWidgetRenderer.renderMonogramAvatarBitmap("+", accent, 84)
            )
            views.setTextViewText(contactNameIds[0], "Pick contact")
            val pi = PendingIntent.getActivity(
                context, appWidgetId + 600,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(contactSlotIds[0], pi)
            return
        }

        contactSlotIds.forEachIndexed { idx, slotId ->
            val contact = contacts.getOrNull(idx)
            if (contact == null) {
                views.setViewVisibility(slotId, View.GONE)
            } else {
                views.setViewVisibility(slotId, View.VISIBLE)
                views.setImageViewBitmap(
                    contactAvatarIds[idx],
                    GlassWidgetRenderer.renderMonogramAvatarBitmap(contact.name, accent, 84)
                )
                views.setTextViewText(contactNameIds[idx], contact.name.substringBefore(" ").take(9))
                // Dialer ONLY (zero CALL_PHONE permission required)
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(contact.phone)}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val pi = PendingIntent.getActivity(
                    context, appWidgetId * 10 + idx + 6000, dialIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(slotId, pi)
            }
        }
    }

    fun handleToggleTask(context: Context, appWidgetId: Int, taskId: String) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val store = WidgetConfigStore(context)
        runBlocking {
            val cfg = store.getPinnedConfig(appWidgetId) ?: return@runBlocking
            val updated = cfg.copy(
                checklistItems = cfg.checklistItems.map { item ->
                    if (item.id == taskId) item.copy(done = !item.done) else item
                }
            )
            store.saveConfig(updated)
        }
        GlazoraWidgetProvider.updateSingleWidget(context, AppWidgetManager.getInstance(context), appWidgetId)
    }

    fun handleCalcKey(context: Context, appWidgetId: Int, key: String) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val store = WidgetConfigStore(context)
        runBlocking {
            val cfg = store.getPinnedConfig(appWidgetId) ?: return@runBlocking
            var expr = cfg.calcExpression
            var display = cfg.calcDisplay
            when (key) {
                "C" -> {
                    expr = ""
                    display = "0"
                }
                "B" -> {
                    expr = if (expr.isNotEmpty()) expr.dropLast(1) else ""
                    display = expr.ifEmpty { "0" }
                }
                "=" -> {
                    val source = expr.ifEmpty { display }
                    val evaluated = CalculatorEvaluator.evaluate(source)
                    display = evaluated
                    expr = if (evaluated == "Error") "" else evaluated
                }
                else -> {
                    if (expr.length < 22) {
                        expr += key
                        display = expr
                    }
                }
            }
            store.saveConfig(cfg.copy(calcExpression = expr, calcDisplay = display))
        }
        GlazoraWidgetProvider.updateSingleWidget(context, AppWidgetManager.getInstance(context), appWidgetId)
    }
}
