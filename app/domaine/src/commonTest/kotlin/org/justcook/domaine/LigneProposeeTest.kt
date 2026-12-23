package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Ce que les cas en données ne disent pas de la ligne proposée. */
class LigneProposeeTest {
    private val hier = Instant.parse("2026-12-22T18:00:00Z")

    private fun aliment(origine: Origine, categorie: String, vararg durees: Pair<Emplacement, Conservation>) = Aliment(
        id = Uuid.parse("00000000-0000-7000-8000-000000000001"),
        versions = Versions(hier, hier),
        cle = null,
        noms = mapOf("fr" to "un aliment"),
        categorie = categorie,
        rayon = "frais",
        dimension = Dimension.MASSE,
        conservation = mapOf(*durees),
        origine = origine,
    )

    @Test
    fun un_aliment_cree_se_range_comme_ceux_de_sa_categorie() {
        val emmental = aliment(Origine.REFERENTIEL, "fromage", Emplacement.FRIGO to Conservation(28, 42))
        val cheddar = aliment(Origine.UTILISATEUR, "fromage")

        assertEquals(Emplacement.FRIGO, cheddar.emplacementPropose(cheddar.durees(emmental)))
        assertEquals(Emplacement.PLACARD, cheddar.emplacementPropose(cheddar.durees(alimentType = null)))
    }

    @Test
    fun un_contenu_a_zero_ne_vide_pas_le_paquet() {
        val cheddar = aliment(Origine.UTILISATEUR, "fromage")

        assertEquals(Quantite.EnNiveau(Niveau.PLEIN), cheddar.quantiteProposee(Precise(0.0, UniteDeBase.GRAMME)))
    }
}
