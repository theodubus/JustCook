package org.justcook.domaine

/** Les refus que les règles nomment, par la clé que portent les cas d'essai. */
enum class Refus(val cle: String) {
    ANNULATION_INVALIDE("annulation-invalide"),
    CONDITIONNEMENT_INCONNU("conditionnement-inconnu"),
    CONSERVATION_INCONNUE("conservation-inconnue"),
    CONTENU_INCONNU("contenu-inconnu"),
    CONVERSION_IMPOSSIBLE("conversion-impossible"),
    FORME_INCOMPATIBLE("forme-incompatible"),
    QUANTITE_INVALIDE("quantite-invalide"),
    UNITE_INCOMPATIBLE("unite-incompatible"),
    UNITE_INCONNUE("unite-inconnue"),
}

/** Ce qu'une règle rend : une valeur, ou un refus nommé, jamais une valeur devinée. */
sealed interface Resultat<out T> {
    data class Valeur<T>(val valeur: T) : Resultat<T>

    data class Refuse(val refus: Refus) : Resultat<Nothing>
}

/** Transforme la valeur ; un refus reste tel quel. */
internal fun <T, R> Resultat<T>.transformer(suite: (T) -> R): Resultat<R> = when (this) {
    is Resultat.Valeur -> Resultat.Valeur(suite(valeur))
    is Resultat.Refuse -> this
}
