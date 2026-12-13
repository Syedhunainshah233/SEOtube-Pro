package com.seotubepro.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ads.BannerAd
import com.seotubepro.app.ui.components.AuroraBackground
import com.seotubepro.app.ui.screens.ChecklistScreen
import com.seotubepro.app.ui.screens.GenerateScreen
import com.seotubepro.app.ui.screens.ScoreScreen
import com.seotubepro.app.ui.screens.SettingsScreen
import com.seotubepro.app.ui.theme.Neon
import com.seotubepro.app.ui.theme.SeoTubeTheme

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Create", Icons.Filled.Create),
    Tab("Score", Icons.Filled.Search),
    Tab("Checklist", Icons.Filled.CheckCircle),
    Tab("Settings", Icons.Filled.Settings),
)

class MainActivity : ComponentActivity() {

    private var sharedUrl by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        readShare(intent)
        AdsManager.gatherConsentAndInit(this) {
            (application as? SeoTubeApp)?.appOpenAdManager?.load()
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
internal fun AppRoot(
    sharedUrl: String? = null,
    onSharedUrlConsumed: () -> Unit = {},
    startTab: Int = 0,
) {
    var selected by rememberSaveable { mutableIntStateOf(startTab) }
    val stateHolder = rememberSaveableStateHolder()
    LaunchedEffect(sharedUrl) { if (sharedUrl != null) selected = 1 }

    AuroraBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    Header()
                    BannerAd(BuildConfig.AD_BANNER_TOP)
                }
            },
            bottomBar = {
                Column {
                    BannerAd(BuildConfig.AD_BANNER_BOTTOM)
                    FloatingNav(selected) { selected = it }
                }
            },
        ) { inner ->
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInVertically(tween(320)) { it / 14 }) togetherWith fadeOut(tween(160))
                },
                label = "tabs",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .consumeWindowInsets(inner)
                    .imePadding(),
            ) { tab ->
                stateHolder.SaveableStateProvider(tab) {
                    when (tab) {
                        0 -> GenerateScreen()
                        1 -> ScoreScreen(sharedUrl, onSharedUrlConsumed)
                        2 -> ChecklistScreen()
                        else -> SettingsScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.app_logo), contentDescription = null,
            modifier = Modifier
                .size(42.dp)
                .shadow(10.dp, RoundedCornerShape(12.dp), spotColor = Neon.Red, ambientColor = Neon.Red),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Neon.Text)) { append("SEO") }
                    withStyle(SpanStyle(color = Neon.Red)) { append("tube") }
                    withStyle(SpanStyle(color = Neon.Orange)) { append(" Pro") }
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text("Rank smarter on every platform", fontSize = 12.sp, color = Neon.Muted)
        }
        Text(
            "PRO",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier
                .shadow(8.dp, RoundedCornerShape(50), spotColor = Neon.Red)
                .clip(RoundedCornerShape(50))
                .background(Neon.Brand)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

/** Floating white pill navigation; the selected tab grows into a gradient pill with its label. */
@Composable
private fun FloatingNav(selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Row(
        Modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp)
            .fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = Neon.Red.copy(alpha = 0.25f), spotColor = Neon.Red.copy(alpha = 0.35f))
            .clip(shape)
            .background(Neon.Surface)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { i, tab -> NavItem(tab, selected == i) { onSelect(i) } }
    }
}

@Composable
private fun NavItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "navScale")
    val bgAlpha by animateFloatAsState(if (selected) 1f else 0f, tween(250), label = "navBg")
    val tint by animateColorAsState(if (selected) Color.White else Neon.Muted, tween(250), label = "navTint")
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier
            .scale(scale)
            .shadow(if (selected) 10.dp else 0.dp, shape, spotColor = Neon.Red.copy(alpha = 0.6f), ambientColor = Neon.Red.copy(alpha = 0.3f), clip = false)
            .clip(shape)
            .background(Neon.BrandHorizontal, shape, alpha = bgAlpha)
            .clickable(interactionSource = interaction, indication = ripple(), role = Role.Tab, onClick = onClick)
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally(),
        ) {
            Row {
                Spacer(Modifier.width(8.dp))
                Text(tab.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
            }
        }
    }
}
