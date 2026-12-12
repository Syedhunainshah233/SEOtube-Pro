package com.seotubepro.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.seotubepro.app.BuildConfig
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.NativeAdCard
import com.seotubepro.app.ads.findActivity
import com.seotubepro.app.seo.ContentGenerator
import com.seotubepro.app.seo.GenerateRequest
import com.seotubepro.app.seo.GeneratedContent
import com.seotubepro.app.seo.Platform
import com.seotubepro.app.seo.Tone
import com.seotubepro.app.ui.components.CopyBlock
import com.seotubepro.app.ui.components.NeonButton
import com.seotubepro.app.ui.components.NeonTextField
import com.seotubepro.app.ui.components.Notice
import com.seotubepro.app.ui.components.PillChip
import com.seotubepro.app.ui.components.PlatformSelector
import com.seotubepro.app.ui.components.SectionCard
import com.seotubepro.app.ui.theme.Neon

@Composable
fun GenerateScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var platform by rememberSaveable { mutableStateOf(Platform.YOUTUBE) }
    var topic by rememberSaveable { mutableStateOf("") }
    var keyword by rememberSaveable { mutableStateOf("") }
    var extra by rememberSaveable { mutableStateOf("") }
    var tone by rememberSaveable { mutableStateOf(Tone.INFORMATIVE) }
    var variant by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<GeneratedContent?>(null) }
    var bonusTitles by remember { mutableStateOf<List<String>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    fun run(nextVariant: Int) {
        focus.clearFocus()
        if (topic.isBlank() && keyword.isBlank()) {
            error = "Enter a topic or a keyword first."
            return
        }
        error = null
        variant = nextVariant
        bonusTitles = emptyList()
        result = ContentGenerator.generate(
            GenerateRequest(
                platform = platform,
                topic = topic,
                keyword = keyword,
                extraKeywords = extra.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                tone = tone,
                variant = nextVariant,
            ),
        )
        AdsManager.onActionCompleted(context.findActivity())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(title = "Generate SEO content", subtitle = "Titles, description, hashtags and tags that follow each platform's rules.") {
            PlatformSelector(platform, { platform = it; result = null })
            Spacer(Modifier.height(12.dp))
            NeonTextField(topic, { topic = it }, "Video topic", placeholder = "e.g. GTA 6 gameplay secrets")
            Spacer(Modifier.height(8.dp))
            NeonTextField(keyword, { keyword = it }, "Focus keyword", placeholder = "e.g. gta 6 tips")
            Spacer(Modifier.height(8.dp))
            NeonTextField(extra, { extra = it }, "Extra keywords (comma separated, optional)", placeholder = "e.g. vice city, rockstar")
            Spacer(Modifier.height(12.dp))
            Text("Tone", style = MaterialTheme.typography.titleSmall, color = Neon.Muted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tone.entries.forEach { t -> PillChip(t.label, t == tone) { tone = t } }
            }
            error?.let {
                Spacer(Modifier.height(10.dp))
                Notice(it, Neon.Bad)
            }
            Spacer(Modifier.height(14.dp))
            NeonButton("Generate", { run(0) }, Modifier.fillMaxWidth(), icon = Icons.Filled.Create)
        }

        val r = result
        AnimatedVisibility(visible = r != null, enter = fadeIn() + slideInVertically { it / 6 }) {
            if (r != null) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val titles = r.titles + bonusTitles
                    CopyBlock("Title ideas", titles.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n"))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonButton(
                            "New set", { run(variant + 1) }, Modifier.weight(1f),
                            secondary = true, icon = Icons.Filled.Refresh,
                        )
                        NeonButton(
                            "+5 titles (ad)",
                            {
                                val act = context.findActivity()
                                if (act == null) return@NeonButton
                                AdsManager.showRewarded(
                                    act,
                                    onReward = {
                                        bonusTitles = ContentGenerator.generate(
                                            GenerateRequest(platform, topic, keyword, tone = tone, variant = variant + 3),
                                        ).titles.filter { it !in r.titles }
                                    },
                                    onUnavailable = {
                                        Toast.makeText(context, "Ad not ready yet. Try again in a few seconds.", Toast.LENGTH_SHORT).show()
                                    },
                                )
                            },
                            Modifier.weight(1f), secondary = true, icon = Icons.Filled.Star,
                        )
                    }
                    CopyBlock(if (platform.isYouTube) "Description" else "Caption", r.description)
                    CopyBlock("Hashtags (${r.hashtags.size})", r.hashtags.joinToString(" "))
                    if (r.tags.isNotEmpty()) CopyBlock("Tags", r.tags.joinToString(", "))
                    CopyBlock("Hook lines (first 3 seconds)", r.hooks.joinToString("\n") { "• $it" })
                    CopyBlock("Thumbnail / cover text", r.thumbnailTexts.joinToString("\n") { "• $it" })
                    r.altText?.let { CopyBlock("Alt text", it) }
                    Notice("Tip: tap Score after posting to check your video. Generated text is a starting point; edit it to match your video.")
                    NativeAdCard(BuildConfig.AD_NATIVE)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
