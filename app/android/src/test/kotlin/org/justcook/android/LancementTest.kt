package org.justcook.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.justcook.domaine.Emplacement
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** L'app se lance, sans téléphone, et son écran d'accueil parle français. */
@RunWith(RobolectricTestRunner::class)
class LancementTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    @Test
    fun l_accueil_affiche_les_textes_du_catalogue_francais() {
        regle.attendre(catalogue.getValue("accueil_stock_vide"))
        assertEquals("Mon stock", catalogue["accueil_titre"])
        for (cle in listOf("accueil_titre", "accueil_stock_vide", "accueil_scanner")) {
            regle.onNodeWithText(catalogue.getValue(cle)).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w400dp-h900dp")
    fun l_accueil_nomme_en_francais_les_emplacements_du_domaine() {
        // Une partie vide ne se montre pas : chacune reçoit un produit.
        remplirLeStock(
            ARanger("beurre-doux", Emplacement.FRIGO),
            ARanger("spaghetti", Emplacement.PLACARD),
            ARanger("petits-pois-surgeles", Emplacement.CONGELATEUR),
        )
        regle.activityRule.scenario.quitterEtRevenir()
        regle.attendre("Frigo")
        for (nom in listOf("Frigo", "Placard", "Congélateur")) {
            regle.onNodeWithText(nom).assertIsDisplayed()
        }
    }
}
