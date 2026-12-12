package com.seotubepro.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import com.seotubepro.app.R
import com.seotubepro.app.ui.components.HeroCard
import com.seotubepro.app.ui.components.NumberDot
import com.seotubepro.app.ui.components.appear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seotubepro.app.BuildConfig
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.BannerAd
import com.seotubepro.app.ads.findActivity
import com.seotubepro.app.seo.Checklists
import com.seotubepro.app.seo.Platform
import com.seotubepro.app.ui.components.NeonButton
import com.seotubepro.app.ui.components.Notice
import com.seotubepro.app.ui.components.PlatformSelector
import com.seotubepro.app.ui.components.SectionCard
import com.seotubepro.app.ui.theme.Neon

private val proTips = mapOf(
    Platform.YOUTUBE to listOf(
        "Search your keyword on YouTube and study the top 5 titles: match the intent, beat the promise.",
        "Use long-tail keywords (3-5 words) on a new channel. Broad terms are owned by big channels.",
        "Pin a comment with a question in the first hour to start conversation.",
        "Add the video to a playlist named with the same keyword.",
    ),
    Platform.YOUTUBE_SHORTS to listOf(
        "Cut every pause; Shorts viewers swipe within 1-2 seconds.",
        "Link each Short to a related long video to move viewers to your channel.",
        "Post Shorts in a series (Part 1, 2, 3) so viewers come back.",
    ),
    Platform.TIKTOK to listOf(
        "Type your keyword in TikTok search and use the autocomplete phrases in your caption.",
        "Reply to comments with video replies; each reply is a new chance to reach For You.",
        "Test one change at a time for a few weeks (hook, length, posting time).",
    ),
    Platform.INSTAGRAM to listOf(
        "Ask people to send the Reel to a friend: sends are the strongest signal for non-followers.",
        "Use Trial Reels to test two hooks for the same idea.",
        "Write captions like a Google snippet: public pro accounts can show in Google search.",
    ),
    Platform.FACEBOOK to listOf(
        "Film your own clips; reaction and stitched content is deprioritized since March 2026.",
        "Keep a steady weekly series so viewers return (loyalty is a ranking signal).",
        "Share to relevant groups with a real comment, not just a link.",
    ),
)

@Composable
fun ChecklistScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var platform by rememberSaveable { mutableStateOf(Platform.YOUTUBE) }
    var unlocked by rememberSaveable { mutableStateOf(false) }
    var askAd by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard(
            title = "Rank higher checklists",
            subtitle = "Exact limits and ranking signals for every platform, updated for 2026.",
            badge = "2026 rules",
            iconRes = R.drawable.app_logo,
            modifier = Modifier.appear(0),
        )
        BannerAd(BuildConfig.AD_BANNER_TOP)
        PlatformSelector(platform, { platform = it }, Modifier.appear(1))
        Notice(Checklists.summary(platform), Neon.Red, Modifier.appear(2))

        SectionCard(
            title = "${platform.label} SEO checklist",
            subtitle = "Official = from the platform's own help or announcements",
            icon = Icons.Filled.CheckCircle,
            modifier = Modifier.appear(3),
        ) {
            Checklists.forPlatform(platform).forEachIndexed { i, item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                    NumberDot(i + 1)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = Neon.Text, modifier = Modifier.weight(1f, fill = false))
                            Spacer(Modifier.width(6.dp))
                            val (badge, color) = if (item.official) "Official" to Neon.Good else "Tip" to androidx.compose.ui.graphics.Color(0xFFB45309)
                            Text(
                                badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = color,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(color.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(item.detail, style = MaterialTheme.typography.bodySmall, color = Neon.Muted)
                    }
                }
            }
        }

        SectionCard(
            title = "Pro growth tips",
            subtitle = "Extra tactics for ${platform.label}",
            icon = Icons.Filled.Star,
            modifier = Modifier.appear(4),
        ) {
            if (unlocked) {
                proTips[platform].orEmpty().forEach { tip ->
                    Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = Neon.Text, modifier = Modifier.padding(vertical = 4.dp))
                }
            } else {
                Text("Watch one short ad to unlock pro tips for every platform.", style = MaterialTheme.typography.bodyMedium, color = Neon.Muted)
                Spacer(Modifier.height(12.dp))
                NeonButton("Unlock pro tips", { askAd = true }, Modifier.fillMaxWidth(), icon = Icons.Filled.Lock)
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    // Intro screen required before a rewarded interstitial: the user can say no.
    if (askAd) {
        AlertDialog(
            onDismissRequest = { askAd = false },
            containerColor = Neon.Surface,
            title = { Text("Unlock pro tips?", color = Neon.Text) },
            text = { Text("Watch a short ad to unlock pro growth tips for all platforms. You can skip this.", color = Neon.Muted) },
            confirmButton = {
                TextButton(onClick = {
                    askAd = false
                    val act = context.findActivity() ?: return@TextButton
                    AdsManager.showRewardedInterstitial(
                        act,
                        onReward = { unlocked = true },
                        onUnavailable = { Toast.makeText(context, "Ad not ready yet. Try again in a few seconds.", Toast.LENGTH_SHORT).show() },
                    )
                }) { Text("Watch ad", color = Neon.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { askAd = false }) { Text("No thanks", color = Neon.Muted) }
            },
        )
    }
}
