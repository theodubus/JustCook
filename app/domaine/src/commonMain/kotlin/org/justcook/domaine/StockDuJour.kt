package org.justcook.domaine

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Tout ce que l'accueil et « Ce qu'il reste » montrent, à une heure donnée.

/** Ce qu'un mouvement a fait, tel qu'il se dit ; les mots sont au catalogue. */
sealed interface ChangementDit {
    data class Range(val reste: Reste) : ChangementDit

    data object PlusLa : ChangementDit

    /** Des pièces en moins, ou une quantité pour ce qui ne se compte pas. */
    data class DeMoins(val quantite: Quantite, val pieces: Int?) : ChangementDit

    data class IlEnReste(val reste: Reste) : ChangementDit

    data object EncoreLa : ChangementDit
}

/** Un mouvement qui compte, et le paquet qu'il a changé. */
data class Changement(val lotId: Uuid, val mouvementId: String, val nom: String, val le: Instant, val dit: ChangementDit)

/** Un paquet, fini ou non, et son journal. */
data class PaquetEtJournal(val paquet: Paquet, val journal: Set<Mouvement>)

data class StockDuJour(
    val vue: VueDuStock = VueDuStock(),
    /** Ce que l'app demande encore aujourd'hui. */
    val demandees: List<LigneDeStock> = emptyList(),
    /** Tout le stock, le plus probablement utilisé d'abord. */
    val parUsage: List<LigneDeStock> = emptyList(),
    /** Du dernier au premier : tout ce qui est arrivé aux paquets encore là, et récemment aux autres. */
    val changements: List<Changement> = emptyList(),
)

/** Le temps que « Derniers changements » garde un mouvement. */
val CHANGEMENTS_RECENTS = 30.days

fun List<PaquetEtJournal>.stockDuJour(langue: String, heure: Instant, fuseau: TimeZone): StockDuJour {
    val vue = map { it.paquet }.vueDuStock(langue)
    val jours = groupBy({ it.paquet.aliment.id }, { it.journal }).mapValues { joursDeSortie(it.value, heure, fuseau) }
    return StockDuJour(
        vue = vue,
        demandees = vue.lignes.demandeesLe(heure.toLocalDateTime(fuseau).date, fuseau),
        parUsage = vue.ordreDesSorties(jours),
        changements = flatMap { it.changements(langue, heure) }.sortedWith(compareByDescending<Changement> { it.le }.thenByDescending { it.mouvementId }),
    )
}

private fun PaquetEtJournal.changements(langue: String, heure: Instant): List<Changement> =
    journal.passes(heure).comptes()
        .filter { paquet.reste != null || it.horodatage > heure - CHANGEMENTS_RECENTS }
        .mapNotNull { mouvement ->
            paquet.dire(mouvement)?.let { Changement(paquet.lot.id, mouvement.id, paquet.aliment.nom(langue), mouvement.horodatage, it) }
        }

/** Ce que [mouvement] a fait au paquet ; rien d'une annulation. */
internal fun Paquet.dire(mouvement: Mouvement): ChangementDit? = when (mouvement) {
    is Mouvement.Ajout -> ChangementDit.Range(resteDe(mouvement.quantite))
    is Mouvement.Ajustement -> ChangementDit.IlEnReste(resteDe(mouvement.quantite))
    is Mouvement.Sortie -> when (val quantite = mouvement.quantite) {
        null -> ChangementDit.PlusLa
        else -> ChangementDit.DeMoins(quantite, taille?.let { (quantite as? Quantite.Precise)?.enPieces(it) })
    }
    is Mouvement.Confirmation -> ChangementDit.EncoreLa
    is Mouvement.Annulation -> null
}

private fun Paquet.resteDe(quantite: Quantite) =
    resteAffiche(aliment.dimension, range, quantite, ouvert = false, portions = produit?.unitesParPaquet)
