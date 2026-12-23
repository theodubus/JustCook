package org.justcook.ecrans

import androidx.compose.runtime.Composable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Changement
import org.justcook.domaine.ChangementDit
import org.justcook.domaine.DateDite
import org.justcook.domaine.Degre
import org.justcook.domaine.Dimension
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.Paquet
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reste
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.dite
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.changement_de_moins
import org.justcook.ecrans.ressources.changement_range
import org.justcook.ecrans.ressources.changement_range_reste
import org.justcook.ecrans.ressources.changement_reste
import org.justcook.ecrans.ressources.date_a_finir
import org.justcook.ecrans.ressources.date_inconnue
import org.justcook.ecrans.ressources.date_jour_et_mois
import org.justcook.ecrans.ressources.date_passee
import org.justcook.ecrans.ressources.date_premier
import org.justcook.ecrans.ressources.date_vers
import org.justcook.ecrans.ressources.date_vers_le
import org.justcook.ecrans.ressources.dates_environ
import org.justcook.ecrans.ressources.deux_details
import org.justcook.ecrans.ressources.mois
import org.justcook.ecrans.ressources.stock_encore_la
import org.justcook.ecrans.ressources.stock_en_nombre
import org.justcook.ecrans.ressources.stock_entame
import org.justcook.ecrans.ressources.stock_pas_entame
import org.justcook.ecrans.ressources.stock_peut_etre
import org.justcook.ecrans.ressources.stock_plus_la
import org.justcook.ecrans.ressources.stock_presque_fini
import org.justcook.ecrans.ressources.stock_probablement
import org.justcook.ecrans.ressources.stock_un_entame

// Comment la vue du stock se dit (docs/specs/vue-du-stock.md, règles 5 à 7).

@Composable
internal fun EtatDuPaquet.mot(): String = stringResource(
    when (this) {
        EtatDuPaquet.FERME -> Res.string.stock_pas_entame
        EtatDuPaquet.ENTAME -> Res.string.stock_entame
        EtatDuPaquet.PRESQUE_FINI -> Res.string.stock_presque_fini
    },
)

/** Le doute, devant ce qu'il en reste. */
@Composable
private fun Degre.devant(reste: String): String = when (this) {
    Degre.SUR -> reste
    Degre.PROBABLE -> stringResource(Res.string.stock_probablement, reste)
    Degre.INCERTAIN -> stringResource(Res.string.stock_peut_etre, reste)
}

/** Ce qu'un paquet dit de lui : son contenu tant qu'il n'est pas entamé, sinon son état. Une salade n'a pas de contenu. */
@Composable
private fun Paquet.etatOuContenu(etat: EtatDuPaquet): String? {
    val contenu = range.takeIf { aliment.dimension != Dimension.PIECE || it != Precise(1.0, UniteDeBase.PIECE) }?.texte()
    return if (etat == EtatDuPaquet.FERME) contenu ?: etat.mot().takeIf { confiance.degre != Degre.SUR } else etat.mot()
}

/** Le nombre, à droite de la ligne : les pièces de ce qui se compte, sinon les paquets s'il y en a plusieurs. */
@Composable
internal fun LigneDeStock.nombre(): String? = when (val reste = reste) {
    is Reste.Compte -> if (seCompte) degre.devant(reste.nombre.toString()) else stringResource(Res.string.stock_en_nombre, paquets.size)
    is Reste.EnEtat -> if (paquets.size > 1) stringResource(Res.string.stock_en_nombre, paquets.size) else null
}

/** Ce qu'il en reste, sous le nom ; rien quand le nombre l'a dit. */
@Composable
internal fun LigneDeStock.resteEnMots(): String? {
    val etat = (reste as? Reste.EnEtat)?.etat ?: return null
    val mots = premier.etatOuContenu(etat) ?: return null
    val duPremier = if (paquets.size > 1 && etat != EtatDuPaquet.FERME) stringResource(Res.string.stock_un_entame, mots) else mots
    return degre.devant(duPremier)
}

/** Ce qu'il en reste d'un seul paquet, dans la fiche. */
@Composable
internal fun Paquet.resteEnMots(): String = when (val reste = affiche) {
    is Reste.Compte -> reste.nombre.toString()
    is Reste.EnEtat -> reste.etat.mot()
}

@Composable
private fun LocalDate.jourEtMois(aujourdhui: LocalDate): String {
    val jour = if (day == 1) stringResource(Res.string.date_premier) else day.toString()
    val court = stringResource(Res.string.date_jour_et_mois, jour, nomDuMois())
    // À un an ou plus, le jour seul désignerait la mauvaise année.
    return if (this >= aujourdhui.plus(1, DateTimeUnit.YEAR)) stringResource(Res.string.date_jour_et_mois, court, year.toString()) else court
}

@Composable
private fun LocalDate.nomDuMois(): String = stringArrayResource(Res.array.mois).getOrElse(month.number - 1) { "" }

@Composable
internal fun DateDite.mots(aujourdhui: LocalDate): String = when (this) {
    is DateDite.EnJours ->
        if (estimee) pluralStringResource(Res.plurals.dates_environ, jours, jours)
        else echeance(LocalDate.fromEpochDays(aujourdhui.toEpochDays() + jours), aujourdhui)
    is DateDite.AuJour -> date.jourEtMois(aujourdhui).let { if (estimee) stringResource(Res.string.date_vers_le, it) else it }
    is DateDite.AuMois -> stringResource(Res.string.date_vers, stringResource(Res.string.date_jour_et_mois, date.nomDuMois(), date.year.toString()))
    DateDite.AFinir -> stringResource(Res.string.date_a_finir)
    DateDite.Passee -> stringResource(Res.string.date_passee)
    DateDite.Inconnue -> stringResource(Res.string.date_inconnue)
}

/** La ligne du dessous : la marque s'il le faut, ce qu'il en reste, puis la date. */
@Composable
internal fun LigneDeStock.details(aujourdhui: LocalDate): String =
    listOfNotNull(marque, resteEnMots(), peremption.dite(aujourdhui).mots(aujourdhui)).joinDetails()

@Composable
internal fun List<String>.joinDetails(): String {
    var texte = first()
    for (suivant in drop(1)) texte = stringResource(Res.string.deux_details, texte, suivant)
    return texte
}

@Composable
private fun Reste.mots(): String = when (this) {
    is Reste.Compte -> nombre.toString()
    is Reste.EnEtat -> etat.mot()
}

/** Ce qu'un mouvement a fait. */
@Composable
internal fun ChangementDit.mots(): String = when (this) {
    is ChangementDit.Range -> when (val reste = reste) {
        is Reste.Compte -> stringResource(Res.string.changement_range_reste, reste.mots())
        is Reste.EnEtat -> stringResource(Res.string.changement_range)
    }
    ChangementDit.PlusLa -> stringResource(Res.string.stock_plus_la)
    is ChangementDit.DeMoins -> stringResource(Res.string.changement_de_moins, pieces?.toString() ?: quantite.texte().orEmpty())
    is ChangementDit.IlEnReste -> when (val reste = reste) {
        is Reste.Compte -> stringResource(Res.string.changement_reste, reste.mots())
        is Reste.EnEtat -> reste.mots()
    }
    ChangementDit.EncoreLa -> stringResource(Res.string.stock_encore_la)
}

/** Quand il a eu lieu : « hier », « il y a 3 jours ». */
@Composable
internal fun Changement.quand(aujourdhui: LocalDate, fuseau: TimeZone): String =
    echeance(le.toLocalDateTime(fuseau).date, aujourdhui)
