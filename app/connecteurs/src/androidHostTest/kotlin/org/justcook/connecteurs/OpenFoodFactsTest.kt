package org.justcook.connecteurs

import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import org.justcook.domaine.Emballage
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.ProduitNomme
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.UniteDeBase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

/** Ce que l'app demande à Open Food Facts, et ce qu'elle comprend de ses réponses. */
class OpenFoodFactsTest {
    private val code = "3017620422003"
    private val maintenant = Instant.parse("2026-12-23T18:00:00Z")

    private fun TestScope.base(telecharger: Telecharger) = OpenFoodFacts(
        version = "0.1",
        telecharger = telecharger,
        horloge = object : Clock {
            override fun now() = maintenant
        },
        temps = testTimeSource,
    )

    private fun lire(corps: String, statut: Int = 200): ReponseSurUnProduit {
        lateinit var reponse: ReponseSurUnProduit
        runTest { reponse = base { _, _ -> Page(statut, corps) }.chercher(code, "fr") }
        return reponse
    }

    private fun trouve(emballage: Emballage, noms: ProduitNomme) =
        ReponseSurUnProduit.Trouve(emballage.copy(off = FicheOpenFoodFacts(code, maintenant)), noms)

    private val ficheEntiere = """{"code": "$code", "status": 1, "status_verbose": "product found", "product": {
        "product_name": "Spread", "product_name_fr": " Pâte à tartiner &quot;noisettes&quot; ",
        "generic_name_fr": "Pâte à tartiner aux noisettes", "brands": "Une marque, Un groupe",
        "quantity": "8 × 25g", "product_quantity": 25, "product_quantity_unit": "g",
        "categories_tags_fr": ["Petit-déjeuners", "en:sweet-spreads", "Pâtes à tartiner", "fr:Une étiquette"]
    }}"""

    @Test
    fun une_fiche_donne_l_emballage_et_les_noms_dans_la_langue_de_l_app() {
        val reponse = lire(ficheEntiere)

        assertEquals(
            trouve(
                Emballage(code, "Une marque", "Pâte à tartiner \"noisettes\"", Precise(200.0, UniteDeBase.GRAMME), unitesParPaquet = 8),
                ProduitNomme(
                    "Pâte à tartiner \"noisettes\"",
                    "Pâte à tartiner aux noisettes",
                    listOf("Petit-déjeuners", "Pâtes à tartiner"),
                ),
            ),
            reponse,
        )
    }

    @Test
    fun un_nom_d_une_autre_langue_s_affiche_mais_ne_devine_pas_l_aliment() {
        assertEquals(
            trouve(Emballage(code, libelle = "Spread"), ProduitNomme()),
            lire("""{"status": 1, "product": {"product_name": "Spread", "product_name_fr": "", "brands": null}}"""),
        )
    }

    @Test
    fun le_chiffre_de_la_base_sert_quand_son_texte_ne_se_lit_pas() {
        fun contenu(champs: String) =
            (lire("""{"status": 1, "product": {"product_name_fr": "Lait", $champs}}""") as ReponseSurUnProduit.Trouve).emballage.conditionnement

        assertEquals(Precise(500.0, UniteDeBase.MILLILITRE), contenu(""""quantity": "1/2 L", "product_quantity": "500", "product_quantity_unit": "ml""""))
        assertEquals(null, contenu(""""product_quantity": "500""""))
        assertEquals(null, contenu(""""product_quantity": "-5", "product_quantity_unit": "g""""))
        assertEquals(null, contenu(""""product_quantity": "NaN", "product_quantity_unit": "g""""))
    }

    @Test
    fun un_produit_absent_ou_une_fiche_vide_est_inconnu() {
        val inconnus = listOf(
            lire("""{"code": "$code", "status": 0, "status_verbose": "product not found"}"""),
            lire("""{"status": 0}""", statut = 404),
            lire("", statut = 404),
            lire("""{"status": 1, "product": {"product_name_fr": " ", "categories_tags_fr": ["en:null"]}}"""),
        )
        assertEquals(List(inconnus.size) { ReponseSurUnProduit.Inconnu }, inconnus)
    }

    @Test
    fun une_reponse_qui_n_en_est_pas_une_se_redemandera() {
        val casses = listOf(
            lire("<html>Bienvenue sur le wifi</html>"),
            lire("[1]"),
            lire("{}"),
            lire("""{"status": 1, "product": []}"""),
            lire("", statut = 500),
            lire("""{"status": 0}""", statut = 429),
        )
        assertEquals(List(casses.size) { ReponseSurUnProduit.SansReponse }, casses)
    }

    @Test
    fun sans_reseau_ou_apres_dix_secondes_il_n_y_a_pas_de_reponse() {
        runTest {
            assertEquals(ReponseSurUnProduit.SansReponse, base { _, _ -> null }.chercher(code, "fr"))
            assertEquals(0, currentTime)

            assertEquals(ReponseSurUnProduit.SansReponse, base { _, _ -> awaitCancellation() }.chercher(code, "fr"))
            assertEquals(10_000, currentTime)
        }
    }

    @Test
    fun vingt_produits_en_une_minute_ne_depassent_pas_quinze_lectures() {
        runTest {
            val lectures = mutableListOf<Long>()
            val base = base { _, _ ->
                lectures += currentTime
                Page(404, "")
            }

            repeat(20) { rang ->
                launch { base.chercher(rang.toString(), "fr") }
                advanceTimeBy(3_000)
            }
            testScheduler.advanceUntilIdle()

            assertEquals(20, lectures.size)
            for (debut in lectures) assertTrue(lectures.count { it in debut..debut + 60_000 } <= 15, "$lectures")
            // La quinzième part sans attendre, la vingtième dès que la limite le permet.
            assertEquals(14 * 3_000L to 4 * 3_000 + 61_000L, lectures[14] to lectures[19])
        }
    }
}
