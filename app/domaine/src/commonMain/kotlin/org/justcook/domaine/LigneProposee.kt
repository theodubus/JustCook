package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise

// Ce que l'écran de validation propose d'un produit, avant toute correction
// (docs/specs/ecran-de-validation.md).

/** Les catégories de frais : au frigo quand elles s'y gardent plus longtemps qu'au placard. */
private val FRAIS = setOf("fruit", "legume", "salade-et-herbe")

/**
 * Où ranger l'aliment : là où l'utilisateur l'a mis la [derniere] fois ; la
 * première, là où ses [durees] le gardent fermé, le placard d'abord.
 */
fun Aliment.emplacementPropose(durees: Map<Emplacement, Conservation>, derniere: Emplacement? = null): Emplacement {
    if (derniere != null) return derniere
    val placard = durees[Emplacement.PLACARD]
    val frigo = durees[Emplacement.FRIGO]
    val mieuxAuFrais = categorie in FRAIS && frigo != null && placard != null && frigo.fermeJoursMin > placard.fermeJoursMin
    return when {
        mieuxAuFrais -> Emplacement.FRIGO
        placard != null -> Emplacement.PLACARD
        frigo != null -> Emplacement.FRIGO
        Emplacement.CONGELATEUR in durees -> Emplacement.CONGELATEUR
        else -> Emplacement.PLACARD
    }
}

/**
 * Ce que contient un paquet : le [contenu] du produit, dans l'unité de
 * l'aliment ; « plein » s'il manque ou ne se convertit pas. Le conditionnement
 * type n'est qu'un ordre de grandeur, et ne passe pas pour un contenu lu.
 */
fun Aliment.quantiteProposee(contenu: Precise?): Quantite {
    val plein = Quantite.EnNiveau(Niveau.PLEIN)
    if (contenu == null || contenu.valeur == 0.0) return plein
    val saisie = QuantiteSaisie.Chiffree(contenu.valeur, contenu.unite.cle)
    return when (val converti = convertir(saisie, dimension.unite, mesures)) {
        is Resultat.Valeur -> converti.valeur
        is Resultat.Refuse -> plein
    }
}
