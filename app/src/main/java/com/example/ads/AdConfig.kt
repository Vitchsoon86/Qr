package com.example.ads

/**
 * Official Google AdMob TEST IDs for safe development & verification.
 * NEVER replace these with live AdMob IDs until your AdMob account is approved,
 * app-ads.txt is configured, and the app is published and verified.
 */
object AdConfig {
    const val IS_TEST_MODE = true

    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    const val NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

    /** Minimum interval between interstitial ads at natural transitions (90 seconds). */
    const val INTERSTITIAL_COOLDOWN_MS = 90_000L
}
