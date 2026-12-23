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

/**
 * Une ligne de la liste. Elle ne garde que ce que l'utilisateur a corrigé :
 * tout le reste se propose de nouveau quand l'aliment change.
 */
data class LigneARanger(
    val id: Uuid,
    /** Aucun tant que personne ne l'a nommé : la ligne ne se range pas. */
    val alimentId: Uuid?,
    /** Aucun quand l'aliment s'est choisi sans code-barres. */
    val emballage: Emballage? = null,
    /** Le jour où le produit a été lu, même rangé plus tard. */
    val acheteLe: LocalDate,
    val nombre: Int = 1,
    val emplacementCorrige: Emplacement? = null,
    val contenuCorrige: Precise? = null,
    /** Une date changée vaut une date lue sur l'emballage. */
    val dateCorrigee: LocalDate? = null,
) {
    init {
        require(nombre >= 1) { "une ligne compte au moins un produit : $nombre" }
    }

    val source: Source get() = if (emballage == null) Source.SAISIE else Source.CODE_BARRES

    /** « + » et « – » ; à un, « – » ne fait rien. */
    fun compter(deplus: Int): LigneARanger = copy(nombre = (nombre + deplus).coerceAtLeast(1))

    private fun memeProduit(autre: LigneARanger): Boolean = when (emballage) {
        null -> autre.emballage == null && alimentId == autre.alimentId
        else -> emballage.codeBarres == autre.emballage?.codeBarres
    }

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

    /**
     * Un produit lu, ou un aliment choisi : un de plus sur sa ligne, sinon une
     * ligne neuve. Il s'ouvre en tête ; si l'utilisateur vient de toucher la
     * fiche, elle reste ouverte ([garderLaFiche]), et le produit se place dessous.
     */
    fun lire(lue: LigneARanger, garderLaFiche: Boolean = false): ListeARanger {
        val deja = lignes.firstOrNull { it.accueille(lue) }
        val ligne = deja?.compter(lue.nombre) ?: lue
        val fiche = lignes.firstOrNull { it.id == ouverte }.takeIf { garderLaFiche }
        return when (fiche?.id) {
            null -> ListeARanger(listOf(ligne) + lignes.sans(ligne.id), ouverte = ligne.id)
            ligne.id -> corriger(ligne.id) { ligne }
            else -> copy(lignes = listOf(fiche, ligne) + lignes.sans(fiche.id).sans(ligne.id))
        }
    }

    fun corriger(id: Uuid, correction: (LigneARanger) -> LigneARanger): ListeARanger =
        copy(lignes = lignes.map { if (it.id == id) correction(it) else it })

    fun ouvrir(id: Uuid): ListeARanger = copy(ouverte = id)

    fun retirer(id: Uuid): ListeARanger =
        ListeARanger(lignes.sans(id), ouverte = ouverte.takeIf { it != id })

    /** Ce qui reste une fois les lignes [pretes] rangées. */
    fun rangee(): ListeARanger = ListeARanger(lignes - pretes.toSet())
}

private fun List<LigneARanger>.sans(id: Uuid) = filter { it.id != id }
