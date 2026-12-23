package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.uuid.Uuid

// L'aliment que l'utilisateur crée quand aucun ne va
// (docs/specs/code-barres.md, règle 18).

/** Vrai si un aliment porte déjà ce [nom], ou l'a pour synonyme : en créer un autre ferait un doublon. */
fun List<Aliment>.portentDeja(nom: String, langue: String): Boolean =
    flatMap { it.synonymes[langue].orEmpty() + it.nom(langue) }.firstOrNull { it.equals(nom.trim(), ignoreCase = true) } != null

/**
 * Un aliment de la catégorie d'[alimentType], dont il prend le rayon ; il se
 * conserve comme lui ([durees]). Il se compte dans l'unité du [contenu] lu sur
 * le paquet, à défaut comme lui.
 */
fun creerAliment(id: Uuid, versions: Versions, nom: String, langue: String, alimentType: Aliment, contenu: Precise?): Aliment {
    val affiche = nom.trim()
    return Aliment(
        id = id,
        versions = versions,
        cle = null,
        noms = mapOf("fr" to affiche, langue to affiche),
        categorie = alimentType.categorie,
        rayon = alimentType.rayon,
        dimension = Dimension.entries.firstOrNull { it.unite == contenu?.unite } ?: alimentType.dimension,
        origine = Origine.UTILISATEUR,
    )
}
