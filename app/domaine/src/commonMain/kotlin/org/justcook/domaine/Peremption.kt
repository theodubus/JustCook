package org.justcook.domaine

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

// La péremption d'un lot (docs/specs/dlc.md) : calculée, jamais stockée.

/** La date d'un lot, lue ou estimée, et ce qu'elle dit de lui ; un lot douteux n'est jamais supprimé. */
data class Peremption(val dlc: Dlc, val etat: EtatDlc)

/** Un lot presse dès deux jours avant sa date. */
private const val JOURS_DE_PRESSE = 2

/** Une date de péremption, et le dernier jour avant le doute. */
private data class Echeance(val dlc: Dlc, val dernierJour: LocalDate)

/**
 * La péremption du lot à [heure], le jour lu dans [fuseau]. [conservation] est
 * celle de son aliment, à son emplacement ; son refus ne gêne pas un lot dont
 * la date s'est lue. Sans date d'achat, le [journal] donne celle du premier ajout ;
 * congelé ou décongelé, sa durée compte de ce jour-là.
 */
fun Lot.peremption(
    journal: Set<Mouvement>,
    conservation: Resultat<Conservation>,
    heure: Instant,
    fuseau: TimeZone,
): Resultat<Peremption> {
    val aujourdhui = heure.toLocalDateTime(fuseau).date
    // Une date estimée que le lot aurait gardée ne fait pas foi : elle se recalcule.
    val ferme = when (dlc?.nature) {
        NatureDlc.REELLE -> Resultat.Valeur(Echeance(dlc, dlc.date))
        NatureDlc.ESTIMEE, null -> conservation.transformer { duree ->
            val achat = gardeDepuis ?: acheteLe ?: entreLe(journal, heure).toLocalDateTime(fuseau).date
            Echeance(duree.dlcEstimee(achat), achat.apres(duree.fermeJoursMax))
        }
    }
    val ouvertJours = (conservation as? Resultat.Valeur)?.valeur?.ouvertJours
    val finOuvert = ouvertJours?.let { ouvertLe?.apres(it) }
    return ferme.transformer { it.ouvertJusquAu(finOuvert) }.transformer { Peremption(it.dlc, it.etat(aujourdhui)) }
}

/** Quand le lot est entré : son premier ajout qui compte ; à défaut, sa création. */
private fun Lot.entreLe(journal: Set<Mouvement>, heure: Instant): Instant =
    journal.passes(heure).comptes().firstOrNull { it is Mouvement.Ajout }?.horodatage ?: versions.creeLe

/** L'ouverture avance la date ou le doute, et ne les repousse jamais. */
private fun Echeance.ouvertJusquAu(fin: LocalDate?): Echeance = when {
    fin == null -> this
    fin < dlc.date -> Echeance(estimee(fin), fin)
    else -> copy(dernierJour = minOf(dernierJour, fin))
}

private fun Echeance.etat(aujourdhui: LocalDate): EtatDlc = when {
    aujourdhui > dernierJour -> EtatDlc.DOUTEUX
    aujourdhui >= dlc.date.minus(JOURS_DE_PRESSE, DateTimeUnit.DAY) -> EtatDlc.PRESSE
    else -> EtatDlc.OK
}

/** La date estimée d'un lot fermé, acheté le jour d'[achat]. */
internal fun Conservation.dlcEstimee(achat: LocalDate) = estimee(achat.apres(fermeJoursMin))

private fun estimee(date: LocalDate) = Dlc(date, NatureDlc.ESTIMEE)

private fun LocalDate.apres(jours: Int) = plus(jours, DateTimeUnit.DAY)
