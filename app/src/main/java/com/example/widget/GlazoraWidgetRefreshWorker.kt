package com.example.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Battery-friendly WorkManager backup job that periodically refreshes all pinned Glazora
 * home screen widgets even when the optional live foreground service is turned off.
 */
class GlazoraWidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            com.example.util.DeviceTelemetryHelper.requestSingleStepSample(applicationContext)
            GlazoraWidgetProvider.updateAllWidgets(applicationContext)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "glazora_periodic_widget_refresh"

        fun scheduleBackup(context: Context) {
            runCatching {
                val request = PeriodicWorkRequestBuilder<GlazoraWidgetRefreshWorker>(
                    15L, TimeUnit.MINUTES
                ).build()
                WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }
    }
}
