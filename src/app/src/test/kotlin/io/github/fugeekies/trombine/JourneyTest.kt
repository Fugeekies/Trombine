package io.github.fugeekies.trombine

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Real gestures, from the button to what is saved. */
@RunWith(RobolectricTestRunner::class)
class JourneyTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var repository: MemoryRepository
    private lateinit var model: TrombineViewModel

    private fun start(friends: List<Friend>) {
        repository = MemoryRepository(friends)
        model = TrombineViewModel(repository, Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions()) } }
        compose.waitForIdle()
    }

    private fun saved(id: String) = repository.saved.single { it.id == id }
    private fun text(value: String) = compose.onNodeWithText(value)
    private fun button(value: String) = compose.onNodeWithContentDescription(value)

    @Test fun `draw a first friend, then note an allergy`() {
        start(emptyList())
        text("Dessiner").performClick()
        button("Prénom").performTextInput("Camille ")
        text("afro").performScrollTo().performClick()
        button("Couleur : roux").performScrollTo().performClick()
        text("Terminé").performClick()
        text("Camille").assertIsDisplayed()
        text("Noter un détail").performClick()
        text("Allergies").performClick()
        button("Détail à noter").performTextInput("Kiwi")
        button("Enregistrer le détail").performClick()
        val friend = repository.saved.single()
        assertEquals("Camille", friend.name)
        assertEquals(Hair.AFRO to HairColor.RED, friend.look.hair to friend.look.hairColor)
        assertEquals(listOf(Detail(DetailKind.ALLERGY, "Kiwi")), friend.details)
    }

    @Test fun `a friend left untouched is not kept`() {
        start(FRIENDS)
        button("Nouvel ami").performClick()
        compose.waitForIdle()
        assertEquals(7, repository.saved.size)
        compose.runOnIdle { assertTrue(model.back()) }
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Mes amis").assertIsDisplayed()
    }

    @Test fun `undo gives the previous looks back`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines"); model.draw() }
        button("Annuler").assertIsNotEnabled()
        text("court").performClick()
        text("Corps").performScrollTo().performClick()
        button("Taille").performSemanticsAction(SemanticsActions.SetProgress) { it(190f) }
        compose.waitForIdle()
        assertEquals(Hair.SHORT to 190, saved("ines").look.let { it.hair to it.height })
        button("Annuler").performClick()
        button("Annuler").performClick()
        compose.waitForIdle()
        assertEquals(INES.look, saved("ines").look)
    }

    @Test fun `search shows the allergy and opens the sheet`() {
        start(FRIENDS)
        button("Chercher dans toutes les fiches").performTextInput("ARACHIDES")
        text("Allergies : Arachides").assertIsDisplayed()
        text("N’aime pas : Arachides (trop sec)").assertIsDisplayed()
        text("Inès").performClick()
        text("« Nénette »").assertIsDisplayed()
    }

    @Test fun `change then delete a detail`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines") }
        text("Coriandre").performScrollTo().performClick()
        button("Détail à noter").performTextReplacement("Persil")
        button("Enregistrer le détail").performClick()
        compose.waitForIdle()
        assertTrue(Detail(DetailKind.DISLIKES, "Persil") in saved("ines").details)
        text("Persil").performScrollTo().performClick()
        button("Supprimer ce détail").performClick()
        compose.waitForIdle()
        assertEquals(INES.details.filter { it.text != "Coriandre" }, saved("ines").details)
    }

    @Test fun `change the birthday, impossible dates refused`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines") }
        button("Modifier l’identité").performClick()
        button("Jour").performTextReplacement("31")
        button("Mois").performTextReplacement("4")
        text("Enregistrer").assertIsNotEnabled()
        button("Mois").performTextReplacement("5")
        button("Année").performTextReplacement("")
        text("Enregistrer").performClick()
        compose.waitForIdle()
        assertEquals(Birthday(31, 5), saved("ines").birthday)
        assertEquals(INES.copy(birthday = Birthday(31, 5)), saved("ines"))
    }

    @Test fun `delete a sheet after confirmation`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("malo") }
        button("Modifier l’identité").performClick()
        text("Supprimer cette fiche").performScrollTo().performClick()
        assertEquals(6, repository.saved.size)
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS.filter { it.id != "malo" }, repository.saved)
        text("Mes amis").assertIsDisplayed()
    }

    @Test fun `tick a gift from the list`() {
        start(FRIENDS)
        text("Cadeaux").performClick()
        text("Cours de tournage").performClick()
        compose.waitForIdle()
        assertTrue(saved("ines").details.single { it.text == "Cours de tournage" }.done)
    }
}
