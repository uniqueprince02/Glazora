package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.GlassThemePreset
import com.example.util.TapActionPreferences
import com.example.util.TapActionTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.glazoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "glazora_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_widget_ids")
        val GLASS_THEME = stringPreferencesKey("glass_theme_preset")
        val TAP_CLOCK = stringPreferencesKey("tap_action_clock")
        val TAP_CALENDAR = stringPreferencesKey("tap_action_calendar")
        val TAP_MUSIC = stringPreferencesKey("tap_action_music")
        val TAP_PHOTO = stringPreferencesKey("tap_action_photo")
        val LIVE_SYNC_SERVICE = booleanPreferencesKey("live_sync_service_enabled")
    }

    val favoriteIds: Flow<Set<String>> = context.glazoraDataStore.data.map { prefs ->
        prefs[Keys.FAVORITES] ?: emptySet()
    }

    val glassTheme: Flow<GlassThemePreset> = context.glazoraDataStore.data.map { prefs ->
        GlassThemePreset.fromKey(prefs[Keys.GLASS_THEME])
    }

    val tapActions: Flow<TapActionPreferences> = context.glazoraDataStore.data.map { prefs ->
        TapActionPreferences(
            clockPackage = prefs[Keys.TAP_CLOCK],
            calendarPackage = prefs[Keys.TAP_CALENDAR],
            musicPackage = prefs[Keys.TAP_MUSIC],
            photoPackage = prefs[Keys.TAP_PHOTO]
        )
    }

    val liveSyncEnabled: Flow<Boolean> = context.glazoraDataStore.data.map { prefs ->
        prefs[Keys.LIVE_SYNC_SERVICE] ?: false
    }

    suspend fun toggleFavorite(widgetId: String) {
        context.glazoraDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(widgetId)) {
                current.remove(widgetId)
            }
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun setGlassTheme(preset: GlassThemePreset) {
        context.glazoraDataStore.edit { prefs ->
            prefs[Keys.GLASS_THEME] = preset.storageKey
        }
    }

    suspend fun setTapAction(target: TapActionTarget, packageName: String?) {
        val key = when (target) {
            TapActionTarget.CLOCK -> Keys.TAP_CLOCK
            TapActionTarget.CALENDAR -> Keys.TAP_CALENDAR
            TapActionTarget.MUSIC -> Keys.TAP_MUSIC
            TapActionTarget.PHOTO -> Keys.TAP_PHOTO
        }
        context.glazoraDataStore.edit { prefs ->
            if (packageName.isNullOrBlank()) {
                prefs.remove(key)
            } else {
                prefs[key] = packageName
            }
        }
    }

    suspend fun setLiveSyncEnabled(enabled: Boolean) {
        context.glazoraDataStore.edit { prefs ->
            prefs[Keys.LIVE_SYNC_SERVICE] = enabled
        }
    }
}
