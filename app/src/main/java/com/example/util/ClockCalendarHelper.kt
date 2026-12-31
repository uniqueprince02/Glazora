package com.example.util

import android.app.AlarmManager
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class NextAlarmSnapshot(
    val triggerTimeMillis: Long?,
    val timeLabel: String,
    val dayLabel: String,
    val countdownLabel: String
) {
    val hasAlarm: Boolean get() = triggerTimeMillis != null
}

data class MonthDayCell(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isWeekend: Boolean
)

data class MonthGridSnapshot(
    val monthTitle: String,
    val year: Int,
    val dayOfYear: Int,
    val daysInYear: Int,
    val weekdayHeaders: List<String>,
    val cells: List<MonthDayCell>
)

data class WeekDayStripItem(
    val shortDay: String,
    val dayOfMonth: Int,
    val isToday: Boolean
)

object ClockCalendarHelper {

    fun cityLabelForZone(zoneId: String): String {
        val raw = zoneId.substringAfterLast("/", zoneId).replace("_", " ").trim()
        return raw.ifEmpty { "Local" }
    }

    fun utcOffsetLabel(zoneId: String, nowMillis: Long = System.currentTimeMillis()): String {
        val tz = TimeZone.getTimeZone(zoneId)
        val offsetMs = tz.getOffset(nowMillis)
        val totalMinutes = offsetMs / 60_000
        val sign = if (totalMinutes >= 0) "+" else "-"
        val hours = abs(totalMinutes) / 60
        val minutes = abs(totalMinutes) % 60
        return if (minutes == 0) "UTC$sign$hours"
        else String.format(Locale.US, "UTC%s%d:%02d", sign, hours, minutes)
    }

    fun readNextAlarm(context: Context, nowMillis: Long = System.currentTimeMillis()): NextAlarmSnapshot {
        val alarmInfo = runCatching {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.nextAlarmClock
        }.getOrNull()

        val trigger = alarmInfo?.triggerTime ?: return NextAlarmSnapshot(
            triggerTimeMillis = null,
            timeLabel = "No alarm",
            dayLabel = "Tap to set",
            countdownLabel = "Not scheduled"
        )

        val date = Date(trigger)
        val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        val dayLabel = SimpleDateFormat("EEE · dd MMM", Locale.getDefault()).format(date)
        val diffMs = (trigger - nowMillis).coerceAtLeast(0L)
        val totalMinutes = diffMs / 60_000L
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val mins = totalMinutes % 60L
        val countdown = when {
            days > 0 -> "in ${days}d ${hours}h"
            hours > 0 -> "in ${hours}h ${mins}m"
            mins > 0 -> "in ${mins}m"
            else -> "now"
        }
        return NextAlarmSnapshot(
            triggerTimeMillis = trigger,
            timeLabel = timeLabel,
            dayLabel = dayLabel,
            countdownLabel = countdown
        )
    }

    fun buildMonthGrid(
        weekStartsOnMonday: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): MonthGridSnapshot {
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
        val targetMonth = todayCal.get(Calendar.MONTH)
        val targetYear = todayCal.get(Calendar.YEAR)

        val firstOfMonth = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val firstDayOfWeek = firstOfMonth.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
        val leadingBlanks = if (weekStartsOnMonday) {
            (firstDayOfWeek + 5) % 7 // Mon=0 .. Sun=6
        } else {
            firstDayOfWeek - 1 // Sun=0 .. Sat=6
        }
        val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

        val prevMonthCal = (firstOfMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val daysInPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = buildList {
            for (i in 0 until leadingBlanks) {
                val day = daysInPrevMonth - leadingBlanks + 1 + i
                val col = i % 7
                add(MonthDayCell(day, isCurrentMonth = false, isToday = false, isWeekend = isWeekendCol(col, weekStartsOnMonday)))
            }
            for (day in 1..daysInMonth) {
                val col = (leadingBlanks + day - 1) % 7
                add(
                    MonthDayCell(
                        dayOfMonth = day,
                        isCurrentMonth = true,
                        isToday = day == todayDay,
                        isWeekend = isWeekendCol(col, weekStartsOnMonday)
                    )
                )
            }
            val remainder = size % 7
            if (remainder != 0) {
                val trailing = 7 - remainder
                for (d in 1..trailing) {
                    val col = (size) % 7
                    add(MonthDayCell(d, isCurrentMonth = false, isToday = false, isWeekend = isWeekendCol(col, weekStartsOnMonday)))
                }
            }
        }

        val headers = if (weekStartsOnMonday) {
            listOf("M", "T", "W", "T", "F", "S", "S")
        } else {
            listOf("S", "M", "T", "W", "T", "F", "S")
        }

        val monthTitle = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date(nowMillis))
        val dayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
        val daysInYear = todayCal.getActualMaximum(Calendar.DAY_OF_YEAR)

        return MonthGridSnapshot(
            monthTitle = monthTitle,
            year = targetYear,
            dayOfYear = dayOfYear,
            daysInYear = daysInYear,
            weekdayHeaders = headers,
            cells = cells
        )
    }

    fun buildWeekStrip(
        weekStartsOnMonday: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): List<WeekDayStripItem> {
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayYear = todayCal.get(Calendar.YEAR)
        val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)
        val startOffset = if (weekStartsOnMonday) {
            -((todayCal.get(Calendar.DAY_OF_WEEK) + 5) % 7)
        } else {
            -(todayCal.get(Calendar.DAY_OF_WEEK) - 1)
        }
        val fmt = SimpleDateFormat("EEE", Locale.getDefault())
        return (0 until 7).map { i ->
            val cal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, startOffset + i) }
            val isToday = cal.get(Calendar.YEAR) == todayYear && cal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear
            WeekDayStripItem(
                shortDay = fmt.format(cal.time).take(1).uppercase(Locale.getDefault()),
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                isToday = isToday
            )
        }
    }

    private fun isWeekendCol(col: Int, weekStartsOnMonday: Boolean): Boolean =
        if (weekStartsOnMonday) col >= 5 else col == 0 || col == 6

    val popularTimeZones: List<String> = listOf(
        TimeZone.getDefault().id,
        "UTC",
        "America/New_York",
        "America/Los_Angeles",
        "America/Chicago",
        "Europe/London",
        "Europe/Paris",
        "Europe/Berlin",
        "Asia/Dubai",
        "Asia/Kolkata",
        "Asia/Singapore",
        "Asia/Tokyo",
        "Asia/Seoul",
        "Australia/Sydney"
    ).distinct()
}
