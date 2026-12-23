package org.justcook.domaine

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

// La date d'une fiche, par trois défileurs (docs/specs/ecran-de-validation.md).

/** Les trois défileurs d'une date. */
enum class Defileur { JOUR, MOIS, ANNEE }

private const val MOIS_PAR_AN = 12
private const val ANS_AVANT = 5
private const val ANS_APRES = 10

/** Les années que montre le défileur, autour de celle d'[aujourdhui]. */
fun anneesProposees(aujourdhui: LocalDate): IntRange = aujourdhui.year - ANS_AVANT..aujourdhui.year + ANS_APRES

/** Le nombre de jours du mois de cette date. */
fun LocalDate.joursDuMois(): Int {
    val premier = LocalDate(year, month, 1)
    return premier.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).day
}

/**
 * La date, un défileur tourné de [crans], sans entraîner les autres : le jour
 * et le mois bouclent, l'année s'arrête au bout de celles proposées. Un jour
 * que le mois n'a pas se ramène au dernier du mois.
 */
fun LocalDate.tourner(defileur: Defileur, crans: Int, aujourdhui: LocalDate): LocalDate = when (defileur) {
    Defileur.JOUR -> LocalDate(year, month, enBoucle(day + crans, joursDuMois()))
    Defileur.MOIS -> auMois(year, enBoucle(month.number + crans, MOIS_PAR_AN))
    Defileur.ANNEE -> auMois((year + crans).coerceIn(anneesProposees(aujourdhui)), month.number)
}

/** Ramène [rang] entre un et [dernier] : après le dernier vient le premier, et l'inverse. */
private fun enBoucle(rang: Int, dernier: Int): Int = ((rang - 1) % dernier + dernier) % dernier + 1

private fun LocalDate.auMois(annee: Int, mois: Int): LocalDate {
    val dernier = LocalDate(annee, mois, 1).joursDuMois()
    return LocalDate(annee, mois, minOf(day, dernier))
}
