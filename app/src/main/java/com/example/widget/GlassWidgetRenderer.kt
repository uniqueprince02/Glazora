package com.example.widget

import android.app.ActivityManager
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.TrafficStats
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.WidgetConfig
import com.example.model.WidgetFontChoice
import com.example.model.WidgetType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object GlassWidgetRenderer {

    fun loadTypeface(context: Context, choice: WidgetFontChoice): Typeface {
        val resId = when (choice) {
            WidgetFontChoice.PLUS_JAKARTA -> R.font.plus_jakarta_sans
            WidgetFontChoice.CINZEL -> R.font.cinzel
            WidgetFontChoice.JETBRAINS_MONO -> R.font.jetbrains_mono
        }
        return runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
            ?: Typeface.DEFAULT
    }

    /**
     * Simulates real liquid glass on home screen launchers (which cannot blur the live wallpaper)
     * with layered translucent diagonal gradients, a top specular reflection sheen, and a glowing border.
     */
    fun renderGlassPanelBitmap(
        config: WidgetConfig,
        widthPx: Int = 520,
        heightPx: Int = 260
    ): Bitmap {
        val w = widthPx.coerceIn(140, 760)
        val h = heightPx.coerceIn(110, 620)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(4f, 4f, w - 4f, h - 4f)
        val radius = (config.cornerRadiusDp * 2.2f).coerceIn(14f, min(w, h) * 0.45f)

        val primary = config.primaryColorHex.toInt()
        val secondary = if (config.useGradient) config.secondaryColorHex.toInt() else primary
        val bgAlpha = (config.transparency * 255f).toInt().coerceIn(22, 238)

        fun withAlpha(color: Int, alpha: Int): Int =
            Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

        // Base dark translucent liquid glass body
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    withAlpha(primary, (bgAlpha * 0.58f).toInt()),
                    withAlpha(Color.rgb(12, 18, 36), bgAlpha),
                    withAlpha(secondary, (bgAlpha * 0.42f).toInt())
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, basePaint)

        // Top specular reflection highlight
        canvas.save()
        val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h * 0.46f,
                intArrayOf(
                    Color.argb(68, 255, 255, 255),
                    Color.argb(12, 255, 255, 255),
                    Color.TRANSPARENT
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h * 0.46f, sheenPaint)
        canvas.restore()

        // Luminous glass rim / border glow
        val glowAlpha = (45 + config.borderGlow * 185f).toInt().coerceIn(30, 235)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f + config.borderGlow * 2.5f
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    Color.argb(glowAlpha, 255, 255, 255),
                    withAlpha(primary, (glowAlpha * 0.85f).toInt()),
                    Color.argb((glowAlpha * 0.35f).toInt(), 255, 255, 255)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
        return bitmap
    }

    fun renderWidgetContentBitmap(
        context: Context,
        type: WidgetType,
        config: WidgetConfig,
        widthPx: Int = 520,
        heightPx: Int = 260
    ): Bitmap? {
        return when (type) {
            WidgetType.ANALOG_CLOCK -> renderAnalogClockBitmap(config, min(widthPx, heightPx).coerceIn(180, 380))
            WidgetType.BATTERY -> renderBatteryBitmap(context, config, widthPx, heightPx)
            WidgetType.CALENDAR -> renderCalendarBitmap(context, config, widthPx, heightPx)
            WidgetType.NET_SPEED -> renderNetSpeedBitmap(context, config, widthPx, heightPx)
            WidgetType.DATA_USAGE -> renderDataUsageBitmap(context, config, widthPx, heightPx)
            WidgetType.PHOTO -> renderPhotoBitmap(context, config, widthPx, heightPx)
            WidgetType.YEAR_PROGRESS -> renderYearProgressBitmap(context, config, widthPx, heightPx)
            WidgetType.DEVICE_INFO -> renderDeviceInfoBitmap(context, config, widthPx, heightPx)
            WidgetType.DAY_COUNTER -> renderDayCounterBitmap(context, config, widthPx, heightPx)
            WidgetType.BATTERY_CELLS -> renderBatteryStyleBitmap(context, config, widthPx, heightPx)
            WidgetType.MONTH_GRID -> PhaseAWidgetRenderer.renderMonthGridBitmap(context, config, widthPx, heightPx)
            WidgetType.DATE_CARDS -> PhaseAWidgetRenderer.renderDateCardsBitmap(context, config, widthPx, heightPx)
            WidgetType.BATTERY_DOTS -> PhaseBWidgetRenderer.renderBatteryDotsBitmap(context, config, widthPx, heightPx)
            WidgetType.MEMORY_RAM -> PhaseBWidgetRenderer.renderMemoryBitmap(context, config, widthPx, heightPx)
            WidgetType.STORAGE -> PhaseBWidgetRenderer.renderStorageBitmap(context, config, widthPx, heightPx)
            WidgetType.UPTIME -> PhaseBWidgetRenderer.renderUptimeBitmap(context, config, widthPx, heightPx)
            WidgetType.SCREEN_TIME -> PhaseBWidgetRenderer.renderScreenTimeBitmap(context, config, widthPx, heightPx)
            WidgetType.STEP_COUNTER -> PhaseBWidgetRenderer.renderStepCounterBitmap(context, config, widthPx, heightPx)
            WidgetType.VOLUME_CONTROL -> PhaseCWidgetRenderer.renderVolumeBitmap(context, config, widthPx, heightPx)
            WidgetType.SOUND_MODE -> PhaseCWidgetRenderer.renderSoundModeBitmap(context, config, widthPx, heightPx)
            WidgetType.TORCH_CONTROL -> PhaseCWidgetRenderer.renderTorchBitmap(context, config, widthPx, heightPx)
            WidgetType.WIFI_CONTROL -> PhaseCWidgetRenderer.renderWifiBitmap(context, config, widthPx, heightPx)
            WidgetType.BLUETOOTH_CONTROL -> PhaseCWidgetRenderer.renderBluetoothBitmap(context, config, widthPx, heightPx)
            WidgetType.MOBILE_DATA -> PhaseCWidgetRenderer.renderMobileDataBitmap(context, config, widthPx, heightPx)
            WidgetType.DARK_MODE -> PhaseCWidgetRenderer.renderDarkModeBitmap(context, config, widthPx, heightPx)
            else -> null
        }
    }

    private fun renderAnalogClockBitmap(config: WidgetConfig, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = size / 2f
        val cy = size / 2f
        val r = size * 0.42f
        val accent = config.primaryColorHex.toInt()
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR)
        val min = cal.get(Calendar.MINUTE)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accent
        }
        canvas.drawCircle(cx, cy, r, ringPaint)

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val major = i % 3 == 0
            tickPaint.color = if (major) accent else Color.argb(170, 255, 255, 255)
            tickPaint.strokeWidth = if (major) 5f else 2.5f
            val inner = r * (if (major) 0.72f else 0.82f)
            canvas.drawLine(
                (cx + inner * cos(angle)).toFloat(),
                (cy + inner * sin(angle)).toFloat(),
                (cx + r * 0.91f * cos(angle)).toFloat(),
                (cy + r * 0.91f * sin(angle)).toFloat(),
                tickPaint
            )
        }

        val hAngle = ((hour + min / 60.0) * 30.0 - 90.0) * PI / 180.0
        val mAngle = (min * 6.0 - 90.0) * PI / 180.0
        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            color = Color.WHITE
            strokeWidth = 8f
        }
        canvas.drawLine(cx, cy, (cx + r * 0.50f * cos(hAngle)).toFloat(), (cy + r * 0.50f * sin(hAngle)).toFloat(), handPaint)
        handPaint.strokeWidth = 5f
        canvas.drawLine(cx, cy, (cx + r * 0.72f * cos(mAngle)).toFloat(), (cy + r * 0.72f * sin(mAngle)).toFloat(), handPaint)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawCircle(cx, cy, 8f, dotPaint)
        return bitmap
    }

    private fun renderBatteryBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 80
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = loadTypeface(context, config.fontChoice)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.30f * config.textScale).coerceIn(28f, 92f)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = tf
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 34f)
            textAlign = Paint.Align.CENTER
        }

        val cx = w / 2f
        val barW = w * 0.72f
        val barH = 18f
        val barTop = h * 0.68f
        canvas.drawText("$pct%", cx, h * 0.48f, textPaint)
        canvas.drawText(if (charging) "CHARGING" else "BATTERY", cx, h * 0.61f, subPaint)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 255, 255, 255) }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (charging) Color.rgb(52, 211, 153) else accent }
        val trackRect = RectF(cx - barW / 2f, barTop, cx + barW / 2f, barTop + barH)
        val fillRect = RectF(cx - barW / 2f, barTop, cx - barW / 2f + barW * (pct / 100f), barTop + barH)
        canvas.drawRoundRect(trackRect, 12f, 12f, trackPaint)
        canvas.drawRoundRect(fillRect, 12f, 12f, fillPaint)
        return bitmap
    }

    private fun renderCalendarBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val now = Date()
        val dayNum = SimpleDateFormat("dd", Locale.getDefault()).format(now)
        val month = SimpleDateFormat("MMMM", Locale.getDefault()).format(now).uppercase()
        val weekday = SimpleDateFormat("EEEE", Locale.getDefault()).format(now)

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadTypeface(context, config.fontChoice)
        val accent = config.primaryColorHex.toInt()
        val cx = w / 2f

        val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 34f)
            textAlign = Paint.Align.CENTER
        }
        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.42f * config.textScale).coerceIn(36f, 120f)
            textAlign = Paint.Align.CENTER
        }
        val wkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 30f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(month, cx, h * 0.28f, monthPaint)
        canvas.drawText(dayNum, cx, h * 0.68f, dayPaint)
        canvas.drawText(weekday, cx, h * 0.85f, wkPaint)
        return bitmap
    }

    private fun renderNetSpeedBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val rxMb = (TrafficStats.getTotalRxBytes().coerceAtLeast(0L) / (1024f * 1024f))
        val txMb = (TrafficStats.getTotalTxBytes().coerceAtLeast(0L) / (1024f * 1024f))
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadTypeface(context, config.fontChoice)
        val accent = config.primaryColorHex.toInt()

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 28f)
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.22f * config.textScale).coerceIn(22f, 64f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("↓ SESSION RX", w * 0.28f, h * 0.40f, labelPaint)
        canvas.drawText(String.format(Locale.US, "%.1f MB", rxMb), w * 0.28f, h * 0.66f, valPaint)
        labelPaint.color = Color.argb(200, 255, 255, 255)
        canvas.drawText("↑ SESSION TX", w * 0.72f, h * 0.40f, labelPaint)
        canvas.drawText(String.format(Locale.US, "%.1f MB", txMb), w * 0.72f, h * 0.66f, valPaint)
        return bitmap
    }

    private fun renderDataUsageBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val (todayMb, monthMb) = queryNetworkUsageMb(context)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadTypeface(context, config.fontChoice)
        val accent = config.primaryColorHex.toInt()

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 28f)
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.20f * config.textScale).coerceIn(20f, 58f)
            textAlign = Paint.Align.CENTER
        }

        if (todayMb >= 0f) {
            canvas.drawText("TODAY", w * 0.28f, h * 0.40f, labelPaint)
            canvas.drawText(formatMb(todayMb), w * 0.28f, h * 0.66f, valPaint)
            labelPaint.color = Color.argb(210, 255, 255, 255)
            canvas.drawText("MONTH", w * 0.72f, h * 0.40f, labelPaint)
            canvas.drawText(formatMb(monthMb), w * 0.72f, h * 0.66f, valPaint)
        } else {
            canvas.drawText("DATA USAGE", w / 2f, h * 0.44f, labelPaint)
            val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = tf
                textSize = 20f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Tap to grant Usage Access", w / 2f, h * 0.64f, hintPaint)
        }
        return bitmap
    }

    @Suppress("DEPRECATION")
    private fun queryNetworkUsageMb(context: Context): Pair<Float, Float> {
        return try {
            val nsm = context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = cal.timeInMillis
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val startOfMonth = cal.timeInMillis

            val dayBucket = nsm.querySummaryForDevice(ConnectivityManager.TYPE_WIFI, null, startOfDay, now)
            val monthBucket = nsm.querySummaryForDevice(ConnectivityManager.TYPE_WIFI, null, startOfMonth, now)
            val dayMb = (dayBucket.rxBytes + dayBucket.txBytes) / (1024f * 1024f)
            val monthMb = (monthBucket.rxBytes + monthBucket.txBytes) / (1024f * 1024f)
            dayMb to monthMb
        } catch (_: Throwable) {
            -1f to -1f
        }
    }

    private fun formatMb(mb: Float): String =
        if (mb >= 1024f) String.format(Locale.US, "%.1f GB", mb / 1024f)
        else String.format(Locale.US, "%.0f MB", mb)

    private fun renderPhotoBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap? {
        val uriString = config.photoUri ?: return null
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = BitmapFactory.decodeStream(stream) ?: return null
                val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                val r = (config.cornerRadiusDp * 2f).coerceIn(12f, min(w, h) * 0.4f)
                val rect = RectF(10f, 10f, w - 10f, h - 10f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                canvas.drawRoundRect(rect, r, r, paint)
                paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
                val scale = maxOf(rect.width() / raw.width, rect.height() / raw.height)
                val dw = raw.width * scale
                val dh = raw.height * scale
                val dst = RectF(
                    rect.centerX() - dw / 2f,
                    rect.centerY() - dh / 2f,
                    rect.centerX() + dw / 2f,
                    rect.centerY() + dh / 2f
                )
                canvas.drawBitmap(raw, null, dst, paint)
                raw.recycle()
                out
            }
        }.getOrNull()
    }

    private fun renderYearProgressBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val totalDays = cal.getActualMaximum(Calendar.DAY_OF_YEAR).coerceAtLeast(365)
        val remaining = (totalDays - dayOfYear).coerceAtLeast(0)
        val fraction = (dayOfYear.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
        val pctText = String.format(Locale.US, "%.1f%%", fraction * 100f)

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = loadTypeface(context, config.fontChoice)

        val yearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 30f)
            textAlign = Paint.Align.CENTER
        }
        val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.28f * config.textScale).coerceIn(26f, 88f)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(210, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 28f)
            textAlign = Paint.Align.CENTER
        }

        val cx = w / 2f
        canvas.drawText("YEAR $year", cx, h * 0.25f, yearPaint)
        canvas.drawText(pctText, cx, h * 0.52f, pctPaint)
        canvas.drawText("Day $dayOfYear of $totalDays · $remaining left", cx, h * 0.66f, subPaint)

        val barW = w * 0.78f
        val barH = (h * 0.085f).coerceIn(12f, 22f)
        val barTop = h * 0.74f
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 255, 255, 255) }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - barW / 2f, barTop, cx + barW / 2f, barTop,
                intArrayOf(accent, Color.rgb(52, 211, 153)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val trackRect = RectF(cx - barW / 2f, barTop, cx + barW / 2f, barTop + barH)
        val fillRect = RectF(cx - barW / 2f, barTop, cx - barW / 2f + barW * fraction.coerceAtLeast(0.03f), barTop + barH)
        canvas.drawRoundRect(trackRect, barH / 2f, barH / 2f, trackPaint)
        canvas.drawRoundRect(fillRect, barH / 2f, barH / 2f, fillPaint)
        return bitmap
    }

    private fun renderDeviceInfoBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val model = Build.MODEL.orEmpty().trim().ifEmpty { "Android" }
        val androidVer = "Android ${Build.VERSION.RELEASE.orEmpty().ifEmpty { "${Build.VERSION.SDK_INT}" }}"

        var ramFrac = 0f
        var ramText = "—"
        runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val totalGb = info.totalMem / (1024f * 1024f * 1024f)
            val usedGb = ((info.totalMem - info.availMem).coerceAtLeast(0L)) / (1024f * 1024f * 1024f)
            ramFrac = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
            ramText = String.format(Locale.US, "%.1f/%.0f GB", usedGb, totalGb)
        }

        var diskFrac = 0f
        var diskText = "—"
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalGb = stat.totalBytes / (1024f * 1024f * 1024f)
            val usedGb = ((stat.totalBytes - stat.availableBytes).coerceAtLeast(0L)) / (1024f * 1024f * 1024f)
            diskFrac = if (totalGb > 0f) (usedGb / totalGb).coerceIn(0f, 1f) else 0f
            diskText = String.format(Locale.US, "%.0f/%.0f GB", usedGb, totalGb)
        }

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = loadTypeface(context, config.fontChoice)
        val padX = w * 0.10f
        val barW = w - padX * 2f
        val barH = (h * 0.075f).coerceIn(10f, 20f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.14f * config.textScale).coerceIn(16f, 38f)
            textAlign = Paint.Align.LEFT
        }
        val osPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = tf
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 26f)
            textAlign = Paint.Align.RIGHT
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 26f)
            textAlign = Paint.Align.LEFT
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 26f)
            textAlign = Paint.Align.RIGHT
        }
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(65, 255, 255, 255) }
        val ramFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val diskFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(52, 211, 153) }

        canvas.drawText(model.take(18), padX, h * 0.25f, titlePaint)
        canvas.drawText(androidVer, w - padX, h * 0.25f, osPaint)

        // RAM bar
        canvas.drawText("RAM", padX, h * 0.45f, labelPaint)
        canvas.drawText(ramText, w - padX, h * 0.45f, valPaint)
        val ramTop = h * 0.50f
        canvas.drawRoundRect(RectF(padX, ramTop, padX + barW, ramTop + barH), barH / 2f, barH / 2f, trackPaint)
        canvas.drawRoundRect(
            RectF(padX, ramTop, padX + barW * ramFrac.coerceAtLeast(0.04f), ramTop + barH),
            barH / 2f, barH / 2f, ramFillPaint
        )

        // Storage bar
        canvas.drawText("STORAGE", padX, h * 0.72f, labelPaint)
        canvas.drawText(diskText, w - padX, h * 0.72f, valPaint)
        val diskTop = h * 0.77f
        canvas.drawRoundRect(RectF(padX, diskTop, padX + barW, diskTop + barH), barH / 2f, barH / 2f, trackPaint)
        canvas.drawRoundRect(
            RectF(padX, diskTop, padX + barW * diskFrac.coerceAtLeast(0.04f), diskTop + barH),
            barH / 2f, barH / 2f, diskFillPaint
        )
        return bitmap
    }

    private fun renderDayCounterBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val target = Calendar.getInstance().apply {
            timeInMillis = config.counterTargetMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val delta = ((target - today) / (24L * 60L * 60L * 1000L)).toInt()
        val numText = if (delta == 0) "0" else "${kotlin.math.abs(delta)}"
        val caption = when {
            delta == 0 -> "TODAY"
            delta > 0 -> "DAYS LEFT"
            else -> "DAYS SINCE"
        }
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(target))

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val accent = config.primaryColorHex.toInt()
        val tf = loadTypeface(context, config.fontChoice)
        val cx = w / 2f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.11f * config.textScale).coerceIn(14f, 32f)
            textAlign = Paint.Align.CENTER
        }
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = (min(w, h) * 0.38f * config.textScale).coerceIn(32f, 112f)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 255, 255)
            typeface = tf
            textSize = (min(w, h) * 0.10f * config.textScale).coerceIn(13f, 28f)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(config.counterTitle.ifBlank { "Milestone" }.uppercase().take(20), cx, h * 0.25f, titlePaint)
        canvas.drawText(numText, cx, h * 0.64f, numPaint)
        canvas.drawText("$caption · $dateStr", cx, h * 0.84f, subPaint)
        return bitmap
    }

    private fun renderBatteryStyleBitmap(context: Context, config: WidgetConfig, w: Int, h: Int): Bitmap {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val isCells = config.designId == "battery_style_cells"
        val accent = if (charging) Color.rgb(52, 211, 153) else config.primaryColorHex.toInt()
        val tf = loadTypeface(context, config.fontChoice)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (!isCells) {
            // Aura Ring
            val cx = w / 2f
            val cy = h / 2f
            val r = min(w, h) * 0.34f
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (r * 0.18f).coerceIn(10f, 22f)
                color = Color.argb(55, 255, 255, 255)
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
            canvas.drawArc(oval, -90f, 360f * (pct / 100f), false, arcPaint)

            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (r * 0.62f * config.textScale).coerceIn(22f, 64f)
                textAlign = Paint.Align.CENTER
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (r * 0.24f * config.textScale).coerceIn(12f, 24f)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("$pct%", cx, cy + pctPaint.textSize * 0.28f, pctPaint)
            canvas.drawText(if (charging) "CHARGING" else "BATTERY", cx, cy + r * 0.56f, lblPaint)
        } else {
            // Power Cells (10 segmented cells)
            val totalCells = 10
            val litCells = ((pct / 100f) * totalCells).toInt().coerceIn(if (pct > 0) 1 else 0, totalCells)
            val padX = w * 0.08f
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                typeface = tf
                textSize = (min(w, h) * 0.14f * config.textScale).coerceIn(15f, 32f)
                textAlign = Paint.Align.LEFT
            }
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(tf, Typeface.BOLD)
                textSize = (min(w, h) * 0.16f * config.textScale).coerceIn(16f, 36f)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(if (charging) "Charging Cells" else "Power Cells", padX, h * 0.34f, labelPaint)
            canvas.drawText("$pct%", w - padX, h * 0.34f, pctPaint)

            val gap = 8f
            val availW = w - padX * 2f - gap * (totalCells - 1)
            val cellW = availW / totalCells
            val cellTop = h * 0.48f
            val cellH = (h * 0.30f).coerceIn(24f, 68f)
            val onPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            val offPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
            for (i in 0 until totalCells) {
                val left = padX + i * (cellW + gap)
                canvas.drawRoundRect(
                    RectF(left, cellTop, left + cellW, cellTop + cellH),
                    10f, 10f,
                    if (i < litCells) onPaint else offPaint
                )
            }
        }
        return bitmap
    }

    fun renderMonogramAvatarBitmap(label: String, accentColor: Int, sizePx: Int = 96): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val r = sizePx / 2f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accentColor
        }
        canvas.drawCircle(r, r, r - 3f, bgPaint)
        canvas.drawCircle(r, r, r - 3f, strokePaint)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.DEFAULT_BOLD
            textSize = sizePx * 0.44f
            textAlign = Paint.Align.CENTER
        }
        val initial = label.trim().firstOrNull()?.uppercase() ?: "?"
        val fm = textPaint.fontMetrics
        val textY = r - (fm.ascent + fm.descent) / 2f
        canvas.drawText(initial, r, textY, textPaint)
        return bitmap
    }
}
