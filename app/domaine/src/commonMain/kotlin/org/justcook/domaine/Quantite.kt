package org.justcook.domaine

/** Les seules unités qui se stockent, une par dimension : masse, volume, pièce. */
enum class UniteDeBase(val cle: String) {
    GRAMME("g"),
    MILLILITRE("ml"),
    PIECE("piece"),
}

/** Un niveau constaté à l'œil, et la fraction du conditionnement qu'il vaut. */
enum class Niveau(val cle: String, val fraction: Double) {
    PLEIN("plein", 1.0),
    ENTAME("entame", 0.5),
    PRESQUE_FINI("presque-fini", 0.15);

    /** Ce que le niveau vaut dans un conditionnement [plein]. */
    internal fun estimer(plein: Quantite.Precise) = Quantite.Precise(fraction * plein.valeur, plein.unite)
}

/** Une quantité telle qu'elle se stocke : précise, ou un niveau, jamais les deux (ADR-0005). */
sealed interface Quantite {
    data class Precise(val valeur: Double, val unite: UniteDeBase) : Quantite {
        init {
            require(estUneQuantite(valeur)) { "une quantité est un nombre positif ou nul : $valeur" }
        }
    }

    data class EnNiveau(val niveau: Niveau) : Quantite
}

/** Un nombre fini, positif ou nul. */
internal fun estUneQuantite(valeur: Double): Boolean = valeur.isFinite() && valeur >= 0
