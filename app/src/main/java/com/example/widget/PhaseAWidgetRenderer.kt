package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.WidgetConfig
import com.example.util.ClockCalendarHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

object PhaseAWidgetRenderer {

    fun renderMonthGridBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val snapshot = ClockCalendarHelper.buildMonthGrid(config.weekStartsOnMonday)
        val isAgenda = config.designId == "month_grid_agenda"
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)

        val padX = w * 0.06f
        val padY = h * 0.09f

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.095f * config.textScale).coerceIn(14f, 34f)
            textAlign = Paint.Align.LEFT
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.072f * config.textScale).coerceIn(12f, 24f)
            textAlign = Paint.Align.RIGHT
        }
        val headerY = padY + headerPaint.textSize * 0.85f
        canvas.drawText(snapshot.monthTitle.uppercase(), padX, headerY, headerPaint)
        val rightMeta = if (isAgenda) "DAY ${snapshot.dayOfYear}/${snapshot.daysInYear}" else snapshot.year.toString()
        canvas.drawText(rightMeta, w - padX, headerY, metaPaint)

        val colW = (w - padX * 2f) / 7f
        val dowTop = headerY + h * 0.08f
        val dowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 255, 255, 255)
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(colW, h * 0.085f) * 0.56f * config.textScale).coerceIn(11f, 22f)
            textAlign = Paint.Align.CENTER
        }
        snapshot.weekdayHeaders.forEachIndexed { col, label ->
            canvas.drawText(label, padX + col * colW + colW / 2f, dowTop, dowPaint)
        }

        val rows = snapshot.cells.chunked(7)
        val gridTop = dowTop + h * 0.05f
        val availH = (h - padY - gridTop).coerceAtLeast(60f)
        val rowH = availH / rows.size.coerceAtLeast(1)

        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = (min(colW, rowH) * 0.52f * config.textScale).coerceIn(11f, 26f)
            textAlign = Paint.Align.CENTER
        }
        val todayBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val fm = dayPaint.fontMetrics

        rows.forEachIndexed { r, week ->
            val cy = gridTop + r * rowH + rowH / 2f
            week.forEachIndexed { c, cell ->
                val cx = padX + c * colW + colW / 2f
                if (cell.isToday) {
                    val radius = (min(colW, rowH) * 0.42f).coerceAtLeast(10f)
                    canvas.drawCircle(cx, cy, radius, todayBg)
                    dayPaint.color = Color.rgb(6, 9, 19)
                    dayPaint.typeface = Typeface.create(tf, Typeface.BOLD)
                } else {
                    dayPaint.typeface = tf
                    dayPaint.color = when {
                        !cell.isCurrentMonth -> Color.argb(68, 255, 255, 255)
                        cell.isWeekend && isAgenda -> accent
                        else -> Color.argb(235, 255, 255, 255)
                    }
                }
                val textY = cy - (fm.ascent + fm.descent) / 2f
                canvas.drawText(cell.dayOfMonth.toString(), cx, textY, dayPaint)
            }
        }
        return bitmap
    }

    fun renderDateCardsBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val now = Date()
        val isRibbon = config.designId == "date_cards_ribbon"
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = GlassWidgetRenderer.loadTypeface(context, config.fontChoice)

        if (!isRibbon) {
            // Split Folio
            val cx = w / 2f
            val weekday = SimpleDateFormat("EEEE", Locale.getDefault()).format(now).uppercase()
            val dayNum = SimpleDateFormat("dd", Locale.getDefault()).format(now)
            val monthYear = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(now).uppercase()

            val cardRect = RectF(w * 0.16f, h * 0.24f, w * 0.84f, h * 0.74f)
            val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(42, 255, 255, 255) }
            val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = accent
            }
            canvas.drawRoundRect(cardRect, 28f, 28f, cardBg)
            canvas.drawRoundRect(cardRect, 28f, 28f, cardStroke)

            val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.095f * config.textScale).coerceIn(13f, 28f)
                textAlign = Paint.Align.CENTER
            }
            val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.34f * config.textScale).coerceIn(34f, 108f)
                textAlign = Paint.Align.CENTER
            }
            val botPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(215, 255, 255, 255)
                typeface = tf
                textSize = (min(w, h) * 0.09f * config.textScale).coerceIn(13f, 26f)
                textAlign = Paint.Align.CENTER
            }
            val fm = dayPaint.fontMetrics
            canvas.drawText(weekday, cx, h * 0.18f, topPaint)
            canvas.drawText(dayNum, cx, cardRect.centerY() - (fm.ascent + fm.descent) / 2f, dayPaint)
            canvas.drawText(monthYear, cx, h * 0.88f, botPaint)
        } else {
            // Week Strip (7-day horizontal ribbon)
            val strip = ClockCalendarHelper.buildWeekStrip(config.weekStartsOnMonday)
            val padX = w * 0.05f
            val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.13f * config.textScale).coerceIn(13f, 26f)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(
                SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(now).uppercase(),
                padX,
                h * 0.25f,
                monthPaint
            )

            val gap = 8f
            val pillW = (w - padX * 2f - gap * 6f) / 7f
            val top = h * 0.35f
            val bot = h * 0.88f

            val dowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(pillW, bot - top) * 0.28f * config.textScale).coerceIn(11f, 20f)
                textAlign = Paint.Align.CENTER
            }
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(pillW, bot - top) * 0.40f * config.textScale).coerceIn(13f, 30f)
                textAlign = Paint.Align.CENTER
            }

            strip.forEachIndexed { i, item ->
                val left = padX + i * (pillW + gap)
                val rect = RectF(left, top, left + pillW, bot)
                val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (item.isToday) accent else Color.argb(30, 255, 255, 255)
                }
                canvas.drawRoundRect(rect, 18f, 18f, bg)
                dowPaint.color = if (item.isToday) Color.rgb(6, 9, 19) else Color.argb(170, 255, 255, 255)
                numPaint.color = if (item.isToday) Color.rgb(6, 9, 19) else Color.WHITE
                canvas.drawText(item.shortDay, rect.centerX(), top + (bot - top) * 0.36f, dowPaint)
                canvas.drawText(item.dayOfMonth.toString(), rect.centerX(), top + (bot - top) * 0.78f, numPaint)
            }
        }
        return bitmap
    }

    fun renderAnalogDialBackdrop(config: WidgetConfig, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = size / 2f
        val cy = size / 2f
        val r = size * 0.44f
        val accent = config.primaryColorHex.toInt()
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accent
        }
        canvas.drawCircle(cx, cy, r, ringPaint)
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 12) {
            val angle = Math.toRadians(i * 30.0 - 90.0)
            val major = i % 3 == 0
            tickPaint.color = if (major) accent else Color.argb(160, 255, 255, 255)
            tickPaint.strokeWidth = if (major) 5f else 2.5f
            val inner = r * (if (major) 0.78f else 0.86f)
            canvas.drawLine(
                (cx + inner * kotlin.math.cos(angle)).toFloat(),
                (cy + inner * kotlin.math.sin(angle)).toFloat(),
                (cx + r * 0.94f * kotlin.math.cos(angle)).toFloat(),
                (cy + r * 0.94f * kotlin.math.sin(angle)).toFloat(),
                tickPaint
            )
        }
        return bitmap
    }
}
