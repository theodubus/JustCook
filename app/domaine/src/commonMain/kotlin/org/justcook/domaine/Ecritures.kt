package org.justcook.domaine

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.justcook.domaine.Quantite.Precise
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Ce qui s'écrit au journal quand on dit ce qu'il reste
// (docs/specs/vue-du-stock.md, « Ce qui s'écrit »).

/** Ce qu'une réponse fait à un paquet. */
sealed interface Geste {
    /** Ce qui sort ; sans quantité, tout ce qui reste. */
    data class Consommer(val quantite: Quantite? = null) : Geste

    /** Ce qu'il en reste, constaté. */
    data class Ajuster(val quantite: Quantite) : Geste

    data object Confirmer : Geste

    fun enMouvement(id: String, heure: Instant): Mouvement = when (this) {
        is Consommer -> Mouvement.Consommation(id, heure, quantite)
        is Ajuster -> Mouvement.Ajustement(id, heure, quantite)
        Confirmer -> Mouvement.Confirmation(id, heure)
    }
}

/** Un geste sur un lot, et d'où il vient. */
data class Ecriture(val lotId: Uuid, val geste: Geste, val source: Source = Source.SAISIE)

/** Ce que « Valider » écrit, d'un seul tenant. */
fun CeQuIlReste.ecritures(): List<Ecriture> {
    fun List<LigneDeStock>.depuis(source: Source) = flatMap { ligne -> reponse(ligne)?.let { ligne.ecritures(it, source) }.orEmpty() }
    return demandees.depuis(Source.RECONCILIATION) + autres.depuis(Source.SAISIE)
}

/** Ce que [reponse] écrit sur les paquets de la ligne, le premier à finir d'abord. */
fun LigneDeStock.ecritures(reponse: Reponse, source: Source = Source.SAISIE): List<Ecriture> = when (reponse) {
    Reponse.EncoreLa -> listOf(premier.ecriture(Geste.Confirmer, source))
    // « Entamé » d'un paquet presque fini ne le remplit pas à moitié.
    Reponse.Entame -> listOf(premier.ecriture(if (premier.entame) Geste.Confirmer else premier.versEtat(EtatDuPaquet.ENTAME), source))
    is Reponse.PlusLa -> paquets.take(reponse.paquets).map { it.ecriture(Geste.Consommer(), source) }
    is Reponse.IlEnReste -> compter(reponse.nombre).map { (paquet, geste) -> paquet.ecriture(geste, source) }
}

/**
 * Les pièces qui restent se placent depuis le dernier paquet : celles qui
 * manquent sortent donc du premier, puis des suivants, et celles en plus y vont.
 */
private fun LigneDeStock.compter(nombre: Int): List<Pair<Paquet, Geste>> {
    var aPlacer = nombre
    return paquets.asReversed().map { paquet ->
        val restent = if (paquet == premier) aPlacer else minOf(paquet.pieces, aPlacer)
        aPlacer -= restent
        paquet to paquet.versCompte(restent)
    }.asReversed()
}

private fun Paquet.ecriture(geste: Geste, source: Source) = Ecriture(lot.id, geste, source)

private fun Paquet.versCompte(nombre: Int): Geste {
    check(reste is Precise) { "ce paquet ne se compte pas" }
    val valeur = nombre * checkNotNull(taille) { "ce paquet ne se compte pas" }
    return when (nombre.compareTo(pieces)) {
        0 -> Geste.Confirmer
        1 -> Geste.Ajuster(Precise(valeur, reste.unite))
        else -> Geste.Consommer(if (nombre == 0) null else Precise(reste.valeur - valeur, reste.unite))
    }
}

/** Corriger un paquet : le dire pas entamé, entamé ou presque fini. */
fun Paquet.versEtat(etat: EtatDuPaquet): Geste {
    if (affiche == Reste.EnEtat(etat)) return Geste.Confirmer
    val niveau = when (etat) {
        EtatDuPaquet.FERME -> Niveau.PLEIN
        EtatDuPaquet.ENTAME -> Niveau.ENTAME
        EtatDuPaquet.PRESQUE_FINI -> Niveau.PRESQUE_FINI
    }
    return Geste.Ajuster(
        when (range) {
            is Quantite.EnNiveau -> Quantite.EnNiveau(niveau)
            is Precise -> niveau.estimer(range)
        },
    )
}

/** Corriger un paquet par sa quantité, dans son unité ; zéro le finit. */
fun Paquet.versQuantite(quantite: Precise): Geste = when {
    quantite.valeur < NEGLIGEABLE -> Geste.Consommer()
    quantite == reste -> Geste.Confirmer
    else -> Geste.Ajuster(quantite)
}

/** Ce qui a été rangé dans un lot, ajouts réunis ; rien si aucun ne compte plus. */
internal fun rangeDans(mode: ModeDuLot, journal: Set<Mouvement>, heure: Instant): Quantite? {
    val ajouts = journal.passes(heure).comptes().filterIsInstance<Mouvement.Ajout>().toSet()
    return (calculerStock(mode, ajouts, heure) as? Resultat.Valeur)?.valeur?.quantite
}

/**
 * Le lot, tel que son [journal] le dit à [heure] : quand il a été confirmé pour
 * la dernière fois, par quoi, et le jour où il a été ouvert. Annuler un mouvement
 * rend donc aussi l'ouverture et la confiance d'avant (ADR-0034).
 */
fun Paquet.lotRelu(journal: Collection<MouvementDuJournal>, heure: Instant, fuseau: TimeZone): Lot {
    val sources = journal.associate { it.mouvement.id to it.source }
    val comptes = journal.map { it.mouvement }.toSet().passes(heure).comptes()
    val dernier = checkNotNull(comptes.lastOrNull()) { "plus aucun mouvement ne compte" }
    // Un paquet qui se compte ne s'ouvre pas : on y prend une pièce.
    val constats = if (taille == null) comptes.filterIsInstance<Mouvement.Ajustement>() else emptyList()
    val ouvert = constats.fold<_, Mouvement?>(null) { ouverture, constat -> if (estEntame(range, constat.quantite)) ouverture ?: constat else null }
    val ouvertLe = ouvert?.horodatage?.toLocalDateTime(fuseau)?.date
    return lot.copy(
        versions = lot.versions.copy(modifieLe = heure),
        // Entré entamé au congélateur, il compte son ouverture de ce jour-là.
        ouvertLe = listOfNotNull(ouvertLe, lot.gardeDepuis).maxOrNull().takeIf { ouvertLe != null },
        confirmeLe = dernier.horodatage,
        confirmePar = sources.getValue(dernier.id),
    )
}
