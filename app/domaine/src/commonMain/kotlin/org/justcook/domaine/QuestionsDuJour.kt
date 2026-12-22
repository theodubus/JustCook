package org.justcook.domaine

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

// Les questions du jour (docs/specs/confiance.md) : rares, à l'ouverture de
// l'app, sur ce qui périme et a pu être fini (D-0023).

/** Où en est un lot de sa date de péremption, du plus au moins urgent. */
enum class EtatDlc(val cle: String) {
    DOUTEUX("douteux"),
    PRESSE("presse"),
    OK("ok"),
}

/** Ce que le choix des questions regarde d'un lot. */
data class LotAVerifier(
    val id: String,
    val confiance: Confiance,
    val demiVieJours: Double,
    val entame: Boolean,
    val cher: Boolean,
    val etatDlc: EtatDlc,
    val derniereQuestionLe: Instant? = null,
)

private const val QUESTIONS_PAR_JOUR = 2
private const val DEMI_VIE_PERISSABLE_JOURS = 7.0
private val DELAI_ENTRE_QUESTIONS = 3.days

/** Les lots à demander aujourd'hui, dans l'ordre, par leur identifiant. */
fun choisirQuestions(lots: Collection<LotAVerifier>, dejaPoseesAujourdhui: Int, heure: Instant): List<String> =
    lots.filter { it.confiance.degre != Degre.SUR && it.vautUneQuestion() && !it.vientDEtreDemande(heure) }
        .sortedWith(compareBy({ it.etatDlc }, { it.confiance.valeur }, { it.id }))
        .take((QUESTIONS_PAR_JOUR - dejaPoseesAujourdhui).coerceAtLeast(0))
        .map { it.id }

/** Ce qui se garde, fermé et bon marché, ne se demande jamais. */
private fun LotAVerifier.vautUneQuestion() = demiVieJours <= DEMI_VIE_PERISSABLE_JOURS || entame || cher

private fun LotAVerifier.vientDEtreDemande(heure: Instant) =
    derniereQuestionLe != null && heure - derniereQuestionLe < DELAI_ENTRE_QUESTIONS
