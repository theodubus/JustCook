package org.justcook.android

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.justcook.domaine.Emballage
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.ProduitNomme
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.UniteDeBase
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.time.Instant

/** Un produit scanné, de sa lecture à sa fiche, sur la vraie base et les vrais aliments. */
@RunWith(RobolectricTestRunner::class)
@Config(application = AppDEssai::class, qualifiers = "w400dp-h900dp")
class ProduitsLusTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    private val app get() = regle.activity.application as AppDEssai
    private val code = "3017620422003"

    private fun toucher(texte: String) = regle.onNodeWithText(texte).performClick()

    private fun ouvrirLesReglages() {
        regle.onNodeWithContentDescription(texte("accueil_menu")).performClick()
        toucher(texte("reglages_titre"))
    }

    private fun fiche(nom: String, vararg categories: String) = ReponseSurUnProduit.Trouve(
        Emballage(code, "Une marque", nom, Precise(250.0, UniteDeBase.GRAMME), off = FicheOpenFoodFacts(code, Instant.parse("2026-12-23T18:00:00Z"))),
        ProduitNomme(nom, categories = categories.toList()),
    )

    private fun lire(reponse: ReponseSurUnProduit? = null) {
        regle.attendre(texte("accueil_stock_vide"))
        if (reponse != null) app.reponses[code] = reponse
        toucher(texte("accueil_scanner"))
        montrer(code)
        regle.attendre(texte("fiche_retirer"))
    }

    private fun montrer(vararg codes: String) {
        regle.waitForIdle()
        regle.runOnUiThread { checkNotNull(app.montrer)(codes.toSet()) }
    }

    @Test
    fun un_paquet_de_quatre_yaourts_se_compte_un_a_un() {
        val yaourts = fiche("Yaourt nature", "Yaourts nature").let {
            it.copy(emballage = it.emballage.copy(conditionnement = Precise(500.0, UniteDeBase.GRAMME), unitesParPaquet = 4))
        }
        lire(yaourts)
        regle.attendre("Yaourt nature")
        toucher(texte("liste_ranger.one", 1))
        regle.attendre("4")
        regle.onNodeWithText("Yaourt nature").assertIsDisplayed()
    }

    @Test
    fun une_fiche_dit_ce_qui_a_ete_lu_et_cite_sa_source() {
        lire(fiche("Le Beurre de Baratte", "Beurres", "Beurres doux"))

        regle.attendre("Beurre doux")
        regle.onNodeWithText("Le Beurre de Baratte · Une marque").assertIsDisplayed()
        regle.onNodeWithText("250 g").assertIsDisplayed()
        regle.onNodeWithText(texte("fiche_source")).performScrollTo().assertIsDisplayed()

        regle.onNodeWithText(texte("fiche_source_page")).performScrollTo().performClick()
        regle.onNodeWithText(texte("fiche_source_licence")).performScrollTo().performClick()
        val ouvertes = List(2) { shadowOf(regle.activity).nextStartedActivity }
        assertEquals(List(2) { Intent.ACTION_VIEW }, ouvertes.map { it.action })
        assertEquals(
            setOf("https://world.openfoodfacts.org/product/$code", "https://opendatacommons.org/licenses/odbl/1-0/"),
            ouvertes.map { it.dataString }.toSet(),
        )
    }

    @Test
    fun le_parcours_principal_prend_deux_appuis() {
        app.reponses[code] = fiche("Le Beurre de Baratte", "Beurres doux")
        regle.attendre(texte("accueil_stock_vide"))

        toucher(texte("accueil_scanner"))
        // Tenu devant la caméra : plusieurs images, un seul paquet.
        repeat(5) { montrer(code) }
        regle.attendre(texte("liste_ranger.one", 1))
        toucher(texte("liste_ranger.one", 1))

        regle.attendre(texte("ranges.one", 1))
        regle.onNodeWithText("Beurre doux").assertIsDisplayed()
    }

    @Test
    fun un_produit_hesitant_se_nomme_d_un_appui() {
        lire(fiche("Tartine du matin", "Beurres doux", "Beurres demi-sel"))
        // « Quel aliment ? » sert déjà de titre avant que la fiche arrive.
        regle.attendre("Tartine du matin")
        regle.attendre(texte("fiche_quel_aliment"))
        regle.onNodeWithText("Tartine du matin").assertIsDisplayed()
        regle.onNodeWithText("Beurre demi-sel").assertIsDisplayed()
        toucher("Beurre doux")

        regle.attendre(texte("liste_ranger.one", 1))
        regle.onNodeWithText("Beurre demi-sel").assertDoesNotExist()
        regle.onNodeWithText("Tartine du matin · Une marque").assertIsDisplayed()
    }

    @Test
    fun un_aliment_que_l_app_n_a_pas_se_cree_en_deux_appuis() {
        lire(fiche("Cheddar en tranches", "Cheddars"))
        // « Quel aliment ? » sert déjà de titre avant que la fiche arrive.
        regle.attendre("Cheddar en tranches")
        regle.attendre(texte("fiche_quel_aliment"))
        toucher(texte("recherche_aliment"))
        regle.onNode(hasSetTextAction()).performTextInput("cheddar")

        toucher(texte("recherche_creer", "cheddar"))
        regle.onNodeWithText("Fromages").performScrollTo().performClick()

        regle.attendre(texte("liste_ranger.one", 1))
        regle.onNodeWithText("Cheddar").assertIsDisplayed()
        regle.onNodeWithText("Frigo").assertIsSelected()
        regle.onNodeWithText("250 g").assertIsDisplayed()
    }

    @Test
    fun sans_reseau_la_ligne_le_dit_et_ne_se_range_pas() {
        lire()

        regle.attendre(texte("fiche_attente_du_reseau"))
        regle.onNodeWithText(texte("fiche_quel_aliment")).assertIsDisplayed()
        regle.onNodeWithText(texte("liste_ranger.other", 0)).assertIsDisplayed()
    }

    @Test
    fun les_reglages_disent_ce_qui_sort_et_le_coupent() {
        regle.attendre(texte("accueil_stock_vide"))
        ouvrirLesReglages()
        regle.onNodeWithText(texte("reglages_open_food_facts_envoi")).assertIsDisplayed()
        regle.onNode(isToggleable()).assertIsOn().performClick()
        regle.onNode(isToggleable()).assertIsOff()
        toucher(texte("fermer"))

        lire(fiche("Le Beurre de Baratte", "Beurres doux"))

        regle.onNodeWithText(texte("fiche_quel_aliment")).assertIsDisplayed()
        regle.onNodeWithText("Beurre doux").assertDoesNotExist()
    }
}
