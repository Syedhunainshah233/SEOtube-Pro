package com.seotubepro.app.data

import android.content.Context
import com.seotubepro.app.BuildConfig

/** Stores the user's own YouTube Data API key on the device only. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("seotube_prefs", Context.MODE_PRIVATE)

    var userApiKey: String
        get() = sp.getString(KEY_API, "") ?: ""
        set(value) = sp.edit().putString(KEY_API, value.trim()).apply()

    /** The key used for requests: the user's own key, or the one built into the app. */
    val effectiveApiKey: String
        get() = userApiKey.ifBlank { BuildConfig.YT_API_KEY }

    val hasBuiltInKey: Boolean get() = BuildConfig.YT_API_KEY.isNotBlank()

    private companion object {
        const val KEY_API = "yt_api_key"
    }
}
