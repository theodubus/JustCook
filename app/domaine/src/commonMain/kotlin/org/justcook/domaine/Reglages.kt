package org.justcook.domaine

/** Ce que l'utilisateur a réglé sur cet appareil. */
data class Reglages(
    /** Chercher dans Open Food Facts un produit que l'appareil ne connaît pas : son code-barres sort du téléphone. */
    val openFoodFacts: Boolean = true,
)
