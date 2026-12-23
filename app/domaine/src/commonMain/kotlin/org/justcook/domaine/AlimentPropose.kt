package org.justcook.domaine

import kotlin.uuid.Uuid

// Deviner l'aliment d'un produit par les mots de sa fiche
// (docs/specs/code-barres.md, règles 10 à 14 ; ADR-0029).

/** Les textes d'une fiche qui nomment le produit, dans la langue de l'app. */
data class ProduitNomme(
    val nom: String? = null,
    val nomGenerique: String? = null,
    /** De la plus large à la plus précise. */
    val categories: List<String> = emptyList(),
)

/** Trois aliments au plus ; [certain], il n'y en a qu'un, et l'app ne demande rien. */
data class AlimentsProposes(val aliments: List<Uuid>, val certain: Boolean) {
    /** Celui que la ligne porte sans rien demander. */
    val sur: Uuid? get() = aliments.firstOrNull().takeIf { certain }
}

private const val CHOIX = 3

/** Un texte de la fiche, par ses mots ; [estUnNom] : le nom du produit, et non une catégorie. */
private class TexteLu(val mots: List<String>, val estUnNom: Boolean)

/** Un nom d'aliment retrouvé dans la fiche ; [texte] est le rang du plus précis des textes qui le portent. */
private class NomRetrouve(val aliment: Uuid, val mots: List<String>, val texte: Int)

/** Les aliments de cette liste que la fiche d'un [produit] désigne, dans [langue]. */
fun List<Aliment>.proposer(produit: ProduitNomme, langue: String): AlimentsProposes {
    val textes = produit.textes()
    val noms = flatMap { aliment ->
        (aliment.synonymes[langue].orEmpty() + aliment.nom(langue)).map { aliment.id to it.motsCompares() }
    }.filter { (_, mots) -> mots.isNotEmpty() }

    fun retrouver(convient: (nom: List<String>, texte: TexteLu) -> Boolean): List<Uuid> =
        noms.map { (aliment, mots) -> NomRetrouve(aliment, mots, textes.indexOfLast { convient(mots, it) }) }
            .filter { it.texte >= 0 }
            .ranger()

    val convenus = retrouver { nom, texte ->
        nom == texte.mots || (texte.estUnNom && nom.size > 1 && nom.ouvre(texte))
    }
    val montres = convenus.ifEmpty { retrouver { nom, texte -> nom.ouvre(texte) } }
    return AlimentsProposes(montres.take(CHOIX), certain = convenus.size == 1)
}

/** Du plus large au plus précis : les catégories, puis le nom générique, puis le nom. */
private fun ProduitNomme.textes(): List<TexteLu> =
    categories.map { TexteLu(it.motsCompares(), estUnNom = false) } +
        listOfNotNull(nomGenerique, nom).map { TexteLu(it.motsCompares(), estUnNom = true) }

private fun List<String>.ouvre(texte: TexteLu): Boolean = texte.mots.take(size) == this

/** Sans ceux qu'un nom plus long contient ; le plus long d'abord, puis celui du texte le plus précis. */
private fun List<NomRetrouve>.ranger(): List<Uuid> =
    filter { nom -> firstOrNull { it.mots.size > nom.mots.size && it.mots.containsAll(nom.mots) } == null }
        .sortedWith(compareBy({ -it.mots.size }, { -it.texte }))
        .map { it.aliment }
        .distinct()

/**
 * Les articles et les prépositions du français, sans accent : ils ne changent
 * pas l'aliment. « Sans » n'en est pas : il dit le contraire. Une autre langue
 * ajoutera les siens.
 */
private val MOTS_VIDES = setOf(
    "a", "au", "aux", "avec", "d", "dans", "de", "des", "du", "en", "l", "la", "le", "les", "pour", "sur", "un", "une",
)

private val CHIFFRE = Regex("[0-9]")

/** Ses mots, sans accent, sans chiffre, sans article ni préposition, sans la marque du pluriel. */
private fun String.motsCompares(): List<String> = mots()
    .filterNot { it in MOTS_VIDES || CHIFFRE in it }
    .map { it.trimEnd('s', 'x') }
    .filter { it.isNotEmpty() }
    .toList()
