package org.justcook.domaine

import kotlinx.datetime.LocalDate
import org.justcook.domaine.Quantite.Precise
import kotlin.uuid.Uuid

// La liste de l'écran de validation (docs/specs/ecran-de-validation.md) : ce que
// fait chaque geste, sans écran ni base.

/** Ce que l'emballage dit d'un produit, avant qu'il se range. */
data class Emballage(
    val codeBarres: String,
    val marque: String? = null,
    val libelle: String? = null,
    val conditionnement: Precise? = null,
    val unitesParPaquet: Int? = null,
    val off: FicheOpenFoodFacts? = null,
) {
    /** Le produit que « Ranger » écrit, avec l'aliment de sa ligne : le prochain scan le proposera. */
    fun enProduit(id: Uuid, versions: Versions, alimentId: Uuid) =
        Produit(id, versions, alimentId, codeBarres, marque, libelle, conditionnement, unitesParPaquet, off)
}

/** Ce que dit l'emballage d'un produit déjà rangé, lu de nouveau. */
fun Produit.emballage(): Emballage? =
    codeBarres?.let { Emballage(it, marque, libelle, conditionnement, unitesParPaquet, off) }

/**
 * Une ligne de la liste. Elle ne garde que ce que l'utilisateur a corrigé :
 * tout le reste se propose de nouveau quand l'aliment change.
 */
data class LigneARanger(
    val id: Uuid,
    /** Aucun tant que personne ne l'a nommé : la ligne ne se range pas. */
    val alimentId: Uuid?,
    /** Aucun quand l'aliment s'est choisi sans code-barres, ou que le code est propre au magasin. */
    val emballage: Emballage? = null,
    /** Le jour où le produit a été lu, même rangé plus tard. */
    val acheteLe: LocalDate,
    val nombre: Int = 1,
    val emplacementCorrige: Emplacement? = null,
    val contenuCorrige: Precise? = null,
    /** Une date changée vaut une date lue sur l'emballage. */
    val dateCorrigee: LocalDate? = null,
    /** Aucune base de produits n'a encore répondu de ce code. */
    val aChercher: Boolean = false,
    /** Les aliments entre lesquels l'app hésite, quand personne ne l'a nommé. */
    val choix: List<Uuid> = emptyList(),
) {
    init {
        require(nombre >= 1) { "une ligne compte au moins un produit : $nombre" }
    }

    val source: Source get() = if (emballage == null) Source.SAISIE else Source.CODE_BARRES

    /** « + » et « – » ; à un, « – » ne fait rien. */
    fun compter(deplus: Int): LigneARanger = copy(nombre = (nombre + deplus).coerceAtLeast(1))

    /** Deux codes propres au magasin ne disent rien l'un de l'autre, tant que personne ne les a nommés. */
    internal fun memeProduit(autre: LigneARanger): Boolean = when (emballage) {
        null -> autre.emballage == null && alimentId != null && alimentId == autre.alimentId
        else -> emballage.codeBarres == autre.emballage?.codeBarres
    }

    /** Un paquet de plus d'un produit que la liste sait déjà nommer. */
    internal fun commeSur(connue: LigneARanger): LigneARanger =
        copy(alimentId = connue.alimentId, emballage = connue.emballage, aChercher = connue.aChercher, choix = connue.choix)

    /** Deux paquets n'ont pas toujours la même date : une date changée ne vaut que pour les siens. */
    internal fun accueille(autre: LigneARanger): Boolean = memeProduit(autre) && dateCorrigee == null
}

/** Ce que l'app sait d'un aliment pour proposer où, combien et jusqu'à quand. */
data class AlimentARanger(
    val aliment: Aliment,
    /** Ses durées, ou celles de l'aliment type de sa catégorie ([durees]). */
    val durees: Map<Emplacement, Conservation>,
    /** Où l'utilisateur l'a rangé la dernière fois. */
    val dernierEmplacement: Emplacement? = null,
)

/** Ce qu'une ligne range : autant de [paquets] pareils, chacun un lot. */
data class Rangement(
    val emplacement: Emplacement,
    val quantite: Quantite,
    val paquets: Int,
    /** Lue si l'utilisateur l'a changée, sinon estimée ; aucune là où l'aliment n'a pas de durée. */
    val dlc: Dlc?,
)

