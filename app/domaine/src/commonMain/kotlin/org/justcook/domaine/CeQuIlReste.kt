package org.justcook.domaine

import kotlin.math.floor

// L'écran « Ce qu'il reste » (docs/specs/vue-du-stock.md, règles 9 à 15) : une
// réponse par ligne, déjà choisie là où l'app demande.

/** Ce qui se dit d'une ligne. */
sealed interface Reponse {
    data object EncoreLa : Reponse

    data object Entame : Reponse

    /** Autant de paquets ne sont plus là, le premier à finir d'abord. */
    data class PlusLa(val paquets: Int = 1) : Reponse

    /** Ce qu'il reste de pièces, tous paquets confondus. */
    data class IlEnReste(val nombre: Int) : Reponse
}

/** Ce que la réponse probable regarde d'un paquet ; [compte] : ses pièces, s'il se compte. */
data class PaquetDemande(val confiance: Confiance, val compte: Int? = null)

/** En dessous, le paquet n'est probablement plus là. */
private const val PROBABLEMENT_LA = 0.5

/** La réponse que l'app choisit d'avance pour des paquets d'une même ligne. */
fun reponseProbable(paquets: List<PaquetDemande>): Reponse {
    val comptes = paquets.mapNotNull { it.compte }
    if (comptes.size < paquets.size) {
        return if (paquets.first().confiance.valeur >= PROBABLEMENT_LA) Reponse.EncoreLa else Reponse.PlusLa()
    }
    val attendu = paquets.sumOf { (it.compte ?: 0) * it.confiance.valeur }
    return Reponse.IlEnReste(floor(attendu + 0.5 + NEGLIGEABLE).toInt())
}

fun LigneDeStock.reponseProbable(): Reponse =
    reponseProbable(paquetsDemandes.map { PaquetDemande(it.confiance, if (seCompte) it.pieces else null) })

/** Ce que l'app demande, ce qu'elle ne demande pas, et ce qui s'en dit déjà. */
data class CeQuIlReste(
    val demandees: List<LigneDeStock> = emptyList(),
    val autres: List<LigneDeStock> = emptyList(),
    val reponses: Map<CleDeLigne, Reponse> = emptyMap(),
) {
    fun reponse(ligne: LigneDeStock): Reponse? = reponses[ligne.cle]

    /** Toucher la réponse choisie l'enlève, sauf là où l'app en attend une. */
    fun repondre(ligne: LigneDeStock, reponse: Reponse): CeQuIlReste =
        if (reponse(ligne)?.memeChoix(reponse) == true) sans(ligne) else copy(reponses = reponses + (ligne.cle to reponse))

    /** « + » et « – » d'une ligne qui se compte ; revenue à ce que dit le stock, elle n'a plus de réponse. */
    fun compter(ligne: LigneDeStock, deplus: Int): CeQuIlReste {
        val enStock = ligne.paquets.sumOf { it.pieces }
        val avant = (reponse(ligne) as? Reponse.IlEnReste)?.nombre ?: enStock
        val nombre = (avant + deplus).coerceAtLeast(0)
        return if (nombre == enStock && ligne !in demandees) sans(ligne) else copy(reponses = reponses + (ligne.cle to Reponse.IlEnReste(nombre)))
    }

    /** « + » et « – » des paquets qui ne sont plus là. */
    fun compterLesPaquets(ligne: LigneDeStock, deplus: Int): CeQuIlReste {
        val avant = reponse(ligne) as? Reponse.PlusLa ?: return this
        return copy(reponses = reponses + (ligne.cle to Reponse.PlusLa((avant.paquets + deplus).coerceIn(1, ligne.paquets.size))))
    }

    /** Les lignes dont au moins un paquet sort du stock, dans l'ordre de l'écran. */
    val sortent: List<LigneDeStock>
        get() = (demandees + autres).filter { ligne -> reponse(ligne).let { it is Reponse.PlusLa || it == Reponse.IlEnReste(0) } }

    /** La ligne entière quitte-t-elle le stock ? */
    fun finit(ligne: LigneDeStock): Boolean = when (val dit = reponse(ligne)) {
        is Reponse.PlusLa -> dit.paquets == ligne.paquets.size
        is Reponse.IlEnReste -> dit.nombre == 0
        Reponse.EncoreLa, Reponse.Entame, null -> false
    }

    private fun sans(ligne: LigneDeStock): CeQuIlReste = if (ligne in demandees) this else copy(reponses = reponses - ligne.cle)
}

/** Le même bouton : le nombre de paquets se règle à part. */
private fun Reponse.memeChoix(autre: Reponse) = this == autre || this is Reponse.PlusLa && autre is Reponse.PlusLa

/**
 * L'écran sur ces lignes : les réponses probables, sous celles déjà données
 * [avant], tant que leur ligne est du même côté et que rien d'autre ne l'a changée.
 */
fun ceQuIlReste(demandees: List<LigneDeStock>, parUsage: List<LigneDeStock>, avant: CeQuIlReste = CeQuIlReste()): CeQuIlReste {
    val autres = parUsage - demandees.toSet()
    fun List<LigneDeStock>.dejaDites(lignes: List<LigneDeStock>): Map<CleDeLigne, Reponse> {
        val confirmations = associate { it.cle to it.confirmations() }
        return lignes.filter { confirmations[it.cle] == it.confirmations() }.mapNotNull { ligne -> avant.reponse(ligne)?.let { ligne.cle to it } }.toMap()
    }
    return CeQuIlReste(
        demandees = demandees,
        autres = autres,
        reponses = demandees.associate { it.cle to it.reponseProbable() } + avant.demandees.dejaDites(demandees) + avant.autres.dejaDites(autres),
    )
}

/** Ce qui change dès qu'on touche à l'un des paquets de la ligne. */
private fun LigneDeStock.confirmations() = paquets.map { it.lot.id to it.lot.confirmeLe }
