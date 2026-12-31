package com.example.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.drawable.toBitmap
import com.example.MainActivity
import com.example.R
import com.example.model.WidgetConfig
import com.example.util.PhaseDShortcutsHelper

/**
 * RemoteViews binder for Phase D Music & Shortcuts widgets.
 * Strictly hides uninstalled apps and unavailable Lens/Voice shortcuts.
 */
object PhaseDWidgetBinder {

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

    fun bindMusicWithArt(
        context: Context,
        views: RemoteViews,
        prevPi: PendingIntent,
        playPi: PendingIntent,
        nextPi: PendingIntent,
        appWidgetId: Int
    ) {
        views.setViewVisibility(R.id.widget_music_container, View.VISIBLE)
        val media = GlazoraMediaListenerService.getActiveMediaInfo(context)
        if (media != null && !media.hasPermission) {
            views.setViewVisibility(R.id.widget_music_art, View.GONE)
            views.setTextViewText(R.id.widget_music_title, "Tap to allow")
            views.setTextViewText(R.id.widget_music_artist, "Notification Access")
            val settingsPi = PendingIntent.getActivity(
                context,
                appWidgetId + 8000,
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, settingsPi)
            views.setOnClickPendingIntent(R.id.btn_music_prev, settingsPi)
            views.setOnClickPendingIntent(R.id.btn_music_play, settingsPi)
            views.setOnClickPendingIntent(R.id.btn_music_next, settingsPi)
            return
        }

        if (media?.albumArt != null) {
            views.setViewVisibility(R.id.widget_music_art, View.VISIBLE)
            views.setImageViewBitmap(R.id.widget_music_art, media.albumArt)
        } else {
            views.setViewVisibility(R.id.widget_music_art, View.GONE)
        }
        views.setTextViewText(
            R.id.widget_music_title,
            media?.title ?: context.getString(R.string.widget_music_idle)
        )
        views.setTextViewText(
            R.id.widget_music_artist,
            media?.artist?.ifBlank { context.getString(R.string.widget_music_tap_hint) }
                ?: context.getString(R.string.widget_music_tap_hint)
        )
        views.setImageViewResource(
            R.id.btn_music_play,
            if (media?.isPlaying == true) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        )
        views.setOnClickPendingIntent(R.id.btn_music_prev, prevPi)
        views.setOnClickPendingIntent(R.id.btn_music_play, playPi)
        views.setOnClickPendingIntent(R.id.btn_music_next, nextPi)
    }

    fun bindAppFolder(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        val apps = PhaseDShortcutsHelper.installedFolderApps(context, config.dockApps, maxCount = 6)
        bindShortcutRow(context, views, apps, config.primaryColorHex.toInt(), appWidgetId, "Pick apps", 9000)
    }

    fun bindAiShortcuts(context: Context, views: RemoteViews, config: WidgetConfig, appWidgetId: Int) {
        val apps = PhaseDShortcutsHelper.installedAiApps(context)
        bindShortcutRow(context, views, apps, config.primaryColorHex.toInt(), appWidgetId, "No AI apps", 9500)
    }

    fun bindSearchWithVoiceAndLens(context: Context, views: RemoteViews, appWidgetId: Int) {
        views.setViewVisibility(R.id.widget_search_container, View.VISIBLE)
        val webIntent = PhaseDShortcutsHelper.resolveWebSearchIntent(context)
        val webPi = PendingIntent.getActivity(
            context, appWidgetId + 7100, webIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_search_web, webPi)
        views.setOnClickPendingIntent(R.id.widget_search_hint, webPi)

        if (PhaseDShortcutsHelper.isVoiceSearchAvailable(context)) {
            views.setViewVisibility(R.id.btn_search_voice, View.VISIBLE)
            val voiceIntent = Intent(RecognizerIntent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            views.setOnClickPendingIntent(
                R.id.btn_search_voice,
                PendingIntent.getActivity(
                    context, appWidgetId + 7200, voiceIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.btn_search_voice, View.GONE)
        }

        val lensIntent = PhaseDShortcutsHelper.resolveLensIntent(context)
        if (lensIntent != null) {
            views.setViewVisibility(R.id.btn_search_lens, View.VISIBLE)
            views.setOnClickPendingIntent(
                R.id.btn_search_lens,
                PendingIntent.getActivity(
                    context, appWidgetId + 7300, lensIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            views.setViewVisibility(R.id.btn_search_lens, View.GONE)
        }
    }

    private fun bindShortcutRow(
        context: Context,
        views: RemoteViews,
        apps: List<com.example.util.InstalledShortcut>,
        accentColor: Int,
        appWidgetId: Int,
        emptyLabel: String,
        reqBase: Int
    ) {
        views.setViewVisibility(R.id.widget_dock_container, View.VISIBLE)
        val pm = context.packageManager
        if (apps.isEmpty()) {
            dockSlotIds.forEachIndexed { idx, slotId ->
                views.setViewVisibility(slotId, if (idx == 0) View.VISIBLE else View.GONE)
            }
            views.setImageViewBitmap(
                dockIconIds[0],
                GlassWidgetRenderer.renderMonogramAvatarBitmap("+", accentColor, 84)
            )
            views.setTextViewText(dockLabelIds[0], emptyLabel)
            views.setOnClickPendingIntent(
                dockSlotIds[0],
                PendingIntent.getActivity(
                    context, appWidgetId + reqBase,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return
        }

        dockSlotIds.forEachIndexed { idx, slotId ->
            val entry = apps.getOrNull(idx)
            val launch = entry?.let { runCatching { pm.getLaunchIntentForPackage(it.packageName) }.getOrNull() }
            if (entry == null || launch == null) {
                views.setViewVisibility(slotId, View.GONE)
            } else {
                views.setViewVisibility(slotId, View.VISIBLE)
                val iconBmp = runCatching { pm.getApplicationIcon(entry.packageName).toBitmap(96, 96) }.getOrNull()
                views.setImageViewBitmap(
                    dockIconIds[idx],
                    iconBmp ?: GlassWidgetRenderer.renderMonogramAvatarBitmap(entry.label, accentColor, 84)
                )
                views.setTextViewText(dockLabelIds[idx], entry.label.take(8))
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                views.setOnClickPendingIntent(
                    slotId,
                    PendingIntent.getActivity(
                        context, appWidgetId * 10 + idx + reqBase, launch,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }
        }
    }
}
