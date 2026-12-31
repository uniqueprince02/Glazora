package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdBannerBar
import com.example.ads.AdManager
import com.example.ads.ConsentManager
import com.example.model.WidgetConfig
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.screens.AppSplashScreen
import com.example.ui.screens.DeveloperSplashScreen
import com.example.ui.screens.HomeGalleryScreen
import com.example.ui.screens.MyWidgetsScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WidgetEditorScreen
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraAppTheme
import com.example.ui.theme.GlazoraTheme
import com.example.ui.viewmodel.GlazoraViewModel

private enum class LaunchStage {
    DEVELOPER_SPLASH,
    APP_SPLASH,
    MAIN
}

private enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Widgets", Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_home"),
    MY_WIDGETS("My Widgets", Icons.Rounded.Widgets, Icons.Outlined.Widgets, "nav_my_widgets"),
    REWARDS("Rewards", Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard, "nav_rewards"),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: GlazoraViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            var launchStage by remember { mutableStateOf(LaunchStage.DEVELOPER_SPLASH) }
            var editingConfig by remember { mutableStateOf<WidgetConfig?>(null) }
            var canRequestAds by remember { mutableStateOf(false) }
            var privacyOptionsRequired by remember { mutableStateOf(false) }

            // Refresh device permissions whenever the user returns from Android Settings
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshCapabilities()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Initialize Google UMP Consent & AdMob strictly AFTER splash screens complete
            LaunchedEffect(launchStage) {
                if (launchStage == LaunchStage.MAIN) {
                    ConsentManager.requestConsent(this@MainActivity) { allowed, privacyReq ->
                        canRequestAds = allowed
                        privacyOptionsRequired = privacyReq
                        if (allowed) {
                            AdManager.initialize(this@MainActivity)
                        }
                    }
                }
            }

            GlazoraAppTheme(preset = uiState.themePreset) {
                when (launchStage) {
                    LaunchStage.DEVELOPER_SPLASH -> DeveloperSplashScreen(
                        onFinished = { launchStage = LaunchStage.APP_SPLASH }
                    )
                    LaunchStage.APP_SPLASH -> AppSplashScreen(
                        onFinished = { launchStage = LaunchStage.MAIN }
                    )
                    LaunchStage.MAIN -> {
                        val activeEdit = editingConfig
                        if (activeEdit != null) {
                            WidgetEditorScreen(
                                initialConfig = activeEdit,
                                capabilities = uiState.deviceCapabilities,
                                lastInterstitialShownMillis = uiState.rewardState.lastInterstitialShownMillis,
                                onInterstitialShown = viewModel::recordInterstitialShown,
                                onSaveConfig = viewModel::saveWidgetConfig,
                                onBack = { editingConfig = null }
                            )
                        } else {
                            GlazoraMainShell(
                                uiState = uiState,
                                adsEnabled = canRequestAds,
                                privacyOptionsRequired = privacyOptionsRequired,
                                onShowPrivacyOptions = {
                                    ConsentManager.showPrivacyOptionsForm(this@MainActivity)
                                },
                                onSearchChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onSelectTheme = viewModel::setThemePreset,
                                onSetTapAction = viewModel::setTapAction,
                                onToggleLiveSync = viewModel::setLiveSyncEnabled,
                                onReplaySplash = { launchStage = LaunchStage.DEVELOPER_SPLASH },
                                onRefreshCapabilities = viewModel::refreshCapabilities,
                                onOpenEditor = { cfg -> editingConfig = cfg },
                                onDeleteConfig = viewModel::deleteWidgetConfig,
                                onEarnProDay = viewModel::earnProDayFromAd,
                                onUnlockDesignWithDay = viewModel::redeemDayForDesign,
                                onRedeemAllPro = viewModel::redeemDaysForAllPro
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlazoraMainShell(
    uiState: com.example.ui.viewmodel.GlazoraUiState,
    adsEnabled: Boolean,
    privacyOptionsRequired: Boolean,
    onShowPrivacyOptions: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (com.example.model.WidgetCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectTheme: (com.example.ui.theme.GlassThemePreset) -> Unit,
    onSetTapAction: (com.example.util.TapActionTarget, String?) -> Unit,
    onToggleLiveSync: (Boolean) -> Unit,
    onReplaySplash: () -> Unit,
    onRefreshCapabilities: () -> Unit,
    onOpenEditor: (WidgetConfig) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onEarnProDay: () -> Unit,
    onUnlockDesignWithDay: (String, (Boolean) -> Unit) -> Unit,
    onRedeemAllPro: (Int, (Boolean) -> Unit) -> Unit
) {
    val glass = GlazoraTheme.glass
    var activeTab by remember { mutableStateOf(AppDestination.HOME) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp

        LiquidGlassBackdrop {
            if (isWideLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = glass.navBarBg,
                        contentColor = glass.textPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = glass.accent,
                                    selectedTextColor = GlassWhite,
                                    unselectedIconColor = glass.textMuted,
                                    unselectedTextColor = glass.textMuted,
                                    indicatorColor = glass.accent.copy(alpha = 0.20f)
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = {
                            AdBannerBar(
                                enabled = adsEnabled,
                                modifier = Modifier.navigationBarsPadding()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        DestinationContent(
                            activeTab = activeTab,
                            uiState = uiState,
                            privacyOptionsRequired = privacyOptionsRequired,
                            onShowPrivacyOptions = onShowPrivacyOptions,
                            onSearchChange = onSearchChange,
                            onCategorySelect = onCategorySelect,
                            onToggleFavorite = onToggleFavorite,
                            onSelectTheme = onSelectTheme,
                            onSetTapAction = onSetTapAction,
                            onToggleLiveSync = onToggleLiveSync,
                            onReplaySplash = onReplaySplash,
                            onRefreshCapabilities = onRefreshCapabilities,
                            onOpenEditor = onOpenEditor,
                            onDeleteConfig = onDeleteConfig,
                            onEarnProDay = onEarnProDay,
                            onUnlockDesignWithDay = onUnlockDesignWithDay,
                            onRedeemAllPro = onRedeemAllPro,
                            onNavigateHome = { activeTab = AppDestination.HOME },
                            onNavigateRewards = { activeTab = AppDestination.REWARDS },
                            contentPadding = innerPadding,
                            isWideLayout = true
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            AdBannerBar(enabled = adsEnabled)
                            NavigationBar(
                                containerColor = glass.navBarBg,
                                contentColor = glass.textPrimary,
                                tonalElevation = 0.dp
                            ) {
                                AppDestination.entries.forEach { dest ->
                                    val selected = activeTab == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = dest },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = glass.accent,
                                            selectedTextColor = GlassWhite,
                                            unselectedIconColor = glass.textMuted,
                                            unselectedTextColor = glass.textMuted,
                                            indicatorColor = glass.accent.copy(alpha = 0.20f)
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    DestinationContent(
                        activeTab = activeTab,
                        uiState = uiState,
                        privacyOptionsRequired = privacyOptionsRequired,
                        onShowPrivacyOptions = onShowPrivacyOptions,
                        onSearchChange = onSearchChange,
                        onCategorySelect = onCategorySelect,
                        onToggleFavorite = onToggleFavorite,
                        onSelectTheme = onSelectTheme,
                        onSetTapAction = onSetTapAction,
                        onToggleLiveSync = onToggleLiveSync,
                        onReplaySplash = onReplaySplash,
                        onRefreshCapabilities = onRefreshCapabilities,
                        onOpenEditor = onOpenEditor,
                        onDeleteConfig = onDeleteConfig,
                        onEarnProDay = onEarnProDay,
                        onUnlockDesignWithDay = onUnlockDesignWithDay,
                        onRedeemAllPro = onRedeemAllPro,
                        onNavigateHome = { activeTab = AppDestination.HOME },
                        onNavigateRewards = { activeTab = AppDestination.REWARDS },
                        contentPadding = innerPadding,
                        isWideLayout = false
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(
    activeTab: AppDestination,
    uiState: com.example.ui.viewmodel.GlazoraUiState,
    privacyOptionsRequired: Boolean,
    onShowPrivacyOptions: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (com.example.model.WidgetCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectTheme: (com.example.ui.theme.GlassThemePreset) -> Unit,
    onSetTapAction: (com.example.util.TapActionTarget, String?) -> Unit,
    onToggleLiveSync: (Boolean) -> Unit,
    onReplaySplash: () -> Unit,
    onRefreshCapabilities: () -> Unit,
    onOpenEditor: (WidgetConfig) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onEarnProDay: () -> Unit,
    onUnlockDesignWithDay: (String, (Boolean) -> Unit) -> Unit,
    onRedeemAllPro: (Int, (Boolean) -> Unit) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateRewards: () -> Unit,
    contentPadding: PaddingValues,
    isWideLayout: Boolean
) {
    Crossfade(
        targetState = activeTab,
        animationSpec = tween(durationMillis = 220),
        modifier = Modifier.padding(0.dp),
        label = "tab_crossfade"
    ) { tab ->
        when (tab) {
            AppDestination.HOME -> HomeGalleryScreen(
                uiState = uiState,
                onSearchChange = onSearchChange,
                onCategorySelect = onCategorySelect,
                onToggleFavorite = onToggleFavorite,
                onOpenEditor = { design, size ->
                    onOpenEditor(WidgetConfig.fromDesign(design).copy(sizePreset = size))
                },
                onUnlockDesignWithDay = onUnlockDesignWithDay,
                onNavigateRewards = onNavigateRewards,
                contentPadding = contentPadding,
                isWideLayout = isWideLayout
            )
            AppDestination.MY_WIDGETS -> MyWidgetsScreen(
                uiState = uiState,
                onEditConfig = onOpenEditor,
                onDeleteConfig = onDeleteConfig,
                onToggleFavorite = onToggleFavorite,
                onBrowseGallery = onNavigateHome,
                contentPadding = contentPadding,
                isWideLayout = isWideLayout
            )
            AppDestination.REWARDS -> RewardsScreen(
                rewardState = uiState.rewardState,
                onEarnProDay = onEarnProDay,
                onRedeemAllPro = onRedeemAllPro,
                onBrowseGallery = onNavigateHome,
                contentPadding = contentPadding
            )
            AppDestination.SETTINGS -> SettingsScreen(
                uiState = uiState,
                privacyOptionsRequired = privacyOptionsRequired,
                onShowPrivacyOptions = onShowPrivacyOptions,
                onSelectTheme = onSelectTheme,
                onSetTapAction = onSetTapAction,
                onToggleLiveSync = onToggleLiveSync,
                onReplaySplash = onReplaySplash,
                onRefreshCapabilities = onRefreshCapabilities,
                contentPadding = contentPadding
            )
        }
    }
}
