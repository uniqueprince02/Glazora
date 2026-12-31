package com.example.ads

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AdManager {
    private var initialized = false
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val _isRewardedLoading = MutableStateFlow(false)
    val isRewardedLoading: StateFlow<Boolean> = _isRewardedLoading

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady

    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        val appContext = context.applicationContext
        runCatching {
            MobileAds.initialize(appContext) {
                _isInitialized.value = true
                preloadInterstitial(appContext)
                preloadRewarded(appContext)
            }
        }.onFailure {
            initialized = false
            _isInitialized.value = false
        }
    }

    fun preloadInterstitial(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            InterstitialAd.load(
                appContext,
                AdConfig.INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                    }
                }
            )
        }
    }

    /**
     * Shows an interstitial ONLY after saving a customised widget, strictly respecting
     * the 2-minute cooldown window.
     */
    fun showInterstitialIfAllowed(
        activity: Activity,
        lastShownMillis: Long,
        onShown: (Long) -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) return
        val now = System.currentTimeMillis()
        if (now - lastShownMillis < AdConfig.INTERSTITIAL_COOLDOWN_MS) return
        val appContext = activity.applicationContext
        val ad = interstitialAd ?: run {
            preloadInterstitial(appContext)
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                preloadInterstitial(appContext)
            }
        }
        interstitialAd = null
        onShown(now)
        runCatching { ad.show(activity) }
    }

    fun preloadRewarded(context: Context) {
        if (_isRewardedLoading.value || rewardedAd != null) return
        _isRewardedLoading.value = true
        val appContext = context.applicationContext
        runCatching {
            RewardedAd.load(
                appContext,
                AdConfig.REWARDED_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _isRewardedReady.value = true
                        _isRewardedLoading.value = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _isRewardedReady.value = false
                        _isRewardedLoading.value = false
                    }
                }
            )
        }.onFailure {
            _isRewardedLoading.value = false
            _isRewardedReady.value = false
        }
    }

    /**
     * Shows a rewarded video ad ONLY when the user taps to watch.
     * Grants +1 stored Pro Day exclusively inside the reward earned callback.
     */
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }
        val appContext = activity.applicationContext
        val ad = rewardedAd
        if (ad == null) {
            preloadRewarded(appContext)
            onUnavailable()
            return
        }
        rewardedAd = null
        _isRewardedReady.value = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded(appContext)
            }
        }
        runCatching {
            ad.show(activity) {
                // Strictly grant only after AdMob confirms the reward callback
                onRewardEarned()
            }
        }.onFailure {
            preloadRewarded(appContext)
            onUnavailable()
        }
    }
}

/**
 * Fixed bottom AdMob banner shown ONLY on main app screens (never on splash screens,
 * never inside widgets, and never overlapping buttons). Collapses cleanly if offline/unavailable.
 */
@Composable
fun AdBannerBar(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val isSdkReady by AdManager.isInitialized.collectAsStateWithLifecycle()
    if (!isSdkReady) return
    val context = LocalContext.current
    var adLoaded by remember { mutableStateOf(false) }

    val adView = remember(context) {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdConfig.BANNER_AD_UNIT_ID
                visibility = View.GONE
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        visibility = View.VISIBLE
                        adLoaded = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        visibility = View.GONE
                        adLoaded = false
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(adView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            adView?.let { v ->
                runCatching {
                    when (event) {
                        Lifecycle.Event.ON_PAUSE -> v.pause()
                        Lifecycle.Event.ON_RESUME -> v.resume()
                        else -> Unit
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView?.let { v ->
                runCatching {
                    v.pause()
                    (v.parent as? ViewGroup)?.removeView(v)
                    v.destroy()
                }
            }
        }
    }

    if (adView != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(if (adLoaded) Modifier.heightIn(min = 50.dp) else Modifier)
                .testTag("admob_banner_bar"),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(factory = { adView })
        }
    }
}
