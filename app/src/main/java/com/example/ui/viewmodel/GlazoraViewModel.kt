package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.RewardBalanceState
import com.example.data.RewardBalanceStore
import com.example.data.WidgetConfigStore
import com.example.model.WidgetCatalog
import com.example.model.WidgetCategory
import com.example.model.WidgetConfig
import com.example.model.WidgetDesign
import com.example.ui.theme.GlassThemePreset
import com.example.util.DeviceCapabilities
import com.example.util.DeviceCapabilitiesState
import com.example.util.TapActionPreferences
import com.example.util.TapActionTarget
import com.example.widget.GlazoraLiveUpdateService
import com.example.widget.GlazoraWidgetProvider
import com.example.widget.GlazoraWidgetRefreshWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlazoraUiState(
    val searchQuery: String = "",
    val selectedCategory: WidgetCategory = WidgetCategory.ALL,
    val favoriteIds: Set<String> = emptySet(),
    val themePreset: GlassThemePreset = GlassThemePreset.MIDNIGHT,
    val deviceCapabilities: DeviceCapabilitiesState,
    val filteredDesigns: List<WidgetDesign> = WidgetCatalog.allDesigns,
    val favoriteDesigns: List<WidgetDesign> = emptyList(),
    val savedConfigs: List<WidgetConfig> = emptyList(),
    val rewardState: RewardBalanceState = RewardBalanceState(),
    val tapActions: TapActionPreferences = TapActionPreferences(),
    val liveSyncEnabled: Boolean = false
)

class GlazoraViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application.applicationContext)
    private val widgetStore = WidgetConfigStore(application.applicationContext)
    private val rewardStore = RewardBalanceStore(application.applicationContext)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(WidgetCategory.ALL)
    private val _capabilities = MutableStateFlow(DeviceCapabilities.read(application.applicationContext))

    init {
        GlazoraWidgetRefreshWorker.scheduleBackup(application.applicationContext)
    }

    val uiState: StateFlow<GlazoraUiState> = combine(
        combine(_searchQuery, _selectedCategory, preferences.favoriteIds) { q, c, f -> Triple(q, c, f) },
        combine(preferences.glassTheme, widgetStore.savedConfigs, _capabilities) { t, cfg, cap -> Triple(t, cfg, cap) },
        rewardStore.state,
        combine(preferences.tapActions, preferences.liveSyncEnabled) { ta, ls -> ta to ls }
    ) { (query, category, favorites), (theme, configs, caps), rewardState, (tapActions, liveSync) ->
        val filtered = WidgetCatalog.allDesigns.filter { design ->
            val matchesCategory = when (category) {
                WidgetCategory.ALL -> true
                WidgetCategory.FAVORITES -> favorites.contains(design.id)
                else -> design.type.category == category
            }
            val matchesQuery = query.isBlank() ||
                design.title.contains(query, ignoreCase = true) ||
                design.subtitle.contains(query, ignoreCase = true) ||
                design.type.displayName.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        GlazoraUiState(
            searchQuery = query,
            selectedCategory = category,
            favoriteIds = favorites,
            themePreset = theme,
            deviceCapabilities = caps,
            filteredDesigns = filtered,
            favoriteDesigns = WidgetCatalog.allDesigns.filter { favorites.contains(it.id) },
            savedConfigs = configs,
            rewardState = rewardState,
            tapActions = tapActions,
            liveSyncEnabled = liveSync
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlazoraUiState(
            deviceCapabilities = _capabilities.value
        )
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: WidgetCategory) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(widgetId: String) {
        viewModelScope.launch {
            preferences.toggleFavorite(widgetId)
        }
    }

    fun setThemePreset(preset: GlassThemePreset) {
        viewModelScope.launch {
            preferences.setGlassTheme(preset)
        }
    }

    fun setTapAction(target: TapActionTarget, packageName: String?) {
        viewModelScope.launch {
            preferences.setTapAction(target, packageName)
            GlazoraWidgetProvider.updateAllWidgets(getApplication<Application>().applicationContext)
        }
    }

    fun setLiveSyncEnabled(enabled: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            preferences.setLiveSyncEnabled(enabled)
            if (enabled) GlazoraLiveUpdateService.start(ctx)
            else GlazoraLiveUpdateService.stop(ctx)
        }
    }

    fun saveWidgetConfig(config: WidgetConfig) {
        viewModelScope.launch {
            widgetStore.saveConfig(config)
        }
    }

    fun deleteWidgetConfig(configId: String) {
        viewModelScope.launch {
            widgetStore.deleteConfig(configId)
        }
    }

    fun earnProDayFromAd() {
        viewModelScope.launch {
            rewardStore.addEarnedProDay()
        }
    }

    fun redeemDayForDesign(designId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(rewardStore.redeemDaysForDesign(designId, daysToSpend = 1))
        }
    }

    fun redeemDaysForAllPro(days: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(rewardStore.redeemDaysForAllPro(days))
        }
    }

    fun recordInterstitialShown(timestampMs: Long) {
        viewModelScope.launch {
            rewardStore.recordInterstitialShown(timestampMs)
        }
    }

    fun refreshCapabilities() {
        _capabilities.value = DeviceCapabilities.read(getApplication<Application>().applicationContext)
    }
}
