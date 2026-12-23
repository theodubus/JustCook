package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise

// Les conversions d'unités par aliment (docs/specs/conversions.md). Elles se
// font à la saisie : seules les unités de base se stockent.

/** Une quantité telle qu'elle se dit, dans une recette ou à la voix, avant sa conversion. */
sealed interface QuantiteSaisie {
    /** [unite] est la clé d'une unité courante (`kg`) ou d'une mesure de cuisine (`cuillere-a-soupe`). */
    data class Chiffree(val valeur: Double, val unite: String) : QuantiteSaisie

    data class EnNiveau(val niveau: Niveau) : QuantiteSaisie
}

/** Ce qu'un aliment sait de lui-même pour se convertir ; ce qui manque ne se devine pas. */
data class MesuresDeLAliment(
    val densiteGParMl: Double? = null,
    val poidsPieceG: Double? = null,
    /** Ce que vaut une mesure de cuisine pour cet aliment, par la clé de la mesure. */
    val equivalences: Map<String, Precise> = emptyMap(),
    val conditionnementType: Precise? = null,
) {
    init {
        for (facteur in listOfNotNull(densiteGParMl, poidsPieceG)) {
            require(facteur.isFinite() && facteur > 0) { "une densité ou un poids est un nombre positif : $facteur" }
        }
    }
}

internal val UNITES_COURANTES = mapOf(
    "mg" to Precise(0.001, UniteDeBase.GRAMME),
    "g" to Precise(1.0, UniteDeBase.GRAMME),
    "kg" to Precise(1000.0, UniteDeBase.GRAMME),
    "ml" to Precise(1.0, UniteDeBase.MILLILITRE),
    "cl" to Precise(10.0, UniteDeBase.MILLILITRE),
    "dl" to Precise(100.0, UniteDeBase.MILLILITRE),
    "l" to Precise(1000.0, UniteDeBase.MILLILITRE),
    "piece" to Precise(1.0, UniteDeBase.PIECE),
)

/** Les mesures de cuisine standard, quand l'aliment ne dit pas ce qu'elles valent pour lui. */
private val MESURES_STANDARD = mapOf(
    "cuillere-a-soupe" to Precise(15.0, UniteDeBase.MILLILITRE),
    "cuillere-a-cafe" to Precise(5.0, UniteDeBase.MILLILITRE),
)

/**
 * Convertit une quantité vers une unité de base, à pleine précision :
 * l'affichage arrondit. [conditionnement] est celui du lot, pour estimer un
 * niveau ; à défaut, celui de l'aliment sert.
 */
fun convertir(
    quantite: QuantiteSaisie,
    vers: UniteDeBase,
    aliment: MesuresDeLAliment = MesuresDeLAliment(),
    conditionnement: Precise? = null,
): Resultat<Precise> {
    val (nombre, unite) = when (quantite) {
        is QuantiteSaisie.Chiffree -> {
            if (!estUneQuantite(quantite.valeur)) return Resultat.Refuse(Refus.QUANTITE_INVALIDE)
            val unite = UNITES_COURANTES[quantite.unite]
                ?: aliment.equivalences[quantite.unite]
                ?: MESURES_STANDARD[quantite.unite]
                ?: return Resultat.Refuse(Refus.UNITE_INCONNUE)
            quantite.valeur to unite
        }
        is QuantiteSaisie.EnNiveau -> {
            val contenant = conditionnement ?: aliment.conditionnementType
                ?: return Resultat.Refuse(Refus.CONDITIONNEMENT_INCONNU)
            quantite.niveau.fraction to contenant
        }
    }
    val facteur = aliment.facteur(unite.unite, vers) ?: return Resultat.Refuse(Refus.CONVERSION_IMPOSSIBLE)
    return Resultat.Valeur(Precise(nombre * unite.valeur * facteur, vers))
}

/** Combien d'unités [vers] vaut une unité [de] ; `null` quand l'aliment n'en dit pas assez. */
private fun MesuresDeLAliment.facteur(de: UniteDeBase, vers: UniteDeBase): Double? {
    if (de == vers) return 1.0
    val depart = grammesPar(de) ?: return null
    val arrivee = grammesPar(vers) ?: return null
    return depart / arrivee
}

private fun MesuresDeLAliment.grammesPar(unite: UniteDeBase): Double? = when (unite) {
    UniteDeBase.GRAMME -> 1.0
    UniteDeBase.MILLILITRE -> densiteGParMl
    UniteDeBase.PIECE -> poidsPieceG
}
