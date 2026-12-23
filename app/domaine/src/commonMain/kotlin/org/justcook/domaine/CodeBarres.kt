package org.justcook.domaine

import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

// Lire un code du commerce (docs/specs/code-barres.md, règles 1, 3 et 4).

private val LONGUEURS = setOf(8, 13)
private const val LONGUEUR_AMERICAINE = 12

/**
 * Le code tel que l'app le garde : à 13 ou 8 chiffres, un code américain ramené
 * à 13 par un zéro. Rien si ce n'est pas un code du commerce, ou si son dernier
 * chiffre, qui contrôle les autres, est faux.
 */
fun lireCodeBarres(lu: String): String? {
    if (!lu.all { it in '0'..'9' }) return null
    val code = if (lu.length == LONGUEUR_AMERICAINE) "0$lu" else lu
    return code.takeIf { it.length in LONGUEURS && it.controleJuste() }
}

/** Depuis la fin, les chiffres comptent une fois, puis trois, et leur somme finit par zéro. */
private fun String.controleJuste(): Boolean =
    reversed().chunked(2) { it.first().digitToInt() + 3 * (it.getOrNull(1)?.digitToInt() ?: 0) }.sum() % 10 == 0

/**
 * Un code que le magasin imprime, comme sur une viande pesée au rayon : il
 * change avec le poids et d'un magasin à l'autre, et ne dit pas le produit.
 */
fun estPropreAuMagasin(code: String): Boolean =
    code.length == 13 && (code.startsWith("2") || code.startsWith("02"))

/** Le temps qu'un code doit quitter l'image pour compter de nouveau. */
private val SORTI = 1.seconds

/**
 * Les codes que la caméra a vus, image après image : en tenir un devant elle
 * n'en compte qu'un, passer un second paquet en compte un de plus.
 */
data class CodesVus(private val dernierement: Map<String, Instant> = emptyMap()) {
    /** Ceux d'une image prise à cette [heure] qui comptent. */
    fun neufs(image: Set<String>, heure: Instant): Set<String> =
        image.filter { code -> dernierement[code]?.let { heure - it >= SORTI } ?: true }.toSet()

    fun apres(image: Set<String>, heure: Instant) = CodesVus(dernierement + image.associateWith { heure })
}
