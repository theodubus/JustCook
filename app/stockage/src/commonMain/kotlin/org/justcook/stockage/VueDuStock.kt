package org.justcook.stockage

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.justcook.domaine.Aliment
import org.justcook.domaine.Dlc
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.Geste
import org.justcook.domaine.Lot
import org.justcook.domaine.Mouvement
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Paquet
import org.justcook.domaine.PaquetEtJournal
import org.justcook.domaine.Produit
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reste
import org.justcook.domaine.Source
import org.justcook.domaine.StockDuJour
import org.justcook.domaine.Versions
import org.justcook.domaine.aDemander
import org.justcook.domaine.conservationA
import org.justcook.domaine.deplacer
import org.justcook.domaine.emballage
import org.justcook.domaine.enPaquet
import org.justcook.domaine.lotRelu
import org.justcook.domaine.paquetsDemandes
import org.justcook.domaine.quantiteProposee
import org.justcook.domaine.stockDuJour
import org.justcook.domaine.versEtat
import org.justcook.domaine.vueDuStock
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Ce que la vue du stock lit et écrit (docs/specs/vue-du-stock.md).

/** Un mouvement écrit, de quoi l'annuler. */
data class MouvementNote(val lotId: Uuid, val mouvementId: String)

/** Des paquets qui en remplacent d'autres, et de quoi rendre les premiers. */
data class PaquetsRemplaces(val neufs: List<Uuid>, internal val anciens: List<Paquet>)

/**
 * Le stock à [heure], dans [langue]. La première lecture du jour choisit ce que
 * l'app demande, et le note : la même liste revient jusqu'au lendemain.
 */
fun Stockage.stockDuJour(langue: String, heure: Instant, fuseau: TimeZone): StockDuJour = base.transactionWithResult {
    val aujourdhui = heure.toLocalDateTime(fuseau).date
    val paquets = paquetsDuStock(heure, fuseau)
    if (base.lotQueries.demandesLe(aujourdhui).executeAsOne() > 0) return@transactionWithResult paquets.stockDuJour(langue, heure, fuseau)
    val demandes = paquets.map { it.paquet }.vueDuStock(langue).lignes.aDemander(heure, fuseau)
        .flatMap { it.paquetsDemandes }
        .associate { it.lot.id to it.lot.copy(versions = it.lot.versions.copy(modifieLe = heure), questionLe = aujourdhui) }
    demandes.values.forEach(::enregistrer)
    paquets.map { it.copy(paquet = it.paquet.copy(lot = demandes[it.paquet.lot.id] ?: it.paquet.lot)) }.stockDuJour(langue, heure, fuseau)
}

/** Tous les paquets, finis compris, lus en une fois. */
private fun Stockage.paquetsDuStock(heure: Instant, fuseau: TimeZone): List<PaquetEtJournal> {
    val aliments = base.alimentQueries.tous().executeAsList().map { it.enAliment() }.associateBy { it.id }
    val produits = base.produitQueries.tous().executeAsList().map { it.enProduit() }.associateBy { it.id }
    val journaux = base.mouvementQueries.desLotsPresents().executeAsList().map { it.enMouvementDuJournal() }
        .groupBy({ it.lotId }, { it.mouvement })
    return lots().mapNotNull { lot ->
        val aliment = checkNotNull(aliments[lot.alimentId]) { "aliment inconnu : ${lot.alimentId}" }
        val journal = journaux[lot.id].orEmpty().toSet()
        val conservation = aliment.conservationA(lot.emplacement, idDeLAlimentType(aliment)?.let(aliments::get))
        lot.enPaquet(aliment, lot.produitId?.let(produits::get), journal, conservation, categories(), heure, fuseau)
            ?.let { PaquetEtJournal(it, journal) }
    }
}

private fun Stockage.paquet(lot: Lot, heure: Instant, fuseau: TimeZone): Paquet {
    val aliment = checkNotNull(aliment(lot.alimentId)) { "aliment inconnu : ${lot.alimentId}" }
    val journal = journal(lot.id).map { it.mouvement }.toSet()
    val paquet = lot.enPaquet(aliment, lot.produitId?.let(::produit), journal, conservation(aliment, lot.emplacement), categories(), heure, fuseau)
    return checkNotNull(paquet) { "stock incalculable : ${lot.id}" }
}

private fun Stockage.lotConnu(id: Uuid): Lot = checkNotNull(lot(id)) { "lot inconnu : $id" }

