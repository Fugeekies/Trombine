package io.github.fugeekies.trombine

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

/** The important dates, from the button to what is saved. */
@RunWith(RobolectricTestRunner::class)
class MomentJourneyTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var repository: MemoryRepository
    private lateinit var model: TrombineViewModel

    private fun start(friends: List<Friend>, open: String?, folders: Boolean = false) {
        repository = MemoryRepository(friends)
        model = TrombineViewModel(repository, Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(folders = folders)) } }
        compose.runOnIdle { open?.let(model::openFriend) }
        compose.waitForIdle()
    }

    private fun moments(id: String) = repository.saved.single { it.id == id }.moments
    private fun text(value: String) = compose.onNodeWithText(value)
    private fun button(value: String) = compose.onNodeWithContentDescription(value)

    @Test fun `note a date with a friend and an animal, then change and delete it`() {
        start(EVERYONE, "ines")
        text("Dates").performClick()
        text("Ajouter une date").performClick()
        text("Enregistrer").performScrollTo().assertIsNotEnabled()
        button("Ce qui s’est passé").performTextInput("Pique-nique ")
        button("Année").performTextInput("2019")
        text("Été").performScrollTo().performClick()
        button("Chercher un ami").performScrollTo().performTextInput("malo")
        text("Malo").performScrollTo().performClick()
        button("Chercher un ami").performTextReplacement("pixel")
        text("Pixel").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        val moment = moments("ines").single()
        assertEquals("Pique-nique" to MomentDate(2019, season = Season.SUMMER), moment.title to moment.date)
        assertEquals(listOf("ines", "malo", "pixel"), repository.saved.sharing(moment.id).map { it.id })
        text("Été 2019").performScrollTo().assertIsDisplayed()

        // From the other sheet: a whole date takes the place of the season, and Pixel was not there after all.
        compose.runOnIdle { model.openFriend("malo") }
        text("Dates").performClick()
        text("Pique-nique").performScrollTo().performClick()
        button("Mois").performTextInput("6")
        text("Été").assertIsOff()
        button("Jour").performTextInput("31")
        text("Cette date n’existe pas.").assertExists()
        text("Enregistrer").performScrollTo().assertIsNotEnabled()
        button("Jour").performTextReplacement("1")
        text("Pixel").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(MomentDate(2019, 6, 1), moments("ines").single().date)
        assertEquals(listOf("ines", "malo"), repository.saved.sharing(moment.id).map { it.id })

        text("1er juin 2019").performScrollTo().performClick()
        button("Supprimer cette date").performClick()
        text("Elle est partagée avec Inès : elle disparaîtra de toutes les fiches.").assertIsDisplayed()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(EVERYONE, repository.saved)
    }

    @Test fun `dates are shown in the order of time`() {
        start(WITH_DATES, "ines")
        text("Dates").performClick()
        val tops = listOf("4 septembre 2017", "Été 2019", "Mai 2021", "2024").map { text(it).fetchSemanticsNode().positionInRoot.y }
        assertEquals(tops.sorted(), tops)
        assertEquals(4, tops.distinct().size)
    }

    @Test fun `a date of a single sheet is deleted from its folder, after a question`() {
        start(FRIENDS.withMoment(Moment("m", "Premier marathon", MomentDate(2024)), listOf("ines")), "ines", folders = true)
        text("Premier marathon").performScrollTo().performClick()
        text("2024").performClick()
        button("Supprimer cette date").performClick()
        text("C’est définitif.").assertIsDisplayed()
        assertEquals(1, moments("ines").size)
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Ajouter une date").assertIsDisplayed()
    }

    @Test fun `deleting a sheet keeps the memories of the others`() {
        start(WITH_DATES, "ines")
        button("Supprimer cette fiche").performClick()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(listOf("corsica"), moments("biscotte").map { it.id })
        assertEquals(listOf("malo", "awa", "biscotte"), repository.saved.sharing("corsica").map { it.id })
    }

    @Test fun `search a date by its season or its title`() {
        start(WITH_DATES, null)
        button("Chercher dans toutes les fiches").performTextInput("ete 2019")
        compose.onAllNodesWithText("Été 2019 : Vacances en Corse").onFirst().assertIsDisplayed()
        button("Chercher dans toutes les fiches").performTextReplacement("marathon")
        text("2024 : Premier marathon").assertIsDisplayed()
    }

    @Test fun `a detail being written survives a look at the dates`() {
        start(FRIENDS, "malo")
        text("Noter un détail").performClick()
        text("Dates").performClick()
        button("Détail à noter").performTextInput("Crêpes")
        button("Enregistrer le détail").performClick()
        compose.waitForIdle()
        assertTrue(Detail(DetailKind.LIKES_EATING, "Crêpes") in repository.saved.single { it.id == "malo" }.details)
    }

    @Test fun `the user can be part of a memory`() {
        start(EVERYONE_AND_ME, "ines")
        text("Dates").performClick()
        text("Ajouter une date").performClick()
        button("Ce qui s’est passé").performTextInput("Première rencontre")
        button("Année").performTextInput("2017")
        text("Moi").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(moments("ines"), moments("me"))
        button("Avec Camille").assertExists()
    }

    @Test fun `the dates of the user stay on their sheet, out of the list and the search`() {
        val trip = Moment("trip", "Croisière", MomentDate(2022))
        start(EVERYONE_AND_ME.withMoment(trip, listOf("me", "awa")).withMoment(Moment("solo", "Permis de conduire", MomentDate(2012)), listOf("me")), null)
        text("Camille").assertDoesNotExist()
        button("Chercher dans toutes les fiches").performTextInput("croisiere")
        text("Awa").assertIsDisplayed()
        text("Camille").assertDoesNotExist()
        button("Chercher dans toutes les fiches").performTextReplacement("permis")
        text("2022 : Croisière").assertDoesNotExist()
        text("2012 : Permis de conduire").assertDoesNotExist()
        compose.runOnIdle { model.openMe() }
        text("Dates").performClick()
        text("Permis de conduire").performScrollTo().assertIsDisplayed()
        button("Avec Awa").assertExists()
        text("Ajouter une date").performClick()
        text("Moi").assertDoesNotExist()
        button("Ce qui s’est passé").performTextInput("Diplôme")
        button("Année").performTextInput("2015")
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf("Permis de conduire", "Diplôme", "Croisière"), moments("me").inOrder().map { it.title })
    }

    @Test fun `a new identity or drawing keeps the dates`() {
        start(WITH_DATES, "malo")
        val before = moments("malo")
        button("Modifier l’identité").performClick()
        button("Surnom").performTextReplacement("Grand Malo")
        text("Enregistrer").performClick()
        text("Dessiner").performClick()
        button("Au hasard").performClick()
        text("Terminé").performClick()
        compose.waitForIdle()
        assertEquals("Grand Malo", repository.saved.single { it.id == "malo" }.nickname)
        assertEquals(2, before.size)
        assertEquals(before, moments("malo"))
    }
}
