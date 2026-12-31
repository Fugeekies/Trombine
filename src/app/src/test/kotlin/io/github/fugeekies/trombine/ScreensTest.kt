package io.github.fugeekies.trombine

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.github.fugeekies.trombine.domain.Detail
import io.github.fugeekies.trombine.domain.DetailKind
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import java.io.File
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Draws every screen of the mock-up into build/screens, to compare them side by side. */
@RunWith(RobolectricTestRunner::class)
class ScreensTest {
    @get:Rule val compose = createComposeRule()

    private fun draw(name: String, friends: List<Friend> = FRIENDS, damaged: Boolean = false, folders: Boolean = false, steps: (TrombineViewModel) -> Unit = {}) {
        val model = TrombineViewModel(MemoryRepository(friends, damaged), Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(reminders = true, folders = folders)) } }
        compose.waitForIdle()
        steps(model)
        compose.waitForIdle()
        val folder = File(System.getProperty("trombine.screens")!!).apply { mkdirs() }
        File(folder, "$name.png").outputStream().use { compose.onAllNodes(isRoot()).onFirst().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun home() = draw("home")
    @Test fun empty() = draw("empty", emptyList())
    @Test fun damaged() = draw("damaged", emptyList(), damaged = true)
    @Test fun sheet() = draw("sheet") { it.openFriend("ines") }
    @Test fun scrolled() = draw("scrolled", listOf(INES.copy(details = INES.details + List(40) { Detail(DetailKind.LIKES_EATING, "Plat n° $it") }))) {
        it.openFriend("ines")
        compose.waitForIdle()
        compose.onNodeWithText("Vert sapin").performScrollTo()
        compose.onNodeWithText("Contact").assertIsDisplayed()
    }
    @Test fun tabAllergies() = draw("tab-allergies") { it.openFriend("ines"); tap("Allergies") }
    @Test fun tabGifts() = draw("tab-gifts") { it.openFriend("ines"); tap("Cadeaux") }
    @Test fun tabNotes() = draw("tab-notes") { it.openFriend("ines"); tap("Notes") }
    @Test fun tabContact() = draw("tab-contact") { it.openFriend("ines"); tap("Contact") }
    @Test fun tabNoAllergy() = draw("tab-no-allergy") { it.openFriend("malo") }
    @Test fun folders() = draw("folders", folders = true) { it.openFriend("ines") }
    @Test fun foldersNoAllergy() = draw("folders-no-allergy", folders = true) { it.openFriend("malo") }
    @Test fun folderOpen() = draw("folder-open", folders = true) { it.openFriend("ines"); tap("Goûts") }
    @Test fun search() = draw("search") { it.query = "arachides" }
    @Test fun gifts() = draw("gifts") { it.tab = Tab.GIFTS }
    @Test fun settings() = draw("settings") { it.tab = Tab.SETTINGS }
    @Test fun editorHair() = draw("editor-hair") { it.openFriend("ines"); it.draw() }
    @Test fun editorAccessories() = draw("editor-accessories") { it.openFriend("awa"); it.draw(); tap("Accessoires") }
    @Test fun editorBody() = draw("editor-body") { it.openFriend("malo"); it.draw(); tap("Corps") }
    @Test fun editorClothes() = draw("editor-clothes") { it.openFriend("theo"); it.draw(); tap("Habits") }
    @Test fun identity() = draw("identity") { it.openFriend("ines"); compose.waitForIdle(); compose.onNodeWithContentDescription("Modifier l’identité").performClick() }
    @Test fun newFriend() = draw("new-friend") { it.create() }
    @Test fun newPet() = draw("new-pet", EVERYONE) { it.create(pet = true) }
    @Test fun newMe() = draw("new-me") { it.openMe() }
    @Test fun newFriendDrawing() = draw("new-friend-drawing") { it.create(); it.finishIdentity() }
    @Test fun linkChoose() = draw("link-choose") { it.openFriend("ines"); compose.waitForIdle(); tap("3 liens"); tap("Ajouter un lien") }
    @Test fun linkEdit() = draw("link-edit") { it.openFriend("ines"); compose.waitForIdle(); tap("3 liens"); compose.onNodeWithContentDescription("Modifier le lien avec Malo").performScrollTo().performClick() }
    @Test fun links() = draw("links") { it.openFriend("ines"); tap("3 liens") }
    @Test fun noLink() = draw("no-link") { it.openFriend("jules") }
    @Test fun searchLink() = draw("search-link") { it.query = "couple" }
    @Test fun detail() = draw("detail") { it.openFriend("ines"); tap("Noter un détail") }
    @Test fun everyone() = draw("everyone", EVERYONE)
    @Test fun animals() = draw("animals", EVERYONE) { it.filter = ListFilter.PETS }
    @Test fun petSheet() = draw("pet-sheet", EVERYONE) { it.openFriend("biscotte") }
    @Test fun petFolders() = draw("pet-folders", EVERYONE, folders = true) { it.openFriend("biscotte") }
    @Test fun petCoat() = draw("pet-coat", EVERYONE) { it.openFriend("biscotte"); it.draw(); tap("Pelage") }
    @Test fun me() = draw("me", EVERYONE_AND_ME) { it.openMe() }
    @Test fun settingsWithMe() = draw("settings-me", EVERYONE_AND_ME) { it.tab = Tab.SETTINGS }
    @Test fun homeWithMyPet() = draw("home-my-pet", EVERYONE_AND_ME)
    @Test fun linkToMe() = draw("link-me", EVERYONE_AND_ME) { it.openFriend("yasmine"); tap("Ajouter un lien"); tap("Moi") }
    @Test fun newSheet() = draw("new-sheet", EVERYONE) { compose.onNodeWithContentDescription("Ajouter").performClick() }

    private fun tap(text: String) {
        compose.waitForIdle()
        compose.onNodeWithText(text).performScrollToIfPossible().performClick()
    }

    private fun SemanticsNodeInteraction.performScrollToIfPossible() = also { runCatching { it.performScrollTo() } }
}