/** Écrit ce qui vient d'être dit, d'un seul tenant : tout, ou rien. */
fun Stockage.noter(ecritures: List<Ecriture>, heure: Instant, fuseau: TimeZone): List<MouvementNote> = base.transactionWithResult {
    val auteur = auteur(heure)
    ecritures.map { (lotId, geste, source) ->
        val mouvement = geste.enMouvement(Uuid.generateV7().toString(), heure)
        ecrire(mouvement, lotId, source, auteur, heure)
        relire(lotId, heure, fuseau)
        MouvementNote(lotId, mouvement.id)
    }
}

/**
 * Annule des mouvements, tout de suite ou plus tard : le stock, l'ouverture et
 * la confiance redeviennent ceux d'avant. Sans son ajout, un paquet n'est plus
 * là, et n'a plus rien à relire.
 */
fun Stockage.annuler(notes: List<MouvementNote>, heure: Instant, fuseau: TimeZone) = base.transaction {
    val auteur = auteur(heure)
    for ((lotId, mouvementId) in notes) {
        val annule = journal(lotId).single { it.mouvement.id == mouvementId }.mouvement
        ecrire(Mouvement.Annulation(Uuid.generateV7().toString(), heure, mouvementId), lotId, Source.SAISIE, auteur, heure)
        val lot = lotConnu(lotId)
        when {
            annule is Mouvement.Ajout -> supprimer(lot, heure)
            lot.versions.supprimeLe == null -> relire(lotId, heure, fuseau)
        }
    }
}

/** Accorde un lot à son journal, qui vient de changer. */
private fun Stockage.relire(lotId: Uuid, heure: Instant, fuseau: TimeZone) =
    enregistrer(paquet(lotConnu(lotId), heure, fuseau).lotRelu(journal(lotId), heure, fuseau))

private fun Stockage.supprimer(lot: Lot, heure: Instant) =
    enregistrer(lot.copy(versions = lot.versions.copy(modifieLe = heure, supprimeLe = heure)))

/** Range des paquets ailleurs ; rend les lots d'avant, que [remettre] rend. */
fun Stockage.deplacer(lots: List<Uuid>, vers: Emplacement, heure: Instant, fuseau: TimeZone): List<Lot> =
    corriger(lots, heure) { it.deplacer(vers, heure, fuseau) }

/** Donne à des paquets la [date] de leur emballage ; sans date, ils reviennent à l'estimation. */
fun Stockage.dater(lots: List<Uuid>, date: LocalDate?, heure: Instant): List<Lot> =
    corriger(lots, heure) { lot -> lot.copy(dlc = date?.let { Dlc(it, NatureDlc.REELLE) }) }

/** Qui corrige un paquet l'a sous les yeux : il est confirmé, sans mouvement. */
private fun Stockage.corriger(lots: List<Uuid>, heure: Instant, correction: (Lot) -> Lot): List<Lot> = base.transactionWithResult {
    lots.map(::lotConnu).onEach { lot ->
        val corrige = correction(lot)
        enregistrer(corrige.copy(versions = lot.versions.copy(modifieLe = heure), confirmeLe = heure, confirmePar = Source.SAISIE))
    }
}

/** Rend des lots tels qu'ils étaient avant une correction. */
fun Stockage.remettre(lots: List<Lot>, heure: Instant) = base.transaction {
    for (lot in lots) enregistrer(lot.copy(versions = lot.versions.copy(modifieLe = heure)))
}

/**
 * « Ce n'est pas le bon aliment » : des paquets neufs remplacent ceux-ci, dont
 * l'ajout s'annule. Ils gardent leur emplacement, leurs dates et ce qu'il en
 * reste, converti dans l'unité du nouvel aliment, sinon par leur état. Le
 * produit retient l'aliment pour le prochain scan.
 */
fun Stockage.changerAliment(lots: List<Uuid>, alimentId: Uuid, heure: Instant, fuseau: TimeZone): PaquetsRemplaces = base.transactionWithResult {
    val aliment = checkNotNull(aliment(alimentId)) { "aliment inconnu : $alimentId" }
    val anciens = lots.map { paquet(lotConnu(it), heure, fuseau) }
    val produits = anciens.mapNotNull { it.produit }.distinct().associate { it.id to renommer(it, aliment, heure) }
    val neufs = anciens.map { ancien ->
        val range = aliment.quantiteProposee(ancien.range as? Precise)
        val neuf = ancien.copy(
            lot = ancien.lot.copy(
                alimentId = alimentId,
                produitId = ancien.lot.produitId?.let(produits::get),
                forme = if (range is Precise) FormeDuLot.PRECIS else FormeDuLot.NIVEAU,
                confirmeLe = heure,
                confirmePar = Source.SAISIE,
            ),
            aliment = aliment,
            range = range,
            reste = range,
        )
        neuf.copy(reste = neuf.resteDe(ancien))
    }
    PaquetsRemplaces(remplacer(anciens, neufs, heure, fuseau), anciens)
}

