package com.seotubepro.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import com.seotubepro.app.R
import com.seotubepro.app.ui.components.HeroCard
import com.seotubepro.app.ui.components.appear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seotubepro.app.BuildConfig
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.NativeAdCard
import com.seotubepro.app.ads.findActivity
import com.seotubepro.app.data.Prefs
import com.seotubepro.app.data.YouTubeApi
import com.seotubepro.app.seo.Platform
import com.seotubepro.app.seo.ScoreResult
import com.seotubepro.app.seo.SelfCheck
import com.seotubepro.app.seo.SeoScorer
import com.seotubepro.app.seo.SeoText
import com.seotubepro.app.seo.VideoInput
import com.seotubepro.app.ui.components.CheckRow
import com.seotubepro.app.ui.components.NeonButton
import com.seotubepro.app.ui.components.NeonTextField
import com.seotubepro.app.ui.components.Notice
import com.seotubepro.app.ui.components.PlatformSelector
import com.seotubepro.app.ui.components.ScoreItemRow
import com.seotubepro.app.ui.components.ScoreRing
import com.seotubepro.app.ui.components.SectionCard
import com.seotubepro.app.ui.components.SwitchRow
import com.seotubepro.app.ui.components.scoreColor
import com.seotubepro.app.ui.theme.Neon
import kotlinx.coroutines.launch

