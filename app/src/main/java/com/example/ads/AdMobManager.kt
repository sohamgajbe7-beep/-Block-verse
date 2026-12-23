package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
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

/**
 * Centralized Google AdMob manager handling SDK initialization, preloading,
 * frequency-capped Interstitial ads, and opt-in Rewarded ads.
 *
 * All ad unit IDs are read from res/values/strings.xml so you can swap
 * the official Google test IDs with your production IDs in one place.
 */
class AdMobManager(private val appContext: Context) {

    private var initialized = false
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var roundsSinceLastInterstitial = 0
    private var lastInterstitialShownMs = 0L

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    fun initialize() {
        if (initialized) return
        initialized = true
        runCatching {
            MobileAds.initialize(appContext) {
                loadInterstitial()
                loadRewarded()
            }
        }.onFailure {
            Log.w(TAG, "AdMob initialization failed: ${it.message}")
        }
    }

    fun loadInterstitial() {
        val unitId = appContext.getString(R.string.admob_interstitial_id)
        if (unitId.isBlank()) return
        InterstitialAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    _isInterstitialReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial load failed: ${error.message}")
                    interstitialAd = null
                    _isInterstitialReady.value = false
                }
            }
        )
    }

    fun loadRewarded() {
        val unitId = appContext.getString(R.string.admob_rewarded_id)
        if (unitId.isBlank()) return
        RewardedAd.load(
            appContext,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _isRewardedReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Rewarded load failed: ${error.message}")
                    rewardedAd = null
                    _isRewardedReady.value = false
                }
            }
        )
    }

    /**
     * Shows an interstitial at a natural round transition (after Game Over / Level Clear),
     * respecting both a round-count cap (every 2 rounds) and a 60-second cooldown.
     */
    fun showInterstitialIfEligible(
        activity: Activity,
        onAdOpened: () -> Unit = {},
        onComplete: () -> Unit
    ) {
        roundsSinceLastInterstitial++
        val now = System.currentTimeMillis()
        val cooldownPassed = now - lastInterstitialShownMs >= INTERSTITIAL_COOLDOWN_MS
        val ad = interstitialAd
        if (ad == null || roundsSinceLastInterstitial < ROUNDS_BETWEEN_INTERSTITIALS || !cooldownPassed) {
            if (ad == null) loadInterstitial()
            onComplete()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                roundsSinceLastInterstitial = 0
                lastInterstitialShownMs = System.currentTimeMillis()
                onAdOpened()
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitial()
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Interstitial show failed: ${error.message}")
                interstitialAd = null
                _isInterstitialReady.value = false
                loadInterstitial()
                onComplete()
            }
        }
        ad.show(activity)
    }

    /**
     * Shows an opt-in rewarded ad and grants the reward only when the user completes it.
     */
    fun showRewarded(
        activity: Activity,
        onAdOpened: () -> Unit = {},
        onRewardEarned: () -> Unit,
        onClosed: () -> Unit = {},
        onUnavailable: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded()
            onUnavailable()
            return
        }

        var rewarded = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                onAdOpened()
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded()
                if (rewarded) onRewardEarned()
                onClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Rewarded show failed: ${error.message}")
                rewardedAd = null
                _isRewardedReady.value = false
                loadRewarded()
                onUnavailable()
            }
        }

        ad.show(activity) {
            rewarded = true
        }
    }

    companion object {
        private const val TAG = "AdMobManager"
        private const val ROUNDS_BETWEEN_INTERSTITIALS = 2
        private const val INTERSTITIAL_COOLDOWN_MS = 60_000L
    }
}