/** Donne à un produit son nouvel [aliment], et son contenu dans l'unité de celui-ci ; rend son identifiant. */
private fun Stockage.renommer(produit: Produit, aliment: Aliment, heure: Instant): Uuid {
    val emballage = checkNotNull(produit.emballage()) { "produit sans code-barres : ${produit.id}" }
    return enregistrerProduit(emballage, aliment.id, aliment.quantiteProposee(produit.conditionnement), Versions(heure, heure))
}

/** Ce qu'il reste d'[ancien], dans l'unité de ce paquet neuf ; ce qui ne se convertit pas garde son état. */
private fun Paquet.resteDe(ancien: Paquet): Quantite {
    val converti = aliment.quantiteProposee(ancien.reste as? Precise)
    if (range is Precise && converti is Precise) return converti
    val etat = when (val affiche = ancien.affiche) {
        is Reste.EnEtat -> affiche.etat
        is Reste.Compte -> if (ancien.entame) EtatDuPaquet.ENTAME else EtatDuPaquet.FERME
    }
    // Ce paquet neuf porte déjà la date d'ouverture de l'ancien : sans elle, il est plein.
    val plein = copy(lot = lot.copy(ouvertLe = null))
    return (plein.versEtat(etat) as? Geste.Ajuster)?.quantite ?: range
}

/**
 * Retire [anciens], et écrit [neufs] à neuf, chacun depuis le lot dont il porte
 * encore l'identifiant : son journal reprend à la date où ce lot est entré.
 */
private fun Stockage.remplacer(anciens: List<Paquet>, neufs: List<Paquet>, heure: Instant, fuseau: TimeZone): List<Uuid> {
    val auteur = auteur(heure)
    fun nouvelId() = Uuid.generateV7().toString()
    fun ajouts(lotId: Uuid) = journal(lotId).filter { it.mouvement is Mouvement.Ajout }
    for (ancien in anciens) {
        for (ajout in ajouts(ancien.lot.id)) ecrire(Mouvement.Annulation(nouvelId(), heure, ajout.mouvement.id), ancien.lot.id, Source.SAISIE, auteur, heure)
        supprimer(ancien.lot, heure)
    }
    return neufs.map { neuf ->
        val entree = ajouts(neuf.lot.id).minBy { it.mouvement.horodatage }
        val lot = neuf.lot.copy(id = Uuid.generateV7(), versions = Versions(heure, heure))
        val reste = neuf.reste
        enregistrer(lot)
        ecrire(Mouvement.Ajout(nouvelId(), entree.mouvement.horodatage, neuf.range), lot.id, entree.source, auteur, heure)
        if (reste != null && reste != neuf.range) {
            val constate = lot.ouvertLe?.atStartOfDayIn(fuseau)?.coerceIn(entree.mouvement.horodatage, lot.confirmeLe) ?: lot.confirmeLe
            ecrire(Mouvement.Ajustement(nouvelId(), constate, reste), lot.id, Source.SAISIE, auteur, heure)
        }
        ecrire(Mouvement.Confirmation(nouvelId(), lot.confirmeLe), lot.id, lot.confirmePar, auteur, heure)
        relire(lot.id, heure, fuseau)
        lot.id
    }
}

/** Rend les paquets d'avant, et leur aliment à leur produit. */
fun Stockage.annuler(remplaces: PaquetsRemplaces, heure: Instant, fuseau: TimeZone) = base.transaction {
    for (produit in remplaces.anciens.mapNotNull { it.produit }.distinct()) {
        val vivant = produit.codeBarres?.let(::produitParCode)
        if (vivant != null && vivant.id != produit.id) enregistrer(vivant.copy(versions = vivant.versions.copy(modifieLe = heure, supprimeLe = heure)))
        enregistrer(produit.copy(versions = produit.versions.copy(modifieLe = heure)))
    }
    remplacer(remplaces.neufs.map { paquet(lotConnu(it), heure, fuseau) }, remplaces.anciens, heure, fuseau)
}
