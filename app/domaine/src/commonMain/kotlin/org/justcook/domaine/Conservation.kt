package org.justcook.domaine

/**
 * La conservation de l'aliment à [emplacement]. Celui que l'utilisateur a créé
 * sans durée prend celles de [alimentType], l'aliment type de sa catégorie.
 * Un aliment du référentiel, jamais : là où il n'a pas de durée, sa source le
 * déconseille ou ne la chiffre pas.
 */
fun Aliment.conservationA(emplacement: Emplacement, alimentType: Aliment?): Resultat<Conservation> {
    val sansDuree = origine == Origine.UTILISATEUR && conservation.isEmpty()
    val durees = if (sansDuree) alimentType?.conservation.orEmpty() else conservation
    return durees[emplacement]?.let { Resultat.Valeur(it) } ?: Resultat.Refuse(Refus.CONSERVATION_INCONNUE)
}
