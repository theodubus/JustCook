package org.justcook.stockage

import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Emballage
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.Mouvement
import org.justcook.domaine.MouvementDuJournal
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Rangement
import org.justcook.domaine.Source
import org.justcook.domaine.Versions
import org.justcook.domaine.durees
import org.justcook.domaine.rangement
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Ce que l'écran de validation lit et écrit (docs/specs/ecran-de-validation.md).

/** Un lot que « Ranger » vient d'écrire, et le mouvement qui l'a rempli. */
data class LotRange(val lotId: Uuid, val ajoutId: String)

/** Ce que « Ranger » a écrit, et la liste d'avant : de quoi l'annuler. */
data class RangementFait(val lots: List<LotRange>, val liste: ListeARanger)

/** La liste que l'utilisateur n'a pas fini de ranger ; vide s'il n'y en a pas. */
fun Stockage.listeEnCours(): ListeARanger =
    base.listeEnCoursQueries.enCours().executeAsOneOrNull() ?: ListeARanger()

fun Stockage.garder(liste: ListeARanger) {
    base.listeEnCoursQueries.garder(liste)
}

/** Ce que l'app sait d'un aliment pour proposer sa ligne ; rien s'il n'est pas dans la base. */
fun Stockage.alimentARanger(id: Uuid): AlimentARanger? = aliment(id)?.let { aliment ->
    val dernier = base.lotQueries.parAliment(id).executeAsList().map { it.enLot() }.maxByOrNull { it.versions.creeLe }
    AlimentARanger(aliment, aliment.durees(alimentType(aliment)), dernier?.emplacement)
}

/** Le produit déjà rangé sous ce code-barres, avec l'aliment que l'utilisateur lui a donné. */
fun Stockage.produitParCode(codeBarres: String) =
    base.produitQueries.parCode(codeBarres).executeAsOneOrNull()?.enProduit()

/**
 * Range les lignes prêtes de la liste : un lot et un ajout par paquet, et le
 * produit lu. Tout s'écrit, ou rien. Les autres lignes restent en cours.
 */
fun Stockage.ranger(liste: ListeARanger, heure: Instant): RangementFait = base.transactionWithResult {
    val auteur = auteur(heure)
    // Tout se calcule avant la première écriture : une ligne rangée changerait
    // le dernier emplacement de son aliment, que l'écran a montré aux suivantes.
    val lots = liste.pretes.map { it to rangementDe(it) }.flatMap { (ligne, rangement) -> rangerLigne(ligne, rangement, auteur, heure) }
    garder(liste.rangee())
    RangementFait(lots, liste)
}

private fun Stockage.rangementDe(ligne: LigneARanger): Rangement {
    val connu = checkNotNull(ligne.alimentId?.let(::alimentARanger)) { "aliment inconnu : ${ligne.alimentId}" }
    return ligne.rangement(connu)
}

private fun Stockage.rangerLigne(ligne: LigneARanger, rangement: Rangement, auteur: Auteur, heure: Instant): List<LotRange> {
    val alimentId = checkNotNull(ligne.alimentId) { "une ligne sans aliment ne se range pas" }
    val versions = Versions(heure, heure)
    val lot = Lot(
        id = Uuid.NIL,
        versions = versions,
        alimentId = alimentId,
        produitId = ligne.emballage?.let { enregistrerProduit(it, alimentId, rangement.quantite, versions) },
        emplacement = rangement.emplacement,
        forme = if (rangement.quantite is Precise) FormeDuLot.PRECIS else FormeDuLot.NIVEAU,
        acheteLe = ligne.acheteLe,
        // Une estimation se recalcule : elle ne se garde pas.
        dlc = rangement.dlc?.takeIf { it.nature == NatureDlc.REELLE },
        confirmeLe = heure,
        confirmePar = ligne.source,
    )
    return List(rangement.paquets) {
        val paquet = lot.copy(id = Uuid.generateV7())
        enregistrer(paquet)
        val ajout = Mouvement.Ajout(Uuid.generateV7().toString(), heure, rangement.quantite)
        ecrire(ajout, paquet.id, ligne.source, auteur, heure)
        LotRange(paquet.id, ajout.id)
    }
}

/**
 * Écrit le produit lu, avec l'aliment et le contenu de sa ligne. Compté dans une
 * autre unité qu'avant, il devient un autre produit : l'ancien, daté, reste à
 * ses lots, dont le stock se calcule avec son contenu (ADR-0028).
 */
private fun Stockage.enregistrerProduit(emballage: Emballage, alimentId: Uuid, quantite: Quantite, versions: Versions): Uuid {
    val lu = emballage.copy(conditionnement = quantite as? Precise).enProduit(Uuid.generateV7(), versions, alimentId)
    val ancien = produitParCode(emballage.codeBarres)
    val memeUnite = ancien != null && ancien.conditionnement?.unite == lu.conditionnement?.unite
    val produit = if (memeUnite) lu.copy(id = ancien.id, versions = ancien.versions.copy(modifieLe = versions.modifieLe)) else lu
    if (ancien != null && !memeUnite) {
        enregistrer(ancien.copy(versions = ancien.versions.copy(modifieLe = versions.modifieLe, supprimeLe = versions.modifieLe)))
    }
    enregistrer(produit)
    return produit.id
}

/**
 * Défait un rangement : une annulation par ajout, les lots supprimés, et la
 * liste rendue, sous ce qui a été lu depuis.
 */
fun Stockage.annuler(fait: RangementFait, heure: Instant): ListeARanger = base.transactionWithResult {
    val auteur = auteur(heure)
    for ((lotId, ajoutId) in fait.lots) {
        val lot = checkNotNull(lot(lotId)) { "lot inconnu : $lotId" }
        ecrire(Mouvement.Annulation(Uuid.generateV7().toString(), heure, ajoutId), lotId, lot.confirmePar, auteur, heure)
        enregistrer(lot.copy(versions = lot.versions.copy(modifieLe = heure, supprimeLe = heure)))
    }
    val rendues = fait.liste.lignes.map { it.id }.toSet()
    val lues = listeEnCours().lignes.filter { it.id !in rendues }
    fait.liste.copy(lignes = lues + fait.liste.lignes).also(::garder)
}

private fun Stockage.ecrire(mouvement: Mouvement, lotId: Uuid, source: Source, auteur: Auteur, heure: Instant) {
    val refus = ajouter(MouvementDuJournal(lotId, mouvement, source, auteur.membreId, auteur.appareilId, enregistreLe = heure))
    check(refus == null) { "mouvement refusé : $refus" }
}
