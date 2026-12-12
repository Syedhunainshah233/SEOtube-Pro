package com.seotubepro.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.BannerAd
import com.seotubepro.app.ui.screens.ChecklistScreen
import com.seotubepro.app.ui.screens.GenerateScreen
import com.seotubepro.app.ui.screens.ScoreScreen
import com.seotubepro.app.ui.screens.SettingsScreen
import com.seotubepro.app.ui.theme.Neon
import com.seotubepro.app.ui.theme.SeoTubeTheme

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Generate", Icons.Filled.Create),
    Tab("Score", Icons.Filled.Search),
    Tab("Checklist", Icons.Filled.CheckCircle),
    Tab("Settings", Icons.Filled.Settings),
)

class MainActivity : ComponentActivity() {

    private var sharedUrl by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        readShare(intent)
        AdsManager.gatherConsentAndInit(this) {
            (application as SeoTubeApp).appOpenAdManager.load()
        }
        setContent {
            SeoTubeTheme {
                AppRoot(sharedUrl = sharedUrl, onSharedUrlConsumed = { sharedUrl = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readShare(intent)
    }

    private fun readShare(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
            sharedUrl = Regex("""https?://\S+""").find(text)?.value ?: text
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppRoot(sharedUrl: String?, onSharedUrlConsumed: () -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val stateHolder = rememberSaveableStateHolder()
    LaunchedEffect(sharedUrl) { if (sharedUrl != null) selected = 1 }

    Scaffold(
        containerColor = Neon.Bg,
        topBar = { Header() },
        bottomBar = {
            Column {
                BannerAd(BuildConfig.AD_BANNER_BOTTOM)
                HorizontalDivider(color = Neon.Border)
                NavigationBar(containerColor = Neon.Surface) {
                    tabs.forEachIndexed { i, tab ->
                        NavigationBarItem(
                            selected = selected == i,
                            onClick = { selected = i },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontWeight = if (selected == i) FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Neon.Red,
                                indicatorColor = Neon.Red,
                                unselectedIconColor = Neon.Muted,
                                unselectedTextColor = Neon.Muted,
                            ),
                        )
                    }
                }
            }
        },
    ) { inner ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(inner)
            .consumeWindowInsets(inner)
            .imePadding()
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tabs",
            modifier = contentModifier,
        ) { tab ->
            stateHolder.SaveableStateProvider(tab) {
                when (tab) {
                    0 -> GenerateScreen()
                    1 -> ScoreScreen(sharedUrl, onSharedUrlConsumed, onOpenSettings = { selected = 3 })
                    2 -> ChecklistScreen()
                    else -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A0003), Neon.Bg)))
            .statusBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(R.drawable.app_logo), contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) { append("SEO") }
                        withStyle(SpanStyle(color = Neon.Red)) { append("tube") }
                        withStyle(SpanStyle(color = Neon.Gold)) { append(" Pro") }
                    },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text("Rank smarter on every platform", fontSize = 12.sp, color = Neon.Muted)
            }
        }
        HorizontalDivider(color = Neon.Border)
    }
}
