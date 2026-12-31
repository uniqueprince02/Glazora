package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.WidgetDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.rewardDataStore: DataStore<Preferences> by preferencesDataStore(name = "glazora_rewards")

data class RewardBalanceState(
    val storedProDays: Int = 0,
    val totalAdsWatched: Int = 0,
    val allProUnlockExpiryMillis: Long = 0L,
    val unlockedDesignExpiries: Map<String, Long> = emptyMap(),
    val lastInterstitialShownMillis: Long = 0L
) {
    fun hasActiveAllPro(nowMillis: Long = System.currentTimeMillis()): Boolean =
        allProUnlockExpiryMillis > nowMillis

    fun isDesignUnlocked(design: WidgetDesign, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (design.isFree) return true
        if (hasActiveAllPro(nowMillis)) return true
        val designExpiry = unlockedDesignExpiries[design.id] ?: 0L
        return designExpiry > nowMillis
    }

    fun designExpiryMillis(designId: String): Long =
        unlockedDesignExpiries[designId] ?: 0L
}

/**
 * Persistent Pro Days Bank (Jetpack DataStore).
 * Users earn +1 stored Pro Day per rewarded ad watched.
 * Stored days NEVER reset when missing a day and can be redeemed anytime to unlock
 * single Pro widgets (1 day = 24h) or All-Pro widget passes (3 days or 7 days).
 * When an unlock expires, placed home screen widgets keep working normally.
 */
class RewardBalanceStore(private val context: Context) {
    private object Keys {
        val STORED_DAYS = intPreferencesKey("stored_pro_days")
        val TOTAL_ADS_WATCHED = intPreferencesKey("total_rewarded_ads_watched")
        val ALL_PRO_EXPIRY = longPreferencesKey("all_pro_unlock_expiry_ms")
        val DESIGN_EXPIRIES_JSON = stringPreferencesKey("design_unlock_expiries_json")
        val LAST_INTERSTITIAL_MS = longPreferencesKey("last_interstitial_shown_ms")
    }

    val state: Flow<RewardBalanceState> = context.rewardDataStore.data.map { prefs ->
        RewardBalanceState(
            storedProDays = prefs[Keys.STORED_DAYS] ?: 0,
            totalAdsWatched = prefs[Keys.TOTAL_ADS_WATCHED] ?: 0,
            allProUnlockExpiryMillis = prefs[Keys.ALL_PRO_EXPIRY] ?: 0L,
            unlockedDesignExpiries = decodeMap(prefs[Keys.DESIGN_EXPIRIES_JSON]),
            lastInterstitialShownMillis = prefs[Keys.LAST_INTERSTITIAL_MS] ?: 0L
        )
    }

    suspend fun addEarnedProDay() {
        context.rewardDataStore.edit { prefs ->
            prefs[Keys.STORED_DAYS] = (prefs[Keys.STORED_DAYS] ?: 0) + 1
            prefs[Keys.TOTAL_ADS_WATCHED] = (prefs[Keys.TOTAL_ADS_WATCHED] ?: 0) + 1
        }
    }

    suspend fun redeemDaysForDesign(designId: String, daysToSpend: Int = 1): Boolean {
        var success = false
        val now = System.currentTimeMillis()
        val durationMs = daysToSpend * 24L * 60L * 60L * 1000L
        context.rewardDataStore.edit { prefs ->
            val currentDays = prefs[Keys.STORED_DAYS] ?: 0
            if (currentDays >= daysToSpend) {
                val map = decodeMap(prefs[Keys.DESIGN_EXPIRIES_JSON]).toMutableMap()
                val base = maxOf(now, map[designId] ?: 0L)
                map[designId] = base + durationMs
                prefs[Keys.STORED_DAYS] = currentDays - daysToSpend
                prefs[Keys.DESIGN_EXPIRIES_JSON] = encodeMap(map)
                success = true
            }
        }
        return success
    }

    suspend fun redeemDaysForAllPro(daysToSpend: Int): Boolean {
        var success = false
        val now = System.currentTimeMillis()
        val durationMs = daysToSpend * 24L * 60L * 60L * 1000L
        context.rewardDataStore.edit { prefs ->
            val currentDays = prefs[Keys.STORED_DAYS] ?: 0
            if (currentDays >= daysToSpend) {
                val base = maxOf(now, prefs[Keys.ALL_PRO_EXPIRY] ?: 0L)
                prefs[Keys.STORED_DAYS] = currentDays - daysToSpend
                prefs[Keys.ALL_PRO_EXPIRY] = base + durationMs
                success = true
            }
        }
        return success
    }

    suspend fun recordInterstitialShown(timestampMs: Long = System.currentTimeMillis()) {
        context.rewardDataStore.edit { prefs ->
            prefs[Keys.LAST_INTERSTITIAL_MS] = timestampMs
        }
    }

    private fun decodeMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.optLong(k, 0L))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeMap(map: Map<String, Long>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}

fun formatRemainingDuration(expiryMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diff = (expiryMillis - nowMillis).coerceAtLeast(0L)
    if (diff == 0L) return "Expired"
    val totalMinutes = diff / 60_000L
    val days = totalMinutes / (60 * 24)
    val hours = (totalMinutes % (60 * 24)) / 60
    val minutes = totalMinutes % 60
    return when {
        days > 0 -> "${days}d ${hours}h left"
        hours > 0 -> "${hours}h ${minutes}m left"
        else -> "${minutes.coerceAtLeast(1)}m left"
    }
}
