package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.WidgetConfigStore
import com.example.model.WidgetCatalog
import com.example.model.WidgetConfig
import com.example.model.WidgetType
import com.example.util.DeviceCapabilities
import com.example.util.DeviceControlsHelper
import com.example.util.TapActionTarget
import kotlinx.coroutines.runBlocking

class GlazoraWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE_TORCH = "com.example.glazora.ACTION_TOGGLE_TORCH"
        const val ACTION_OPEN_WIFI = "com.example.glazora.ACTION_OPEN_WIFI"
        const val ACTION_OPEN_BT = "com.example.glazora.ACTION_OPEN_BT"
        const val ACTION_OPEN_DATA = "com.example.glazora.ACTION_OPEN_DATA"
        const val ACTION_OPEN_AIRPLANE = "com.example.glazora.ACTION_OPEN_AIRPLANE"
        const val ACTION_MEDIA_PREV = "com.example.glazora.ACTION_MEDIA_PREV"
        const val ACTION_MEDIA_PLAY_PAUSE = "com.example.glazora.ACTION_MEDIA_PLAY_PAUSE"
        const val ACTION_MEDIA_NEXT = "com.example.glazora.ACTION_MEDIA_NEXT"
        const val ACTION_REFRESH_WIDGET = "com.example.glazora.ACTION_REFRESH_WIDGET"
        const val ACTION_PINNED_SUCCESS = "com.example.glazora.ACTION_PINNED_SUCCESS"
        const val ACTION_STEP_VOLUME = "com.example.glazora.ACTION_STEP_VOLUME"
        const val ACTION_CYCLE_SOUND_MODE = "com.example.glazora.ACTION_CYCLE_SOUND_MODE"
        const val ACTION_OPEN_DISPLAY = "com.example.glazora.ACTION_OPEN_DISPLAY"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GlazoraWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, GlazoraWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }

        fun updateSingleWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val store = WidgetConfigStore(context)
            val config = runBlocking { store.getPinnedConfig(appWidgetId) }
                ?: WidgetConfig.fromDesign(WidgetCatalog.allDesigns.first())
            val design = WidgetCatalog.allDesigns.firstOrNull { it.id == config.designId }
                ?: WidgetCatalog.allDesigns.first()

            val options = manager.getAppWidgetOptions(appWidgetId)
            val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180).coerceAtLeast(100)
            val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 90).coerceAtLeast(60)
            val widthPx = (minW * 2.6f).toInt().coerceIn(220, 740)
            val heightPx = (minH * 2.6f).toInt().coerceIn(140, 560)

            val views = RemoteViews(context.packageName, R.layout.widget_glazora_host)
            views.setImageViewBitmap(
                R.id.widget_glass_bg,
                GlassWidgetRenderer.renderGlassPanelBitmap(config, widthPx, heightPx)
            )

            // Hide all content containers first
            views.setViewVisibility(R.id.widget_content_image, View.GONE)
            views.setViewVisibility(R.id.widget_clock_container, View.GONE)
            views.setViewVisibility(R.id.widget_tools_container, View.GONE)
            views.setViewVisibility(R.id.widget_search_container, View.GONE)
            views.setViewVisibility(R.id.widget_music_container, View.GONE)
            views.setViewVisibility(R.id.widget_dock_container, View.GONE)
            views.setViewVisibility(R.id.widget_note_container, View.GONE)
            views.setViewVisibility(R.id.widget_calc_container, View.GONE)
            views.setViewVisibility(R.id.widget_contacts_container, View.GONE)
            views.setViewVisibility(R.id.widget_analog_container, View.GONE)
            views.setViewVisibility(R.id.widget_world_clock_container, View.GONE)
            views.setViewVisibility(R.id.widget_alarm_container, View.GONE)
            views.setViewVisibility(R.id.widget_text_label, View.GONE)

            val openAppIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val tapTarget: TapActionTarget? = when (design.type) {
                WidgetType.DIGITAL_CLOCK, WidgetType.ANALOG_CLOCK,
                WidgetType.WORLD_CLOCK, WidgetType.NEXT_ALARM -> TapActionTarget.CLOCK
                WidgetType.CALENDAR, WidgetType.YEAR_PROGRESS,
                WidgetType.MONTH_GRID, WidgetType.DATE_CARDS -> TapActionTarget.CALENDAR
                WidgetType.MUSIC_PLAYER, WidgetType.MUSIC_STUDIO -> TapActionTarget.MUSIC
                WidgetType.PHOTO -> TapActionTarget.PHOTO
                else -> null
            }
            val rootTapIntent = if (tapTarget != null) {
                PendingIntent.getActivity(
                    context,
                    appWidgetId + 10_000,
                    Intent(context, TapDispatchActivity::class.java).apply {
                        putExtra(TapDispatchActivity.EXTRA_TARGET_KEY, tapTarget.key)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                openAppIntent
            }
            views.setOnClickPendingIntent(R.id.widget_root, rootTapIntent)

            when (design.type) {
                WidgetType.DIGITAL_CLOCK -> {
                    views.setViewVisibility(R.id.widget_clock_container, View.VISIBLE)
                    val clockFmt = if (config.use24HourClock) "HH:mm" else "h:mm a"
                    views.setCharSequence(R.id.widget_text_clock, "setFormat12Hour", clockFmt)
                    views.setCharSequence(R.id.widget_text_clock, "setFormat24Hour", clockFmt)
                    views.setTextViewTextSize(
                        R.id.widget_text_clock,
                        android.util.TypedValue.COMPLEX_UNIT_SP,
                        (30f * config.textScale).coerceIn(18f, 48f)
                    )
                    views.setTextColor(R.id.widget_text_date, config.primaryColorHex.toInt())
                    views.setOnClickPendingIntent(R.id.widget_clock_container, rootTapIntent)
                }

                WidgetType.QUICK_TOOLS -> {
                    views.setViewVisibility(R.id.widget_tools_container, View.VISIBLE)
                    val hasFlash = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
                    views.setViewVisibility(R.id.btn_tool_torch, if (hasFlash) View.VISIBLE else View.GONE)
                    views.setOnClickPendingIntent(R.id.btn_tool_torch, broadcastIntent(context, ACTION_TOGGLE_TORCH, 10))
                    views.setOnClickPendingIntent(R.id.btn_tool_wifi, broadcastIntent(context, ACTION_OPEN_WIFI, 11))
                    views.setOnClickPendingIntent(R.id.btn_tool_bt, broadcastIntent(context, ACTION_OPEN_BT, 12))
                    views.setOnClickPendingIntent(R.id.btn_tool_data, broadcastIntent(context, ACTION_OPEN_DATA, 13))
                    views.setOnClickPendingIntent(R.id.btn_tool_airplane, broadcastIntent(context, ACTION_OPEN_AIRPLANE, 14))
                }

                WidgetType.SEARCH_BAR, WidgetType.SEARCH_LENS -> {
                    PhaseDWidgetBinder.bindSearchWithVoiceAndLens(context, views, appWidgetId)
                }

                WidgetType.MUSIC_PLAYER, WidgetType.MUSIC_STUDIO -> {
                    PhaseDWidgetBinder.bindMusicWithArt(
                        context = context,
                        views = views,
                        prevPi = broadcastIntent(context, ACTION_MEDIA_PREV, 30),
                        playPi = broadcastIntent(context, ACTION_MEDIA_PLAY_PAUSE, 31),
                        nextPi = broadcastIntent(context, ACTION_MEDIA_NEXT, 32),
                        appWidgetId = appWidgetId
                    )
                }

                WidgetType.APP_FOLDER -> PhaseDWidgetBinder.bindAppFolder(context, views, config, appWidgetId)
                WidgetType.AI_SHORTCUTS -> PhaseDWidgetBinder.bindAiShortcuts(context, views, config, appWidgetId)

                WidgetType.ANALOG_CLOCK -> PhaseAWidgetBinder.bindAnalogClock(views, config, widthPx, heightPx, rootTapIntent)
                WidgetType.WORLD_CLOCK -> PhaseAWidgetBinder.bindWorldClock(views, config, rootTapIntent)
                WidgetType.NEXT_ALARM -> PhaseAWidgetBinder.bindNextAlarm(context, views, config, rootTapIntent)
                WidgetType.APP_DOCK -> Phase3WidgetBinder.bindAppDock(context, views, config, appWidgetId)
                WidgetType.NOTE_CHECKLIST -> Phase3WidgetBinder.bindNoteChecklist(context, views, config, appWidgetId)
                WidgetType.CALCULATOR -> Phase3WidgetBinder.bindCalculator(context, views, config, appWidgetId)
                WidgetType.FAV_CONTACTS -> Phase3WidgetBinder.bindFavContacts(context, views, config, appWidgetId)

                else -> {
                    val bmp = GlassWidgetRenderer.renderWidgetContentBitmap(context, design.type, config, widthPx, heightPx)
                    if (bmp != null) {
                        views.setViewVisibility(R.id.widget_content_image, View.VISIBLE)
                        views.setImageViewBitmap(R.id.widget_content_image, bmp)
                    } else {
                        views.setViewVisibility(R.id.widget_text_label, View.VISIBLE)
                        views.setTextViewText(R.id.widget_text_label, config.label.ifBlank { design.title })
                    }
                    if ((design.type == WidgetType.DATA_USAGE || design.type == WidgetType.SCREEN_TIME) &&
                        !DeviceCapabilities.read(context).usageAccessGranted
                    ) {
                        val settingsIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            PendingIntent.getActivity(context, 40, settingsIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                        )
                    } else if (design.type == WidgetType.STEP_COUNTER && !DeviceCapabilities.read(context).activityRecognitionGranted) {
                        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent)
                    } else if (design.type == WidgetType.VOLUME_CONTROL) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_STEP_VOLUME, appWidgetId + 200)
                        )
                    } else if (design.type == WidgetType.SOUND_MODE) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_CYCLE_SOUND_MODE, appWidgetId + 210)
                        )
                    } else if (design.type == WidgetType.TORCH_CONTROL) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_TOGGLE_TORCH, appWidgetId + 220)
                        )
                    } else if (design.type == WidgetType.WIFI_CONTROL) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_OPEN_WIFI, appWidgetId + 230)
                        )
                    } else if (design.type == WidgetType.BLUETOOTH_CONTROL) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_OPEN_BT, appWidgetId + 240)
                        )
                    } else if (design.type == WidgetType.MOBILE_DATA) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_OPEN_DATA, appWidgetId + 250)
                        )
                    } else if (design.type == WidgetType.DARK_MODE) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_OPEN_DISPLAY, appWidgetId + 260)
                        )
                    } else if (
                        design.type == WidgetType.NET_SPEED ||
                        design.type == WidgetType.BATTERY ||
                        design.type == WidgetType.BATTERY_CELLS ||
                        design.type == WidgetType.BATTERY_DOTS ||
                        design.type == WidgetType.MEMORY_RAM ||
                        design.type == WidgetType.STORAGE ||
                        design.type == WidgetType.UPTIME ||
                        design.type == WidgetType.SCREEN_TIME ||
                        design.type == WidgetType.STEP_COUNTER ||
                        design.type == WidgetType.DEVICE_INFO ||
                        design.type == WidgetType.DAY_COUNTER
                    ) {
                        views.setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, ACTION_REFRESH_WIDGET, appWidgetId + 100)
                        )
                    }
                }
            }

            manager.updateAppWidget(appWidgetId, views)
        }

        private fun broadcastIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, GlazoraWidgetProvider::class.java).apply { this.action = action }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun toggleTorch(context: Context) {
            DeviceControlsHelper.toggleTorch(context)
            updateAllWidgets(context)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateSingleWidget(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val store = WidgetConfigStore(context)
        runBlocking {
            appWidgetIds.forEach { store.removePinnedConfig(it) }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_TORCH -> toggleTorch(context)
            ACTION_STEP_VOLUME -> {
                DeviceControlsHelper.stepMediaVolume(context, android.media.AudioManager.ADJUST_RAISE)
                updateAllWidgets(context)
            }
            ACTION_CYCLE_SOUND_MODE -> {
                val changed = DeviceControlsHelper.cycleSoundMode(context)
                if (!changed) {
                    DeviceCapabilities.openDndAccessSettings(context)
                }
                updateAllWidgets(context)
            }
            ACTION_OPEN_WIFI -> openSettings(context, Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            ACTION_OPEN_BT -> openSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
            ACTION_OPEN_DATA -> openSettings(context, Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            ACTION_OPEN_AIRPLANE -> openSettings(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
            ACTION_OPEN_DISPLAY -> openSettings(context, Settings.ACTION_DISPLAY_SETTINGS)
            ACTION_MEDIA_PREV, ACTION_MEDIA_PLAY_PAUSE, ACTION_MEDIA_NEXT -> {
                GlazoraMediaListenerService.sendAction(context, intent.action ?: return)
                updateAllWidgets(context)
            }
            ACTION_REFRESH_WIDGET -> updateAllWidgets(context)
            Phase3WidgetBinder.ACTION_TOGGLE_TASK -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                val taskId = intent.getStringExtra(Phase3WidgetBinder.EXTRA_TASK_ID) ?: return
                Phase3WidgetBinder.handleToggleTask(context, id, taskId)
            }
            Phase3WidgetBinder.ACTION_CALC_KEY -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                val key = intent.getStringExtra(Phase3WidgetBinder.EXTRA_CALC_KEY) ?: return
                Phase3WidgetBinder.handleCalcKey(context, id, key)
            }
            ACTION_PINNED_SUCCESS -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    runBlocking { WidgetConfigStore(context).bindPendingConfigToAppWidgetId(id) }
                    updateSingleWidget(context, AppWidgetManager.getInstance(context), id)
                }
            }
        }
    }

    private fun openSettings(context: Context, action: String) {
        runCatching {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}
