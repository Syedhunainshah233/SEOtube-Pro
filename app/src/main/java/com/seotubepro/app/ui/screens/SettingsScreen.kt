package com.seotubepro.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import com.seotubepro.app.ui.components.HeroCard
import com.seotubepro.app.ui.components.appear
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seotubepro.app.BuildConfig
import com.seotubepro.app.R
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.findActivity
import com.seotubepro.app.ui.components.NeonButton
import com.seotubepro.app.ui.components.SectionCard
import com.seotubepro.app.ui.theme.Neon

const val WEBSITE = "https://syedhunainshah233.github.io/SEOtube-Pro/"

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard(
            title = "Settings",
            subtitle = "Privacy, terms and app info.",
            badge = "SEOtube Pro",
            iconRes = R.drawable.app_logo,
            modifier = Modifier.appear(0),
        )
        SectionCard(title = "About", icon = Icons.Filled.Info, modifier = Modifier.appear(1)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.app_logo), contentDescription = "SEOtube Pro logo", modifier = Modifier.size(96.dp))
                Spacer(Modifier.height(8.dp))
                Text("SEOtube Pro ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = Neon.Text)
                Spacer(Modifier.height(4.dp))
                Text(
                    "SEOtube Pro is an independent tool and is not affiliated with or endorsed by YouTube, Google, TikTok, Instagram, Facebook or Meta. Scores are estimates; no tool can guarantee rankings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neon.Muted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "YouTube data is provided by YouTube API Services. By using the YouTube link feature you agree to the YouTube Terms of Service.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Neon.Muted,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(12.dp))
            NeonButton("Website", { uri.openUri(WEBSITE) }, Modifier.fillMaxWidth(), secondary = true)
            Spacer(Modifier.height(8.dp))
            NeonButton("Privacy policy", { uri.openUri(WEBSITE + "privacy.html") }, Modifier.fillMaxWidth(), secondary = true)
            Spacer(Modifier.height(8.dp))
            NeonButton("Terms of use", { uri.openUri(WEBSITE + "terms.html") }, Modifier.fillMaxWidth(), secondary = true)
            Spacer(Modifier.height(8.dp))
            NeonButton("YouTube Terms of Service", { uri.openUri("https://www.youtube.com/t/terms") }, Modifier.fillMaxWidth(), secondary = true)
            if (AdsManager.privacyOptionsRequired) {
                Spacer(Modifier.height(8.dp))
                NeonButton("Ad privacy choices", {
                    context.findActivity()?.let { AdsManager.showPrivacyOptions(it) }
                }, Modifier.fillMaxWidth(), secondary = true)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
