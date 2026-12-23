package org.justcook.domaine

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

// La vue du stock (docs/specs/vue-du-stock.md) : ce qui périme bientôt, puis
// chaque emplacement, les paquets d'un même produit sur une ligne.

/** Un lot, et ce que les règles en disent à une heure donnée. */
data class Paquet(
    val lot: Lot,
    val aliment: Aliment,
    val produit: Produit? = null,
    /** Ce qui a été rangé. */
    val range: Quantite,
    /** Ce qu'il en reste ; rien quand il est épuisé. */
    val reste: Quantite?,
    /** Aucune là où rien ne dit combien de temps l'aliment se garde. */
    val peremption: Peremption?,
    val confiance: Confiance,
    val demiVieJours: Double,
    val cher: Boolean,
    /** Aucun paquet de sa ligne ne se compte : une pièce, une salade, y a donc un état. */
    val seul: Boolean = true,
) {
    /** Ce que vaut une de ses pièces, s'il se compte. */
    val taille: Double? get() = tailleDUnePiece(aliment.dimension, range, produit?.unitesParPaquet, seule = seul && !reste.plusDUne())

    val entame: Boolean get() = lot.ouvertLe != null || reste != null && estEntame(range, reste)

    val affiche: Reste
        get() = resteAffiche(aliment.dimension, range, checkNotNull(reste) { "paquet épuisé" }, lot.ouvertLe != null, produit?.unitesParPaquet, seul)
}

/** Ce qui réunit des paquets sur une ligne : le même aliment, le même produit, le même emplacement. */
data class CleDeLigne(val alimentId: Uuid, val produitId: Uuid?, val emplacement: Emplacement)

/** Une ligne de la vue ; ses [paquets], le premier à finir d'abord. */
data class LigneDeStock(
    val nom: String,
    val paquets: List<Paquet>,
    /** Elle ne se montre que pour distinguer deux produits du même nom. */
    val marque: String? = null,
) {
    init {
        require(paquets.isNotEmpty()) { "une ligne a au moins un paquet" }
    }

    val premier: Paquet get() = paquets.first()

    val cle: CleDeLigne get() = premier.lot.cleDeLigne()

    val emplacement: Emplacement get() = premier.lot.emplacement

    /** La date la plus proche de ses paquets. */
    val peremption: Peremption? get() = paquets.mapNotNull { it.peremption }.minWithOrNull(compareBy({ it.dlc.date }, { it.etat }))

    val etatDlc: EtatDlc get() = peremption?.etat ?: EtatDlc.OK

    val seCompte: Boolean get() = paquets.asSequence().all { it.taille != null }

    /** Les pièces de tous ses paquets ; ce qui ne se compte pas dit l'état du premier. */
    val reste: Reste
        get() = if (seCompte) Reste.Compte(paquets.sumOf { it.pieces }) else premier.affiche

    /** Le doute sur ce [reste] : le plus grand de ceux des paquets qu'il compte. */
    val degre: Degre get() = paquetsDemandes.map { it.confiance.degre }.max()
}

/** Les pièces d'un paquet qui se compte ; aucune pour un autre. */
internal val Paquet.pieces: Int get() = (affiche as? Reste.Compte)?.nombre ?: 0

private fun Lot.cleDeLigne() = CleDeLigne(alimentId, produitId, emplacement)

/** Le stock tel qu'il se montre. */
data class VueDuStock(
    /** Ce qui presse, puis ce dont la date est passée. */
    val aFinir: List<LigneDeStock> = emptyList(),
    /** Tout le reste ; un emplacement vide n'y est pas. */
    val parEmplacement: Map<Emplacement, List<LigneDeStock>> = emptyMap(),
) {
    val lignes: List<LigneDeStock> get() = aFinir + parEmplacement.values.flatten()
}

/** L'entamé, sinon celui dont la date vient le plus tôt, sinon le plus ancien. */
private val PREMIER_A_FINIR = compareByDescending<Paquet> { it.entame }
    .thenBy(nullsLast()) { it.peremption?.dlc?.date }
    .thenBy { it.lot.acheteLe }
    .thenBy { it.lot.id }

private val PAR_DATE = compareBy<LigneDeStock, _>(nullsLast()) { it.peremption?.dlc?.date }
private val PAR_NOM = compareBy<LigneDeStock> { it.nom.sansAccent() }
private val DANS_L_ORDRE_DES_PAQUETS = compareBy<LigneDeStock> { it.premier.lot.id }

