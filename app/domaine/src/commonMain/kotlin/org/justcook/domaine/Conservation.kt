package org.justcook.domaine

/**
 * Combien de temps l'aliment se garde, partout où on le sait. Celui que
 * l'utilisateur a créé sans durée prend celles de [alimentType], l'aliment type
 * de sa catégorie. Un aliment du référentiel, jamais : là où il n'a pas de
 * durée, sa source le déconseille ou ne la chiffre pas.
 */
fun Aliment.durees(alimentType: Aliment?): Map<Emplacement, Conservation> {
    val sansDuree = origine == Origine.UTILISATEUR && conservation.isEmpty()
    return if (sansDuree) alimentType?.conservation.orEmpty() else conservation
}

/** La conservation de l'aliment à [emplacement], ou un refus là où rien ne la dit. */
fun Aliment.conservationA(emplacement: Emplacement, alimentType: Aliment?): Resultat<Conservation> =
    durees(alimentType)[emplacement]?.let { Resultat.Valeur(it) } ?: Resultat.Refuse(Refus.CONSERVATION_INCONNUE)
