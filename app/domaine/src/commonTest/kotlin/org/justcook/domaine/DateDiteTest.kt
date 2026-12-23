package org.justcook.domaine

import kotlinx.datetime.LocalDate
import org.justcook.domaine.DateDite.AuJour
import org.justcook.domaine.DateDite.AuMois
import org.justcook.domaine.DateDite.EnJours
import kotlin.test.Test
import kotlin.test.assertEquals

/** Règle 7 de docs/specs/vue-du-stock.md : comment une date se dit. */
class DateDiteTest {
    private fun dite(peremption: Peremption?) = peremption.dite(aujourdhui)

    @Test
    fun une_date_lue_se_dit_en_jours_jusqu_a_une_semaine_puis_par_le_jour() {
        assertEquals(EnJours(0, estimee = false), dite(lue(decembre(23), EtatDlc.PRESSE)))
        val demain = dite(lue(decembre(24), EtatDlc.PRESSE)) as EnJours
        assertEquals(1 to false, demain.jours to demain.estimee)
        assertEquals(EnJours(7, estimee = false), dite(lue(decembre(30))))
        assertEquals(AuJour(decembre(31), estimee = false), dite(lue(decembre(31))))
        // Lue, elle reste au jour près, si loin qu'elle soit.
        assertEquals(AuJour(LocalDate(2028, 1, 20), estimee = false), dite(lue(LocalDate(2028, 1, 20))))
    }

    @Test
    fun une_estimation_le_dit_et_au_dela_de_trois_mois_ne_dit_que_le_mois() {
        assertEquals(EnJours(5, estimee = true), dite(estimee(decembre(28))))
        assertEquals(true, (dite(estimee(decembre(24), EtatDlc.PRESSE)) as EnJours).estimee)
        val dansTroisMois = LocalDate(2027, 3, 23)
        val auJour = dite(estimee(dansTroisMois)) as AuJour
        assertEquals(dansTroisMois to true, auJour.date to auJour.estimee)
        assertEquals(false, (dite(lue(dansTroisMois)) as AuJour).estimee)
        assertEquals(AuMois(LocalDate(2027, 3, 24)), dite(estimee(LocalDate(2027, 3, 24))))
    }

    @Test
    fun une_estimation_atteinte_est_a_finir_et_une_date_douteuse_passee() {
        assertEquals(DateDite.AFinir, dite(estimee(decembre(23), EtatDlc.PRESSE)))
        assertEquals(DateDite.AFinir, dite(estimee(decembre(21), EtatDlc.PRESSE)))
        assertEquals(DateDite.Passee, dite(estimee(decembre(21), EtatDlc.DOUTEUX)))
        assertEquals(DateDite.Passee, dite(lue(decembre(22), EtatDlc.DOUTEUX)))
    }

    @Test
    fun sans_duree_connue_il_n_y_a_pas_de_date() {
        assertEquals(DateDite.Inconnue, dite(null))
    }
}
