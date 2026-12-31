package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.WidgetConfig
import com.example.util.DeviceTelemetryHelper
import java.util.Locale
import kotlin.math.min

object PhaseBWidgetRenderer {

    fun renderBatteryDotsBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val bat = DeviceTelemetryHelper.readBattery(context)
        val isBars = config.designId == "battery_dots_bars"
        val accent = if (bat.isCharging) Color.rgb(52, 211, 153) else config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val padX = w * 0.08f

        if (!isBars) {
            // 12 LED Dot Matrix
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.14f * config.textScale).coerceIn(13f, 28f)
            }
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.22f * config.textScale).coerceIn(18f, 40f)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(if (bat.isCharging) "CHARGING" else "BATTERY", padX, h * 0.34f, titlePaint)
            canvas.drawText("${bat.percent}%", w - padX, h * 0.36f, pctPaint)

            val total = 12
            val lit = ((bat.percent / 100f) * total).toInt().coerceIn(if (bat.percent > 0) 1 else 0, total)
            val span = w - padX * 2f
            val step = span / total
            val radius = (min(step * 0.34f, h * 0.16f)).coerceIn(6f, 20f)
            val cy = h * 0.68f
            val onPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            val offPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
            for (i in 0 until total) {
                canvas.drawCircle(padX + i * step + step / 2f, cy, radius, if (i < lit) onPaint else offPaint)
            }
        } else {
            // 5 Vertical Volt Bars + Temperature
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(13f, 26f)
            }
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.32f * config.textScale).coerceIn(24f, 68f)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(200, 255, 255, 255)
                typeface = tf
                textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(12f, 24f)
            }
            canvas.drawText("VOLT BARS", padX, h * 0.25f, titlePaint)
            canvas.drawText("${bat.percent}%", padX, h * 0.60f, pctPaint)
            canvas.drawText("${String.format(Locale.US, "%.1f", bat.tempCelsius)}°C · ${bat.sourceLabel}", padX, h * 0.82f, subPaint)

            val bars = 5
            val lit = ((bat.percent / 100f) * bars).toInt().coerceIn(if (bat.percent > 0) 1 else 0, bars)
            val areaLeft = w * 0.56f
            val areaRight = w - padX
            val gap = 10f
            val barW = ((areaRight - areaLeft - gap * (bars - 1)) / bars).coerceAtLeast(10f)
            val baseBottom = h * 0.82f
            val maxH = h * 0.58f
            val onPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            val offPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
            for (i in 0 until bars) {
                val left = areaLeft + i * (barW + gap)
                val barH = maxH * (0.34f + i * 0.165f)
                canvas.drawRoundRect(
                    RectF(left, baseBottom - barH, left + barW, baseBottom),
                    10f, 10f,
                    if (i < lit) onPaint else offPaint
                )
            }
        }
        return bitmap
    }

    fun renderMemoryBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val mem = DeviceTelemetryHelper.readMemory(context)
        val pct = (mem.usedFraction * 100).toInt()
        val usedStr = String.format(Locale.US, "%.1f", mem.usedGb)
        val totalStr = String.format(Locale.US, "%.0f GB", mem.totalGb)
        val freeStr = String.format(Locale.US, "%.1f GB free", mem.freeGb)
        return if (config.designId == "memory_ram_strip") {
            renderBarCard(context, config, w, h, "MEMORY RAM", "$usedStr / $totalStr", freeStr, mem.usedFraction)
        } else {
            renderRingCard(context, config, w, h, "RAM", "$pct%", "$usedStr / $totalStr", mem.usedFraction)
        }
    }

    fun renderStorageBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val disk = DeviceTelemetryHelper.readStorage()
        val pct = (disk.usedFraction * 100).toInt()
        val usedTotal = String.format(Locale.US, "%.0f / %.0f GB", disk.usedGb, disk.totalGb)
        val freeStr = String.format(Locale.US, "%.0f GB free", disk.freeGb)
        return if (config.designId == "storage_vault_bar") {
            renderBarCard(context, config, w, h, "STORAGE", usedTotal, freeStr, disk.usedFraction)
        } else {
            renderRingCard(context, config, w, h, "DISK", "$pct%", freeStr, disk.usedFraction)
        }
    }

    fun renderUptimeBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val up = DeviceTelemetryHelper.readUptime()
        val main = if (up.days > 0) "${up.days}d ${up.hours}h" else "${up.hours}h ${up.minutes}m"
        return if (config.designId == "uptime_pulse") {
            renderRingCard(context, config, w, h, "AWAKE", main, "${up.awakePercent}% active", up.awakePercent / 100f)
        } else {
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val accent = config.primaryColorHex.toInt()
            val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
            val cx = w / 2f
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.14f * config.textScale).coerceIn(13f, 26f)
                textAlign = Paint.Align.CENTER
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.34f * config.textScale).coerceIn(22f, 64f)
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 255, 255, 255)
                typeface = tf
                textSize = (min(w, h) * 0.12f * config.textScale).coerceIn(12f, 22f)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("SYSTEM UPTIME", cx, h * 0.28f, lblPaint)
            canvas.drawText(main, cx, h * 0.62f, valPaint)
            canvas.drawText("Running since last boot", cx, h * 0.84f, subPaint)
            bitmap
        }
    }

    fun renderScreenTimeBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val st = DeviceTelemetryHelper.readScreenTime(context)
        if (!st.hasPermission) {
            return renderPermissionPrompt(context, config, w, h, "SCREEN TIME", "Tap to allow")
        }
        val totalStr = DeviceTelemetryHelper.formatDuration(st.totalMillis)
        if (config.designId != "screen_time_apps") {
            return renderRingCard(
                context, config, w, h, "TODAY",
                totalStr,
                "Screen time",
                (st.totalMillis / (6L * 3600L * 1000L).toFloat()).coerceIn(0.06f, 1f)
            )
        }
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val padX = w * 0.08f
        val hdrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 24f)
        }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.12f * config.textScale).coerceIn(14f, 28f)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("TOP APPS TODAY", padX, h * 0.22f, hdrPaint)
        canvas.drawText(totalStr, w - padX, h * 0.22f, totalPaint)

        val apps = st.topApps
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = tf
            textSize = (min(w, h) * 0.095f * config.textScale).coerceIn(12f, 22f)
        }
        val durPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 255, 255)
            typeface = tf
            textSize = namePaint.textSize
            textAlign = Paint.Align.RIGHT
        }
        if (apps.isEmpty()) {
            canvas.drawText("No usage recorded yet today", padX, h * 0.56f, namePaint)
            return bitmap
        }
        val maxMs = apps.maxOf { it.millis }.coerceAtLeast(1L)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(50, 255, 255, 255) }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        apps.forEachIndexed { i, entry ->
            val y = h * (0.40f + i * 0.22f)
            canvas.drawText(entry.label.take(18), padX, y, namePaint)
            canvas.drawText(DeviceTelemetryHelper.formatDuration(entry.millis), w - padX, y, durPaint)
            val barTop = y + 8f
            val barH = (h * 0.045f).coerceIn(6f, 14f)
            val barW = w - padX * 2f
            canvas.drawRoundRect(RectF(padX, barTop, padX + barW, barTop + barH), 8f, 8f, trackPaint)
            canvas.drawRoundRect(
                RectF(padX, barTop, padX + barW * (entry.millis.toFloat() / maxMs.toFloat()).coerceIn(0.06f, 1f), barTop + barH),
                8f, 8f, fillPaint
            )
        }
        return bitmap
    }

    fun renderStepCounterBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val steps = DeviceTelemetryHelper.readStepsToday(context)
        if (!steps.hasPermission) {
            return renderPermissionPrompt(context, config, w, h, "STEP COUNTER", "Tap to allow")
        }
        if (!steps.hasSensor) {
            return renderPermissionPrompt(context, config, w, h, "STEP COUNTER", "No step sensor")
        }
        val frac = (steps.todaySteps.toFloat() / steps.dailyGoal.toFloat()).coerceIn(0f, 1f)
        val left = (steps.dailyGoal - steps.todaySteps).coerceAtLeast(0)
        return if (config.designId == "step_counter_strip") {
            renderBarCard(context, config, w, h, "STEPS TODAY", "${steps.todaySteps}", "$left steps to goal", frac)
        } else {
            renderRingCard(context, config, w, h, "STEPS", "${steps.todaySteps}", "Goal ${steps.dailyGoal}", frac)
        }
    }

    private fun renderRingCard(
        context: Context,
        config: WidgetConfig,
        w: Int,
        h: Int,
        label: String,
        value: String,
        sub: String,
        fraction: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val cx = w / 2f
        val cy = h * 0.46f
        val r = (min(w, h) * 0.30f).coerceAtLeast(24f)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (r * 0.18f).coerceIn(8f, 20f)
            color = Color.argb(52, 255, 255, 255)
            strokeCap = Paint.Cap.ROUND
        }
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = trackPaint.strokeWidth
            color = accent
            strokeCap = Paint.Cap.ROUND
        }
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(oval, 0f, 360f, false, trackPaint)
        canvas.drawArc(oval, -90f, 360f * fraction.coerceIn(0.03f, 1f), false, arcPaint)

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (r * 0.52f * config.textScale).coerceIn(15f, 44f)
            textAlign = Paint.Align.CENTER
        }
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (r * 0.24f * config.textScale).coerceIn(11f, 22f)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.085f * config.textScale).coerceIn(11f, 22f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(value, cx, cy + valPaint.textSize * 0.22f, valPaint)
        canvas.drawText(label, cx, cy + r * 0.52f, lblPaint)
        canvas.drawText(sub, cx, h * 0.90f, subPaint)
        return bitmap
    }

    private fun renderBarCard(
        context: Context,
        config: WidgetConfig,
        w: Int,
        h: Int,
        label: String,
        value: String,
        sub: String,
        fraction: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val padX = w * 0.08f
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.14f * config.textScale).coerceIn(13f, 24f)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.16f * config.textScale).coerceIn(14f, 30f)
            textAlign = Paint.Align.RIGHT
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.115f * config.textScale).coerceIn(11f, 22f)
        }
        canvas.drawText(label, padX, h * 0.34f, lblPaint)
        canvas.drawText(value, w - padX, h * 0.34f, valPaint)

        val barTop = h * 0.48f
        val barH = (h * 0.18f).coerceIn(12f, 32f)
        val barW = w - padX * 2f
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(52, 255, 255, 255) }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(RectF(padX, barTop, padX + barW, barTop + barH), barH / 2f, barH / 2f, trackPaint)
        canvas.drawRoundRect(
            RectF(padX, barTop, padX + barW * fraction.coerceIn(0.04f, 1f), barTop + barH),
            barH / 2f, barH / 2f, fillPaint
        )
        canvas.drawText(sub, padX, h * 0.86f, subPaint)
        return bitmap
    }

    private fun renderPermissionPrompt(
        context: Context,
        config: WidgetConfig,
        w: Int,
        h: Int,
        title: String,
        actionLabel: String
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val cx = w / 2f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(12f, 24f)
            textAlign = Paint.Align.CENTER
        }
        val msgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.16f * config.textScale).coerceIn(14f, 34f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, cx, h * 0.42f, titlePaint)
        canvas.drawText(actionLabel, cx, h * 0.64f, msgPaint)
        return bitmap
    }
}
