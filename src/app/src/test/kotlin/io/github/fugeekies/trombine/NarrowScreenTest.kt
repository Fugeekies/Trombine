package io.github.fugeekies.trombine

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.domain.LinkKind
import io.github.fugeekies.trombine.domain.sharing
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import java.io.File
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Most phones are 360 dp wide, narrower than the mock-up: no text may be cut there. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr-w360dp-h800dp-xhdpi")
class NarrowScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun check(name: String, folders: Boolean = false, shortened: List<String> = emptyList(), steps: (TrombineViewModel) -> Unit) {
        val model = TrombineViewModel(MemoryRepository(EVERYONE), Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(folders = folders)) } }
        compose.waitForIdle()
        steps(model)
        compose.waitForIdle()
        val folder = File(System.getProperty("trombine.screens")!!).apply { mkdirs() }
        File(folder, "narrow-$name.png").outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        val cut = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().filter { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            layouts.any { it.multiParagraph.didExceedMaxLines }
        }.map { it.config.getOrNull(SemanticsProperties.Text).toString() }
        assertEquals(shortened, cut)
    }

    private fun tap(text: String) {
        compose.waitForIdle()
        compose.onNodeWithText(text).performClick()
    }

    @Test fun home() = check("home") {}
    @Test fun sheet() = check("sheet") { it.openFriend("ines") }
    @Test fun noLink() = check("no-link") { it.openFriend("jules") }
    @Test fun allergies() = check("allergies") { it.openFriend("ines"); tap("Allergies") }

    /** Only the preview of a full folder may end with an ellipsis. */
    @Test fun folders() = check("folders", folders = true, listOf("[Ramen, Tarte au citron, Coriandre, Escalade, Poterie, Vert sapin, Corail]")) { it.openFriend("ines") }

    @Test fun contact() = check("contact") { it.openFriend("ines"); tap("Contact") }
    @Test fun folder() = check("folder", folders = true) { it.openFriend("ines"); compose.waitForIdle(); compose.onNodeWithText("Contact").performScrollTo(); tap("Contact") }
    @Test fun detail() = check("detail") { it.openFriend("ines"); tap("Noter un détail") }
    @Test fun links() = check("links") { it.openFriend("ines"); tap("4 liens") }
    @Test fun longNameInLinks() = check("links-long-name") { model ->
        model.update("malo") { it.copy(name = "Maximilienne-Alexandrine") }
        model.openFriend("ines")
        tap("4 liens")
        compose.onNodeWithContentDescription("Supprimer le lien avec Maximilienne-Alexandrine").performScrollTo().assertTouchWidthIsEqualTo(48.dp).assertTouchHeightIsEqualTo(48.dp)
    }
    @Test fun linkKinds() = check("link-kinds") { it.openFriend("jules"); tap("Ajouter un lien"); tap("Awa") }
    @Test fun editor() = check("editor") { it.openFriend("ines"); it.draw() }
    @Test fun gifts() = check("gifts") { it.tab = Tab.GIFTS }
    @Test fun settings() = check("settings") { it.tab = Tab.SETTINGS }

    @Test fun dates() = check("dates") { model -> model.openFriend("ines"); WITH_DATES.first().moments.forEach { model.saveMoment(it, WITH_DATES.sharing(it.id).map { friend -> friend.id }) }; tap("Dates") }
    @Test fun newDate() = check("new-date") { it.openFriend("ines"); tap("Dates"); tap("Ajouter une date") }

    @Test fun pet() = check("pet") { it.openFriend("biscotte") }
    @Test fun petHealth() = check("pet-health") { it.openFriend("biscotte"); tap("Santé") }
    @Test fun petFolders() = check("pet-folders", folders = true) { it.openFriend("biscotte") }
    @Test fun petHome() = check("pet-home") { it.openFriend("popcorn"); it.link("popcorn", "yasmine", emptyList()); tap("Ajouter un lien"); tap("Inès") }
    @Test fun petFamily() = check("pet-family") { it.openFriend("biscotte"); it.link("biscotte", "malo", listOf(LinkKind.PARENT, LinkKind.HUMAN)); it.link("biscotte", "pixel", listOf(LinkKind.SIBLING)); tap("2 liens") }
    @Test fun newSheet() = check("new-sheet") { compose.onNodeWithContentDescription("Ajouter").performClick() }

    @Test fun newFriend() = check("new-friend") { it.create() }
    @Test fun newPet() = check("new-pet") { it.create(pet = true) }

    /** What the keyboard leaves of a small phone, upright then on its side. */
    @Config(qualifiers = "fr-w360dp-h300dp-xhdpi")
    @Test fun newFriendWithKeyboard() = check("new-friend-keyboard") { fillIdentity(it) }

    @Config(qualifiers = "fr-w640dp-h160dp-land-xhdpi")
    @Test fun newFriendWithKeyboardOnItsSide() = check("new-friend-keyboard-land") { fillIdentity(it) }

    @Config(fontScale = 1.3f)
    @Test fun newPetInLargeText() = check("new-pet-large") { it.create(pet = true) }

    private fun fillIdentity(model: TrombineViewModel) {
        model.create()
        compose.waitForIdle()
        listOf("Prénom" to "Maximilienne-Alexandrine", "Surnom" to "Max", "Jour" to "31", "Mois" to "12", "Année" to "1990").forEach { (field, text) ->
            compose.onNodeWithContentDescription(field).performScrollTo().assertIsDisplayed().performTextInput(text)
        }
        compose.onNodeWithText("Dessiner").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { model.back() }
        compose.onNodeWithContentDescription("Prénom").assertTextEquals("Maximilienne-Alexandrine")
    }

    @Config(fontScale = 1.3f)
    @Test fun petInLargeText() = check("pet-large") { it.openFriend("biscotte") }

    @Config(fontScale = 1.3f)
    @Test fun noLinkInLargeText() = check("no-link-large") { it.openFriend("jules") }

    /** At this extreme size, the links pill does not fit yet; the buttons, the tabs and the list of links must. */
    @Config(qualifiers = "fr-w320dp-h640dp-xhdpi", fontScale = 1.3f)
    @Test fun linksOnTinyScreen() = check("links-tiny", shortened = listOf("[4 liens]")) { it.openFriend("ines"); tap("4 liens") }

    @Config(fontScale = 2f)
    @Test fun sheetInHugeText() = check("sheet-huge") { it.openFriend("malo") }

    @Config(fontScale = 1.3f)
    @Test fun sheetInLargeText() = check("sheet-large") { it.openFriend("ines") }
}
