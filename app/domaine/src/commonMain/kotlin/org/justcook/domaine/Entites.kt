package org.justcook.domaine

import kotlinx.datetime.LocalDate
import org.justcook.domaine.Quantite.Precise
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Les entités de la phase 0 (docs/specs/modele-de-donnees.md) : des valeurs
// que le stockage garde et que les règles lisent.

/** Ce que porte toute entité, sauf le mouvement ; supprimée, elle laisse une trace. */
data class Versions(val creeLe: Instant, val modifieLe: Instant, val supprimeLe: Instant? = null)

/** Ce qui se mesure d'un aliment, et l'unité de base où son stock se compte. */
enum class Dimension(val cle: String, val unite: UniteDeBase) {
    MASSE("masse", UniteDeBase.GRAMME),
    VOLUME("volume", UniteDeBase.MILLILITRE),
    PIECE("piece", UniteDeBase.PIECE),
}

/** Les quatorze allergènes de la réglementation européenne. */
enum class Allergene(val cle: String) {
    GLUTEN("gluten"),
    CRUSTACES("crustaces"),
    OEUFS("oeufs"),
    POISSONS("poissons"),
    ARACHIDES("arachides"),
    SOJA("soja"),
    LAIT("lait"),
    FRUITS_A_COQUE("fruits-a-coque"),
    CELERI("celeri"),
    MOUTARDE("moutarde"),
    SESAME("sesame"),
    SULFITES("sulfites"),
    LUPIN("lupin"),
    MOLLUSQUES("mollusques"),
}

enum class Regime(val cle: String) {
    VEGETARIEN("vegetarien"),
    VEGAN("vegan"),
    SANS_GLUTEN("sans-gluten"),
    SANS_LACTOSE("sans-lactose"),
    HALAL("halal"),
    CASHER("casher"),
}

/** D'où vient un aliment : livré avec l'app, ou créé par l'utilisateur. */
enum class Origine(val cle: String) {
    REFERENTIEL("referentiel"),
    UTILISATEUR("utilisateur"),
}

/** Combien de jours un aliment se garde à un emplacement, fermé, puis une fois ouvert. */
data class Conservation(val fermeJoursMin: Int, val fermeJoursMax: Int, val ouvertJours: Int? = null)

/** La notion canonique, indépendante de la marque (ADR-0005). */
data class Aliment(
    val id: Uuid,
    val versions: Versions,
    /** L'identifiant lisible du référentiel ; aucun pour un aliment créé par l'utilisateur. */
    val cle: String?,
    /** Le nom affiché, par code de langue. */
    val noms: Map<String, String>,
    /** Ce que la voix ou un ticket peut dire pour lui, par code de langue. */
    val synonymes: Map<String, List<String>> = emptyMap(),
    val categorie: String,
    val rayon: String,
    val dimension: Dimension,
    val mesures: MesuresDeLAliment = MesuresDeLAliment(),
    val conservation: Map<Emplacement, Conservation> = emptyMap(),
    val regimes: Set<Regime> = emptySet(),
    val allergenes: Set<Allergene> = emptySet(),
    val origine: Origine,
) {
    init {
        require("fr" in noms) { "un aliment a un nom français : $noms" }
    }
}

/** Une famille d'aliments du référentiel, par sa clé et ses noms par code de langue. */
data class Categorie(
    val cle: String,
    val noms: Map<String, String>,
    /** En combien de jours l'app perd la moitié de sa confiance dans un lot. */
    val demiVieJours: Double,
    /** Ses aliments valent une question. */
    val chere: Boolean,
)

/** Le lien vers une fiche d'Open Food Facts, pour l'attribution. */
data class FicheOpenFoodFacts(val code: String, val luLe: Instant)

/** Un article du commerce, rattaché à un aliment. */
data class Produit(
    val id: Uuid,
    val versions: Versions,
    val alimentId: Uuid,
    val codeBarres: String? = null,
    val marque: String? = null,
    /** Le nom sur l'emballage. */
    val libelle: String? = null,
    val conditionnement: Precise? = null,
    val unitesParPaquet: Int? = null,
    val off: FicheOpenFoodFacts? = null,
)

/** La forme dans laquelle le stock d'un lot se compte et s'affiche. */
enum class FormeDuLot(val cle: String) {
    PRECIS("precis"),
    NIVEAU("niveau"),
}

/** Une date lue sur l'emballage est réelle ; sinon, elle s'estime. */
enum class NatureDlc(val cle: String) {
    REELLE("reelle"),
    ESTIMEE("estimee"),
}

data class Dlc(val date: LocalDate, val nature: NatureDlc)

/** Ce qui est physiquement là. Sa quantité n'y est pas : elle se calcule depuis son journal (ADR-0004). */
data class Lot(
    val id: Uuid,
    val versions: Versions,
    val alimentId: Uuid,
    /** Quand le produit est connu. */
    val produitId: Uuid? = null,
    val emplacement: Emplacement,
    val forme: FormeDuLot,
    val acheteLe: LocalDate? = null,
    val dlc: Dlc? = null,
    val ouvertLe: LocalDate? = null,
    /** Le jour où il est entré au congélateur, ou en est sorti : sa durée en repart. */
    val gardeDepuis: LocalDate? = null,
    /** Le jour où l'app a demandé ce qu'il en reste, pour la dernière fois. */
    val questionLe: LocalDate? = null,
    /** La dernière confirmation, d'où la confiance se calcule. */
    val confirmeLe: Instant,
    val confirmePar: Source,
)

/** Un mouvement du journal d'un lot, avec d'où il vient. */
data class MouvementDuJournal(
    val lotId: Uuid,
    val mouvement: Mouvement,
    val source: Source,
    /** Le membre qui l'a fait. */
    val auteurId: Uuid,
    /** L'appareil où il a été saisi. */
    val appareilId: Uuid,
    /** Quand il a été écrit ; [Mouvement.horodatage] dit quand la chose a eu lieu. */
    val enregistreLe: Instant,
    /** La recette cuisinée qui l'a produit. */
    val realisationId: Uuid? = null,
)

data class Foyer(
    val id: Uuid,
    val versions: Versions,
    val nom: String? = null,
    /** Le nombre de couverts d'une requête du soir. */
    val couvertsDefaut: Int,
)

data class Membre(
    val id: Uuid,
    val versions: Versions,
    val foyerId: Uuid,
    val nom: String? = null,
    /** Les aliments qu'il n'aime pas. */
    val aversions: Set<Uuid> = emptySet(),
    val regimes: Set<Regime> = emptySet(),
    val allergies: Set<Allergene> = emptySet(),
)

/**
 * Comment compter le stock d'un lot : dans l'unité de son [aliment], avec le
 * conditionnement de son [produit], à défaut celui de l'aliment.
 */
fun Lot.mode(aliment: Aliment, produit: Produit? = null): ModeDuLot {
    val conditionnement = produit?.conditionnement ?: aliment.mesures.conditionnementType
    return when (forme) {
        FormeDuLot.PRECIS -> ModeDuLot.Precis(aliment.dimension.unite, conditionnement)
        FormeDuLot.NIVEAU -> ModeDuLot.EnNiveau(conditionnement)
    }
}
