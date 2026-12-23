package org.justcook.domaine

// Ce qu'une base de produits du commerce répond d'un code-barres
// (docs/specs/code-barres.md, règles 6 à 8). Le domaine ne sait pas laquelle.

sealed interface ReponseSurUnProduit {
    /** Sa fiche : ce que dit l'[emballage], et les [noms] d'où l'aliment se devine. */
    data class Trouve(val emballage: Emballage, val noms: ProduitNomme) : ReponseSurUnProduit

    /** La base ne le connaît pas, ou n'en dit rien : la demande ne se refait pas. */
    data object Inconnu : ReponseSurUnProduit

    /** Pas de réseau, ou pas de réponse à temps : la demande se refera. */
    data object SansReponse : ReponseSurUnProduit
}
