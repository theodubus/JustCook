package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Ce que les cas en données ne disent pas de l'aliment proposé. */
class AlimentProposeTest {
    private val hier = Instant.parse("2026-12-22T18:00:00Z")

    private fun aliment(rang: Long, nom: String, vararg synonymes: String, anglais: String? = null) = Aliment(
        id = Uuid.fromLongs(0, rang),
        versions = Versions(hier, hier),
        cle = null,
        noms = listOfNotNull("fr" to nom, anglais?.let { "en" to it }).toMap(),
        synonymes = mapOf("fr" to synonymes.toList()),
        categorie = "laitage",
        rayon = "frais",
        dimension = Dimension.MASSE,
        origine = Origine.REFERENTIEL,
    )

    private fun List<Aliment>.pour(produit: ProduitNomme, langue: String = "fr"): Pair<List<String>, Boolean> {
        val proposes = proposer(produit, langue)
        return proposes.aliments.map { id -> single { it.id == id }.nom(langue) } to proposes.certain
    }

    @Test
    fun seul_un_aliment_certain_se_porte_sans_demander() {
        val un = listOf(Uuid.fromLongs(0, 1))

        assertEquals(un.single(), AlimentsProposes(un, certain = true).sur)
        assertEquals(null, AlimentsProposes(un, certain = false).sur)
    }

    @Test
    fun sans_garde_son_sens() {
        val aliments = listOf(aliment(1, "chocolat au lait"))

        assertEquals(emptyList<String>() to false, aliments.pour(ProduitNomme(categories = listOf("Chocolats sans lait"))))
        assertEquals(listOf("chocolat au lait") to true, aliments.pour(ProduitNomme(categories = listOf("Chocolats avec du lait"))))
    }

    @Test
    fun un_mot_a_chiffres_ne_compte_pas() {
        val aliments = listOf(aliment(1, "farine de blé"))

        assertEquals(listOf("farine de blé") to true, aliments.pour(ProduitNomme(categories = listOf("Farines de blé T45 1000"))))
    }

    @Test
    fun un_nom_sans_mot_a_comparer_ne_convient_a_rien() {
        val aliments = listOf(aliment(1, "7 x 4"), aliment(2, "pesto"))

        assertEquals(emptyList<String>() to false, aliments.pour(ProduitNomme(nom = "N° 5", categories = listOf("100", "2 x 100"))))
        assertEquals(listOf("pesto") to false, aliments.pour(ProduitNomme(nom = "Pesto rosso")))
    }

    @Test
    fun a_longueur_egale_le_nom_du_produit_passe_avant_ses_categories() {
        val aliments = listOf(aliment(1, "biscuits"), aliment(2, "farine"), aliment(3, "miel"))

        assertEquals(
            listOf("miel", "farine", "biscuits") to false,
            aliments.pour(ProduitNomme(nom = "Miel", nomGenerique = "Farine", categories = listOf("Biscuits"))),
        )
    }

    @Test
    fun un_aliment_reconnu_par_deux_noms_ne_se_montre_qu_une_fois() {
        val aliments = listOf(aliment(1, "bœuf haché", "steak haché"))

        assertEquals(listOf("bœuf haché") to true, aliments.pour(ProduitNomme(categories = listOf("Steaks hachés", "Bœuf haché"))))
    }

    @Test
    fun une_categorie_plus_longue_ne_rend_pas_certain() {
        val aliments = listOf(aliment(1, "lait frais"))

        assertEquals(listOf("lait frais") to false, aliments.pour(ProduitNomme(categories = listOf("Laits frais entiers"))))
        assertEquals(listOf("lait frais") to true, aliments.pour(ProduitNomme(nom = "Lait frais entier")))
        assertEquals(listOf("lait frais") to true, aliments.pour(ProduitNomme(nomGenerique = "Lait frais entier")))
    }

    @Test
    fun les_noms_se_comparent_dans_la_langue_de_l_app() {
        val aliments = listOf(aliment(1, "beurre", anglais = "butter"))

        assertEquals(listOf("butter") to true, aliments.pour(ProduitNomme(nom = "Butter"), "en"))
        assertEquals(emptyList<String>() to false, aliments.pour(ProduitNomme(nom = "Butter")))
    }
}
