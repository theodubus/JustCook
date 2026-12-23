package org.justcook.stockage

import app.cash.sqldelight.db.SqlDriver
import kotlinx.datetime.TimeZone
import org.justcook.domaine.Aliment
import org.justcook.domaine.Categorie
import org.justcook.domaine.Conservation
import org.justcook.domaine.Emplacement
import org.justcook.domaine.Foyer
import org.justcook.domaine.Lot
import org.justcook.domaine.Membre
import org.justcook.domaine.ModeDuLot
import org.justcook.domaine.Mouvement
import org.justcook.domaine.MouvementDuJournal
import org.justcook.domaine.Origine
import org.justcook.domaine.Peremption
import org.justcook.domaine.Produit
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Refus
import org.justcook.domaine.Reglages
import org.justcook.domaine.Resultat
import org.justcook.domaine.Stock
import org.justcook.domaine.Versions
import org.justcook.domaine.calculerStock
import org.justcook.domaine.conservationA
import org.justcook.domaine.creerAliment
import org.justcook.domaine.mode
import org.justcook.domaine.peremption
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
    internal val base = ouvrirBase(pilote)

    /**
     * Met la base au référentiel livré avec l'app (ADR-0027) : un aliment neuf
     * ou changé s'écrit, un aliment retiré garde sa ligne, datée, pour les lots
     * qui le citent, et aucun ne perd de quoi compter leur stock (ADR-0028).
     * Ceux de l'utilisateur ne bougent pas.
     */
    internal fun chargerReferentiel(heure: Instant) = base.transaction {
        val connus = base.alimentQueries.parOrigine(Origine.REFERENTIEL).executeAsList()
            .map { it.enAliment() }.associateBy { it.id }
        val livres = referentiel.aliments.associateBy { it.id }
        for ((id, livre) in livres) {
            val connu = connus[id]
            val aliment = when (connu) {
                null -> livre.enAliment(Versions(heure, heure))
                else -> livre.enAliment(connu.versions.copy(supprimeLe = null)).comptantComme(connu)
            }
            if (aliment != connu) enregistrer(aliment.copy(versions = aliment.versions.copy(modifieLe = heure)))
        }
        for (retire in (connus - livres.keys).values.filter { it.versions.supprimeLe == null }) {
            enregistrer(retire.copy(versions = retire.versions.copy(modifieLe = heure, supprimeLe = heure)))
        }
    }

    /** La conservation d'un aliment à [emplacement], par la règle du domaine ; un refus là où rien ne la dit. */
    fun conservation(aliment: Aliment, emplacement: Emplacement): Resultat<Conservation> =
        aliment.conservationA(emplacement, alimentType(aliment))

    /** L'aliment type de la catégorie de [aliment], dont un aliment créé prend les durées. */
    internal fun alimentType(aliment: Aliment): Aliment? = idDeLAlimentType(aliment)?.let(::aliment)

    internal fun idDeLAlimentType(aliment: Aliment): Uuid? = referentiel.alimentType(aliment.categorie)

    /** Les familles d'aliments, entre lesquelles l'utilisateur range ceux qu'il crée. */
    fun categories(): List<Categorie> = referentiel.categories

    /** Crée un aliment de cette [categorie], que [contenu] dit comment compter. */
    fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?, heure: Instant): Aliment {
        val type = checkNotNull(referentiel.alimentType(categorie.cle)?.let(::aliment)) { "catégorie sans aliment type : ${categorie.cle}" }
        return creerAliment(Uuid.generateV7(), Versions(heure, heure), nom, langue, type, contenu).also(::enregistrer)
    }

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

    /** Ce que l'utilisateur a réglé ; sans réglage, ceux de l'app. */
    fun reglages(): Reglages = base.reglagesQueries.enVigueur().executeAsOneOrNull() ?: Reglages()

    fun regler(reglages: Reglages) {
        base.reglagesQueries.regler(reglages)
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
     * stock, et n'écrit rien, si le journal ne se calcule pas avec lui, à son
     * heure comme à la fin. Un journal ne se réécrit pas : une annulation sans
     * cible, ou une seconde unité, y rendrait le stock incalculable pour toujours.
     */
    fun ajouter(entree: MouvementDuJournal): Refus? = base.transactionWithResult {
        val mouvement = entree.mouvement
        val journal = mouvements(entree.lotId) + mouvement
        val mode = mode(entree.lotId)
        val refus = listOf(mouvement.horodatage, journal.maxOf { it.horodatage })
            .firstNotNullOfOrNull { (calculerStock(mode, journal, it) as? Resultat.Refuse)?.refus }
        if (refus == null) base.mouvementQueries.ajouter(entree.enLigne())
        refus
    }

    /** Le journal d'un lot, dans l'ordre où la base le rend : la règle du stock le trie. */
    fun journal(lotId: Uuid): List<MouvementDuJournal> =
        base.mouvementQueries.duLot(lotId).executeAsList().map { it.enMouvementDuJournal() }

    /** Le stock d'un lot à [heure], calculé par le domaine depuis le journal enregistré. */
    fun stock(lotId: Uuid, heure: Instant): Resultat<Stock> = base.transactionWithResult {
        calculerStock(mode(lotId), mouvements(lotId), heure)
    }

    /**
     * La péremption d'un lot à [heure], dans [fuseau], avec la conservation de
     * son aliment ; un refus si rien ne la dit et qu'aucune date ne s'est lue.
     */
    fun peremption(lotId: Uuid, heure: Instant, fuseau: TimeZone): Resultat<Peremption> = base.transactionWithResult {
        val lot = lotConnu(lotId)
        lot.peremption(mouvements(lotId), conservation(alimentDe(lot), lot.emplacement), heure, fuseau)
    }

    private fun mouvements(lotId: Uuid): Set<Mouvement> = journal(lotId).map { it.mouvement }.toSet()

    private fun mode(lotId: Uuid): ModeDuLot {
        val lot = lotConnu(lotId)
        return lot.mode(alimentDe(lot), lot.produitId?.let(::produit))
    }

    private fun lotConnu(id: Uuid): Lot = requireNotNull(lot(id)) { "lot inconnu : $id" }

    private fun alimentDe(lot: Lot): Aliment = checkNotNull(aliment(lot.alimentId)) { "aliment inconnu : ${lot.alimentId}" }
}

/**
 * Cet aliment d'une version plus récente, compté comme l'appareil le compte déjà :
 * dans la dimension [connu], et avec un conditionnement type si [connu] en a un.
 */
private fun Aliment.comptantComme(connu: Aliment): Aliment {
    val nouveau = mesures.conditionnementType.takeIf { dimension == connu.dimension }
    return copy(
        dimension = connu.dimension,
        mesures = mesures.copy(conditionnementType = nouveau ?: connu.mesures.conditionnementType),
    )
}
