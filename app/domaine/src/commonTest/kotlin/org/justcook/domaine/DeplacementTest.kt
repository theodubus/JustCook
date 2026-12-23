package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals

/** Ce que les cas en données de docs/specs/deplacement.cas.json ne disent pas. */
class DeplacementTest {
    @Test
    fun rester_au_congelateur_ne_fait_pas_repartir_la_duree() {
        val congele = paquet(1, emplacement = Emplacement.CONGELATEUR, ouvertLe = decembre(20)).lot
        assertEquals(congele, congele.deplacer(Emplacement.CONGELATEUR, maintenant, paris))
    }

    @Test
    fun un_lot_ferme_ne_s_ouvre_pas_en_chemin() {
        val sorti = paquet(1, emplacement = Emplacement.CONGELATEUR).lot.deplacer(Emplacement.FRIGO, maintenant, paris)
        assertEquals(null, sorti.ouvertLe)
        assertEquals(aujourdhui, sorti.gardeDepuis)
    }
}