@Composable
fun ScoreScreen(
    sharedUrl: String?,
    onSharedUrlConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val prefs = remember { Prefs(context) }
    val scroll = rememberScrollState()

    var platform by rememberSaveable { mutableStateOf(Platform.YOUTUBE) }
    var url by rememberSaveable { mutableStateOf("") }
    var keyword by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var views by rememberSaveable { mutableStateOf("") }
    var likes by rememberSaveable { mutableStateOf("") }
    var comments by rememberSaveable { mutableStateOf("") }
    var thumb by rememberSaveable { mutableStateOf(false) }
    var captions by rememberSaveable { mutableStateOf(false) }
    var hd by rememberSaveable { mutableStateOf(true) }
    var checks by remember { mutableStateOf(setOf<SelfCheck>()) }

    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // text, isError
    var fetchedFrom by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<ScoreResult?>(null) }
    var resultY by remember { mutableStateOf(0) }

    fun calculate() {
        focus.clearFocus()
        val input = VideoInput(
            platform = platform,
            keyword = keyword,
            title = title,
            description = description,
            tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            durationSeconds = SeoText.parseUserDuration(duration),
            hasCustomThumbnail = if (platform.isYouTube) thumb else null,
            hasCaptions = if (platform.isYouTube) captions else null,
            isHd = if (platform.isYouTube) hd else null,
            views = views.filter { it.isDigit() }.toLongOrNull(),
            likes = likes.filter { it.isDigit() }.toLongOrNull(),
            comments = comments.filter { it.isDigit() }.toLongOrNull(),
            checks = checks,
        )
        result = SeoScorer.score(input)
        AdsManager.onActionCompleted(context.findActivity())
        scope.launch {
            kotlinx.coroutines.delay(60)
            scroll.animateScrollTo(resultY.coerceAtLeast(0))
        }
    }

    fun fetch() {
        focus.clearFocus()
        message = null
        val detected = Platform.fromUrl(url)
        if (detected != null && !detected.isYouTube) {
            platform = detected
            message = "${detected.label} doesn't let apps read other people's videos. Paste your caption below and tick the checklist to get your score." to false
            return
        }
        val id = SeoText.extractYouTubeId(url)
        if (id == null) {
            message = "That doesn't look like a YouTube link. Example: https://youtu.be/VIDEO_ID" to true
            return
        }
        val key = prefs.effectiveApiKey
        if (key.isBlank()) {
            message = "Link check is not available right now. You can still fill the details below by hand." to true
            return
        }
        loading = true
        scope.launch {
            val res = YouTubeApi.fetchVideo(id, key, context.packageName)
            loading = false
            res.onSuccess { v ->
                platform = if (detected == Platform.YOUTUBE_SHORTS) Platform.YOUTUBE_SHORTS else Platform.YOUTUBE
                title = v.title
                description = v.description
                tags = v.tags.joinToString(", ")
                duration = v.durationSeconds?.toString() ?: ""
                views = v.views?.toString() ?: ""
                likes = v.likes?.toString() ?: ""
                comments = v.comments?.toString() ?: ""
                thumb = v.hasCustomThumbnail
                captions = v.hasCaptions
                hd = v.isHd
                fetchedFrom = v.channelTitle
                if (keyword.isBlank()) keyword = SeoText.words(v.title).filter { it.length > 2 }.take(2).joinToString(" ")
                message = "Loaded \"${v.title}\" by ${v.channelTitle}. Your score is below; the video details follow it." to false
                calculate()
            }.onFailure { e ->
                message = (e.message ?: "Could not load the video.") to true
            }
        }
    }

    LaunchedEffect(sharedUrl) {
        if (!sharedUrl.isNullOrBlank()) {
            url = sharedUrl
            onSharedUrlConsumed()
            fetch()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard(
            title = "Check your video's SEO",
            subtitle = "Paste a YouTube link for an instant score, or fill in details for any platform.",
            badge = "Score 0-100",
            iconRes = R.drawable.app_logo,
            modifier = Modifier.appear(0),
        )
        SectionCard(
            title = "Paste a video link",
            subtitle = "YouTube links are scored automatically",
            icon = Icons.Filled.Search,
            modifier = Modifier.appear(1),
        ) {
            NeonTextField(url, { url = it }, "Video link", placeholder = "https://youtu.be/...", keyboardType = KeyboardType.Uri, leadingIcon = Icons.Filled.PlayArrow)
            Spacer(Modifier.height(12.dp))
            if (loading) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Neon.Red, strokeWidth = 3.dp, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.size(12.dp))
                    Text("Loading video data...", color = Neon.Muted)
                }
            } else {
                NeonButton("Fetch & score", { fetch() }, Modifier.fillMaxWidth(), enabled = url.isNotBlank(), icon = Icons.Filled.Search)
            }
            message?.let { (text, isError) ->
                Spacer(Modifier.height(10.dp))
                Notice(text, if (isError) Neon.Bad else Neon.Gold)
            }
        }

        val r = result
        AnimatedVisibility(visible = r != null, modifier = Modifier.onGloballyPositioned { resultY = it.positionInParent().y.toInt() }, enter = fadeIn() + slideInVertically { it / 6 }) {
            if (r != null) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionCard(Modifier.appear(0)) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(r.scoreName, style = MaterialTheme.typography.titleMedium, color = Neon.Muted)
                            Spacer(Modifier.height(10.dp))
                            ScoreRing(r.score)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                r.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(scoreColor(r.score))
                                    .padding(horizontal = 18.dp, vertical = 6.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "This score checks how well the video is optimized. Ranking also depends on watch time, competition and your channel, so no score can guarantee a top spot.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Neon.Muted,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = Neon.Border)
                        r.items.forEach { ScoreItemRow(it) }
                    }
                    NativeAdCard(BuildConfig.AD_NATIVE)
                }
            }
        }
        SectionCard(
            title = "Video details",
            subtitle = fetchedFrom?.let { "Loaded from YouTube · $it" } ?: "Fill what you have; empty parts are skipped",
            icon = Icons.Filled.Edit,
            modifier = Modifier.appear(2),
        ) {
            PlatformSelector(platform, { platform = it; result = null })
            Spacer(Modifier.height(12.dp))
            NeonTextField(keyword, { keyword = it }, "Focus keyword", placeholder = "e.g. gta 6 tips")
            Spacer(Modifier.height(8.dp))
            if (platform.isYouTube) {
                NeonTextField(title, { title = it }, "Title", counterMax = 100)
                Spacer(Modifier.height(4.dp))
            }
            NeonTextField(
                description, { description = it },
                if (platform.isYouTube) "Description" else "Caption (with hashtags)",
                singleLine = false, minLines = 4, counterMax = platform.captionMax,
            )
            Spacer(Modifier.height(4.dp))
            if (platform.isYouTube) {
                NeonTextField(tags, { tags = it }, "Tags (comma separated)", singleLine = false)
                Spacer(Modifier.height(8.dp))
            }
            NeonTextField(duration, { duration = it }, "Video length (seconds or m:ss)", placeholder = "e.g. 8:45", keyboardType = KeyboardType.Text)
            Spacer(Modifier.height(10.dp))
            if (platform.isYouTube) {
                SwitchRow("Custom / HD thumbnail", thumb) { thumb = it }
                SwitchRow("Captions uploaded", captions) { captions = it }
                SwitchRow("Uploaded in HD", hd) { hd = it }
            } else {
                Text("Quick checklist", style = MaterialTheme.typography.titleSmall, color = Neon.Text)
                SelfCheck.entries.forEach { c ->
                    CheckRow(c.label, c in checks) { on -> checks = if (on) checks + c else checks - c }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Stats (optional, adds engagement score)", style = MaterialTheme.typography.titleSmall, color = Neon.Text)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonTextField(views, { views = it }, "Views", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                NeonTextField(likes, { likes = it }, "Likes", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                NeonTextField(comments, { comments = it }, "Comments", Modifier.weight(1f), keyboardType = KeyboardType.Number)
            }
            Spacer(Modifier.height(14.dp))
            NeonButton("Calculate score", { calculate() }, Modifier.fillMaxWidth().testTag("calc_btn"), icon = Icons.Filled.Star)
        }

        Spacer(Modifier.height(8.dp))
    }
}
