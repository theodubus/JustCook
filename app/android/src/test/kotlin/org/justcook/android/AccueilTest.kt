package org.justcook.android

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.justcook.domaine.Emplacement
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.UniteDeBase
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/** L'accueil montre le stock, et la fiche le corrige (docs/specs/vue-du-stock.md), sur la vraie base. */
@RunWith(RobolectricTestRunner::class)
@Config(application = AppDEssai::class, qualifiers = "w400dp-h1600dp")
class AccueilTest {
    @get:Rule
    val regle = createEmptyComposeRule()

    private var activite: ActivityScenario<ActivitePrincipale>? = null

    private val beurre = ARanger("beurre-doux", Emplacement.FRIGO, contenu = Precise(250.0, UniteDeBase.GRAMME))
    private val oeufs = ARanger("oeuf", Emplacement.FRIGO, nombre = 6)

    private fun ouvrir(vararg produits: ARanger, depuis: Duration = 0.days) {
        remplirLeStock(*produits, depuis = depuis)
        activite = ActivityScenario.launch(ActivitePrincipale::class.java)
    }

    @After
    fun fermer() {
        activite?.close()
    }

    private fun toucher(texte: String) = regle.onNodeWithText(texte).performScrollTo().performClick()

    @Test
    fun le_stock_se_montre_par_partie_et_une_partie_se_replie() {
        ouvrir(beurre, oeufs, ARanger("spaghetti", Emplacement.PLACARD))
        regle.attendre("Beurre doux")
        regle.onNodeWithText("6").assertIsDisplayed()
        regle.onNodeWithText("Spaghetti").assertIsDisplayed()
        regle.onAllNodesWithText("Congélateur").assertCountEquals(0)

        toucher("Placard")
        regle.onAllNodesWithText("Spaghetti").assertCountEquals(0)
        toucher("Placard")
        regle.onNodeWithText("Spaghetti").assertIsDisplayed()
    }

    @Test
    fun ce_qui_perime_bientot_vient_d_abord_et_dit_son_emplacement() {
        ouvrir(ARanger("steak", Emplacement.FRIGO), depuis = 2.days)
        regle.attendre(texte("accueil_a_finir"))
        // « Frigo » n'est plus un bloc : c'est l'emplacement de la ligne.
        regle.onNodeWithText("Steak").assertIsDisplayed()
        assertEquals(1, regle.onAllNodesWithText("Frigo").fetchSemanticsNodes().size)
    }

    @Test
    fun plus_la_en_deux_appuis_et_annuler_en_un() {
        ouvrir(beurre)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        toucher(texte("etat_plus_la"))
        regle.attendre(texte("accueil_stock_vide"))
        regle.onNodeWithText(texte("mises_a_jour_notees.one", 1)).assertIsDisplayed()

        regle.onNodeWithText(texte("annuler")).performClick()
        regle.attendre("Beurre doux")
    }

    @Test
    fun la_fiche_dit_un_paquet_entame_et_son_histoire_l_annule() {
        ouvrir(beurre)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        toucher(texte("etat_entame"))
        regle.attendre(texte("changement_annuler", texte("stock_entame")), parSonNom = true)
        regle.onNodeWithText(texte("etat_entame")).assertIsSelected()

        regle.onNodeWithContentDescription(texte("changement_annuler", texte("stock_entame"))).performScrollTo().performClick()
        regle.waitUntil(10_000) { regle.onAllNodesWithText(texte("etat_pas_entame")).fetchSemanticsNodes().single().config[SemanticsProperties.Selected] }
    }

    @Test
    fun ce_qui_se_compte_se_corrige_par_moins_et_ne_s_ecrit_qu_une_fois() {
        ouvrir(oeufs)
        regle.attendre("6")
        toucher("Œuf")
        repeat(2) { regle.onNodeWithContentDescription(texte("fiche_un_de_moins")).performScrollTo().performClick() }
        regle.attendre(texte("mises_a_jour_notees.one", 1))
        regle.onNodeWithContentDescription(texte("changement_annuler", texte("changement_de_moins", "2"))).assertExists()
    }

