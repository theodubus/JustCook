package org.justcook.android

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/** « Ce qu'il reste », de la carte du jour à l'annulation (docs/specs/vue-du-stock.md), sur la vraie base. */
@RunWith(RobolectricTestRunner::class)
@Config(application = AppDEssai::class, qualifiers = "w400dp-h1200dp")
class CeQuIlResteTest {
    @get:Rule
    val regle = createEmptyComposeRule()

    private var activite: ActivityScenario<ActivitePrincipale>? = null

    private val salade = ARanger("salade-verte", Emplacement.FRIGO)
    private val oeufs = ARanger("oeuf", Emplacement.FRIGO, nombre = 6)
    private val laits = ARanger("lait-demi-ecreme", Emplacement.PLACARD, nombre = 3, contenu = Precise(1000.0, UniteDeBase.MILLILITRE))
    private val spaghetti = ARanger("spaghetti", Emplacement.PLACARD)

    private fun ouvrir(vararg produits: ARanger, depuis: Duration = 0.days) {
        remplirLeStock(*produits, depuis = depuis)
        activite = ActivityScenario.launch(ActivitePrincipale::class.java)
        regle.attendre(texte("reste_jai_utilise"))
    }

    @After
    fun fermer() {
        activite?.close()
    }

    private fun toucher(texte: String, rang: Int = 0) = regle.onAllNodesWithText(texte)[rang].performClick()

    private fun choisis(texte: String) =
        regle.onAllNodesWithText(texte).fetchSemanticsNodes().map { it.config[SemanticsProperties.Selected] }

    @Test
    fun deux_appuis_repondent_a_tout_et_la_carte_s_en_va() {
        // Six jours : la salade n'est probablement plus là, et trois œufs sur six.
        ouvrir(salade, oeufs, spaghetti, depuis = 6.days)
        toucher(texte("reste_question"))
        regle.onNodeWithText(texte("reste_jai_aussi_utilise")).assertIsDisplayed()
        assertEquals(listOf(true, false), choisis(texte("etat_plus_la")))
        assertEquals(listOf(false), choisis(texte("reste_encore_la")))
        regle.onNodeWithText(texte("reste_nombre", 3)).assertIsDisplayed()
        regle.onNodeWithText(texte("reste_sort", "salade verte")).assertIsDisplayed()
        toucher(texte("reste_valider.other", 2))

        regle.attendre(texte("mises_a_jour_notees.other", 2))
        regle.onAllNodesWithText(texte("reste_question")).assertCountEquals(0)
        regle.onAllNodesWithText("Salade verte").assertCountEquals(0)
        toucher(texte("annuler"))
        regle.attendre(texte("reste_question"))
        regle.onNodeWithText("Salade verte").assertIsDisplayed()
    }

    @Test
    fun sans_rien_a_demander_il_n_y_a_pas_de_carte_et_rien_n_est_coche() {
        ouvrir(salade, spaghetti)
        regle.onAllNodesWithText(texte("reste_question")).assertCountEquals(0)
        toucher(texte("reste_jai_utilise"))
        regle.onNodeWithText(texte("reste_touche")).assertIsDisplayed()
        assertEquals(listOf(false, false), choisis(texte("etat_entame")))
        regle.onNodeWithText(texte("reste_valider.other", 0)).assertIsNotEnabled()
    }

    @Test
    fun noter_trois_produits_prend_cinq_appuis() {
        ouvrir(salade, oeufs, laits)
        toucher(texte("reste_jai_utilise"))
        // Les lignes suivent l'ordre alphabétique : lait, œuf, salade.
        toucher(texte("etat_entame"), rang = 0)
        regle.onAllNodesWithContentDescription(texte("fiche_un_de_moins"))[0].performClick()
        toucher(texte("etat_plus_la"), rang = 1)
        toucher(texte("reste_valider.other", 3))

        regle.attendre(texte("mises_a_jour_notees.other", 3))
        regle.onNodeWithText("5").assertIsDisplayed()
        regle.onAllNodesWithText("Salade verte").assertCountEquals(0)
    }

    @Test
    fun plus_la_compte_les_paquets_et_quitter_garde_les_reponses_sans_rien_ecrire() {
        ouvrir(laits)
        toucher(texte("reste_jai_utilise"))
        toucher(texte("etat_plus_la"))
        regle.onNodeWithText(texte("reste_paquets_sur", 1, 3)).assertIsDisplayed()
        regle.onAllNodesWithContentDescription(texte("fiche_un_de_plus"))[0].performClick()
        regle.onNodeWithText(texte("reste_sort", texte("reste_paquets_partis", "lait demi-écrémé", 2, 3))).assertIsDisplayed()

        regle.onAllNodesWithContentDescription(texte("reste_revenir"))[0].performClick()
        regle.onNodeWithText("×3").assertIsDisplayed()
        toucher(texte("reste_jai_utilise"))
        regle.onNodeWithText(texte("reste_paquets_sur", 2, 3)).assertIsDisplayed()
        toucher(texte("reste_valider.one", 1))
        regle.attendre(texte("mises_a_jour_notees.one", 1))
        regle.onAllNodesWithText("×3").assertCountEquals(0)
    }

    /** Les images à regarder, hors de la suite : -Dimages=<dossier>. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(application = AppDEssai::class, qualifiers = "w400dp-h860dp-xhdpi")
    fun l_accueil_et_l_ecran_se_dessinent() {
        remplirLeStock(salade, oeufs, ARanger("steak", Emplacement.FRIGO), depuis = 6.days)
        ouvrir(laits, spaghetti, ARanger("beurre-doux", Emplacement.FRIGO, contenu = Precise(250.0, UniteDeBase.GRAMME)), ARanger("petits-pois-surgeles", Emplacement.CONGELATEUR))
        fun garder(nom: String) {
            regle.waitForIdle()
            val image = regle.onRoot().captureToImage().asAndroidBitmap()
            assertEquals(true, image.width > 0)
            System.getenv("JUSTCOOK_IMAGES")?.let { dossier -> File(dossier, "$nom.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        }
        garder("accueil")
        toucher("Beurre doux")
        garder("fiche")
        toucher(texte("reste_question"))
        garder("reste")
    }
}
