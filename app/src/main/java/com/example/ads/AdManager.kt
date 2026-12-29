package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "QrArtAdManager"

object AdManager {
    private val initialized = AtomicBoolean(false)
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var lastInterstitialShownAt = 0L

    fun initializeIfNeeded(context: Context, personalizedAdsAllowed: Boolean) {
        if (!initialized.compareAndSet(false, true)) return
        runCatching {
            MobileAds.initialize(context.applicationContext) {
                Log.d(TAG, "AdMob initialized in TEST mode.")
                preloadInterstitial(context.applicationContext, personalizedAdsAllowed)
                preloadRewarded(context.applicationContext, personalizedAdsAllowed)
            }
        }.onFailure { e ->
            initialized.set(false)
            Log.w(TAG, "AdMob initialization skipped or failed", e)
        }
    }

    fun buildAdRequest(personalizedAdsAllowed: Boolean): AdRequest {
        val builder = AdRequest.Builder()
        if (!personalizedAdsAllowed) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    fun preloadInterstitial(context: Context, personalizedAdsAllowed: Boolean) {
        runCatching {
            InterstitialAd.load(
                context,
                AdConfig.INTERSTITIAL_UNIT_ID,
                buildAdRequest(personalizedAdsAllowed),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    }
                },
            )
        }
    }

    /** Shows interstitial ONLY at natural transitions with strict cooldown. Never blocks user action. */
    fun showInterstitialAtTransition(
        activity: Activity?,
        personalizedAdsAllowed: Boolean,
        onAdImpression: () -> Unit = {},
        onComplete: () -> Unit = {},
    ) {
        if (activity == null) {
            onComplete()
            return
        }
        val now = System.currentTimeMillis()
        val ad = interstitialAd
        if (ad == null || (now - lastInterstitialShownAt) < AdConfig.INTERSTITIAL_COOLDOWN_MS) {
            onComplete()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdImpression() {
                onAdImpression()
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lastInterstitialShownAt = System.currentTimeMillis()
                preloadInterstitial(activity.applicationContext, personalizedAdsAllowed)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                interstitialAd = null
                onComplete()
            }
        }
        ad.show(activity)
    }

    fun preloadRewarded(context: Context, personalizedAdsAllowed: Boolean) {
        runCatching {
            RewardedAd.load(
                context,
                AdConfig.REWARDED_UNIT_ID,
                buildAdRequest(personalizedAdsAllowed),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        Log.d(TAG, "Rewarded ad failed to load: ${error.message}")
                    }
                },
            )
        }
    }

    fun showOptionalRewardedAd(
        activity: Activity?,
        personalizedAdsAllowed: Boolean,
        onAdImpression: () -> Unit = {},
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
    ) {
        val ad = rewardedAd
        if (activity == null || ad == null) {
            if (activity != null) preloadRewarded(activity.applicationContext, personalizedAdsAllowed)
            onUnavailable()
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdImpression() {
                onAdImpression()
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewarded(activity.applicationContext, personalizedAdsAllowed)
                if (!earned) onUnavailable()
            }

            override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                rewardedAd = null
                onUnavailable()
            }
        }
        ad.show(activity) {
            earned = true
            onRewardEarned()
        }
    }
}

/** Non-intrusive bottom banner using official AdMob TEST unit. Never encourages clicking. */
@Composable
fun AdBannerSlot(
    personalizedAdsAllowed: Boolean,
    labelAd: String,
    onAdImpression: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var loaded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loaded) {
                Text(
                    text = "$labelAd • TEST",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (loaded) 52.dp else 1.dp),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        val adView = AdView(ctx).apply {
                            setAdSize(AdSize.BANNER)
                            adUnitId = AdConfig.BANNER_UNIT_ID
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                            )
                            adListener = object : AdListener() {
                                override fun onAdLoaded() {
                                    loaded = true
                                }

                                override fun onAdImpression() {
                                    onAdImpression()
                                }

                                override fun onAdFailedToLoad(error: LoadAdError) {
                                    loaded = false
                                }
                            }
                        }
                        addView(adView)
                        runCatching {
                            adView.loadAd(AdManager.buildAdRequest(personalizedAdsAllowed))
                        }
                    }
                },
                onRelease = { container ->
                    (container.getChildAt(0) as? AdView)?.destroy()
                },
            )
        }
    }
}

/** Policy-compliant Native Ad card with clear "Ad / إعلان" disclosure badge. */
@Composable
fun AdNativeCardSlot(
    personalizedAdsAllowed: Boolean,
    labelAd: String,
    onAdImpression: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(personalizedAdsAllowed) {
        runCatching {
            val loader = AdLoader.Builder(context, AdConfig.NATIVE_UNIT_ID)
                .forNativeAd { ad ->
                    nativeAd?.destroy()
                    nativeAd = ad
                }
                .withAdListener(
                    object : AdListener() {
                        override fun onAdImpression() {
                            onAdImpression()
                        }
                    },
                )
                .withNativeAdOptions(NativeAdOptions.Builder().build())
                .build()
            loader.loadAd(AdManager.buildAdRequest(personalizedAdsAllowed))
        }
        onDispose {
            nativeAd?.destroy()
            nativeAd = null
        }
    }

    val ad = nativeAd ?: return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "$labelAd • TEST",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                if (!ad.advertiser.isNullOrBlank()) {
                    Text(
                        text = ad.advertiser.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!ad.headline.isNullOrBlank()) {
                Text(
                    text = ad.headline.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (!ad.body.isNullOrBlank()) {
                Text(
                    text = ad.body.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
