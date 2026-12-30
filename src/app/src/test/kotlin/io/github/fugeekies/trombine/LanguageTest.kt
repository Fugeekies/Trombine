package io.github.fugeekies.trombine

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import io.github.fugeekies.trombine.ui.Tab
import io.github.fugeekies.trombine.ui.TrombineViewModel
import androidx.lifecycle.ViewModelProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Before Android 13, Trombine changes its language by itself; the screen is rebuilt at once. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class LanguageTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun `the chosen language shows at once, and the phone's comes back`() {
        compose.runOnIdle { ViewModelProvider(compose.activity)[TrombineViewModel::class.java].tab = Tab.SETTINGS }
        choose("Deutsch")
        compose.onNodeWithText("Geburtstagserinnerungen").assertExists()
        choose("Wie das Handy")
        compose.onNodeWithText("Rappels d’anniversaire").assertExists()
    }

    private fun choose(language: String) {
        compose.waitForIdle()
        compose.onNodeWithText(language).performScrollTo().performClick()
        compose.waitForIdle()
    }
}
