package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.WidgetConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.widgetConfigStore: DataStore<Preferences> by preferencesDataStore(name = "glazora_widgets")

class WidgetConfigStore(private val context: Context) {
    private object Keys {
        val SAVED_CONFIGS = stringPreferencesKey("saved_widget_configs_json")
        val PENDING_PIN_CONFIG = stringPreferencesKey("pending_pin_widget_config_json")
        fun pinnedKey(appWidgetId: Int) = stringPreferencesKey("pinned_widget_$appWidgetId")
    }

    val savedConfigs: Flow<List<WidgetConfig>> = context.widgetConfigStore.data.map { prefs ->
        decodeList(prefs[Keys.SAVED_CONFIGS])
            .sortedByDescending { it.updatedAtMillis }
    }

    suspend fun saveConfig(config: WidgetConfig) {
        val stamped = config.copy(updatedAtMillis = System.currentTimeMillis())
        context.widgetConfigStore.edit { prefs ->
            val list = decodeList(prefs[Keys.SAVED_CONFIGS]).toMutableList()
            val idx = list.indexOfFirst { it.id == stamped.id }
            if (idx >= 0) list[idx] = stamped else list.add(0, stamped)
            prefs[Keys.SAVED_CONFIGS] = encodeList(list)
            if (stamped.appWidgetId > 0) {
                prefs[Keys.pinnedKey(stamped.appWidgetId)] = stamped.toJsonString()
            }
        }
    }

    suspend fun deleteConfig(configId: String) {
        context.widgetConfigStore.edit { prefs ->
            val list = decodeList(prefs[Keys.SAVED_CONFIGS]).filterNot { it.id == configId }
            prefs[Keys.SAVED_CONFIGS] = encodeList(list)
        }
    }

    suspend fun setPendingPinConfig(config: WidgetConfig) {
        context.widgetConfigStore.edit { prefs ->
            prefs[Keys.PENDING_PIN_CONFIG] = config.toJsonString()
        }
    }

    suspend fun bindPendingConfigToAppWidgetId(appWidgetId: Int): WidgetConfig? {
        var bound: WidgetConfig? = null
        context.widgetConfigStore.edit { prefs ->
            val raw = prefs[Keys.PENDING_PIN_CONFIG]
            val parsed = raw?.let { WidgetConfig.fromJsonString(it) }
            if (parsed != null) {
                val updated = parsed.copy(
                    appWidgetId = appWidgetId,
                    updatedAtMillis = System.currentTimeMillis()
                )
                prefs[Keys.pinnedKey(appWidgetId)] = updated.toJsonString()
                val list = decodeList(prefs[Keys.SAVED_CONFIGS]).toMutableList()
                val idx = list.indexOfFirst { it.id == updated.id }
                if (idx >= 0) list[idx] = updated else list.add(0, updated)
                prefs[Keys.SAVED_CONFIGS] = encodeList(list)
                prefs.remove(Keys.PENDING_PIN_CONFIG)
                bound = updated
            }
        }
        return bound
    }

    suspend fun getPinnedConfig(appWidgetId: Int): WidgetConfig? {
        val prefs = context.widgetConfigStore.data.first()
        return prefs[Keys.pinnedKey(appWidgetId)]?.let { WidgetConfig.fromJsonString(it) }
    }

    suspend fun removePinnedConfig(appWidgetId: Int) {
        context.widgetConfigStore.edit { prefs ->
            prefs.remove(Keys.pinnedKey(appWidgetId))
        }
    }

    private fun decodeList(raw: String?): List<WidgetConfig> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    WidgetConfig.fromJsonString(arr.getString(i))?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeList(list: List<WidgetConfig>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJsonString()) }
        return arr.toString()
    }
}
