package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AlimentCreeTest {
    private val hier = Instant.parse("2026-12-22T18:00:00Z")
    private val versions = Versions(hier, hier)
    private val auFrigo = mapOf(Emplacement.FRIGO to Conservation(28, 42, 21))

    private val emmental = Aliment(
        id = Uuid.fromLongs(0, 1),
        versions = versions,
        cle = "emmental",
        noms = mapOf("fr" to "emmental", "en" to "Swiss cheese"),
        synonymes = mapOf("fr" to listOf("gruyère")),
        categorie = "fromage",
        rayon = "cremerie",
        dimension = Dimension.MASSE,
        conservation = auFrigo,
        allergenes = setOf(Allergene.LAIT),
        origine = Origine.REFERENTIEL,
    )

    private fun creer(contenu: Precise? = null, type: Aliment = emmental, langue: String = "fr") =
        creerAliment(Uuid.fromLongs(0, 2), versions, " cheddar ", langue, type, contenu)

    @Test
    fun un_aliment_cree_se_range_et_se_conserve_comme_ceux_de_sa_categorie() {
        val cheddar = creer()

        assertEquals(mapOf("fr" to "cheddar"), cheddar.noms)
        assertEquals("fromage" to "cremerie", cheddar.categorie to cheddar.rayon)
        assertEquals(auFrigo, cheddar.durees(emmental))
        assertEquals(Origine.UTILISATEUR, cheddar.origine)
        // L'app n'affirme rien d'un aliment qu'elle ne connaît pas.
        assertEquals(emptySet(), cheddar.allergenes)
    }

    @Test
    fun il_se_compte_comme_son_paquet_sinon_comme_sa_categorie() {
        assertEquals(Dimension.MASSE, creer().dimension)
        assertEquals(Dimension.VOLUME, creer(Precise(500.0, UniteDeBase.MILLILITRE)).dimension)
        assertEquals(Dimension.PIECE, creer(type = emmental.copy(dimension = Dimension.PIECE)).dimension)
    }

    @Test
    fun il_a_toujours_un_nom_francais() {
        assertEquals(mapOf("fr" to "cheddar", "en" to "cheddar"), creer(langue = "en").noms)
    }

    @Test
    fun un_nom_ou_un_synonyme_deja_porte_ne_se_cree_pas() {
        val aliments = listOf(emmental)

        for (pris in listOf("emmental", " Emmental ", "GRUYÈRE")) assertTrue(aliments.portentDeja(pris, "fr"), pris)
        for (libre in listOf("emment", "gruyere", "swiss cheese")) assertFalse(aliments.portentDeja(libre, "fr"), libre)
        assertTrue(aliments.portentDeja("swiss cheese", "en"))
    }
}
