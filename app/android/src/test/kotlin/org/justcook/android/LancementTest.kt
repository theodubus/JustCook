package org.justcook.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** L'app se lance, sans téléphone, et son écran d'accueil parle français. */
@RunWith(RobolectricTestRunner::class)
class LancementTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    /** Le catalogue français, lu à sa source. */
    private val catalogue: Map<String, String> = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(File("../ecrans/src/commonMain/composeResources/values/strings.xml"))
        .getElementsByTagName("string")
        .let { textes -> (0 until textes.length).map { textes.item(it) as Element } }
        .associate { it.getAttribute("name") to it.textContent }

    @Test
    fun l_accueil_affiche_les_textes_du_catalogue_francais() {
        assertEquals("Qu’est-ce qu’on mange ce soir ?", catalogue["accueil_question"])
        for (cle in listOf("accueil_titre", "accueil_question", "accueil_stock_vide")) {
            regle.onNodeWithText(catalogue.getValue(cle)).assertIsDisplayed()
        }
    }

    @Test
    fun l_accueil_nomme_en_francais_les_emplacements_du_domaine() {
        for (nom in listOf("Frigo", "Placard", "Congélateur")) {
            regle.onNodeWithText(nom).assertIsDisplayed()
        }
    }
}
