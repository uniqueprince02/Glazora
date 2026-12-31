package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.WidgetConfigStore
import com.example.model.WidgetConfig
import kotlinx.coroutines.runBlocking

object WidgetPinHelper {
    /**
     * Attempts to pin the widget directly using AppWidgetManager.requestPinAppWidget().
     * Returns true if the launcher accepted the pin request, false if manual placement instructions should be shown.
     */
    fun requestPin(context: Context, config: WidgetConfig): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, GlazoraWidgetProvider::class.java)
        runBlocking {
            WidgetConfigStore(context).saveConfig(config)
            WidgetConfigStore(context).setPendingPinConfig(config)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, GlazoraWidgetProvider::class.java).apply {
                action = GlazoraWidgetProvider.ACTION_PINNED_SUCCESS
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                config.id.hashCode(),
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            return runCatching {
                manager.requestPinAppWidget(provider, null, successCallback)
            }.getOrDefault(false)
        }
        return false
    }
}