/** Ce que la ligne range, corrections comprises, pour l'aliment qu'elle nomme. */
fun LigneARanger.rangement(connu: AlimentARanger): Rangement {
    val emplacement = emplacementCorrige ?: connu.aliment.emplacementPropose(connu.durees, connu.dernierEmplacement)
    // Sans code-barres, trois poireaux font un seul lot de trois.
    val enPieces = emballage == null && contenuCorrige == null && connu.aliment.dimension == Dimension.PIECE
    return Rangement(
        emplacement = emplacement,
        quantite = when {
            enPieces -> Precise(nombre.toDouble(), UniteDeBase.PIECE)
            else -> connu.aliment.quantiteProposee(contenuCorrige ?: emballage?.conditionnement)
        },
        paquets = if (enPieces) 1 else nombre,
        dlc = dateCorrigee?.let { Dlc(it, NatureDlc.REELLE) } ?: connu.durees[emplacement]?.dlcEstimee(acheteLe),
    )
}

/** La liste, le dernier produit lu en premier ; [ouverte] est la ligne dépliée en fiche. */
data class ListeARanger(val lignes: List<LigneARanger> = emptyList(), val ouverte: Uuid? = null) {
    /** Les lignes que « Ranger » prend ; les autres attendent un aliment. */
    val pretes: List<LigneARanger> get() = lignes.filter { it.alimentId != null }

    /** Les codes que personne n'a encore cherchés, le plus ancien d'abord. */
    val codesAChercher: List<String>
        get() = lignes.filter { it.aChercher }.mapNotNull { it.emballage?.codeBarres }.distinct().reversed()

    /**
     * Un produit lu, ou un aliment choisi : un de plus sur sa ligne, sinon une
     * ligne neuve. Il s'ouvre en tête ; si l'utilisateur vient de toucher la
     * fiche, elle reste ouverte ([garderLaFiche]), et le produit se place dessous.
     */
    fun lire(lue: LigneARanger, garderLaFiche: Boolean = false): ListeARanger {
        val deja = lignes.firstOrNull { it.accueille(lue) }
        val ligne = deja?.compter(lue.nombre) ?: lignes.firstOrNull { it.memeProduit(lue) }?.let(lue::commeSur) ?: lue
        val fiche = lignes.firstOrNull { it.id == ouverte }.takeIf { garderLaFiche }
        return when (fiche?.id) {
            null -> ListeARanger(listOf(ligne) + lignes.sans(ligne.id), ouverte = ligne.id)
            ligne.id -> corriger(ligne.id) { ligne }
            else -> copy(lignes = listOf(fiche, ligne) + lignes.sans(fiche.id).sans(ligne.id))
        }
    }

    fun corriger(id: Uuid, correction: (LigneARanger) -> LigneARanger): ListeARanger =
        copy(lignes = lignes.map { if (it.id == id) correction(it) else it })

    /** La fiche trouvée complète les lignes de son code, sans changer l'aliment que l'utilisateur a donné. */
    fun completer(trouve: ReponseSurUnProduit.Trouve, proposes: AlimentsProposes): ListeARanger =
        repondre(trouve.emballage.codeBarres) {
            it.copy(emballage = trouve.emballage, alimentId = it.alimentId ?: proposes.sur, choix = proposes.aliments)
        }

    /** Personne ne connaît ce code : ses lignes attendent un nom de l'utilisateur. */
    fun sansFiche(code: String): ListeARanger = repondre(code) { it }

    private fun repondre(code: String, reponse: (LigneARanger) -> LigneARanger): ListeARanger =
        copy(lignes = lignes.map { if (it.aChercher && it.emballage?.codeBarres == code) reponse(it).copy(aChercher = false) else it })

    /** Donne son aliment à une ligne, et à celles du même code qui en attendent un. */
    fun nommer(id: Uuid, alimentId: Uuid): ListeARanger {
        val nommee = lignes.firstOrNull { it.id == id } ?: return this
        return copy(
            lignes = lignes.map {
                val attend = it.alimentId == null && it.memeProduit(nommee)
                if (it.id == id || attend) it.copy(alimentId = alimentId) else it
            },
        )
    }

    fun ouvrir(id: Uuid): ListeARanger = copy(ouverte = id)

    fun retirer(id: Uuid): ListeARanger =
        ListeARanger(lignes.sans(id), ouverte = ouverte.takeIf { it != id })

    /** Ce qui reste une fois les lignes [pretes] rangées. */
    fun rangee(): ListeARanger = ListeARanger(lignes - pretes.toSet())

    /**
     * Rend la liste d'[avant] un rangement annulé, sous ce qui a été lu depuis.
     * Une ligne restée en cours garde ce qui lui est arrivé entre-temps, et une
     * ligne retirée ne revient pas.
     */
    fun reprendre(avant: ListeARanger): ListeARanger {
        val actuelles = lignes.associateBy { it.id }
        val rendues = avant.lignes.mapNotNull { actuelles[it.id] ?: it.takeIf { it.alimentId != null } }
        return avant.copy(lignes = lignes - rendues.toSet() + rendues)
    }
}

private fun List<LigneARanger>.sans(id: Uuid) = filter { it.id != id }
