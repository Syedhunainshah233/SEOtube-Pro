package com.seotubepro.app.ui.screens

import android.widget.Toast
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import com.seotubepro.app.ui.components.HeroCard
import com.seotubepro.app.ui.components.appear
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seotubepro.app.BuildConfig
import com.seotubepro.app.R
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.findActivity
import com.seotubepro.app.data.Prefs
import com.seotubepro.app.ui.components.NeonButton
import com.seotubepro.app.ui.components.NeonTextField
import com.seotubepro.app.ui.components.Notice
import com.seotubepro.app.ui.components.SectionCard
import com.seotubepro.app.ui.theme.Neon

const val WEBSITE = "https://syedhunainshah233.github.io/SEOtube-Pro/"

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val prefs = remember { Prefs(context) }
    var key by remember { mutableStateOf(prefs.userApiKey) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard(
            title = "Settings",
            subtitle = "Your API key, privacy and app info.",
            badge = "SEOtube Pro",
            iconRes = R.drawable.app_logo,
            modifier = Modifier.appear(0),
        )
        SectionCard(
            title = "YouTube API key",
            subtitle = "Needed only for \"Fetch & score\" with a YouTube link",
            icon = Icons.Filled.Lock,
            modifier = Modifier.appear(1),
        ) {
            if (prefs.hasBuiltInKey) {
                Notice("This build already includes an API key. Add your own only if you hit the daily limit.", Neon.Good)
                Spacer(Modifier.height(10.dp))
            }
            NeonTextField(key, { key = it }, "API key", placeholder = "AIza...", keyboardType = KeyboardType.Password)
            Spacer(Modifier.height(12.dp))
            NeonButton("Save key", {
                prefs.userApiKey = key
                Toast.makeText(context, "Saved on this device", Toast.LENGTH_SHORT).show()
            }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Text(
                "How to get a free key:\n" +
                    "1. Open console.cloud.google.com and create a project.\n" +
                    "2. Enable \"YouTube Data API v3\".\n" +
                    "3. Credentials → Create credentials → API key.\n" +
                    "4. Restrict it to YouTube Data API v3 and paste it here.\n" +
                    "Free quota: 10,000 units a day (about 10,000 video checks).",
                style = MaterialTheme.typography.bodySmall,
                color = Neon.Muted,
            )
            Spacer(Modifier.height(10.dp))
            NeonButton("Open Google Cloud Console", { uri.openUri("https://console.cloud.google.com/apis/library/youtube.googleapis.com") }, Modifier.fillMaxWidth(), secondary = true)
        }

        SectionCard(title = "About", icon = Icons.Filled.Info, modifier = Modifier.appear(2)) {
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
