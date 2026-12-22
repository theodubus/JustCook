package org.justcook.domaine

/** Les refus que les règles nomment, par la clé que portent les cas d'essai. */
enum class Refus(val cle: String) {
    CONDITIONNEMENT_INCONNU("conditionnement-inconnu"),
    CONVERSION_IMPOSSIBLE("conversion-impossible"),
    QUANTITE_INVALIDE("quantite-invalide"),
    UNITE_INCONNUE("unite-inconnue"),
}

/** Ce qu'une règle rend : une valeur, ou un refus nommé, jamais une valeur devinée. */
sealed interface Resultat<out T> {
    data class Valeur<T>(val valeur: T) : Resultat<T>

    data class Refuse(val refus: Refus) : Resultat<Nothing>
}
