package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.math.ceil

// Ce qu'il reste d'un paquet, tel qu'il se dit (docs/specs/vue-du-stock.md, règle 5).

/** L'état d'un paquet qui ne se compte pas ; l'app dit « pas entamé » d'un paquet fermé. */
enum class EtatDuPaquet(val cle: String) {
    FERME("ferme"),
    ENTAME("entame"),
    PRESQUE_FINI("presque-fini"),
}

/** Ce qu'il reste : un nombre, ou un état. */
sealed interface Reste {
    data class Compte(val nombre: Int) : Reste

    data class EnEtat(val etat: EtatDuPaquet) : Reste
}

/** Au-delà, un paquet ne se compte plus de tête. */
private const val PIECES_AU_PLUS = 12

/**
 * Ce que vaut une pièce d'un paquet qui se compte, un œuf ou un pot de yaourt,
 * dans l'unité de son lot ; rien s'il ne se compte pas. Une pièce [seule], une
 * salade, s'entame plutôt.
 */
fun tailleDUnePiece(dimension: Dimension, range: Quantite, portions: Int?, seule: Boolean = true): Double? = when {
    range !is Precise -> null
    dimension == Dimension.PIECE -> 1.0.takeIf { (range.valeur > 1 || !seule) && range.valeur <= PIECES_AU_PLUS }
    portions != null && portions in 2..PIECES_AU_PLUS -> range.valeur / portions
    else -> null
}

/** Le nombre de pièces de cette [taille] ; une pièce entamée compte pour une. */
internal fun Precise.enPieces(taille: Double): Int = ceil(valeur / taille - NEGLIGEABLE).toInt()

/** Ce [reste] est-il moins que ce qui a été [range] ? */
fun estEntame(range: Quantite, reste: Quantite): Boolean = when (reste) {
    is Quantite.EnNiveau -> reste.niveau != Niveau.PLEIN
    is Precise -> range is Precise && reste.valeur < range.valeur - NEGLIGEABLE
}

/** Reste-t-il plus d'une pièce ? Rangée seule, puis corrigée à deux, elle se compte. */
internal fun Quantite?.plusDUne(): Boolean = this is Precise && valeur > 1

/** Ce que l'app dit d'un paquet dont il reste [reste] sur [range], déjà [ouvert] ou non, et [seul] sur sa ligne. */
fun resteAffiche(dimension: Dimension, range: Quantite, reste: Quantite, ouvert: Boolean, portions: Int? = null, seul: Boolean = true): Reste {
    val taille = tailleDUnePiece(dimension, range, portions, seule = seul && !reste.plusDUne())
    if (taille != null && reste is Precise) return Reste.Compte(reste.enPieces(taille))
    val presqueFini = when (reste) {
        is Quantite.EnNiveau -> reste.niveau == Niveau.PRESQUE_FINI
        is Precise -> range is Precise && reste.valeur < SEUIL_ENTAME * range.valeur - NEGLIGEABLE
    }
    return Reste.EnEtat(
        when {
            presqueFini -> EtatDuPaquet.PRESQUE_FINI
            ouvert || estEntame(range, reste) -> EtatDuPaquet.ENTAME
            else -> EtatDuPaquet.FERME
        },
    )
}
