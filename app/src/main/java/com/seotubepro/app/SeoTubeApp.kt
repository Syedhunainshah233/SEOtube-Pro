package com.seotubepro.app

import android.app.Application
import com.seotubepro.app.ads.AppOpenAdManager

class SeoTubeApp : Application() {
    lateinit var appOpenAdManager: AppOpenAdManager
        private set

    override fun onCreate() {
        super.onCreate()
        appOpenAdManager = AppOpenAdManager(this).also { it.register() }
    }
}
