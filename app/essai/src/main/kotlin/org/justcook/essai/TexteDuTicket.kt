package org.justcook.essai

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Un bout de texte lu sur la photo : son milieu, sa hauteur, et l'angle de sa ligne en degrés. */
data class Morceau(val texte: String, val x: Float, val y: Float, val hauteur: Float, val angle: Float = 0f)

/**
 * Remet en lignes ce que le lecteur de texte rend par blocs : sur un ticket,
 * il sépare le libellé, à gauche, de son prix, à droite. Deux morceaux sont
 * de la même ligne si leurs milieux, une fois la photo redressée, sont à
 * moins d'une demi-hauteur l'un de l'autre.
 */
fun enLignes(morceaux: List<Morceau>): List<String> {
    if (morceaux.isEmpty()) return emptyList()
    val penche = Math.toRadians(-morceaux.map { it.angle }.sorted()[morceaux.size / 2].toDouble())
    val droits = morceaux.map {
        it.copy(
            x = (it.x * cos(penche) - it.y * sin(penche)).toFloat(),
            y = (it.x * sin(penche) + it.y * cos(penche)).toFloat(),
        )
    }.sortedBy { it.y }
    val lignes = mutableListOf(mutableListOf(droits.first()))
    for (morceau in droits.drop(1)) {
        val ligne = lignes.last()
        val milieu = ligne.map { it.y }.average()
        if (abs(morceau.y - milieu) < minOf(morceau.hauteur, ligne.first().hauteur) / 2) ligne += morceau else lignes += mutableListOf(morceau)
    }
    return lignes.map { ligne -> ligne.sortedBy { it.x }.joinToString(" ") { it.texte.trim() } }
}

/** Les lignes du ticket, numérotées comme la consigne les attend. */
fun numeroter(lignes: List<String>): String = lignes.withIndex().joinToString("\n") { (i, l) -> "${i + 1} $l" }

private val DETAIL = Regex(
    """\d+(?:[.,]\d+)?\s*(?:kg|g|l)?\s*[x*×]\s*\d+(?:[.,]\d+)?\s*(?:€|eur)?(?:\s*/\s*\w+)?[\s\d.,€]*""",
    RegexOption.IGNORE_CASE,
)

/** Sans les lignes de détail (« 2 x 0,55 », « 0,614 kg x 2,49 ») : le modèle y répète l'aliment du dessus. */
fun sansDetails(lignes: List<String>): List<String> = lignes.filterNot { DETAIL.matches(it.trim()) }
