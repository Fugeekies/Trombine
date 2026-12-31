package io.github.fugeekies.trombine

import android.content.Intent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import io.github.fugeekies.trombine.domain.*
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** Real gestures, from the button to what is saved. */
@RunWith(RobolectricTestRunner::class)
class JourneyTest {
    @get:Rule val compose = createComposeRule()
    private val ines = FRIENDS.first { it.id == "ines" }
    private lateinit var repository: MemoryRepository
    private lateinit var model: TrombineViewModel

    private fun start(friends: List<Friend>, folders: Boolean = false) {
        repository = MemoryRepository(friends)
        model = TrombineViewModel(repository, Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(folders = folders)) } }
        compose.waitForIdle()
    }

    private fun saved(id: String) = repository.saved.single { it.id == id }
    private fun text(value: String) = compose.onNodeWithText(value)
    private fun button(value: String) = compose.onNodeWithContentDescription(value)

    @Test fun `draw a first friend, then note an allergy`() {
        start(emptyList())
        text("Dessiner").performClick()
        button("Prénom").performTextInput("Camille ")
        button("Surnom").performTextInput("Cam")
        button("Jour").performTextInput("31")
        button("Mois").performTextInput("4")
        text("Cette date n’existe pas.").assertIsDisplayed()
        text("Dessiner").assertIsNotEnabled()
        button("Mois").performTextReplacement("5")
        text("Dessiner").performClick()
        button("Prénom").assertDoesNotExist()
        text("afro").performScrollTo().performClick()
        button("Couleur : roux").performScrollTo().performClick()
        text("Terminé").performClick()
        text("Camille").assertIsDisplayed()
        text("Allergies").performClick()
        text("Noter un détail").performClick()
        button("Détail à noter").performTextInput("Kiwi")
        button("Enregistrer le détail").performClick()
        val friend = repository.saved.single()
        assertEquals(listOf("Camille", "Cam", Birthday(31, 5)), listOf(friend.name, friend.nickname, friend.birthday))
        assertEquals(Hair.AFRO to HairColor.RED, friend.look.hair to friend.look.hairColor)
        assertEquals(listOf(Detail(DetailKind.ALLERGY, "Kiwi")), friend.details)
    }

    @Test fun `a friend left untouched is not kept`() {
        start(FRIENDS)
        button("Ajouter").performClick()
        text("Un ami").performClick()
        text("Nouvel ami").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
        button("Retour").performClick()
        text("Mes amis").assertIsDisplayed()
        button("Ajouter").performClick()
        text("Un animal").performClick()
        text("Dessiner").performClick()
        compose.waitForIdle()
        assertEquals(7, repository.saved.size)
        compose.runOnIdle { assertTrue(model.back()) }
        text("Nouvel animal").assertIsDisplayed()
        compose.runOnIdle { assertTrue(model.back()) }
        text("Mes amis").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
    }

    @Test fun `going back from the drawing loses nothing, giving up asks first`() {
        start(FRIENDS)
        compose.runOnIdle { model.create() }
        button("Prénom").performTextInput("Camille")
        button("Jour").performTextInput("3")
        button("Mois").performTextInput("7")
        text("Dessiner").performClick()
        text("afro").performScrollTo().performClick()
        compose.runOnIdle { model.back() }
        button("Prénom").assertTextEquals("Camille").performTextReplacement("Camille B")
        button("Jour").assertTextEquals("3")
        text("Dessiner").performClick()
        button("Annuler").assertIsEnabled()
        compose.runOnIdle { model.back() }
        button("Retour").performClick()
        text("Abandonner cette fiche ?").assertIsDisplayed()
        text("Continuer").performClick()
        button("Prénom").assertTextEquals("Camille B")
        compose.waitForIdle()
        repository.saved.first().let { assertEquals(Triple("Camille B", Birthday(3, 7), Hair.AFRO), Triple(it.name, it.birthday, it.look.hair)) }
        button("Retour").performClick()
        text("Abandonner").performClick()
        text("Mes amis").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
    }

    @Test fun `an incomplete date alone is not lost without asking`() {
        start(FRIENDS)
        compose.runOnIdle { model.create() }
        button("Jour").performTextInput("3")
        button("Retour").performClick()
        text("Abandonner").performClick()
        text("Mes amis").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
    }

    @Test fun `turning the phone keeps the text and the question`() {
        repository = MemoryRepository(FRIENDS)
        model = TrombineViewModel(repository, Dispatchers.Unconfined)
        val phone = StateRestorationTester(compose)
        phone.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions()) } }
        compose.runOnIdle { model.create(pet = true) }
        button("Race").performTextInput("Beagle")
        button("Jour").performTextInput("31")
        phone.emulateSavedInstanceStateRestore()
        button("Race").assertTextEquals("Beagle")
        button("Jour").assertTextEquals("31")
        button("Retour").performClick()
        phone.emulateSavedInstanceStateRestore()
        text("Continuer").performClick()
        button("Race").assertTextEquals("Beagle")
    }

    @Test fun `a reminder opened during a creation keeps what was started`() {
        start(FRIENDS)
        compose.runOnIdle { model.create(); model.openFriend("ines") }
        text("« Nénette »").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
        compose.runOnIdle { model.create() }
        button("Prénom").performTextInput("Camille")
        compose.runOnIdle { model.openFriend("ines") }
        text("« Nénette »").assertIsDisplayed()
        assertEquals(listOf("Camille") + FRIENDS.map { it.name }, repository.saved.map { it.name })
        compose.runOnIdle { model.back() }
        text("Mes amis").assertIsDisplayed()
    }

    @Test fun `drawing again does not go through the identity`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines") }
        text("Dessiner").performClick()
        button("Prénom").assertDoesNotExist()
        compose.runOnIdle { model.back() }
        text("« Nénette »").assertIsDisplayed()
        assertEquals(FRIENDS, repository.saved)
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
        assertEquals(ines.look, saved("ines").look)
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
        assertEquals(ines.details.filter { it.text != "Coriandre" }, saved("ines").details)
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
        assertEquals(ines.copy(birthday = Birthday(31, 5)), saved("ines"))
    }

    @Test fun `delete a sheet after confirmation`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("malo") }
        button("Supprimer cette fiche").assertTouchWidthIsEqualTo(48.dp).performClick()
        text("Supprimer la fiche « Malo » ?").assertIsDisplayed()
        text("Annuler").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Supprimer la fiche « Malo » ?").assertDoesNotExist()
        button("Supprimer cette fiche").performClick()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS.without("malo"), repository.saved)
        text("Mes amis").assertIsDisplayed()
    }

    @Test fun `tick a gift from the list`() {
        start(FRIENDS)
        text("Cadeaux").performClick()
        text("Cours de tournage").performClick()
        compose.waitForIdle()
        assertTrue(saved("ines").details.single { it.text == "Cours de tournage" }.done)
    }

    @Test fun `add a family link, seen from both sheets`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("yasmine") }
        text("Ajouter un lien").performClick()
        text("Jules").performScrollTo().performClick()
        text("Qui est Jules pour Yasmine ?").assertIsDisplayed()
        text("Enregistrer").assertIsNotEnabled()
        text("Parent").performClick()
        text("Amis très proches").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("jules", LinkKind.PARENT), Link("jules", LinkKind.CLOSE_FRIENDS)), saved("yasmine").links)
        text("Parent, amis très proches").performScrollTo().performClick()
        text("1 lien").performClick()
        text("Enfant, amis très proches").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { model.back() }
        text("1 lien").performClick()
        text("Parent, amis très proches").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { model.back() }
        text("Mes amis").assertIsDisplayed()
    }

    @Test fun `change then delete a link`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines") }
        text("3 liens").performClick()
        button("Modifier le lien avec Malo").performScrollTo().performClick()
        text("Connaissances").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("ines", LinkKind.ACQUAINTANCES)), saved("malo").links)
        button("Supprimer le lien avec Malo").performScrollTo().performClick()
        text("Supprimer le lien avec Malo ?").assertIsDisplayed()
        text("Annuler").performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("ines", LinkKind.ACQUAINTANCES)), saved("malo").links)
        button("Supprimer le lien avec Malo").performScrollTo().performClick()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<Link>(), saved("malo").links)
        assertEquals(ines.links.filter { it.friendId != "malo" }, saved("ines").links)
        button("Supprimer le lien avec Malo").assertDoesNotExist()
        button("Supprimer le lien avec Awa").assertExists()
    }

    @Test fun `delete every link of an animal with a person at once`() {
        start(EVERYONE.link("biscotte", "malo", listOf(LinkKind.PARENT, LinkKind.CLOSE_FRIENDS, LinkKind.HUMAN)))
        val others = saved("malo").links.filter { it.friendId != "biscotte" }
        compose.runOnIdle { model.openFriend("biscotte") }
        text("Vit avec Malo").performClick()
        text("Parent, amis très proches, vit avec").assertExists()
        button("Supprimer le lien avec Malo").performScrollTo().performClick()
        text("Tout ce qui relie ces deux fiches sera effacé. Les fiches elles-mêmes sont gardées.").assertIsDisplayed()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<Link>(), saved("biscotte").links)
        assertEquals(others, saved("malo").links)
        text("Ajouter un lien").assertIsDisplayed()
    }

    @Test fun `delete a link between two animals`() {
        start(EVERYONE.link("pixel", "caramel", listOf(LinkKind.CHILD)))
        compose.runOnIdle { model.openFriend("pixel") }
        text("2 liens").performClick()
        button("Supprimer le lien avec Caramel").performScrollTo().performClick()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("ines", LinkKind.HUMAN)), saved("pixel").links)
        assertFalse(saved("caramel").links.any { it.friendId == "pixel" })
        text("Vit avec Inès").assertIsDisplayed()
    }

    @Test fun `search a link by its name`() {
        start(FRIENDS)
        button("Chercher dans toutes les fiches").performTextInput("couple")
        text("En couple : Malo").assertIsDisplayed()
        text("En couple : Inès").assertIsDisplayed()
    }

    @Test fun `each tab shows its notes, allergies have their own`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("ines") }
        text("Ramen").assertExists()
        text("Cheveux bruns").assertDoesNotExist()
        text("Notes").performClick()
        text("Ramen").assertDoesNotExist()
        text("Déteste être en retard").assertExists()
        text("Arachides").assertDoesNotExist()
        text("Allergies").performClick()
        text("Arachides").assertIsDisplayed()
        text("Poils de chat").assertIsDisplayed()
    }

    @Test fun `a new note goes where the tab says`() {
        start(FRIENDS)
        compose.runOnIdle { model.openFriend("malo") }
        text("Contact").performClick()
        text("Noter un détail").performClick()
        button("Détail à noter").performTextInput("06 39 98 45 31")
        button("Enregistrer le détail").performClick()
        compose.waitForIdle()
        assertTrue(Detail(DetailKind.PHONE, "06 39 98 45 31") in saved("malo").details)
        text("06 39 98 45 31").assertExists()
    }

    @Test fun `call and directions are left to the phone`() {
        start(FRIENDS)
        val app = shadowOf(RuntimeEnvironment.getApplication())
        compose.runOnIdle { model.openFriend("ines") }
        text("Contact").performClick()
        text("Appeler").performScrollTo().performClick()
        app.nextStartedActivity.let { assertEquals(Intent.ACTION_DIAL to "tel:06%2039%2098%2012%2004", it.action to it.dataString) }
        text("Itinéraire").performScrollTo().performClick()
        app.nextStartedActivity.let { assertEquals(Intent.ACTION_VIEW to "geo:0,0?q=12%20rue%20des%20Lilas%2C%2069003%20Lyon", it.action to it.dataString) }
    }

    @Test fun `folders open, take a note and close`() {
        start(FRIENDS, folders = true)
        compose.runOnIdle { model.openFriend("ines") }
        text("Ramen, Tarte au citron, Coriandre, Escalade, Poterie, Vert sapin, Corail").assertExists()
        text("Cadeaux").performClick()
        text("Noter un détail").performClick()
        button("Détail à noter").performTextInput("Bougie")
        button("Enregistrer le détail").performClick()
        text("Bougie").assertIsDisplayed()
        button("Retour à la fiche").performClick()
        text("Cours de tournage, Bougie").assertExists()
        assertEquals(Detail(DetailKind.GIFT, "Bougie"), saved("ines").details.last())
    }

    @Test fun `the settings choose tabs or folders`() {
        var chosen: Boolean? = null
        model = TrombineViewModel(MemoryRepository(FRIENDS), Dispatchers.Unconfined)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(folders = chosen == true, onFolders = { chosen = it })) } }
        compose.runOnIdle { model.tab = Tab.SETTINGS }
        text("Onglets").assertIsSelected()
        text("Pochettes").performClick()
        compose.runOnIdle { assertEquals(true, chosen) }
    }

    @Test fun `add an animal, say who it lives with and note a care`() {
        start(FRIENDS)
        button("Ajouter").performClick()
        text("Qui ajoutes-tu ?").assertIsDisplayed()
        text("Un animal").performClick()
        button("Surnom").assertDoesNotExist()
        button("Nom").performTextInput("Rex")
        button("Race").performTextInput("Européen")
        button("Jour").performTextInput("29")
        button("Mois").performTextInput("2")
        text("Dessiner").performClick()
        button("Nom").assertDoesNotExist()
        text("chat").performClick()
        text("Oreilles").performClick()
        text("touffues").performClick()
        text("Terminé").performClick()
        text("Rex").assertIsDisplayed()
        text("Tailles").assertDoesNotExist()
        text("Ajouter un lien").performClick()
        text("Un lien avec qui ?").assertIsDisplayed()
        text("Inès").performClick()
        text("Qui est Inès pour Rex ?").assertIsDisplayed()
        text("Rex vit avec Inès").performClick()
        text("Enregistrer").performScrollTo().performClick()
        button("Fermer").performClick()
        text("Vit avec Inès").assertIsDisplayed()
        text("Santé").performClick()
        text("Noter un détail").performClick()
        text("Soins").performClick()
        button("Détail à noter").performTextInput("Vaccin")
        button("Enregistrer le détail").performClick()
        compose.waitForIdle()
        val rex = repository.saved.single { it.name == "Rex" }
        assertEquals(PetLook(Species.CAT, PetEars.TUFTED), rex.pet)
        assertEquals("Européen" to Birthday(29, 2), rex.breed to rex.birthday)
        assertEquals(listOf(Detail(DetailKind.CARE, "Vaccin")), rex.details)
        assertEquals(listOf(Link("ines", LinkKind.HUMAN)), rex.links)
        assertTrue(Link(rex.id, LinkKind.PET) in saved("ines").links)
    }

    @Test fun `an animal is the child of the person it lives with`() {
        start(EVERYONE)
        compose.runOnIdle { model.openFriend("biscotte") }
        text("Vit avec Malo").performClick()
        button("Modifier le lien avec Malo").performScrollTo().performClick()
        text("Parent").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("malo", LinkKind.PARENT), Link("malo", LinkKind.HUMAN)), saved("biscotte").links)
        assertTrue(saved("malo").links.containsAll(listOf(Link("biscotte", LinkKind.CHILD), Link("biscotte", LinkKind.PET))))
        text("Parent, vit avec").performScrollTo().performClick()
        text("2 liens").performClick()
        text("Enfant, animal").performScrollTo().assertIsDisplayed()
        button("Modifier le lien avec Biscotte").performScrollTo().performClick()
        text("Biscotte vit avec Malo").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("malo", LinkKind.PARENT)), saved("biscotte").links)
    }

    @Test fun `a cat is the parent of another animal`() {
        start(EVERYONE)
        compose.runOnIdle { model.openFriend("pixel") }
        text("Vit avec Inès").performClick()
        text("Ajouter un lien").performScrollTo().performClick()
        button("Chercher un ami").performTextInput("caramel")
        text("Caramel").performClick()
        text("Pixel vit avec Caramel").assertDoesNotExist()
        text("Enfant").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(Link("caramel", LinkKind.CHILD) in saved("pixel").links)
        assertTrue(Link("pixel", LinkKind.PARENT) in saved("caramel").links)
        button("Fermer").performClick()
        text("2 liens").assertIsDisplayed()
    }

    @Test fun `two animals can be linked when there is nobody else`() {
        start(PETS.filter { it.id == "biscotte" || it.id == "pixel" })
        compose.runOnIdle { model.openFriend("pixel") }
        text("Ajouter un lien").performClick()
        text("Biscotte").performClick()
        text("Amis très proches").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("biscotte", LinkKind.CLOSE_FRIENDS)), saved("pixel").links)
        assertEquals(listOf(Link("pixel", LinkKind.CLOSE_FRIENDS)), saved("biscotte").links)
    }

    @Test fun `alone, an animal has nobody to be linked to`() {
        start(PETS.filter { it.id == "pixel" })
        compose.runOnIdle { model.openFriend("pixel") }
        text("Pixel").assertIsDisplayed()
        text("Ajouter un lien").assertDoesNotExist()
    }

    @Test fun `the dice and undo work on an animal`() {
        start(EVERYONE)
        compose.runOnIdle { model.openFriend("pixel"); model.draw() }
        button("Au hasard").performClick()
        button("Annuler").performClick()
        compose.waitForIdle()
        assertEquals(EVERYONE.first { it.id == "pixel" }, saved("pixel"))
    }

    @Test fun `the list shows everyone, friends or animals`() {
        start(EVERYONE)
        text("Animaux").performClick()
        text("Pixel").assertIsDisplayed()
        text("Malo").assertDoesNotExist()
        compose.onNode(hasText("Amis") and hasAnyAncestor(hasAnyChild(hasText("Tous")))).performClick()
        text("Pixel").assertDoesNotExist()
        text("Malo").assertIsDisplayed()
        button("Chercher dans toutes les fiches").performTextInput("pelage roux")
        text("Physique : Pelage roux").assertIsDisplayed()
        button("Chercher dans toutes les fiches").performTextReplacement("beagle")
        text("Race : Beagle").assertIsDisplayed()
    }

    @Test fun `call the vet`() {
        start(EVERYONE)
        compose.runOnIdle { model.openFriend("biscotte") }
        text("Contact").performClick()
        text("Appeler").performScrollTo().performClick()
        assertEquals("tel:02%2061%2091%2027%2040", shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity.dataString)
    }

    @Test fun `make my sheet in the settings, once, and link it from both sides`() {
        start(FRIENDS)
        text("Réglages").performClick()
        text("Ma fiche").performClick()
        button("Prénom").performTextInput("Camille")
        text("Dessiner").performClick()
        text("Terminé").performClick()
        text("Ajouter un lien").performClick()
        text("Jules").performScrollTo().performClick()
        text("En couple").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        val me = repository.saved.me!!
        assertEquals(listOf(Link("jules", LinkKind.COUPLE)), me.links)
        assertEquals(listOf(Link(me.id, LinkKind.COUPLE)), saved("jules").links)
        compose.runOnIdle { model.openFriend("yasmine") }
        text("Ajouter un lien").performClick()
        text("Moi").performClick()
        text("Qui est Camille pour Yasmine ?").assertIsDisplayed()
        text("Amis très proches").performScrollTo().performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(Link("yasmine", LinkKind.CLOSE_FRIENDS) in repository.saved.me!!.links)
        compose.runOnIdle { model.back() }
        text("Ma fiche").performClick()
        text("2 liens").assertIsDisplayed()
        assertEquals(1, repository.saved.count { it.me })
        assertEquals(7, repository.saved.size)
    }

    @Test fun `my sheet left untouched is not kept, a deleted one can be made again`() {
        start(FRIENDS + ME)
        compose.runOnIdle { model.tab = Tab.SETTINGS; model.openMe() }
        button("Supprimer cette fiche").performClick()
        text("Supprimer la fiche « Camille » ?").assertIsDisplayed()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Ma fiche").performClick()
        text("Dessiner").performClick()
        compose.waitForIdle()
        assertEquals(7, repository.saved.size)
        compose.runOnIdle { model.back() }
        compose.runOnIdle { model.back() }
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Mes amis").assertDoesNotExist()
        text("Dessine-toi, puis relie-toi à tes amis et à tes animaux").assertIsDisplayed()
    }

    @Test fun `giving up my sheet leaves nothing and goes back to the settings`() {
        start(FRIENDS)
        text("Réglages").performClick()
        text("Ma fiche").performClick()
        button("Prénom").performTextInput("Camille")
        text("Dessiner").performClick()
        text("afro").performScrollTo().performClick()
        compose.runOnIdle { model.back() }
        button("Prénom").assertTextEquals("Camille")
        button("Retour").performClick()
        text("Abandonner").performClick()
        compose.waitForIdle()
        assertEquals(FRIENDS, repository.saved)
        text("Dessine-toi, puis relie-toi à tes amis et à tes animaux").assertIsDisplayed()
    }

    @Test fun `delete a link with me, from my sheet and from the other one`() {
        start(EVERYONE_AND_ME)
        compose.runOnIdle { model.openMe() }
        text("2 liens").performClick()
        button("Supprimer le lien avec Jules").performScrollTo().performClick()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("popcorn", LinkKind.PET)), saved("me").links)
        assertEquals(emptyList<Link>(), saved("jules").links)
        compose.runOnIdle { model.openFriend("popcorn") }
        text("Vit avec Camille").performClick()
        button("Supprimer le lien avec Camille").performScrollTo().performClick()
        text("Supprimer le lien avec Camille ?").assertIsDisplayed()
        text("Supprimer").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<Link>(), saved("me").links)
        assertEquals(emptyList<Link>(), saved("popcorn").links)
    }

    @Test fun `I am neither in the list, nor in the search, nor in the presents`() {
        start(EVERYONE_AND_ME)
        val top = { name: String -> text(name).fetchSemanticsNode().positionInRoot.y }
        text("Camille").assertDoesNotExist()
        text("Popcorn").assertIsDisplayed()
        assertTrue(top("Popcorn") <= top("Malo"))
        button("Chercher dans toutes les fiches").performTextInput("kiwi")
        text("Camille").assertDoesNotExist()
        button("Chercher dans toutes les fiches").performTextReplacement("couple")
        text("En couple : Camille").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { model.tab = Tab.GIFTS }
        text("Pinceaux").assertDoesNotExist()
    }

    @Test fun `say from its sheet that an animal lives with me`() {
        start(EVERYONE + ME)
        compose.runOnIdle { model.openFriend("caramel") }
        text("Vit avec Awa").performClick()
        text("Ajouter un lien").performScrollTo().performClick()
        text("Moi").performClick()
        text("Caramel vit avec Camille").performClick()
        text("Enregistrer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(Link("caramel", LinkKind.PET)), saved("me").links)
        assertEquals("caramel", repository.saved.inListOrder().first().id)
    }

    @Test fun `alone, I am still invited to draw a first friend`() {
        start(listOf(ME))
        text("Dessine ton premier ami").assertIsDisplayed()
    }
}
