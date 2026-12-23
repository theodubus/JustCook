package org.justcook.domaine

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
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

private const val QUESTIONS_PAR_JOUR = 5
private const val DEMI_VIE_PERISSABLE_JOURS = 7.0
private val DELAI_ENTRE_QUESTIONS = 3.days

/** Les douteux d'abord, puis ce qui presse ; à égalité, le moins sûr. */
private val PAR_URGENCE = compareBy<LotAVerifier>({ it.etatDlc }, { it.confiance.valeur }, { it.id })

/** Les lots à demander aujourd'hui, dans l'ordre, par leur identifiant. */
fun choisirQuestions(lots: Collection<LotAVerifier>, dejaPoseesAujourdhui: Int, heure: Instant): List<String> =
    lots.filter { it.confiance.degre != Degre.SUR && it.vautUneQuestion() && !it.vientDEtreDemande(heure) }
        .sortedWith(PAR_URGENCE)
        .take((QUESTIONS_PAR_JOUR - dejaPoseesAujourdhui).coerceAtLeast(0))
        .map { it.id }

/** Ce qui se garde, fermé et bon marché, ne se demande jamais. */
private fun LotAVerifier.vautUneQuestion() = demiVieJours <= DEMI_VIE_PERISSABLE_JOURS || entame || cher

private fun LotAVerifier.vientDEtreDemande(heure: Instant) =
    derniereQuestionLe != null && heure - derniereQuestionLe < DELAI_ENTRE_QUESTIONS

// « Il en reste ? » (docs/specs/vue-du-stock.md, règles 8, 9 et 11) : une
// question parle d'une ligne de la vue.

/** Ce dont parle une question sur la ligne : toutes les pièces de ce qui se compte, sinon le premier à finir. */
val LigneDeStock.paquetsDemandes: List<Paquet> get() = if (seCompte) paquets else listOf(premier)

private fun LigneDeStock.aVerifier(fuseau: TimeZone) = LotAVerifier(
    id = premier.lot.id.toString(),
    confiance = Confiance(paquetsDemandes.map { it.confiance.valeur }.min()),
    demiVieJours = premier.demiVieJours,
    entame = premier.entame,
    cher = premier.cher,
    etatDlc = if (seCompte) etatDlc else premier.peremption?.etat ?: EtatDlc.OK,
    derniereQuestionLe = paquetsDemandes.mapNotNull { it.lot.questionLe }.maxOrNull()?.atStartOfDayIn(fuseau),
)

/** Les lignes à demander, la plus pressante d'abord, quand la liste du jour n'est pas encore faite. */
fun List<LigneDeStock>.aDemander(heure: Instant, fuseau: TimeZone): List<LigneDeStock> {
    val parId = associateBy { it.premier.lot.id.toString() }
    return choisirQuestions(map { it.aVerifier(fuseau) }, dejaPoseesAujourdhui = 0, heure).map(parId::getValue)
}

/** Celles que la liste d'aujourd'hui demande encore : ce qui a changé depuis en est sorti. */
fun List<LigneDeStock>.demandeesLe(aujourdhui: LocalDate, fuseau: TimeZone): List<LigneDeStock> =
    filter { ligne ->
        ligne.paquetsDemandes.asSequence().all { it.lot.questionLe == aujourdhui && it.lot.confirmeLe.toLocalDateTime(fuseau).date < aujourdhui }
    }.map { it to it.aVerifier(fuseau) }.sortedWith(compareBy(PAR_URGENCE) { it.second }).map { it.first }

/** Pourquoi l'app demande ; les mots sont au catalogue. */
sealed interface Raison {
    /** Il en restait [nombre], la dernière fois que ce fut sûr, le [date]. */
    data class Restait(val nombre: Int, val date: LocalDate) : Raison

    data object AFinirAujourdhui : Raison

    data class Ouvert(val date: LocalDate) : Raison

    data class Achete(val date: LocalDate) : Raison
}

fun LigneDeStock.raison(heure: Instant, fuseau: TimeZone): Raison {
    val confirme = paquetsDemandes.map { it.lot.confirmeLe }.min().toLocalDateTime(fuseau).date
    val ouvert = premier.lot.ouvertLe
    return when {
        seCompte -> Raison.Restait(paquets.sumOf { it.pieces }, confirme)
        premier.peremption?.let { it.etat != EtatDlc.DOUTEUX && it.dlc.date == heure.toLocalDateTime(fuseau).date } == true -> Raison.AFinirAujourdhui
        ouvert != null -> Raison.Ouvert(ouvert)
        else -> Raison.Achete(premier.lot.acheteLe ?: confirme)
    }
}
