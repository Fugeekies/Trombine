package io.github.fugeekies.trombine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.TrombineTheme
import io.github.fugeekies.trombine.ui.label
import io.github.fugeekies.trombine.ui.sheet.HeaderActions
import io.github.fugeekies.trombine.ui.sheet.SheetHeader
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment

/** Every sign in every language holds on one line of the sheet, on a phone 360 dp wide with large text. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class ZodiacSignScreenTest(language: String) {
    init {
        // Before the activity of the rule starts.
        RuntimeEnvironment.setQualifiers("$language-w360dp-h800dp-xhdpi")
        RuntimeEnvironment.setFontScale(1.3f)
    }

    @get:Rule val compose = createComposeRule()

    private fun text(id: Int, vararg values: Any) = RuntimeEnvironment.getApplication().createConfigurationContext(RuntimeEnvironment.getApplication().resources.configuration).getString(id, *values)

    @Test fun `each sign is shown whole, and none without a birthday`() {
        var friend by mutableStateOf(INES)
        compose.setContent { TrombineTheme { SheetHeader(friend, EVERYONE, MOCKUP_DAY, HeaderActions({}, {}, {}, {}, {}), 0.dp, 0.dp) } }
        // The 25th is in the sign begun that month.
        val names = (1..12).map { month ->
            val birthday = Birthday(25, month)
            friend = INES.copy(birthday = birthday)
            compose.waitForIdle()
            val name = text(ZodiacSign.of(birthday).label())
            val layouts = mutableListOf<TextLayoutResult>()
            compose.onNodeWithContentDescription(text(R.string.zodiac_sign, name)).assertIsDisplayed().assertTextEquals(name)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertEquals(name, 1, layouts.single().lineCount)
            name
        }
        assertEquals(12, names.distinct().size)
        friend = INES.copy(birthday = null)
        compose.waitForIdle()
        names.forEach { compose.onNodeWithText(it).assertDoesNotExist() }
    }

    companion object {
        @JvmStatic @Parameters(name = "{0}") fun languages() = listOf("fr", "en", "de", "it", "es")
    }
}
