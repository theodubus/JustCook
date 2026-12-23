package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/** Ce que les cas en données de docs/specs/confiance.cas.json ne disent pas. */
class ConfianceTest {
    @Test
    fun le_degre_change_pile_a_ses_seuils() {
        assertEquals(Degre.SUR, Confiance(0.8).degre)
        assertEquals(Degre.PROBABLE, Confiance(0.7999).degre)
        assertEquals(Degre.PROBABLE, Confiance(0.5).degre)
        assertEquals(Degre.INCERTAIN, Confiance(0.4999).degre)
    }

    @Test
    fun une_confiance_est_entre_zero_et_un() {
        for (juste in listOf(0.0, 1.0)) assertEquals(juste, Confiance(juste).valeur)
        for (fausse in listOf(-0.01, 1.01, Double.NaN)) assertFailsWith<IllegalArgumentException> { Confiance(fausse) }
    }

    @Test
    fun une_demi_vie_est_positive() {
        val heure = Instant.parse("2026-11-10T18:00:00Z")
        for (fausse in listOf(0.0, -1.0, Double.NaN)) {
            assertFailsWith<IllegalArgumentException> { calculerConfiance(heure - 1.days, Source.TICKET, fausse, heure) }
        }
    }

    @Test
    fun au_congelateur_la_confiance_baisse_comme_celle_des_surgeles() {
        val categories = listOf(Categorie("volaille", emptyMap(), 3.0, chere = true), Categorie("surgele", emptyMap(), 90.0, chere = false))
        assertEquals(3.0, categories.demiVieJours("volaille", Emplacement.FRIGO))
        assertEquals(3.0, categories.demiVieJours("volaille", Emplacement.PLACARD))
        assertEquals(90.0, categories.demiVieJours("volaille", Emplacement.CONGELATEUR))
        // Une catégorie retirée par une version plus récente ne bloque pas le stock.
        assertEquals(3.0, categories.drop(1).demiVieJours("volaille", Emplacement.FRIGO))
    }
}
