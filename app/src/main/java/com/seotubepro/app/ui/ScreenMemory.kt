package com.seotubepro.app.ui

import androidx.compose.runtime.mutableStateOf
import com.seotubepro.app.seo.GeneratedContent
import com.seotubepro.app.seo.ScoreResult

/**
 * Results that must survive switching tabs. Each tab's composition is disposed when the
 * user leaves it, so plain `remember` state would be lost.
 */
object ScreenMemory {
    val generated = mutableStateOf<GeneratedContent?>(null)
    val bonusTitles = mutableStateOf<List<String>>(emptyList())
    val scoreResult = mutableStateOf<ScoreResult?>(null)
    val scoreMessage = mutableStateOf<Pair<String, Boolean>?>(null)
    val fetchedFrom = mutableStateOf<String?>(null)

    fun reset() {
        generated.value = null
        bonusTitles.value = emptyList()
        scoreResult.value = null
        scoreMessage.value = null
        fetchedFrom.value = null
    }
}
