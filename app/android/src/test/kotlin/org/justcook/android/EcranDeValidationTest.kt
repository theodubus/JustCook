package org.justcook.android

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeWithVelocity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** L'écran de validation, de l'accueil à la liste rangée, sur la vraie base et les vrais aliments. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp")
class EcranDeValidationTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    private fun toucher(texte: String) = regle.onNodeWithText(texte).performClick()

    private fun toucherNomme(nom: String) = regle.onNodeWithContentDescription(nom).performClick()

    private fun valeur(defileur: String): String =
        regle.onNodeWithContentDescription(texte(defileur)).fetchSemanticsNode().config[SemanticsProperties.StateDescription]

    /** De l'accueil à la fiche de l'aliment, par la recherche. */
    private fun ajouter(cherche: String, nom: String) {
        regle.attendre(texte("accueil_stock_vide"))
        toucher(texte("accueil_ajouter"))
        regle.onNode(hasSetTextAction()).performTextInput(cherche)
        toucher(nom)
        regle.attendre(texte("fiche_nombre"))
    }

    @Test
    fun ranger_deux_produits_corriges_puis_annuler() {
        ajouter("beurre dou", "Beurre doux")
        toucherNomme(texte("fiche_un_de_plus"))
        toucher("Congélateur")
        toucher(texte("fiche_contenu_inconnu"))
        regle.onNode(hasSetTextAction()).performTextInput("250")
        toucher(texte("valider"))
        toucher(texte("liste_ranger.other", 2))

        regle.attendre("×2")
        regle.onNodeWithText("Beurre doux").assertIsDisplayed()
        regle.onNodeWithText(texte("ranges.other", 2)).assertIsDisplayed()
        toucher(texte("annuler"))

        regle.attendre(texte("liste_ranger.other", 2))
        regle.onNodeWithText("250 g").assertIsDisplayed()
        regle.onNodeWithText("Congélateur").assertIsSelected()
        toucher(texte("fermer"))
        regle.attendre(texte("accueil_stock_vide"))
        regle.onNodeWithText(texte("accueil_reprendre.one", 1)).assertIsDisplayed()
    }

    @Test
    fun la_date_se_corrige_sans_glisser_et_se_rend_a_l_app() {
        ajouter("beurre dou", "Beurre doux")
        val estimee = listOf("defileur_jour", "defileur_mois", "defileur_annee").map(::valeur)

        val suivant = regle.onNode(nomQuiCommencePar("defileur_annee_apres"))
        suivant.performClick()
        assertEquals((estimee[2].toInt() + 1).toString(), valeur("defileur_annee"))
        assertEquals(estimee[1], valeur("defileur_mois"))

        regle.onNodeWithText(texte("fiche_revenir_a_l_estimation")).performScrollTo().performClick()
        assertEquals(estimee, listOf("defileur_jour", "defileur_mois", "defileur_annee").map(::valeur))
    }

    @Test
    fun un_defileur_suit_le_doigt() {
        ajouter("beurre dou", "Beurre doux")
        val avant = valeur("defileur_annee").toInt()

        regle.onNodeWithContentDescription(texte("defileur_annee")).performTouchInput {
            swipeWithVelocity(center, center.copy(y = center.y - 2.2f * height), endVelocity = 0f, durationMillis = 600)
        }

        regle.waitForIdle()
        assertEquals(avant + 2, valeur("defileur_annee").toInt())
        regle.onNodeWithText(texte("fiche_revenir_a_l_estimation")).assertExists()
    }

    /** Fait glisser un défileur de [crans], et le lâche à [vitesse], sans attendre qu'il s'arrête. */
    private fun lancer(defileur: String, crans: Float, vitesse: Float) =
        regle.onNodeWithContentDescription(texte(defileur)).performTouchInput {
            swipeWithVelocity(center, center.copy(y = center.y - crans * height), endVelocity = vitesse, durationMillis = 200)
        }

    @Test
    fun la_date_affichee_est_celle_qui_se_range_meme_pendant_l_elan() {
        ajouter("beurre dou", "Beurre doux")
        val avant = valeur("defileur_annee").toInt()
        regle.mainClock.autoAdvance = false
        lancer("defileur_annee", crans = 2.2f, vitesse = 1000f)
        regle.mainClock.advanceTimeBy(150)
        val affichee = valeur("defileur_annee")

        toucher(texte("liste_ranger.one", 1))
        regle.mainClock.advanceTimeBy(200)
        regle.mainClock.autoAdvance = true
        regle.attendre(texte("annuler"))
        toucher(texte("annuler"))

        regle.attendre(texte("fiche_nombre"))
        assertTrue(affichee.toInt() > avant)
        assertEquals(affichee, valeur("defileur_annee"))
    }

    @Test
    fun deux_defileurs_a_la_suite_tournent_chacun_a_part() {
        ajouter("beurre dou", "Beurre doux")
        val avant = valeur("defileur_annee").toInt()
        val mois = catalogue.getValue("defileur_mois_apres").substringBefore("%")
        val suivant = regle.onNode(nomQuiCommencePar("defileur_mois_apres"))
        fun nomDuSuivant() = suivant.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single().removePrefix(mois)
        regle.mainClock.autoAdvance = false

        // L'un lancé, l'autre glissé avant qu'il s'arrête.
        val attendu = nomDuSuivant()
        lancer("defileur_annee", crans = 2.2f, vitesse = 200f)
        regle.mainClock.advanceTimeBy(150)
        lancer("defileur_mois", crans = 1.2f, vitesse = 0f)
        regle.mainClock.advanceTimeBy(5_000)
        assertEquals((avant + 2).toString() to attendu, valeur("defileur_annee") to valeur("defileur_mois"))

        // L'un lancé, l'autre avancé d'un appui.
        val ensuite = nomDuSuivant()
        lancer("defileur_annee", crans = 2.2f, vitesse = 200f)
        regle.mainClock.advanceTimeBy(150)
        suivant.performClick()
        regle.mainClock.advanceTimeBy(5_000)
        assertEquals((avant + 4).toString() to ensuite, valeur("defileur_annee") to valeur("defileur_mois"))
    }

    @Test
    fun l_accueil_dit_le_temps_d_ouverture_de_la_base() {
        regle.attendre(texte("accueil_stock_vide"))

        val debut = catalogue.getValue("accueil_ouverture").substringBefore("%")
        assertEquals(1, regle.onAllNodesWithText(debut, substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun changer_l_aliment_garde_ce_qui_a_ete_corrige() {
        ajouter("beurre dou", "Beurre doux")
        toucherNomme(texte("fiche_un_de_plus"))
        toucher("Beurre doux")
        regle.onNode(hasSetTextAction()).performTextInput("spag")
        toucher("Spaghetti")

        regle.attendre("Spaghetti")
        regle.onNodeWithText("Placard").assertIsSelected()
        regle.onNodeWithText(texte("liste_ranger.other", 2)).assertIsDisplayed()
    }

    /** Le téléphone de ce test est en anglais, une langue que l'app n'a pas. */
    @Test
    fun un_aliment_se_trouve_par_son_synonyme_dans_la_langue_de_l_app() {
        ajouter("viande hac", "Bœuf haché")

        regle.onNodeWithText("Bœuf haché").assertIsDisplayed()
        regle.onNodeWithText("Frigo").assertIsSelected()
    }

    @Test
    fun une_ligne_fermee_dit_son_contenu_et_son_emplacement() {
        ajouter("poireau", "Poireau")
        toucherNomme(texte("fiche_un_de_plus"))
        toucher(texte("liste_sans_code_barres"))
        regle.onNode(hasSetTextAction()).performTextInput("beurre dou")
        toucher("Beurre doux")

        regle.attendre("2 pièces · Frigo")
        toucher("Poireau")
        regle.onNodeWithText("Beurre doux").assertIsDisplayed()
        regle.onNodeWithText(texte("liste_ranger.other", 2)).assertIsDisplayed()
    }

    @Test
    fun une_liste_se_vide_ligne_a_ligne_ou_d_un_coup() {
        ajouter("beurre dou", "Beurre doux")
        toucher(texte("fiche_retirer"))
        regle.onNodeWithText(texte("liste_ranger.other", 0)).assertIsNotEnabled()

        toucher(texte("liste_sans_code_barres"))
        regle.onNode(hasSetTextAction()).performTextInput("poireau")
        toucher("Poireau")
        regle.attendre(texte("fiche_nombre"))
        toucher(texte("liste_vider"))
        regle.onAllNodesWithText(texte("liste_vider"))[1].performClick()

        regle.onNodeWithText(texte("accueil_ajouter")).assertIsDisplayed()
    }

    @Test
    fun chaque_commande_a_un_nom_pour_le_lecteur_d_ecran() {
        fun assertNommees() {
            val muettes = regle.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)).fetchSemanticsNodes()
                .filter { noeud ->
                    listOf(SemanticsProperties.ContentDescription, SemanticsProperties.Text).none { it in noeud.config } &&
                        SemanticsProperties.EditableText !in noeud.config
                }
            assertEquals(emptyList<Any>(), muettes.map { it.config })
        }
        regle.attendre(texte("accueil_stock_vide"))
        assertNommees()
        ajouter("beurre dou", "Beurre doux")
        assertNommees()
    }

    private fun nomQuiCommencePar(cle: String): SemanticsMatcher {
        val debut = catalogue.getValue(cle).substringBefore("%")
        return SemanticsMatcher("nom : $debut…") { noeud ->
            noeud.config.getOrElseNullable(SemanticsProperties.ContentDescription) { null }.orEmpty().any { it.startsWith(debut) }
        }
    }
}