    @Test
    fun oter_un_paquet_dans_son_histoire_retire_aussi_le_message_de_la_saisie() {
        ouvrir(beurre)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        toucher(texte("etat_entame"))
        regle.attendre(texte("mises_a_jour_notees.one", 1))
        regle.onNodeWithContentDescription(texte("changement_annuler", texte("changement_range"))).performScrollTo().performClick()
        regle.attendre(texte("accueil_stock_vide"))
        regle.onAllNodesWithText(texte("annuler")).assertCountEquals(0)
    }

    @Test
    fun un_avocat_puis_un_filet_de_trois_en_font_quatre() {
        remplirLeStock(ARanger("avocat", Emplacement.FRIGO), depuis = 1.hours)
        ouvrir(ARanger("avocat", Emplacement.FRIGO, nombre = 3))
        regle.attendre("Avocat")
        regle.onNodeWithText("4").assertIsDisplayed()
    }

    /** `onStop` écrit ce qui se réglait encore, `onStart` relit le stock. */
    @Test
    fun quitter_l_app_ecrit_le_nombre_et_y_revenir_montre_ce_qui_a_change() {
        ouvrir(oeufs)
        regle.attendre("6")
        toucher("Œuf")
        regle.onNodeWithContentDescription(texte("fiche_un_de_moins")).performScrollTo().performClick()
        remplirLeStock(beurre)
        activite?.quitterEtRevenir()
        regle.attendre("Beurre doux")
        regle.onNodeWithContentDescription(texte("changement_annuler", texte("changement_de_moins", "1"))).assertExists()
    }

    @Test
    fun un_paquet_se_range_ailleurs_et_un_produit_se_cherche() {
        ouvrir(beurre, oeufs)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        regle.onNodeWithText("Congélateur").performScrollTo().performClick()
        regle.waitUntil(10_000) { regle.onAllNodesWithText("Congélateur").fetchSemanticsNodes().size == 2 }

        toucher(texte("accueil_chercher"), defiler = false)
        regle.onNode(hasSetTextAction()).performTextInput("oeu")
        regle.onNodeWithText("Œuf").assertIsDisplayed()
        regle.onAllNodesWithText("Beurre doux").assertCountEquals(0)
    }

    @Test
    fun ce_n_est_pas_le_bon_aliment_remplace_la_ligne() {
        ouvrir(beurre)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        toucher(texte("stock_fiche_autre_aliment"))
        regle.onNode(hasSetTextAction()).performTextInput("margarine")
        regle.onNode(hasText("Margarine")).performClick()
        regle.attendre(texte("mises_a_jour_notees.one", 1))
        regle.onNodeWithText("Margarine").assertIsDisplayed()
        regle.onAllNodesWithText("Beurre doux").assertCountEquals(0)
    }

    @Test
    fun les_derniers_changements_rendent_un_produit_fini() {
        ouvrir(beurre)
        regle.attendre("Beurre doux")
        toucher("Beurre doux")
        toucher(texte("etat_plus_la"))
        regle.attendre(texte("accueil_stock_vide"))
        regle.onNodeWithContentDescription(texte("accueil_menu")).performClick()
        regle.onNodeWithText(texte("changements_titre")).performClick()
        regle.onNodeWithContentDescription(texte("changement_annuler", "Beurre doux · " + texte("stock_plus_la"))).performClick()
        regle.onNodeWithText(texte("fermer")).performClick()
        regle.attendre("Beurre doux")
        regle.onAllNodesWithText(texte("accueil_stock_vide")).assertCountEquals(0)
    }

    private fun toucher(texte: String, defiler: Boolean) =
        regle.onNodeWithText(texte).let { if (defiler) it.performScrollTo() else it }.performClick()
}
