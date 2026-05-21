package com.convertx.app.presentation

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // Test IDs — Replace before Play Store release
        const val BANNER_ID       = "ca-app-pub-3940256099942544/6300978111"
        const val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

        // Show interstitial every 8 conversions
        private const val INTERSTITIAL_THRESHOLD = 8

        // Min 3 minutes between interstitials
        private const val INTERSTITIAL_COOLDOWN_MS = 3 * 60 * 1000L
    }

    private var interstitialAd: InterstitialAd? = null
    private var conversionCount = 0
    private var lastShownTime = 0L

    private val _isAdLoaded = MutableStateFlow(false)
    val isAdLoaded: StateFlow<Boolean> = _isAdLoaded

    fun initialize() {
        MobileAds.initialize(context) {
            loadInterstitial()
        }
    }

    private fun loadInterstitial() {
        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            INTERSTITIAL_ID,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    _isAdLoaded.value = true
                    Log.d("AdManager", "Interstitial loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    _isAdLoaded.value = false
                    Log.e("AdManager", "Interstitial failed: ${error.message}")
                }
            }
        )
    }

    fun onConversionPerformed(activity: Activity) {
        conversionCount++
        val now = System.currentTimeMillis()
        val cooldownPassed = now - lastShownTime > INTERSTITIAL_COOLDOWN_MS

        if (conversionCount >= INTERSTITIAL_THRESHOLD && cooldownPassed) {
            showInterstitial(activity)
            conversionCount = 0
            lastShownTime = now
        }
    }

    private fun showInterstitial(activity: Activity) {
        val ad = interstitialAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isAdLoaded.value = false
                loadInterstitial() // Preload next one
            }
            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial()
            }
        }
        ad.show(activity)
    }

    fun preloadIfNeeded() {
        if (interstitialAd == null) loadInterstitial()
    }
}