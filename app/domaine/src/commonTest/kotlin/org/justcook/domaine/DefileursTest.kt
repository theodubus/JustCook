package org.justcook.domaine

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DefileursTest {
    private val aujourdhui = LocalDate(2026, 12, 23)

    private fun LocalDate.puis(defileur: Defileur, crans: Int) = tourner(defileur, crans, aujourdhui)

    @Test
    fun le_jour_boucle_dans_son_mois() {
        assertEquals(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31).puis(Defileur.JOUR, 1))
        assertEquals(LocalDate(2026, 4, 30), LocalDate(2026, 4, 1).puis(Defileur.JOUR, -1))
        assertEquals(LocalDate(2026, 4, 2), LocalDate(2026, 4, 28).puis(Defileur.JOUR, 4))
        assertEquals(LocalDate(2026, 4, 12), LocalDate(2026, 4, 10).puis(Defileur.JOUR, 2))
    }

    @Test
    fun le_mois_boucle_sans_changer_l_annee() {
        assertEquals(LocalDate(2026, 1, 15), LocalDate(2026, 12, 15).puis(Defileur.MOIS, 1))
        assertEquals(LocalDate(2026, 11, 15), LocalDate(2026, 1, 15).puis(Defileur.MOIS, -2))
    }

    @Test
    fun un_jour_que_le_mois_n_a_pas_se_ramene_au_dernier() {
        assertEquals(LocalDate(2027, 2, 28), LocalDate(2027, 1, 31).puis(Defileur.MOIS, 1))
        assertEquals(LocalDate(2028, 2, 29), LocalDate(2028, 1, 31).puis(Defileur.MOIS, 1))
        assertEquals(LocalDate(2029, 2, 28), LocalDate(2028, 2, 29).puis(Defileur.ANNEE, 1))
        // Deux crans d'un coup ne s'arrêtent pas sur février.
        assertEquals(LocalDate(2027, 3, 31), LocalDate(2027, 1, 31).puis(Defileur.MOIS, 2))
    }

    @Test
    fun l_annee_va_de_cinq_ans_avant_a_dix_ans_apres() {
        assertEquals(2021..2036, anneesProposees(aujourdhui))
        assertEquals(LocalDate(2036, 6, 1), LocalDate(2035, 6, 1).puis(Defileur.ANNEE, 3))
        assertEquals(LocalDate(2021, 6, 1), LocalDate(2022, 6, 1).puis(Defileur.ANNEE, -3))
    }

    @Test
    fun chaque_mois_a_ses_jours() {
        assertEquals(listOf(31, 28, 30), listOf(12, 2, 4).map { LocalDate(2026, it, 1).joursDuMois() })
    }
}
