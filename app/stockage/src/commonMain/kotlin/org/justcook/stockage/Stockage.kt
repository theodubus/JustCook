package org.justcook.stockage

import app.cash.sqldelight.db.SqlDriver
import org.justcook.domaine.Aliment
import org.justcook.domaine.Conservation
import org.justcook.domaine.Emplacement
import org.justcook.domaine.Foyer
import org.justcook.domaine.Lot
import org.justcook.domaine.Membre
import org.justcook.domaine.ModeDuLot
import org.justcook.domaine.Mouvement
import org.justcook.domaine.MouvementDuJournal
import org.justcook.domaine.Origine
import org.justcook.domaine.Produit
import org.justcook.domaine.Refus
import org.justcook.domaine.Resultat
import org.justcook.domaine.Stock
import org.justcook.domaine.Versions
import org.justcook.domaine.calculerStock
import org.justcook.domaine.conservationA
import org.justcook.domaine.mode
import org.justcook.stockage.base.Appareil
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Qui saisit : un membre, sur un appareil. */
data class Auteur(val membreId: Uuid, val appareilId: Uuid)

/**
 * Ce que l'app garde sur l'appareil (ADR-0023). Une entité s'écrit en entier,
 * neuve ou modifiée ; supprimée, elle garde sa ligne, datée. Un mouvement ne
 * fait que s'ajouter. Les appels bloquent : ils se font hors du fil de l'écran.
 */
class Stockage(pilote: SqlDriver, private val referentiel: Referentiel) {
    private val base = ouvrirBase(pilote)

    /**
     * Met la base au référentiel livré avec l'app (ADR-0027) : un aliment neuf
     * ou changé s'écrit, un aliment retiré garde sa ligne, datée, pour les lots
     * qui le citent. Ceux de l'utilisateur ne bougent pas.
     */
    internal fun chargerReferentiel(heure: Instant) = base.transaction {
        val connus = base.alimentQueries.parOrigine(Origine.REFERENTIEL).executeAsList()
            .map { it.enAliment() }.associateBy { it.id }
        val livres = referentiel.aliments.associateBy { it.id }
        for ((id, livre) in livres) {
            val connu = connus[id]
            val aliment = livre.enAliment(connu?.versions?.copy(supprimeLe = null) ?: Versions(heure, heure))
            if (aliment != connu) enregistrer(aliment.copy(versions = aliment.versions.copy(modifieLe = heure)))
        }
        for (retire in (connus - livres.keys).values.filter { it.versions.supprimeLe == null }) {
            enregistrer(retire.copy(versions = retire.versions.copy(modifieLe = heure, supprimeLe = heure)))
        }
    }

    /** La conservation d'un aliment à [emplacement], par la règle du domaine ; un refus là où rien ne la dit. */
    fun conservation(aliment: Aliment, emplacement: Emplacement): Resultat<Conservation> =
        aliment.conservationA(emplacement, referentiel.alimentType(aliment.categorie)?.let(::aliment))

    /** L'auteur des saisies de cet appareil ; le premier appel crée son foyer, son membre et l'appareil. */
    fun auteur(heure: Instant): Auteur = base.transactionWithResult {
        val connu = base.foyerQueries.cetAppareil().executeAsOneOrNull()
        val appareil = connu ?: Appareil(id = Uuid.generateV7(), membre_id = creerMembre(heure).id)
            .also(base.foyerQueries::creerAppareil)
        Auteur(appareil.membre_id, appareil.id)
    }

    /** Un foyer d'une personne : un couvert. */
    private fun creerMembre(heure: Instant): Membre {
        val foyer = Foyer(Uuid.generateV7(), Versions(heure, heure), couvertsDefaut = 1)
        enregistrer(foyer)
        return Membre(Uuid.generateV7(), Versions(heure, heure), foyer.id).also(::enregistrer)
    }

    fun enregistrer(aliment: Aliment) {
        base.alimentQueries.enregistrer(aliment.enLigne())
    }

    fun enregistrer(produit: Produit) {
        base.produitQueries.enregistrer(produit.enLigne())
    }

    fun enregistrer(lot: Lot) {
        base.lotQueries.enregistrer(lot.enLigne())
    }

    fun enregistrer(foyer: Foyer) {
        base.foyerQueries.enregistrerFoyer(foyer.enLigne())
    }

    fun enregistrer(membre: Membre) {
        base.foyerQueries.enregistrerMembre(membre.enLigne())
    }

    fun aliment(id: Uuid): Aliment? = base.alimentQueries.parId(id).executeAsOneOrNull()?.enAliment()

    fun produit(id: Uuid): Produit? = base.produitQueries.parId(id).executeAsOneOrNull()?.enProduit()

    fun lot(id: Uuid): Lot? = base.lotQueries.parId(id).executeAsOneOrNull()?.enLot()

    fun foyer(id: Uuid): Foyer? = base.foyerQueries.foyerParId(id).executeAsOneOrNull()?.enFoyer()

    fun membre(id: Uuid): Membre? = base.foyerQueries.membreParId(id).executeAsOneOrNull()?.enMembre()

    /** Les aliments, sans les supprimés ; de même pour [produits] et [lots]. */
    fun aliments(): List<Aliment> = base.alimentQueries.presents().executeAsList().map { it.enAliment() }

    fun produits(): List<Produit> = base.produitQueries.presents().executeAsList().map { it.enProduit() }

    fun lots(): List<Lot> = base.lotQueries.presents().executeAsList().map { it.enLot() }

    /**
     * Ajoute un mouvement au journal de son lot ; rend le refus de la règle du
     * stock, et n'écrit rien, si le lot ne peut pas le compter. Un journal ne
     * se réécrit pas : une annulation sans cible y rendrait le stock
     * incalculable pour toujours.
     */
    fun ajouter(entree: MouvementDuJournal): Refus? = base.transactionWithResult {
        val mouvement = entree.mouvement
        val cible = (mouvement as? Mouvement.Annulation)?.let { annulation ->
            journal(entree.lotId).map { it.mouvement }.find { it.id == annulation.annuleId }
        }
        when (val essai = calculerStock(mode(entree.lotId), setOfNotNull(cible, mouvement), mouvement.horodatage)) {
            is Resultat.Refuse -> essai.refus
            is Resultat.Valeur -> {
                base.mouvementQueries.ajouter(entree.enLigne())
                null
            }
        }
    }

    /** Le journal d'un lot, dans l'ordre où la base le rend : la règle du stock le trie. */
    fun journal(lotId: Uuid): List<MouvementDuJournal> =
        base.mouvementQueries.duLot(lotId).executeAsList().map { it.enMouvementDuJournal() }

    /** Le stock d'un lot à [heure], calculé par le domaine depuis le journal enregistré. */
    fun stock(lotId: Uuid, heure: Instant): Resultat<Stock> = base.transactionWithResult {
        calculerStock(mode(lotId), journal(lotId).map { it.mouvement }.toSet(), heure)
    }

    private fun mode(lotId: Uuid): ModeDuLot {
        val lot = requireNotNull(lot(lotId)) { "lot inconnu : $lotId" }
        val aliment = checkNotNull(aliment(lot.alimentId)) { "aliment inconnu : ${lot.alimentId}" }
        return lot.mode(aliment, lot.produitId?.let(::produit))
    }
}
