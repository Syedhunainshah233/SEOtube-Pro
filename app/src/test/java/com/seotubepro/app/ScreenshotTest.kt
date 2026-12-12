package com.seotubepro.app

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.seotubepro.app.ads.AdsManager
import com.seotubepro.app.ui.theme.SeoTubeTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders each screen to PNG so the design can be reviewed without a phone. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = Application::class)
class ScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        AdsManager.adsEnabled = false
        com.seotubepro.app.ui.ScreenMemory.reset()
    }

    private fun show(tab: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent { SeoTubeTheme { AppRoot(startTab = tab) } }
        compose.mainClock.advanceTimeBy(1800)
    }

    private fun shot(name: String) {
        compose.mainClock.advanceTimeBy(1800)
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test fun create() { show(0); shot("01-create") }

    @Test fun score() { show(1); shot("03-score") }

    @Test fun checklist() { show(2); shot("05-checklist") }

    @Test fun settings() { show(3); shot("06-settings") }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun createResult() {
        show(0)
        compose.onNodeWithText("Video topic").performTextInput("GTA 6 gameplay secrets")
        compose.onNodeWithText("Focus keyword").performTextInput("gta 6 tips")
        compose.onNodeWithTag("generate_btn").performClick()
        compose.mainClock.advanceTimeBy(2500)
        shot("02-create-result")
    }

    @Test
    @Config(qualifiers = "w411dp-h2800dp-xxhdpi")
    fun scoreResult() {
        show(1)
        compose.onNodeWithText("Focus keyword").performTextInput("gta 6 tips")
        compose.onNodeWithText("Title").performTextInput("GTA 6 Tips: 7 Secrets Nobody Tells You")
        compose.onNodeWithText("Description").performTextInput(
            "GTA 6 tips for beginners: the best secrets in Vice City.\n\n0:00 Intro\n0:40 Money\n2:10 Cars\n\n#gta6 #gaming",
        )
        compose.onNodeWithTag("calc_btn").performClick()
        compose.mainClock.advanceTimeBy(2500)
        shot("04-score-result")
    }

    @Test
    @Config(qualifiers = "w411dp-h2800dp-xxhdpi")
    fun scoreSurvivesTabSwitch() {
        show(1)
        compose.onNodeWithText("Focus keyword").performTextInput("gta 6 tips")
        compose.onNodeWithText("Title").performTextInput("GTA 6 Tips: 7 Secrets Nobody Tells You")
        compose.onNodeWithTag("calc_btn").performClick()
        compose.mainClock.advanceTimeBy(2500)
        compose.onNodeWithText("Optimization score").assertExists()
        compose.onNodeWithContentDescription("Checklist").performClick()
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithContentDescription("Score").performClick()
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("Optimization score").assertExists()
    }
}
