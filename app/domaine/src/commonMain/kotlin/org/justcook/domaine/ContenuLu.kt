package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise

// Lire le contenu d'un paquet sur sa fiche (docs/specs/code-barres.md, règle 15).

/** Comment une fiche écrit chaque unité, sans accent ni pluriel, et la clé de l'unité courante. */
private val ECRITURES = mapOf(
    "g" to "g", "gr" to "g", "gramme" to "g",
    "kg" to "kg", "kilo" to "kg",
    "ml" to "ml", "cl" to "cl", "dl" to "dl",
    "l" to "l", "litre" to "l",
    "oeuf" to "piece", "piece" to "piece", "unite" to "piece",
)

/** « 250 g », « 1,5L » ou « 4 x 125 g », au début du texte ; six chiffres au plus, au-delà c'est une erreur. */
private val CONTENU = Regex("""^\s*(?:(\d{1,6})\s*[x×*]\s*)?(\d{1,6}(?:[.,]\d{1,6})?)\s*([a-z]+)""")

/**
 * Ce que contient un paquet, en unité de base : ce que dit le [texte] de sa
 * fiche, à défaut le [chiffre] calculé par la base, qui se trompe parfois.
 */
fun lireContenu(texte: String?, chiffre: Precise? = null): Resultat<Precise> {
    val contenu = listOfNotNull(texte?.contenu(), chiffre).firstOrNull { it.valeur > 0 }
    return if (contenu == null) Resultat.Refuse(Refus.CONTENU_INCONNU) else Resultat.Valeur(contenu)
}

/** Combien de portions a un paquet (« 4 x 125 g ») ; rien quand le [texte] n'en dit pas plusieurs. */
fun lirePortions(texte: String?): Int? =
    texte?.let { CONTENU.find(it.sansAccent()) }?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it > 1 }

private fun String.contenu(): Precise? {
    val (portions, nombre, ecriture) = CONTENU.find(sansAccent())?.destructured ?: return null
    val unite = ECRITURES[ecriture.removeSuffix("s")]?.let(UNITES_COURANTES::get) ?: return null
    val valeur = nombre.replace(',', '.').toDouble() * unite.valeur
    return Precise(if (portions.isEmpty()) valeur else portions.toInt() * valeur, unite.unite)
}
