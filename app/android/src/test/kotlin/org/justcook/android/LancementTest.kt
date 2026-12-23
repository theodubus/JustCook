package org.justcook.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** L'app se lance, sans téléphone, et son écran d'accueil parle français. */
@RunWith(RobolectricTestRunner::class)
class LancementTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    @Test
    fun l_accueil_affiche_les_textes_du_catalogue_francais() {
        regle.attendre(catalogue.getValue("accueil_stock_vide"))
        assertEquals("Qu’est-ce qu’on mange ce soir ?", catalogue["accueil_question"])
        for (cle in listOf("accueil_titre", "accueil_question", "accueil_stock_vide")) {
            regle.onNodeWithText(catalogue.getValue(cle)).assertIsDisplayed()
        }
    }

    @Test
    fun l_accueil_nomme_en_francais_les_emplacements_du_domaine() {
        regle.attendre("Frigo")
        for (nom in listOf("Frigo", "Placard", "Congélateur")) {
            regle.onNodeWithText(nom).assertIsDisplayed()
        }
    }
}
