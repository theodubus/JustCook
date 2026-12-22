package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.UniteDeBase.GRAMME
import org.justcook.domaine.UniteDeBase.MILLILITRE
import org.justcook.domaine.UniteDeBase.PIECE
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Ce que les cas en données de docs/specs/conversions.cas.json ne disent pas. */
class ConversionsTest {
    private fun chiffree(valeur: Double, unite: String) = QuantiteSaisie.Chiffree(valeur, unite)

    private fun valeur(valeur: Double, unite: UniteDeBase) = Resultat.Valeur(Precise(valeur, unite))

    @Test
    fun une_unite_courante_ne_se_redefinit_pas_par_l_aliment() {
        val aliment = MesuresDeLAliment(equivalences = mapOf("kg" to Precise(1.0, GRAMME)))
        assertEquals(valeur(2000.0, GRAMME), convertir(chiffree(2.0, "kg"), GRAMME, aliment))
    }

    @Test
    fun une_mesure_de_l_aliment_l_emporte_meme_quand_elle_ne_se_convertit_pas() {
        // La cuillère standard donnerait 15 ml : ce serait deviner contre ce que l'aliment dit.
        val farine = MesuresDeLAliment(equivalences = mapOf("cuillere-a-soupe" to Precise(10.0, GRAMME)))
        assertEquals(
            Resultat.Refuse(Refus.CONVERSION_IMPOSSIBLE),
            convertir(chiffree(1.0, "cuillere-a-soupe"), MILLILITRE, farine),
        )
    }

    @Test
    fun entre_piece_et_volume_il_faut_le_poids_et_la_densite() {
        val refus = Resultat.Refuse(Refus.CONVERSION_IMPOSSIBLE)
        for (aliment in listOf(MesuresDeLAliment(densiteGParMl = 1.03), MesuresDeLAliment(poidsPieceG = 60.0))) {
            assertEquals(refus, convertir(chiffree(2.0, "piece"), MILLILITRE, aliment))
            assertEquals(refus, convertir(chiffree(100.0, "ml"), PIECE, aliment))
        }
    }

    @Test
    fun ce_qui_n_est_pas_un_nombre_est_refuse() {
        for (faux in listOf(Double.NaN, Double.POSITIVE_INFINITY, -0.001)) {
            assertEquals(Resultat.Refuse(Refus.QUANTITE_INVALIDE), convertir(chiffree(faux, "g"), GRAMME))
        }
    }

    @Test
    fun une_quantite_stockee_est_un_nombre_positif_ou_nul() {
        for (juste in listOf(0.0, Double.MAX_VALUE)) assertEquals(juste, Precise(juste, GRAMME).valeur)
        for (faux in listOf(Double.NaN, Double.POSITIVE_INFINITY, -0.001)) {
            assertFailsWith<IllegalArgumentException> { Precise(faux, GRAMME) }
        }
    }

    @Test
    fun une_densite_ou_un_poids_est_un_nombre_positif() {
        for (juste in listOf(Double.MIN_VALUE, Double.MAX_VALUE)) {
            assertEquals(juste, MesuresDeLAliment(densiteGParMl = juste, poidsPieceG = juste).densiteGParMl)
        }
        for (faux in listOf(Double.NaN, Double.POSITIVE_INFINITY, 0.0, -1.0)) {
            assertFailsWith<IllegalArgumentException> { MesuresDeLAliment(densiteGParMl = faux) }
            assertFailsWith<IllegalArgumentException> { MesuresDeLAliment(poidsPieceG = faux) }
        }
    }
}
