package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioManager
import com.example.model.WidgetConfig
import com.example.util.DeviceControlsHelper
import kotlin.math.min

/**
 * Canvas bitmap renderers for all 7 Phase C Control widgets (both designs each).
 * Scales cleanly across 1x1 through 4x4 launcher sizes.
 */
object PhaseCWidgetRenderer {

    fun renderVolumeBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val vol = DeviceControlsHelper.readVolume(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val padX = w * 0.08f
        val barW = w - padX * 2f

        if (config.designId == "volume_media_strip") {
            drawLabelValue(canvas, tf, accent, "MEDIA VOLUME", "${vol.mediaPercent}%", padX, w - padX, h * 0.34f, min(w, h), config.textScale)
            drawProgressBar(canvas, padX, h * 0.50f, barW, (h * 0.18f).coerceIn(10f, 28f), vol.mediaPercent / 100f, accent)
            drawHint(canvas, tf, if (vol.isMediaMuted) "Muted · Tap to unmute" else "Tap to step media volume", w / 2f, h * 0.86f, min(w, h), config.textScale)
        } else {
            drawLabelValue(canvas, tf, accent, "VOLUME", "${vol.mediaPercent}%", padX, w - padX, h * 0.20f, min(w, h), config.textScale)
            val rows = listOf(
                Triple("Media", vol.mediaPercent, accent),
                Triple("Ring", vol.ringPercent, Color.rgb(226, 232, 240)),
                Triple("Alarm", vol.alarmPercent, Color.rgb(52, 211, 153))
            )
            rows.forEachIndexed { idx, (label, pct, color) ->
                val y = h * (0.37f + idx * 0.21f)
                val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = Color.argb(220, 255, 255, 255)
                    typeface = tf
                    textSize = (min(w, h) * 0.095f * config.textScale).coerceIn(11f, 22f)
                }
                val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = Color.WHITE
                    typeface = Typeface.create(tf, Typeface.BOLD)
                    textSize = lblPaint.textSize
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText(label, padX, y, lblPaint)
                canvas.drawText("$pct%", w - padX, y, pctPaint)
                drawProgressBar(canvas, padX, y + 6f, barW, (h * 0.055f).coerceIn(6f, 14f), pct / 100f, color)
            }
        }
        return bitmap
    }

    fun renderSoundModeBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val mode = DeviceControlsHelper.readSoundMode(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)

        if (config.designId == "sound_mode_tiles") {
            val padX = w * 0.06f
            val gap = w * 0.03f
            val tileW = (w - padX * 2f - gap * 2f) / 3f
            val tileTop = h * 0.20f
            val tileBottom = h * 0.80f
            val items = listOf(
                Triple("SOUND", mode.ringerMode == AudioManager.RINGER_MODE_NORMAL, accent),
                Triple("VIBRATE", mode.ringerMode == AudioManager.RINGER_MODE_VIBRATE, accent),
                Triple(if (mode.hasDndAccess) "SILENT" else "ALLOW", mode.ringerMode == AudioManager.RINGER_MODE_SILENT, accent)
            )
            items.forEachIndexed { idx, (label, active, color) ->
                val left = padX + idx * (tileW + gap)
                val rect = RectF(left, tileTop, left + tileW, tileBottom)
                val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = if (active) Color.argb(120, Color.red(color), Color.green(color), Color.blue(color))
                    else Color.argb(32, 255, 255, 255)
                }
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = if (active) 3f else 1.5f
                    this.color = if (active) color else Color.argb(55, 255, 255, 255)
                }
                canvas.drawRoundRect(rect, 18f, 18f, bg)
                canvas.drawRoundRect(rect, 18f, 18f, stroke)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = if (active) Color.WHITE else Color.argb(175, 255, 255, 255)
                    typeface = Typeface.create(tf, Typeface.BOLD)
                    textSize = (min(tileW, tileBottom - tileTop) * 0.22f * config.textScale).coerceIn(11f, 22f)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(label, rect.centerX(), rect.centerY() + p.textSize * 0.34f, p)
            }
        } else {
            val hint = if (mode.hasDndAccess) "Tap to cycle" else "DND needed for Silent"
            drawCenteredControl(canvas, tf, accent, "SOUND MODE", mode.label.uppercase(), hint, true, w, h, config.textScale)
        }
        return bitmap
    }

    fun renderTorchBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val torch = DeviceControlsHelper.readTorch(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val status = when {
            !torch.hasFlash -> "NO FLASH"
            torch.isEnabled -> "ON"
            else -> "OFF"
        }
        val hint = if (torch.hasFlash) "Tap to toggle" else "Not on device"
        drawCenteredControl(canvas, tf, accent, "TORCH", status, hint, torch.isEnabled, w, h, config.textScale)
        return bitmap
    }

    fun renderWifiBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val wifi = DeviceControlsHelper.readWifi(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        drawCenteredControl(canvas, tf, accent, "WI-FI", wifi.label.uppercase(), "Tap for Internet panel", wifi.isEnabled || wifi.isConnected, w, h, config.textScale)
        return bitmap
    }

    fun renderBluetoothBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val bt = DeviceControlsHelper.readBluetooth(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val hint = when {
            !bt.hasAdapter -> "Not on device"
            !bt.hasPermission -> "Tap for Bluetooth settings"
            else -> "Tap for paired devices"
        }
        drawCenteredControl(canvas, tf, accent, "BLUETOOTH", bt.label.uppercase(), hint, bt.isEnabled, w, h, config.textScale)
        return bitmap
    }

    fun renderMobileDataBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val data = DeviceControlsHelper.readMobileData(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        val status = if (data.isConnected) "ACTIVE" else "STANDBY"
        drawCenteredControl(canvas, tf, accent, data.carrierLabel.uppercase().take(16), status, "Tap for Internet panel", data.isConnected, w, h, config.textScale)
        return bitmap
    }

    fun renderDarkModeBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val dm = DeviceControlsHelper.readDarkMode(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)
        drawCenteredControl(canvas, tf, accent, "THEME MODE", "${dm.label.uppercase()} MODE", "Tap for Display settings", dm.isDarkMode, w, h, config.textScale)
        return bitmap
    }

    private fun drawCenteredControl(
        canvas: Canvas,
        tf: Typeface,
        accent: Int,
        title: String,
        value: String,
        hint: String,
        active: Boolean,
        w: Int,
        h: Int,
        textScale: Float
    ) {
        val cx = w / 2f
        val minDim = min(w, h)
        val dotColor = if (active) accent else Color.argb(95, 255, 255, 255)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dotColor }
        canvas.drawCircle(cx, h * 0.22f, (minDim * 0.045f).coerceIn(5f, 12f), dotPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (minDim * 0.11f * textScale).coerceIn(11f, 22f)
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (minDim * 0.20f * textScale).coerceIn(14f, 40f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, cx, h * 0.40f, titlePaint)
        canvas.drawText(value, cx, h * 0.64f, valPaint)
        drawHint(canvas, tf, hint, cx, h * 0.84f, minDim, textScale)
    }

    private fun drawLabelValue(
        canvas: Canvas,
        tf: Typeface,
        accent: Int,
        label: String,
        value: String,
        leftX: Float,
        rightX: Float,
        y: Float,
        minDim: Int,
        textScale: Float
    ) {
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (minDim * 0.12f * textScale).coerceIn(11f, 24f)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (minDim * 0.14f * textScale).coerceIn(12f, 28f)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(label, leftX, y, lblPaint)
        canvas.drawText(value, rightX, y, valPaint)
    }

    private fun drawProgressBar(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, frac: Float, color: Int) {
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.argb(52, 255, 255, 255) }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), h / 2f, h / 2f, track)
        canvas.drawRoundRect(RectF(x, y, x + w * frac.coerceIn(0.05f, 1f), y + h), h / 2f, h / 2f, fill)
    }

    private fun drawHint(canvas: Canvas, tf: Typeface, text: String, cx: Float, y: Float, minDim: Int, textScale: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(185, 255, 255, 255)
            typeface = tf
            textSize = (minDim * 0.085f * textScale).coerceIn(10f, 18f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text, cx, y, p)
    }
}
