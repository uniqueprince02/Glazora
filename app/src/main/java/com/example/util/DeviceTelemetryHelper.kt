package com.example.util

import android.Manifest
import android.app.ActivityManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class BatteryTelemetry(
    val percent: Int,
    val isCharging: Boolean,
    val sourceLabel: String,
    val tempCelsius: Float
)

data class SpaceTelemetry(
    val usedGb: Double,
    val totalGb: Double,
    val freeGb: Double,
    val usedFraction: Float
)

data class UptimeTelemetry(
    val elapsedMillis: Long,
    val awakeMillis: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val awakePercent: Int
)

data class AppUsageEntry(
    val label: String,
    val millis: Long
)

data class ScreenTimeTelemetry(
    val hasPermission: Boolean,
    val totalMillis: Long,
    val topApps: List<AppUsageEntry>
)

data class StepCounterTelemetry(
    val hasPermission: Boolean,
    val hasSensor: Boolean,
    val todaySteps: Int,
    val dailyGoal: Int = 8000
)

/**
 * Pure real-data device telemetry helpers for Phase B reactive widgets.
 * Never fabricates data: returns explicit permission/sensor flags when unavailable.
 */
object DeviceTelemetryHelper {
    private const val STEP_PREFS = "glazora_step_counter_prefs"
    private const val KEY_STEP_DAY = "step_day_key"
    private const val KEY_STEP_BASELINE = "step_baseline_total"
    private const val KEY_STEP_LATEST = "step_latest_total"

    fun readBattery(context: Context): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) ((level * 100) / scale).coerceIn(0, 100) else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Power"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> if (charging) "Charging" else "On Battery"
        }
        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        return BatteryTelemetry(
            percent = pct,
            isCharging = charging,
            sourceLabel = source,
            tempCelsius = rawTemp / 10f
        )
    }

    fun readMemory(context: Context): SpaceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mi = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(mi) }
        val total = mi.totalMem.coerceAtLeast(1L)
        val avail = mi.availMem.coerceIn(0L, total)
        val used = (total - avail).coerceAtLeast(0L)
        val gib = 1024.0 * 1024.0 * 1024.0
        return SpaceTelemetry(
            usedGb = used / gib,
            totalGb = total / gib,
            freeGb = avail / gib,
            usedFraction = (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        )
    }

    fun readStorage(): SpaceTelemetry {
        val stats = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val total = (stats?.totalBytes ?: 1L).coerceAtLeast(1L)
        val free = (stats?.availableBytes ?: 0L).coerceIn(0L, total)
        val used = (total - free).coerceAtLeast(0L)
        val gb = 1_000_000_000.0
        return SpaceTelemetry(
            usedGb = used / gb,
            totalGb = total / gb,
            freeGb = free / gb,
            usedFraction = (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        )
    }

    fun readUptime(
        elapsedMs: Long = SystemClock.elapsedRealtime(),
        awakeMs: Long = SystemClock.uptimeMillis()
    ): UptimeTelemetry {
        val safeElapsed = elapsedMs.coerceAtLeast(0L)
        val safeAwake = awakeMs.coerceIn(0L, safeElapsed.coerceAtLeast(1L))
        val totalMinutes = safeElapsed / 60_000L
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val mins = totalMinutes % 60L
        val awakePct = if (safeElapsed > 0L) ((safeAwake * 100L) / safeElapsed).toInt().coerceIn(0, 100) else 0
        return UptimeTelemetry(
            elapsedMillis = safeElapsed,
            awakeMillis = safeAwake,
            days = days,
            hours = hours,
            minutes = mins,
            awakePercent = awakePct
        )
    }

    fun formatDuration(millis: Long): String {
        val totalMinutes = (millis.coerceAtLeast(0L)) / 60_000L
        val h = totalMinutes / 60L
        val m = totalMinutes % 60L
        return if (h > 0L) "${h}h ${m}m" else "${m}m"
    }

    fun readScreenTime(context: Context): ScreenTimeTelemetry {
        if (!DeviceCapabilities.checkUsageStatsPermission(context)) {
            return ScreenTimeTelemetry(hasPermission = false, totalMillis = 0L, topApps = emptyList())
        }
        val now = System.currentTimeMillis()
        val startOfDay = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return ScreenTimeTelemetry(hasPermission = true, totalMillis = 0L, topApps = emptyList())

        val stats = runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startOfDay, now)
        }.getOrNull().orEmpty()

        val pm = context.packageManager
        val aggregated = stats
            .filter { it.totalTimeInForeground > 0L }
            .groupBy { it.packageName }
            .mapValues { (_, list) -> list.sumOf { it.totalTimeInForeground } }

        val total = aggregated.values.sum()
        val topApps = aggregated.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { (pkg, ms) ->
                val label = runCatching {
                    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getApplicationInfo(pkg, 0)
                    }
                    pm.getApplicationLabel(info).toString()
                }.getOrDefault(pkg.substringAfterLast('.'))
                AppUsageEntry(label = label, millis = ms)
            }

        return ScreenTimeTelemetry(hasPermission = true, totalMillis = total, topApps = topApps)
    }

    fun readStepsToday(context: Context): StepCounterTelemetry {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (!granted || sensor == null) {
            return StepCounterTelemetry(
                hasPermission = granted,
                hasSensor = sensor != null,
                todaySteps = 0
            )
        }
        val prefs = context.getSharedPreferences(STEP_PREFS, Context.MODE_PRIVATE)
        val todayKey = currentDayKey()
        val savedDay = prefs.getString(KEY_STEP_DAY, null)
        val baseline = prefs.getFloat(KEY_STEP_BASELINE, -1f)
        val latest = prefs.getFloat(KEY_STEP_LATEST, -1f)
        val todaySteps = if (savedDay == todayKey && baseline >= 0f && latest >= baseline) {
            (latest - baseline).toInt()
        } else {
            0
        }
        return StepCounterTelemetry(
            hasPermission = true,
            hasSensor = true,
            todaySteps = todaySteps
        )
    }

    fun saveStepSample(context: Context, totalSinceBoot: Float) {
        val prefs = context.getSharedPreferences(STEP_PREFS, Context.MODE_PRIVATE)
        val todayKey = currentDayKey()
        val savedDay = prefs.getString(KEY_STEP_DAY, null)
        val currentBaseline = prefs.getFloat(KEY_STEP_BASELINE, -1f)
        val newBaseline = if (savedDay != todayKey || currentBaseline < 0f || totalSinceBoot < currentBaseline) {
            totalSinceBoot
        } else {
            currentBaseline
        }
        prefs.edit()
            .putString(KEY_STEP_DAY, todayKey)
            .putFloat(KEY_STEP_BASELINE, newBaseline)
            .putFloat(KEY_STEP_LATEST, totalSinceBoot)
            .apply()
    }

    fun requestSingleStepSample(context: Context, onSampled: (Int) -> Unit = {}) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val sensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val value = event.values.firstOrNull() ?: return
                saveStepSample(context, value)
                runCatching { sm.unregisterListener(this) }
                onSampled(readStepsToday(context).todaySteps)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        runCatching { sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL) }
    }

    private fun currentDayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
