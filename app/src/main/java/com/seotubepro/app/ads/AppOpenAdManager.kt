package com.seotubepro.app.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.seotubepro.app.BuildConfig

/**
 * Shows an app open ad when the user comes back to the app (not on the very first launch),
 * at most once every 4 hours, and never on top of another full-screen ad.
 */
class AppOpenAdManager(private val app: Application) :
    DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private var ad: AppOpenAd? = null
    private var loadedAt = 0L
    private var isLoading = false
    private var isShowing = false
    private var lastShownAt = 0L
    private var currentActivity: Activity? = null
    private var firstStart = true

    fun register() {
        app.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun load() {
        if (!AdsManager.isInitialized || isLoading || isAdFresh()) return
        isLoading = true
        AppOpenAd.load(app, BuildConfig.AD_APP_OPEN, AdRequest.Builder().build(), object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(loaded: AppOpenAd) {
                ad = loaded; loadedAt = SystemClock.elapsedRealtime(); isLoading = false
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                isLoading = false; Log.w("AppOpenAd", error.message)
            }
        })
    }

    private fun isAdFresh(): Boolean =
        ad != null && SystemClock.elapsedRealtime() - loadedAt < 4 * HOUR

    override fun onStart(owner: LifecycleOwner) {
        if (firstStart) { firstStart = false; load(); return }
        val activity = currentActivity ?: return
        val cooledDown = SystemClock.elapsedRealtime() - lastShownAt > 4 * HOUR || lastShownAt == 0L
        val loaded = ad
        if (isShowing || AdsManager.isShowingFullScreen || !cooledDown || loaded == null || !isAdFresh()) {
            load(); return
        }
        loaded.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() { isShowing = true }
            override fun onAdDismissedFullScreenContent() { ad = null; isShowing = false; load() }
            override fun onAdFailedToShowFullScreenContent(error: AdError) { ad = null; isShowing = false; load() }
        }
        lastShownAt = SystemClock.elapsedRealtime()
        loaded.show(activity)
    }

    override fun onActivityStarted(activity: Activity) { if (!isShowing) currentActivity = activity }
    override fun onActivityResumed(activity: Activity) { if (!isShowing) currentActivity = activity }
    override fun onActivityDestroyed(activity: Activity) { if (currentActivity === activity) currentActivity = null }
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    private companion object { const val HOUR = 3_600_000L }
}
