package com.example.ads

/**
 * Single centralized config file for all Google AdMob test IDs and ad pacing rules.
 * Replace test unit IDs with production IDs before Play Store release.
 */
object AdConfig {
    const val APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    /** Minimum cooldown between interstitial ads after saving a customised widget. */
    const val INTERSTITIAL_COOLDOWN_MS = 120_000L // 2 minutes
}