/** Ce qui presse vient avant ce dont la date est passée. */
private val A_FINIR = listOf(EtatDlc.PRESSE, EtatDlc.DOUTEUX)

/** Range les paquets en lignes, nommées dans [langue]. */
fun List<Paquet>.vueDuStock(langue: String): VueDuStock {
    val lignes = filter { it.reste != null }.groupBy { it.lot.cleDeLigne() }.values
        .map { LigneDeStock(it.first().aliment.nom(langue), it.comptesEnsemble().sortedWith(PREMIER_A_FINIR)) }
        .avecLesMarques()
    val (aFinir, autres) = lignes.partition { it.etatDlc in A_FINIR }
    return VueDuStock(
        aFinir = aFinir.sortedWith(compareBy<LigneDeStock> { A_FINIR.indexOf(it.etatDlc) }.then(PAR_DATE).then(PAR_NOM).then(DANS_L_ORDRE_DES_PAQUETS)),
        parEmplacement = Emplacement.entries.associateWith { lieu ->
            autres.filter { it.emplacement == lieu }.sortedWith(PAR_NOM.then(PAR_DATE).then(DANS_L_ORDRE_DES_PAQUETS))
        }.filterValues { it.isNotEmpty() },
    )
}

/** Un avocat, puis un filet de trois : la ligne en compte quatre. */
private fun List<Paquet>.comptesEnsemble(): List<Paquet> = if (asSequence().any { it.taille != null }) map { it.copy(seul = false) } else this

private fun List<LigneDeStock>.avecLesMarques(): List<LigneDeStock> {
    val produitsParNom = groupBy({ it.nom }, { it.cle.produitId }).mapValues { it.value.distinct().size }
    return map { if (produitsParNom.getValue(it.nom) > 1) it.copy(marque = it.premier.produit?.marque) else it }
}

/**
 * Ce que « J'ai utilisé » propose, le plus probable d'abord : ce qui presse et
 * ce qui est douteux, dans l'ordre de la vue ; puis ce qui sort le plus souvent,
 * par aliment ([joursDeSortie]), l'entamé et l'ordre alphabétique à égalité.
 */
fun VueDuStock.ordreDesSorties(joursDeSortie: Map<Uuid, Int>): List<LigneDeStock> =
    aFinir + parEmplacement.values.flatten().sortedWith(
        compareByDescending<LigneDeStock> { joursDeSortie[it.cle.alimentId] ?: 0 }
            .thenByDescending { it.premier.entame }.then(PAR_NOM).then(DANS_L_ORDRE_DES_PAQUETS),
    )

/** Ce qui compte pour dire qu'un aliment sert souvent. */
private val USAGE_RECENT = 60.days

/** Le nombre de jours où un aliment est sorti récemment, d'après les [journaux] de tous ses lots, finis compris. */
fun joursDeSortie(journaux: Collection<Set<Mouvement>>, heure: Instant, fuseau: TimeZone): Int =
    journaux.flatMap { it.passes(heure).comptes() }
        .filter { it is Mouvement.Sortie && it.horodatage > heure - USAGE_RECENT }
        .distinctBy { it.horodatage.toLocalDateTime(fuseau).date }.size

/**
 * Le paquet que ce lot fait à [heure], d'après son [journal] ; rien s'il ne se
 * calcule pas, ou qu'aucun ajout ne compte plus.
 */
fun Lot.enPaquet(
    aliment: Aliment,
    produit: Produit?,
    journal: Set<Mouvement>,
    conservation: Resultat<Conservation>,
    categories: List<Categorie>,
    heure: Instant,
    fuseau: TimeZone,
): Paquet? {
    val mode = mode(aliment, produit)
    val range = rangeDans(mode, journal, heure) ?: return null
    val stock = calculerStock(mode, journal, heure) as? Resultat.Valeur ?: return null
    val demiVie = categories.demiVieJours(aliment.categorie, emplacement)
    return Paquet(
        lot = this,
        aliment = aliment,
        produit = produit,
        range = range,
        reste = stock.valeur.quantite,
        peremption = (peremption(journal, conservation, heure, fuseau) as? Resultat.Valeur)?.valeur,
        confiance = calculerConfiance(confirmeLe, confirmePar, demiVie, heure),
        demiVieJours = demiVie,
        cher = categories.asSequence().any { it.cle == aliment.categorie && it.chere },
    )
}
