package com.example.widget

import android.app.PendingIntent
import android.content.Context
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.model.WidgetConfig
import com.example.util.ClockCalendarHelper
import java.util.TimeZone
import kotlin.math.min

object PhaseAWidgetBinder {

    private val wcRowIds = intArrayOf(R.id.wc_row_0, R.id.wc_row_1, R.id.wc_row_2)
    private val wcCityIds = intArrayOf(R.id.wc_city_0, R.id.wc_city_1, R.id.wc_city_2)
    private val wcOffsetIds = intArrayOf(R.id.wc_offset_0, R.id.wc_offset_1, R.id.wc_offset_2)
    private val wcClockIds = intArrayOf(R.id.wc_clock_0, R.id.wc_clock_1, R.id.wc_clock_2)

    fun bindAnalogClock(
        views: RemoteViews,
        config: WidgetConfig,
        widthPx: Int,
        heightPx: Int,
        tapIntent: PendingIntent
    ) {
        views.setViewVisibility(R.id.widget_analog_container, View.VISIBLE)
        val dialSize = min(widthPx, heightPx).coerceIn(180, 380)
        views.setImageViewBitmap(
            R.id.widget_analog_dial_bg,
            PhaseAWidgetRenderer.renderAnalogDialBackdrop(config, dialSize)
        )
        views.setOnClickPendingIntent(R.id.widget_analog_container, tapIntent)
    }

    fun bindWorldClock(
        views: RemoteViews,
        config: WidgetConfig,
        tapIntent: PendingIntent
    ) {
        views.setViewVisibility(R.id.widget_world_clock_container, View.VISIBLE)
        val isAtlas = config.designId == "world_clock_atlas"
        val slotCount = if (isAtlas) 3 else 2
        val defaultZones = listOf(TimeZone.getDefault().id, "Europe/London", "Asia/Tokyo")
        val zones = List(3) { idx -> config.worldClockZones.getOrElse(idx) { defaultZones[idx] } }
        val fmt = if (config.use24HourClock) "HH:mm" else "h:mm a"
        val accent = config.primaryColorHex.toInt()
        val timeSize = (if (isAtlas) 18f else 22f) * config.textScale

        for (i in 0 until 3) {
            if (i >= slotCount) {
                views.setViewVisibility(wcRowIds[i], View.GONE)
            } else {
                val zoneId = zones[i]
                views.setViewVisibility(wcRowIds[i], View.VISIBLE)
                views.setTextViewText(wcCityIds[i], ClockCalendarHelper.cityLabelForZone(zoneId))
                views.setTextColor(wcCityIds[i], if (i == 0) accent else android.graphics.Color.WHITE)
                views.setTextViewText(wcOffsetIds[i], ClockCalendarHelper.utcOffsetLabel(zoneId))
                views.setCharSequence(wcClockIds[i], "setTimeZone", zoneId)
                views.setCharSequence(wcClockIds[i], "setFormat12Hour", fmt)
                views.setCharSequence(wcClockIds[i], "setFormat24Hour", fmt)
                views.setTextViewTextSize(wcClockIds[i], TypedValue.COMPLEX_UNIT_SP, timeSize.coerceIn(14f, 34f))
            }
        }
        views.setOnClickPendingIntent(R.id.widget_world_clock_container, tapIntent)
    }

    fun bindNextAlarm(
        context: Context,
        views: RemoteViews,
        config: WidgetConfig,
        tapIntent: PendingIntent
    ) {
        views.setViewVisibility(R.id.widget_alarm_container, View.VISIBLE)
        val alarm = ClockCalendarHelper.readNextAlarm(context)
        val accent = config.primaryColorHex.toInt()
        val isBeacon = config.designId == "next_alarm_beacon"
        val fmt = if (config.use24HourClock) "HH:mm" else "h:mm a"

        views.setTextColor(R.id.widget_alarm_label, accent)
        views.setTextViewText(R.id.widget_alarm_label, if (alarm.hasAlarm) "NEXT ALARM" else "ALARM")
        views.setTextViewText(R.id.widget_alarm_time, alarm.timeLabel)
        views.setTextViewTextSize(
            R.id.widget_alarm_time,
            TypedValue.COMPLEX_UNIT_SP,
            ((if (isBeacon) 24f else 20f) * config.textScale).coerceIn(16f, 36f)
        )
        views.setTextViewText(
            R.id.widget_alarm_sub,
            if (alarm.hasAlarm) "${alarm.dayLabel} · ${alarm.countdownLabel}"
            else "No alarm set · Tap to set"
        )
        views.setViewVisibility(R.id.widget_alarm_now_clock, if (isBeacon) View.VISIBLE else View.GONE)
        views.setCharSequence(R.id.widget_alarm_now_clock, "setFormat12Hour", "'Now ' $fmt")
        views.setCharSequence(R.id.widget_alarm_now_clock, "setFormat24Hour", "'Now ' $fmt")
        views.setOnClickPendingIntent(R.id.widget_alarm_container, tapIntent)
    }
}
