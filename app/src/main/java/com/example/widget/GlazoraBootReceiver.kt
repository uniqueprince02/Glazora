package com.example.widget

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restores all pinned Glazora home screen widgets and WorkManager backup after reboot, update,
 * clock/timezone/date shifts, or next-alarm changes.
 */
class GlazoraBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED -> {
                runCatching {
                    GlazoraWidgetRefreshWorker.scheduleBackup(context)
                    GlazoraWidgetProvider.updateAllWidgets(context)
                }
            }
        }
    }
}
