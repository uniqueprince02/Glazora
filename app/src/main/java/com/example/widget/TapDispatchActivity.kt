package com.example.widget

import android.app.Activity
import android.os.Bundle
import com.example.data.AppPreferences
import com.example.util.TapActionHelper
import com.example.util.TapActionTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Lightweight no-UI activity launched directly via PendingIntent.getActivity so Android 12-17
 * always permits opening the user's chosen app at tap time—and immediately falls back to the
 * system default if that chosen app was uninstalled after the widget was placed.
 */
class TapDispatchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = TapActionTarget.fromKey(intent?.getStringExtra(EXTRA_TARGET_KEY))
        if (target != null) {
            val prefs = runBlocking { AppPreferences(applicationContext).tapActions.first() }
            val chosenPkg = prefs.packageFor(target)
            val launchIntent = TapActionHelper.buildWidgetTapIntent(applicationContext, target, chosenPkg)
            runCatching {
                startActivity(launchIntent)
            }.onFailure {
                runCatching {
                    startActivity(TapActionHelper.buildDefaultSystemIntent(applicationContext, target))
                }
            }
        }
        finish()
    }

    companion object {
        const val EXTRA_TARGET_KEY = "extra_tap_action_target"
    }
}
