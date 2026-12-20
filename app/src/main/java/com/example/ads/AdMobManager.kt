package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AdConfigEntity
import com.google.android.gms.ads.AdError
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
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

class AdMobManager {
    private val initialized = AtomicBoolean(false)
    private var rewardedAd: RewardedAd? = null
    private var rewardedLoadedUnitId: String = ""
    private var isRewardedLoading = false

    private var interstitialAd: InterstitialAd? = null
    private var interstitialLoadedUnitId: String = ""
    private var isInterstitialLoading = false
    private var completedGameExits = 0

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        try {
            MobileAds.initialize(context.applicationContext) {
                Log.d(TAG, "Google Mobile Ads initialized")
            }
        } catch (t: Throwable) {
            initialized.set(false)
            Log.w(TAG, "Unable to initialize Mobile Ads SDK", t)
        }
    }

    fun syncAndPreload(context: Context, adConfig: AdConfigEntity) {
        initialize(context)
        if (!adConfig.adsEnabled) return
        if (adConfig.rewardedEnabled) {
            preloadRewarded(context, adConfig.effectiveRewardedId)
        }
        if (adConfig.interstitialEnabled) {
            preloadInterstitial(context, adConfig.effectiveInterstitialId)
        }
    }

    fun preloadRewarded(context: Context, adUnitId: String) {
        if (isRewardedLoading) return
        if (rewardedAd != null && rewardedLoadedUnitId == adUnitId) return
        rewardedAd = null
        _isRewardedReady.value = false
        isRewardedLoading = true
        val appCtx = context.applicationContext
        try {
            RewardedAd.load(
                appCtx,
                adUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        rewardedLoadedUnitId = adUnitId
                        isRewardedLoading = false
                        _isRewardedReady.value = true
                        Log.d(TAG, "Rewarded ad loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        rewardedLoadedUnitId = ""
                        isRewardedLoading = false
                        _isRewardedReady.value = false
                        Log.w(TAG, "Rewarded ad failed: ${error.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            isRewardedLoading = false
            _isRewardedReady.value = false
            Log.w(TAG, "Rewarded load exception", t)
        }
    }

    fun showRewarded(
        activity: Activity?,
        adConfig: AdConfigEntity,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (!adConfig.adsEnabled || !adConfig.rewardedEnabled) {
            onUnavailable("Rewarded ads are currently paused by Admin.")
            return
        }
        if (activity == null) {
            onUnavailable("Unable to open ad right now. Try again.")
            return
        }
        val adUnitId = adConfig.effectiveRewardedId
        val ad = rewardedAd
        if (ad == null || rewardedLoadedUnitId != adUnitId) {
            preloadRewarded(activity, adUnitId)
            onUnavailable("Video ad is loading — please try again in a few seconds.")
            return
        }

        rewardedAd = null
        _isRewardedReady.value = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded(activity, adUnitId)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                preloadRewarded(activity, adUnitId)
                onUnavailable("Ad could not be shown. Please retry.")
            }
        }

        ad.show(activity) {
            onRewardEarned()
        }
    }

    fun preloadInterstitial(context: Context, adUnitId: String) {
        if (isInterstitialLoading) return
        if (interstitialAd != null && interstitialLoadedUnitId == adUnitId) return
        interstitialAd = null
        isInterstitialLoading = true
        val appCtx = context.applicationContext
        try {
            InterstitialAd.load(
                appCtx,
                adUnitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        interstitialLoadedUnitId = adUnitId
                        isInterstitialLoading = false
                        Log.d(TAG, "Interstitial ad loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        interstitialLoadedUnitId = ""
                        isInterstitialLoading = false
                        Log.w(TAG, "Interstitial ad failed: ${error.message}")
                    }
                }
            )
        } catch (t: Throwable) {
            isInterstitialLoading = false
            Log.w(TAG, "Interstitial load exception", t)
        }
    }

    fun onGameExit(activity: Activity?, adConfig: AdConfigEntity) {
        if (activity == null || !adConfig.adsEnabled || !adConfig.interstitialEnabled) return
        val threshold = adConfig.interstitialEveryRounds.coerceIn(1, 20)
        completedGameExits += 1
        val adUnitId = adConfig.effectiveInterstitialId
        if (completedGameExits < threshold) {
            preloadInterstitial(activity, adUnitId)
            return
        }
        val ad = interstitialAd
        if (ad == null || interstitialLoadedUnitId != adUnitId) {
            preloadInterstitial(activity, adUnitId)
            return
        }
        completedGameExits = 0
        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial(activity, adUnitId)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                preloadInterstitial(activity, adUnitId)
            }
        }
        ad.show(activity)
    }

    companion object {
        private const val TAG = "AdMobManager"
    }
}

@Composable
fun AdMobBannerStrip(
    adUnitId: String,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled || adUnitId.isBlank()) return
    val context = LocalContext.current
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }

    key(adUnitId) {
        val adView = remember(context, adUnitId) {
            runCatching {
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    this.adUnitId = adUnitId
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            }.getOrNull()
        }

        if (adView != null) {
            DisposableEffect(adView) {
                onDispose {
                    runCatching { adView.destroy() }
                }
            }
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = if (adLoaded) 50.dp else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
