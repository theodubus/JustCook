package org.justcook.domaine

/**
 * Où se range un lot. La clé est celle du modèle de données
 * (docs/specs/modele-de-donnees.md) ; son nom affiché vient du catalogue.
 */
enum class Emplacement(val cle: String) {
    FRIGO("frigo"),
    PLACARD("placard"),
    CONGELATEUR("congelateur"),
}
