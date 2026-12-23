package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.math.max
import kotlin.time.Instant

// Le stock d'un lot, calculé depuis son journal (docs/specs/stock-journal.md) :
// il ne s'écrit jamais (ADR-0004).

/** La forme dans laquelle le stock d'un lot se compte ; le conditionnement fait passer d'un niveau à une quantité. */
sealed interface ModeDuLot {
    val conditionnement: Precise?

    data class Precis(val unite: UniteDeBase, override val conditionnement: Precise? = null) : ModeDuLot

    data class EnNiveau(override val conditionnement: Precise? = null) : ModeDuLot
}

/** Une entrée immuable du journal d'un lot : une erreur se corrige par un mouvement nouveau. */
sealed interface Mouvement {
    val id: String
    val horodatage: Instant

    data class Ajout(
        override val id: String,
        override val horodatage: Instant,
        val quantite: Quantite,
    ) : Mouvement

    /** Ce qui quitte le lot ; sans quantité, tout ce qui reste. */
    sealed interface Sortie : Mouvement {
        val quantite: Quantite?
    }

    data class Consommation(
        override val id: String,
        override val horodatage: Instant,
        override val quantite: Quantite? = null,
    ) : Sortie

    data class Perte(
        override val id: String,
        override val horodatage: Instant,
        override val quantite: Quantite? = null,
    ) : Sortie

    /** La quantité ou le niveau constaté, qui remplace le calcul. */
    data class Ajustement(
        override val id: String,
        override val horodatage: Instant,
        val quantite: Quantite,
    ) : Mouvement

    /** Le stock calculé est confirmé tel quel. */
    data class Confirmation(override val id: String, override val horodatage: Instant) : Mouvement

    /** Le mouvement [annuleId] ne compte plus. */
    data class Annulation(
        override val id: String,
        override val horodatage: Instant,
        val annuleId: String,
    ) : Mouvement
}

/** Ce qui reste d'un lot, dans la forme du lot ; aucune quantité quand il est épuisé. */
data class Stock(val quantite: Quantite?) {
    val epuise: Boolean get() = quantite == null
}

/** En dessous, un reste n'est que l'arrondi du calcul : le lot est épuisé (ADR-0020). */
internal const val NEGLIGEABLE = 1e-6

// Les milieux entre les fractions des niveaux : un reste prend le niveau le plus proche.
private const val SEUIL_PLEIN = 0.75
internal const val SEUIL_ENTAME = 0.325

/**
 * Le stock du lot à [heure]. Le [journal] est un ensemble : ni l'ordre où les
 * mouvements arrivent, ni un mouvement reçu deux fois n'y changent rien.
 */
fun calculerStock(lot: ModeDuLot, journal: Set<Mouvement>, heure: Instant): Resultat<Stock> {
    val passes = journal.passes(heure)
    val effets = passes.filter { it !is Mouvement.Annulation }
    if (!effets.map { it.id }.containsAll(passes.annules())) return Resultat.Refuse(Refus.ANNULATION_INVALIDE)
    val comptes = passes.comptes()
    return when (lot) {
        is ModeDuLot.Precis -> comptes.rejouer(0.0, lot::apres)
            .transformer { reste -> Stock(if (reste < NEGLIGEABLE) null else Precise(reste, lot.unite)) }
        is ModeDuLot.EnNiveau -> comptes.rejouer(null, lot::apres)
            .transformer { niveau -> Stock(niveau?.let { Quantite.EnNiveau(it) }) }
    }
}

/** Les mouvements qui ont eu lieu à [heure]. */
internal fun Set<Mouvement>.passes(heure: Instant): List<Mouvement> = filter { it.horodatage <= heure }

/** Ceux qui comptent, dans leur ordre : ni les annulations, ni ce qu'elles annulent. */
internal fun List<Mouvement>.comptes(): List<Mouvement> {
    val annules = annules()
    return filter { it !is Mouvement.Annulation && it.id !in annules }.sortedWith(compareBy({ it.horodatage }, { it.id }))
}

