package org.justcook.domaine

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/** Comment la vue dit une date (docs/specs/vue-du-stock.md, règle 7) ; les mots sont au catalogue. */
sealed interface DateDite {
    /** « demain », « dans 5 jours » ; estimée, « environ 5 jours ». */
    data class EnJours(val jours: Int, val estimee: Boolean) : DateDite

    /** « 20 janvier » ; estimée, « vers le 20 janvier ». */
    data class AuJour(val date: LocalDate, val estimee: Boolean) : DateDite

    /** « vers mars 2027 ». */
    data class AuMois(val date: LocalDate) : DateDite

    /** Une estimation atteinte, sans être encore douteuse. */
    data object AFinir : DateDite

    data object Passee : DateDite

    /** « pas de date » : le produit n'alerte jamais. */
    data object Inconnue : DateDite
}

/** Jusqu'à une semaine, une date se dit en jours. */
private const val JOURS_COMPTES = 7

/** Au-delà, une estimation ne se dit qu'au mois. */
private const val MOIS_AU_JOUR_PRES = 3

fun Peremption?.dite(aujourdhui: LocalDate): DateDite {
    if (this == null) return DateDite.Inconnue
    if (etat == EtatDlc.DOUTEUX) return DateDite.Passee
    val estimee = dlc.nature == NatureDlc.ESTIMEE
    val jours = aujourdhui.daysUntil(dlc.date)
    return when {
        estimee && jours <= 0 -> DateDite.AFinir
        jours <= JOURS_COMPTES -> DateDite.EnJours(jours, estimee)
        estimee && dlc.date > aujourdhui.plus(MOIS_AU_JOUR_PRES, DateTimeUnit.MONTH) -> DateDite.AuMois(dlc.date)
        else -> DateDite.AuJour(dlc.date, estimee)
    }
}
