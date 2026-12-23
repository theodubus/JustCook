package org.justcook.ecrans

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Aliment
import org.justcook.domaine.Quantite
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.nom
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.date_aujourd_hui
import org.justcook.ecrans.ressources.date_demain
import org.justcook.ecrans.ressources.date_hier
import org.justcook.ecrans.ressources.dates_dans
import org.justcook.ecrans.ressources.dates_il_y_a
import org.justcook.ecrans.ressources.langue
import org.justcook.ecrans.ressources.nombre_virgule
import org.justcook.ecrans.ressources.quantite_g
import org.justcook.ecrans.ressources.quantite_kg
import org.justcook.ecrans.ressources.quantite_l
import org.justcook.ecrans.ressources.quantite_ml
import org.justcook.ecrans.ressources.quantites_pieces
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToLong

// Comment une valeur du domaine se dit : toujours par le catalogue (ADR-0011).

/**
 * La langue dans laquelle l'app parle, qui est aussi celle des noms d'aliments :
 * celle du catalogue choisi, et non celle du téléphone, que l'app n'a pas toujours.
 */
@Composable
internal fun langue(): String = stringResource(Res.string.langue)

@Composable
internal fun Aliment.titre(): String = nom(langue()).replaceFirstChar { it.uppercase() }

private const val MILLE = 1000

/** Une quantité dans l'unité qui se lit le mieux ; rien pour un niveau, qui n'a pas de chiffre. */
@Composable
internal fun Quantite.texte(): String? {
    val precise = this as? Quantite.Precise ?: return null
    val valeur = precise.valeur
    val grand = valeur >= MILLE
    val fin = if (valeur < 10) 1 else 0
    return when (precise.unite) {
        UniteDeBase.GRAMME ->
            if (grand) stringResource(Res.string.quantite_kg, nombre(valeur / MILLE, 2)) else stringResource(Res.string.quantite_g, nombre(valeur, fin))
        UniteDeBase.MILLILITRE ->
            if (grand) stringResource(Res.string.quantite_l, nombre(valeur / MILLE, 2)) else stringResource(Res.string.quantite_ml, nombre(valeur, fin))
        UniteDeBase.PIECE -> pluralStringResource(Res.plurals.quantites_pieces, ceil(valeur).toInt(), nombre(valeur, fin))
    }
}

/** Un nombre arrondi à [decimales] au plus, sans zéro inutile. */
@Composable
internal fun nombre(valeur: Double, decimales: Int): String {
    val echelle = 10.0.pow(decimales).toLong()
    val arrondi = (valeur * echelle).roundToLong()
    val fraction = (arrondi % echelle).toString().padStart(decimales, '0').trimEnd('0')
    val entier = (arrondi / echelle).toString()
    return if (fraction.isEmpty()) entier else entier + stringResource(Res.string.nombre_virgule) + fraction
}

/** Dans combien de jours vient [date]. */
@Composable
internal fun echeance(date: LocalDate, aujourdhui: LocalDate): String = when (val jours = aujourdhui.daysUntil(date)) {
    -1 -> stringResource(Res.string.date_hier)
    0 -> stringResource(Res.string.date_aujourd_hui)
    1 -> stringResource(Res.string.date_demain)
    else ->
        if (jours > 0) pluralStringResource(Res.plurals.dates_dans, jours, jours)
        else pluralStringResource(Res.plurals.dates_il_y_a, -jours, -jours)
}
