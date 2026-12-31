package io.github.fugeekies.trombine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.github.fugeekies.trombine.domain.Release
import io.github.fugeekies.trombine.ui.TrombineTheme
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import io.github.fugeekies.trombine.ui.settings.SettingsScreen
import io.github.fugeekies.trombine.ui.settings.UpdateState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The update line of the settings: nothing is asked before the first touch. */
@RunWith(RobolectricTestRunner::class)
class UpdateLineTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `asks only when touched, then offers the download`() {
        var state by mutableStateOf<UpdateState>(UpdateState.Unknown)
        var checks = 0
        val downloads = mutableListOf<Release>()
        compose.setContent {
            TrombineTheme { SettingsScreen(SettingsActions(version = "0.1.0", update = state, onCheckUpdate = { checks++ }, onDownload = { downloads += it }), null) {} }
        }
        compose.waitForIdle()
        assertEquals(0, checks)
        val line = compose.onNodeWithText("Mise à jour").performScrollTo()
        compose.onNodeWithText("Version 0.1.0", substring = true).assertExists()
        line.performClick()
        assertEquals(1, checks)

        // A second touch while it searches asks nothing more.
        state = UpdateState.Checking
        compose.onNodeWithText("Recherche", substring = true).assertExists()
        line.performClick()
        assertEquals(1, checks)

        state = UpdateState.Failed
        compose.onNodeWithText("connexion", substring = true).assertExists()
        line.performClick()
        assertEquals(2, checks)

        state = UpdateState.UpToDate
        compose.onNodeWithText("la plus récente", substring = true).assertExists()

        val release = Release("0.2.0", "https://github.com/Fugeekies/Trombine/releases/download/v0.2.0/Trombine-0.2.0.apk")
        state = UpdateState.Available(release)
        compose.onNodeWithText("Télécharger la version 0.2.0").performScrollTo().performClick()
        assertEquals(listOf(release), downloads)
        assertEquals(2, checks)
    }
}
