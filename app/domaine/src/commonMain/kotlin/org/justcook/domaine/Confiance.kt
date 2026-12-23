package org.justcook.domaine

import kotlin.math.pow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

// La confiance d'un lot (docs/specs/confiance.md) : calculée, jamais stockée (ADR-0006).

/** D'où vient une saisie, et la confiance qu'elle donne au moment où elle se fait. */
enum class Source(val cle: String, val confiance: Double) {
    TICKET("ticket", 0.95),
    PHOTO("photo", 0.9),
    CODE_BARRES("code-barres", 1.0),
    VOIX("voix", 0.9),
    RECETTE("recette", 0.85),
    ESTIMATION("estimation", 0.6),
    RECONCILIATION("reconciliation", 1.0),
    SAISIE("saisie", 0.95),
}

/** Ce que l'app dit d'un lot : d'un lot probable, « probablement ». */
enum class Degre(val cle: String) {
    SUR("sur"),
    PROBABLE("probable"),
    INCERTAIN("incertain"),
}

/** La confiance d'un lot, entre 0 et 1. */
data class Confiance(val valeur: Double) {
    init {
        require(valeur in 0.0..1.0) { "une confiance est entre 0 et 1 : $valeur" }
    }

    val degre: Degre
        get() = when {
            valeur >= 0.8 -> Degre.SUR
            valeur >= 0.5 -> Degre.PROBABLE
            else -> Degre.INCERTAIN
        }
}

/** La catégorie des surgelés, au référentiel. */
private const val SURGELES = "surgele"

/** Celle du frais : l'app doute vite d'une catégorie que sa version ne connaît plus. */
private const val DEMI_VIE_INCONNUE = 3.0

/**
 * En combien de jours la confiance d'un lot de cette [categorie] baisse de
 * moitié ; au congélateur, à la vitesse des surgelés, quel que soit l'aliment.
 */
fun List<Categorie>.demiVieJours(categorie: String, emplacement: Emplacement): Double {
    val cle = if (emplacement == Emplacement.CONGELATEUR) SURGELES else categorie
    return firstOrNull { it.cle == cle }?.demiVieJours ?: DEMI_VIE_INCONNUE
}

/**
 * La confiance, à [heure], d'un lot confirmé pour la dernière fois à
 * [confirmeLe] : elle baisse de moitié à chaque demi-vie de sa catégorie.
 */
fun calculerConfiance(confirmeLe: Instant, confirmePar: Source, demiVieJours: Double, heure: Instant): Confiance {
    require(demiVieJours > 0) { "une demi-vie est positive : $demiVieJours" }
    // Une confirmation datée après l'heure compte comme faite à cette heure.
    val age = (heure - confirmeLe).coerceAtLeast(Duration.ZERO)
    return Confiance(confirmePar.confiance * 0.5.pow(age / 1.days / demiVieJours))
}
