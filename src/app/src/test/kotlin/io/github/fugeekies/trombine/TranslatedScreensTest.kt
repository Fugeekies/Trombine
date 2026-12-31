package io.github.fugeekies.trombine

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import io.github.fugeekies.trombine.domain.Friend
import io.github.fugeekies.trombine.domain.LinkKind
import io.github.fugeekies.trombine.ui.*
import io.github.fugeekies.trombine.ui.settings.SettingsActions
import java.io.File
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment

/** Every screen in every language, on a phone 360 dp wide: no text may be cut. The pictures of site/ come from here. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class TranslatedScreensTest(private val language: String) {
    init {
        // Before the activity of the rule starts.
        RuntimeEnvironment.setQualifiers("$language-w360dp-h800dp-xhdpi")
    }

    @get:Rule val compose = createComposeRule()

    private val cut = mutableListOf<String>()

    private fun text(@StringRes id: Int) = RuntimeEnvironment.getApplication().createConfigurationContext(RuntimeEnvironment.getApplication().resources.configuration).getString(id)

    private fun tap(@StringRes id: Int) {
        compose.waitForIdle()
        compose.onNode(hasText(text(id)) and hasClickAction()).performClick()
    }

    private fun shoot(name: String) {
        compose.waitForIdle()
        val folder = File(System.getProperty("trombine.screens")!!, language).apply { mkdirs() }
        File(folder, "$name.png").outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            // The preview of a folder, on three lines, may be shortened; a word broken in two is as bad as a cut one.
            if (layouts.any { (it.multiParagraph.didExceedMaxLines && it.layoutInput.maxLines != 3) || it.breaksWord() }) {
                cut += "$name: ${node.config.getOrNull(SemanticsProperties.Text)}"
            }
        }
    }

    private fun TextLayoutResult.breaksWord(): Boolean {
        val text = layoutInput.text.text
        return (0 until lineCount - 1).any { line ->
            val end = getLineEnd(line)
            end in 1 until text.length && text[end - 1].isLetter() && text[end].isLetter()
        }
    }

    @Test fun screens() {
        val model = TrombineViewModel(MemoryRepository(WITH_DATES.map { it.translated() }), Dispatchers.Unconfined)
        var folders by mutableStateOf(false)
        compose.setContent { TrombineTheme { TrombineApp(model, MOCKUP_DAY, SettingsActions(reminders = true, folders = folders)) } }
        shoot("home")
        model.query = INES.translated().details.first().text
        shoot("search")
        model.query = ""
        model.tab = Tab.GIFTS
        shoot("gifts")
        model.tab = Tab.SETTINGS
        shoot("settings")
        model.openFriend("ines")
        shoot("sheet")
        tap(R.string.category_contact)
        shoot("contact")
        tap(R.string.category_dates)
        shoot("dates")
        tap(R.string.add_moment)
        shoot("new-date")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        tap(R.string.kind_allergy)
        shoot("allergies")
        folders = true
        shoot("folders")
        tap(R.string.note_detail)
        shoot("detail")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(text(R.string.edit_identity)).performClick()
        shoot("identity")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        model.openFriend("jules")
        tap(R.string.add_link)
        compose.waitForIdle()
        compose.onNodeWithText("Awa").performClick()
        shoot("links")
        model.openFriend("malo")
        compose.waitForIdle()
        model.draw()
        listOf(R.string.tab_hair to "hair", R.string.tab_face to "face", R.string.tab_body to "body", R.string.tab_clothes to "clothes", R.string.tab_accessories to "accessories").forEach { (tab, name) ->
            compose.waitForIdle()
            compose.onNode(hasText(text(tab)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Tab)).performScrollTo().performClick()
            shoot("editor-$name")
        }
        model.finishDrawing()
        folders = false
        model.openFriend("biscotte")
        shoot("pet")
        tap(R.string.category_health)
        shoot("pet-health")
        tap(R.string.category_contact)
        shoot("pet-contact")
        tap(R.string.note_detail)
        shoot("pet-detail")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(text(R.string.edit_identity)).performClick()
        shoot("pet-identity")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        model.openFriend("ines")
        shoot("sheet-with-pet")
        val links = RuntimeEnvironment.getApplication().createConfigurationContext(RuntimeEnvironment.getApplication().resources.configuration).resources.getQuantityString(R.plurals.links, 4, 4)
        compose.onNodeWithText(links).performClick()
        shoot("links-list")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        model.link("popcorn", "yasmine", emptyList())
        model.openFriend("popcorn")
        shoot("pet-no-link")
        tap(R.string.add_link)
        compose.waitForIdle()
        compose.onNodeWithText("Awa").performClick()
        shoot("pet-home")
        model.openFriend("caramel")
        compose.waitForIdle()
        model.draw()
        listOf(R.string.pet_tab_species to "species", R.string.pet_tab_ears to "ears", R.string.pet_tab_coat to "coat", R.string.group_eyes to "eyes", R.string.group_head to "head", R.string.pet_accessory to "accessory", R.string.pet_tab_size to "size").forEach { (tab, name) ->
            compose.waitForIdle()
            compose.onNode(hasText(text(tab)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Tab)).performScrollTo().performClick()
            shoot("pet-$name")
        }
        model.finishDrawing()
        // Only dogs and cats can have a flat muzzle.
        model.openFriend("biscotte")
        compose.waitForIdle()
        model.draw()
        compose.waitForIdle()
        compose.onNode(hasText(text(R.string.group_head)) and SemanticsMatcher.expectValue(SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Tab)).performScrollTo().performClick()
        tap(R.string.muzzle_flat)
        shoot("pet-muzzle")
        model.finishDrawing()
        model.replaceAll(model.friends!! + ME)
        model.link("me", "popcorn", listOf(LinkKind.PET))
        model.back()
        model.tab = Tab.SETTINGS
        shoot("settings-me")
        model.openMe()
        shoot("me")
        model.openFriend("yasmine")
        tap(R.string.add_link)
        tap(R.string.me)
        shoot("link-me")
        compose.onNodeWithContentDescription(text(R.string.close)).performClick()
        model.tab = Tab.FRIENDS
        model.back()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(text(R.string.add)).performClick()
        shoot("new-sheet")
        tap(R.string.add_person)
        shoot("new-friend")
        model.back()
        model.create(pet = true)
        shoot("new-pet")
        assertEquals(emptyList<String>(), cut)
    }

    private fun Friend.translated(): Friend {
        val index = LANGUAGES.indexOf(language) - 1
        if (index < 0) return this
        return copy(
            nickname = NOTES[nickname]?.get(index) ?: nickname,
            breed = NOTES[breed]?.get(index) ?: breed,
            details = details.map { it.copy(text = NOTES[it.text]?.get(index) ?: it.text) },
            moments = moments.map { it.copy(title = NOTES[it.title]?.get(index) ?: it.title) },
        )
    }

    companion object {
        private val LANGUAGES = listOf("fr", "en", "de", "it", "es")

        /** The invented notes of Samples.kt, in the other languages. */
        private val NOTES = mapOf(
            "Vacances en Corse" to listOf("Holiday in Corsica", "Urlaub auf Korsika", "Vacanza in Corsica", "Vacaciones en Córcega"),
            "Première rencontre" to listOf("First meeting", "Kennenlernen", "Primo incontro", "Primer encuentro"),
            "Premier marathon" to listOf("First marathon", "Erster Marathon", "Prima maratona", "Primer maratón"),
            "Emménagement" to listOf("Moving in together", "Zusammenziehen", "Convivenza", "Mudanza"),
            "Le Grand" to listOf("Big M", "Der Lange", "Il Lungo", "El Largo"),
            "Arachides" to listOf("Peanuts", "Erdnüsse", "Arachidi", "Cacahuetes"),
            "Poils de chat" to listOf("Cat hair", "Katzenhaare", "Peli di gatto", "Pelo de gato"),
            "Tarte au citron" to listOf("Lemon tart", "Zitronentarte", "Torta al limone", "Tarta de limón"),
            "Coriandre" to listOf("Coriander", "Koriander", "Coriandolo", "Cilantro"),
            "Vert sapin" to listOf("Fir green", "Tannengrün", "Verde abete", "Verde abeto"),
            "Corail" to listOf("Coral", "Koralle", "Corallo", "Coral"),
            "Haut M" to listOf("Top M", "Oberteil M", "Maglia M", "Camiseta M"),
            "Pointure 38" to listOf("Shoe size 38", "Schuhgröße 38", "Scarpe 38", "Calzado 38"),
            "Escalade" to listOf("Climbing", "Klettern", "Arrampicata", "Escalada"),
            "Poterie" to listOf("Pottery", "Töpfern", "Ceramica", "Cerámica"),
            "Cours de tournage" to listOf("Pottery wheel class", "Töpferkurs", "Corso di tornio", "Curso de torno"),
            "Sac à magnésie" to listOf("Chalk bag", "Chalkbag", "Sacchetto per magnesite", "Bolsa de magnesio"),
            "Sa sœur s’appelle Lina" to listOf("Her sister is called Lina", "Ihre Schwester heißt Lina", "Sua sorella si chiama Lina", "Su hermana se llama Lina"),
            "Déteste être en retard" to listOf("Hates being late", "Hasst Unpünktlichkeit", "Odia arrivare in ritardo", "Odia llegar tarde"),
            "Sonnette de vélo" to listOf("Bike bell", "Fahrradklingel", "Campanello da bici", "Timbre de bici"),
            "Vélo" to listOf("Cycling", "Radfahren", "Bici", "Bici"),
            "Fruits de mer" to listOf("Seafood", "Meeresfrüchte", "Frutti di mare", "Marisco"),
            "Pellicules 35 mm" to listOf("35 mm film", "35-mm-Filme", "Rullini 35 mm", "Carretes de 35 mm"),
            "Livre de Malick Sidibé" to listOf("Malick Sidibé book", "Buch von Malick Sidibé", "Libro di Malick Sidibé", "Libro de Malick Sidibé"),
            "Casquette vintage" to listOf("Vintage cap", "Vintage-Kappe", "Cappellino vintage", "Gorra vintage"),
            "Arachides (trop sec)" to listOf("Peanuts (too dry)", "Erdnüsse (zu trocken)", "Arachidi (troppo secche)", "Cacahuetes (muy secos)"),
            "Brassard de course" to listOf("Running armband", "Laufarmband", "Fascia da corsa", "Brazalete para correr"),
            "Médiators gravés" to listOf("Engraved guitar picks", "Gravierte Plektren", "Plettri incisi", "Púas grabadas"),
            "Carottes" to listOf("Carrots", "Karotten", "Carote", "Zanahorias"),
            "Fromage" to listOf("Cheese", "Käse", "Formaggio", "Queso"),
            "L’orage" to listOf("Thunderstorms", "Gewitter", "I temporali", "Las tormentas"),
            "Balle qui couine" to listOf("Squeaky ball", "Quietschball", "Palla che fischia", "Pelota con sonido"),
            "Poulet" to listOf("Chicken", "Huhn", "Pollo", "Pollo"),
            "Vaccin en mars" to listOf("Vaccine in March", "Impfung im März", "Vaccino a marzo", "Vacuna en marzo"),
            "Antipuces chaque mois" to listOf("Flea treatment monthly", "Flohmittel jeden Monat", "Antipulci ogni mese", "Antipulgas cada mes"),
            "Tapis de fouille" to listOf("Snuffle mat", "Schnüffelteppich", "Tappeto olfattivo", "Alfombra olfativa"),
            "Se promène à 18 h" to listOf("Walk at 6 pm", "Gassi um 18 Uhr", "Passeggiata alle 18", "Paseo a las 18 h"),
            "Tire un peu en laisse" to listOf("Pulls on the lead a bit", "Zieht etwas an der Leine", "Tira un po’ al guinzaglio", "Tira un poco de la correa"),
            "Arbre à chat" to listOf("Cat tree", "Kratzbaum", "Tiragraffi", "Árbol para gatos"),
            "Européen" to listOf("European Shorthair", "Europäisch Kurzhaar", "Europeo", "Europeo"),
            "Bélier" to listOf("Lop", "Widder", "Ariete", "Belier"),
        )

        @JvmStatic @Parameters(name = "{0}") fun languages() = LANGUAGES
    }
}
