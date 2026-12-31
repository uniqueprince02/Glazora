package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.provider.AlarmClock
import android.provider.CalendarContract
import com.example.MainActivity

enum class TapActionTarget(
    val key: String,
    val label: String,
    val widgetScope: String,
    val defaultLabel: String
) {
    CLOCK("clock", "Clock Widgets", "Digital & Analog Clock", "System Clock"),
    CALENDAR("calendar", "Calendar Widgets", "Calendar & Year Progress", "System Calendar"),
    MUSIC("music", "Music Widgets", "Music Player tap area", "System Music"),
    PHOTO("photo", "Photo Widgets", "Photo Frames", "System Gallery");

    companion object {
        fun fromKey(key: String?): TapActionTarget? =
            entries.firstOrNull { it.key == key }
    }
}

data class TapActionPreferences(
    val clockPackage: String? = null,
    val calendarPackage: String? = null,
    val musicPackage: String? = null,
    val photoPackage: String? = null
) {
    fun packageFor(target: TapActionTarget): String? = when (target) {
        TapActionTarget.CLOCK -> clockPackage
        TapActionTarget.CALENDAR -> calendarPackage
        TapActionTarget.MUSIC -> musicPackage
        TapActionTarget.PHOTO -> photoPackage
    }
}

data class LaunchableApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

object TapActionHelper {

    fun loadLaunchableApps(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())

        return resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                val label = runCatching { info.loadLabel(pm).toString().trim() }
                    .getOrNull()
                    ?.ifEmpty { pkg }
                    ?: pkg
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                LaunchableApp(packageName = pkg, label = label, icon = icon)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    /**
     * Returns the installed app's label, or null if the package is blank or uninstalled.
     */
    fun resolveInstalledAppLabel(context: Context, packageName: String?): String? {
        if (packageName.isNullOrBlank()) return null
        val pm = context.packageManager
        if (pm.getLaunchIntentForPackage(packageName) == null) return null
        return runCatching {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(appInfo).toString().trim().ifEmpty { packageName }
        }.getOrNull()
    }

    /**
     * Builds the final Intent to open on widget tap.
     * Uses the chosen app if still installed; otherwise falls back automatically to the system default.
     */
    fun buildWidgetTapIntent(
        context: Context,
        target: TapActionTarget,
        customPackage: String?
    ): Intent {
        if (!customPackage.isNullOrBlank()) {
            val customIntent = context.packageManager.getLaunchIntentForPackage(customPackage)
            if (customIntent != null) {
                return customIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return buildDefaultSystemIntent(context, target)
    }

    fun buildDefaultSystemIntent(context: Context, target: TapActionTarget): Intent {
        val pm = context.packageManager
        val candidates: List<Intent> = when (target) {
            TapActionTarget.CLOCK -> listOf(
                Intent(AlarmClock.ACTION_SHOW_ALARMS),
                Intent(AlarmClock.ACTION_SHOW_TIMERS),
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            )
            TapActionTarget.CALENDAR -> listOf(
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
                Intent(Intent.ACTION_VIEW).setData(
                    CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                )
            )
            TapActionTarget.MUSIC -> listOf(
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
            )
            TapActionTarget.PHOTO -> listOf(
                Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY),
                Intent(Intent.ACTION_VIEW).setType("image/*")
            )
        }

        val resolved = candidates.firstOrNull { candidate ->
            runCatching { candidate.resolveActivity(pm) != null }.getOrDefault(false)
        } ?: Intent(context, MainActivity::class.java)

        return resolved.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