/** Deux annulations du même mouvement comptent pour une (ADR-0021). */
private fun List<Mouvement>.annules(): Set<String> = filterIsInstance<Mouvement.Annulation>().map { it.annuleId }.toSet()

/** Applique les mouvements un à un, jusqu'au premier refus. */
private fun <T> List<Mouvement>.rejouer(depart: T, apres: (T, Mouvement) -> Resultat<T>): Resultat<T> =
    fold<Mouvement, Resultat<T>>(Resultat.Valeur(depart)) { etat, mouvement ->
        when (etat) {
            is Resultat.Valeur -> apres(etat.valeur, mouvement)
            is Resultat.Refuse -> etat
        }
    }

private fun ModeDuLot.Precis.apres(reste: Double, mouvement: Mouvement): Resultat<Double> = when (mouvement) {
    is Mouvement.Ajout -> valeurDe(mouvement.quantite).transformer { reste + it }
    is Mouvement.Sortie -> when (val sortie = mouvement.quantite) {
        null -> Resultat.Valeur(0.0)
        else -> valeurDe(sortie).transformer { max(0.0, reste - it) }
    }
    is Mouvement.Ajustement -> when (val constat = mouvement.quantite) {
        is Precise -> valeurDe(constat)
        is Quantite.EnNiveau -> when (val plein = conditionnement) {
            null -> Resultat.Refuse(Refus.CONDITIONNEMENT_INCONNU)
            else -> valeurDe(constat.niveau.estimer(plein))
        }
    }
    is Mouvement.Confirmation, is Mouvement.Annulation -> Resultat.Valeur(reste)
}

/** La quantité dans l'unité du lot : la conversion s'est faite à la saisie. */
private fun ModeDuLot.Precis.valeurDe(quantite: Quantite): Resultat<Double> = when (quantite) {
    is Quantite.EnNiveau -> Resultat.Refuse(Refus.FORME_INCOMPATIBLE)
    is Precise ->
        if (quantite.unite == unite) Resultat.Valeur(quantite.valeur) else Resultat.Refuse(Refus.UNITE_INCOMPATIBLE)
}

private fun ModeDuLot.EnNiveau.apres(niveau: Niveau?, mouvement: Mouvement): Resultat<Niveau?> = when (mouvement) {
    is Mouvement.Ajout -> niveauDe(mouvement.quantite)
    is Mouvement.Ajustement -> niveauDe(mouvement.quantite)
    is Mouvement.Sortie -> when (val sortie = mouvement.quantite) {
        null -> Resultat.Valeur(null)
        is Quantite.EnNiveau -> Resultat.Refuse(Refus.FORME_INCOMPATIBLE)
        is Precise -> apresSortie(niveau, sortie)
    }
    is Mouvement.Confirmation, is Mouvement.Annulation -> Resultat.Valeur(niveau)
}

private fun niveauDe(quantite: Quantite): Resultat<Niveau?> = when (quantite) {
    is Quantite.EnNiveau -> Resultat.Valeur(quantite.niveau)
    is Precise -> Resultat.Refuse(Refus.FORME_INCOMPATIBLE)
}

private fun ModeDuLot.EnNiveau.apresSortie(niveau: Niveau?, sortie: Precise): Resultat<Niveau?> {
    val plein = conditionnement ?: return Resultat.Refuse(Refus.CONDITIONNEMENT_INCONNU)
    if (sortie.unite != plein.unite) return Resultat.Refuse(Refus.UNITE_INCOMPATIBLE)
    val avant = niveau?.estimer(plein)?.valeur ?: 0.0
    val reste = avant - sortie.valeur
    fun atteint(seuil: Double) = reste >= seuil * plein.valeur - NEGLIGEABLE
    return Resultat.Valeur(
        when {
            reste < NEGLIGEABLE -> null
            atteint(SEUIL_PLEIN) -> Niveau.PLEIN
            atteint(SEUIL_ENTAME) -> Niveau.ENTAME
            else -> Niveau.PRESQUE_FINI
        },
    )
}
