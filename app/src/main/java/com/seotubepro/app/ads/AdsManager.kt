package com.seotubepro.app.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.seotubepro.app.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Loads and shows full-screen ads. Test ad units are used in debug builds,
 * the real SEOtube Pro units in release builds (see app/build.gradle.kts).
 */
object AdsManager {
    private const val TAG = "AdsManager"

    /** Show an interstitial after every Nth action, and never more often than this gap. */
    private const val INTERSTITIAL_EVERY = 1
    private const val INTERSTITIAL_MIN_GAP_MS = 0L

    private val started = AtomicBoolean(false)
    @Volatile var isInitialized = false
        private set
    @Volatile var isShowingFullScreen = false

    /** Turned off in screenshot tests. */
    @Volatile var adsEnabled = true

    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var rewardedInterstitial: RewardedInterstitialAd? = null
    private var actionCount = 0
    private var lastInterstitialAt = 0L

    private lateinit var consentInfo: ConsentInformation

    /** Runs Google's consent (UMP) flow, then starts the Mobile Ads SDK. Call from the main activity. */
    fun gatherConsentAndInit(activity: Activity, onReady: () -> Unit = {}) {
        consentInfo = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()
        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) Log.w(TAG, "Consent form: ${formError.message}")
                    if (consentInfo.canRequestAds()) init(activity, onReady)
                }
            },
            { requestError ->
                Log.w(TAG, "Consent update failed: ${requestError.message}")
                if (consentInfo.canRequestAds()) init(activity, onReady)
            },
        )
        // Consent from a previous session lets ads start right away.
        if (consentInfo.canRequestAds()) init(activity, onReady)
    }

    val privacyOptionsRequired: Boolean
        get() = ::consentInfo.isInitialized &&
            consentInfo.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { err ->
            if (err != null) Log.w(TAG, "Privacy options: ${err.message}")
        }
    }

    private fun init(context: Context, onReady: () -> Unit) {
        if (!started.compareAndSet(false, true)) return
        MobileAds.initialize(context.applicationContext) {
            isInitialized = true
            preloadAll(context.applicationContext)
            onReady()
        }
    }

    private fun request(): AdRequest = AdRequest.Builder().build()

    private fun preloadAll(context: Context) {
        loadInterstitial(context)
        loadRewarded(context)
        loadRewardedInterstitial(context)
    }

    private fun loadInterstitial(context: Context) {
        if (!isInitialized || interstitial != null) return
        InterstitialAd.load(context, BuildConfig.AD_INTERSTITIAL, request(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null; Log.w(TAG, "Interstitial: ${error.message}") }
        })
    }

    private fun loadRewarded(context: Context) {
        if (!isInitialized || rewarded != null) return
        RewardedAd.load(context, BuildConfig.AD_REWARDED, request(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad }
            override fun onAdFailedToLoad(error: LoadAdError) { rewarded = null; Log.w(TAG, "Rewarded: ${error.message}") }
        })
    }

    private fun loadRewardedInterstitial(context: Context) {
        if (!isInitialized || rewardedInterstitial != null) return
        RewardedInterstitialAd.load(
            context, BuildConfig.AD_REWARDED_INTERSTITIAL, request(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) { rewardedInterstitial = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { rewardedInterstitial = null; Log.w(TAG, "Rewarded interstitial: ${error.message}") }
            },
        )
    }

    private fun callback(context: Context, onDone: () -> Unit, reload: (Context) -> Unit) = object : FullScreenContentCallback() {
        override fun onAdShowedFullScreenContent() { isShowingFullScreen = true }
        override fun onAdDismissedFullScreenContent() {
            isShowingFullScreen = false
            reload(context.applicationContext)
            onDone()
        }
        override fun onAdFailedToShowFullScreenContent(error: AdError) {
            isShowingFullScreen = false
            reload(context.applicationContext)
            onDone()
        }
    }

    /**
     * Counts a completed action (score or generate). Every action shows an interstitial when one is loaded,
     * as the owner asked. [onDone] always runs, ad or not.
     */
    fun onActionCompleted(activity: Activity?, onDone: () -> Unit = {}) {
        actionCount++
        val ad = interstitial
        val now = SystemClock.elapsedRealtime()
        if (activity == null || ad == null || actionCount % INTERSTITIAL_EVERY != 0 ||
            now - lastInterstitialAt < INTERSTITIAL_MIN_GAP_MS
        ) {
            if (ad == null && activity != null) loadInterstitial(activity)
            onDone(); return
        }
        lastInterstitialAt = now
        interstitial = null
        ad.fullScreenContentCallback = callback(activity, onDone) { loadInterstitial(it) }
        ad.show(activity)
    }

    fun isRewardedReady(): Boolean = rewarded != null

    /** Shows a rewarded ad; [onReward] runs only if the user watched it. */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded
        if (ad == null) { loadRewarded(activity); onUnavailable(); return }
        rewarded = null
        var earned = false
        ad.fullScreenContentCallback = callback(activity, { if (earned) onReward() }) { loadRewarded(it) }
        ad.show(activity) { earned = true }
    }

    fun isRewardedInterstitialReady(): Boolean = rewardedInterstitial != null

    /** Shows a rewarded interstitial. Call only after the user agreed on an intro dialog. */
    fun showRewardedInterstitial(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewardedInterstitial
        if (ad == null) { loadRewardedInterstitial(activity); onUnavailable(); return }
        rewardedInterstitial = null
        var earned = false
        ad.fullScreenContentCallback = callback(activity, { if (earned) onReward() }) { loadRewardedInterstitial(it) }
        ad.show(activity) { earned = true }
    }
}

/** Finds the hosting Activity from a Compose context. */
fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
