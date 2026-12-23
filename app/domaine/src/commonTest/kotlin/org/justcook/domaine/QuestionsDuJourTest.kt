package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** Ce que les cas en données de docs/specs/questions-du-jour.cas.json ne disent pas. */
class QuestionsDuJourTest {
    private val heure = Instant.parse("2026-11-10T18:00:00Z")

    private fun lot(id: String, derniereQuestionLe: Instant? = null, demiVieJours: Double = 3.0) = LotAVerifier(
        id = id,
        confiance = Confiance(0.5),
        demiVieJours = demiVieJours,
        entame = false,
        cher = false,
        etatDlc = EtatDlc.OK,
        derniereQuestionLe = derniereQuestionLe,
    )

    @Test
    fun le_delai_se_compte_a_la_seconde() {
        val lots = listOf(lot("trop-tot", heure - 3.days + 1.seconds), lot("a-temps", heure - 3.days))
        assertEquals(listOf("a-temps"), choisirQuestions(lots, 0, heure))
    }

    @Test
    fun ce_qui_se_garde_plus_de_sept_jours_ne_se_demande_pas() {
        val lots = listOf(lot("yaourt", demiVieJours = 7.0), lot("pates", demiVieJours = 7.01))
        assertEquals(listOf("yaourt"), choisirQuestions(lots, 0, heure))
    }

    @Test
    fun l_ordre_d_arrivee_des_lots_ne_compte_pas() {
        val lots = listOf(lot("c"), lot("a"), lot("b"))
        for (ordre in listOf(lots, lots.reversed(), lots.sortedBy { it.id })) {
            assertEquals(listOf("a", "b", "c"), choisirQuestions(ordre, 0, heure))
        }
    }
}
