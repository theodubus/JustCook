package org.justcook.stockage

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.justcook.domaine.Aliment
import org.justcook.domaine.Allergene
import org.justcook.domaine.Categorie
import org.justcook.domaine.Dimension
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Origine
import org.justcook.domaine.Regime
import org.justcook.domaine.Versions
import kotlin.uuid.Uuid

// Les aliments livrés avec l'app (docs/specs/referentiel.md), tels que leurs
// fichiers les écrivent.

/** D'où sortent leurs identifiants : le changer donnerait à chaque aliment un second identifiant. */
private val ESPACE_DE_NOMS = Uuid.parse("43bb75c2-5eb1-4bf1-a325-8bcd07a11268")

/** L'app ne lit pas d'où vient un chiffre (`source`, `raison`, `borne`) : le contrôle du dépôt l'a vérifié. */
private val lecture = Json { ignoreUnknownKeys = true }

/** Le référentiel, depuis le contenu de `aliments.json` et de `categories.json`. */
class Referentiel(aliments: String, categories: String) {
    internal val aliments = lecture.decodeFromString<List<AlimentLivre>>(aliments)
    private val categoriesLivrees = lecture.decodeFromString<List<CategorieLivree>>(categories)
    private val alimentsTypes = categoriesLivrees.associate { it.cle to it.alimentType }

    val categories: List<Categorie> = categoriesLivrees.map { Categorie(it.cle, it.noms, it.demiVieJours, it.chere) }

    /** L'aliment dont la conservation vaut pour ceux que l'utilisateur crée dans [categorie]. */
    internal fun alimentType(categorie: String): Uuid? = alimentsTypes[categorie]?.let(::idDuReferentiel)
}

@Serializable
private data class CategorieLivree(
    val cle: String,
    val noms: Map<String, String>,
    @SerialName("demi_vie_jours") val demiVieJours: Double,
    val chere: Boolean,
    @SerialName("aliment_type") val alimentType: String,
)

@Serializable
internal data class MesureLivree(val valeur: Double)

@Serializable
internal data class MesuresLivrees(
    @SerialName("densite_g_par_ml") val densiteGParMl: MesureLivree? = null,
    @SerialName("poids_piece_g") val poidsPieceG: MesureLivree? = null,
)

@Serializable
internal data class AlimentLivre(
    val cle: String,
    val noms: Map<String, String>,
    val synonymes: Map<String, List<String>>,
    val categorie: String,
    val rayon: String,
    val dimension: String,
    val conservation: Map<String, ConservationEnBase>,
    val mesures: MesuresLivrees,
    @SerialName("etiquettes_regime") val regimes: List<String>,
    val allergenes: List<String>,
    @SerialName("conditionnement_type") val conditionnementType: QuantiteEnBase? = null,
) {
    val id get() = idDuReferentiel(cle)

    internal fun enAliment(versions: Versions) = Aliment(
        id = id,
        versions = versions,
        cle = cle,
        noms = noms,
        synonymes = synonymes,
        categorie = categorie,
        rayon = rayon,
        dimension = parCle<Dimension>(dimension) { it.cle },
        mesures = MesuresDeLAliment(
            densiteGParMl = mesures.densiteGParMl?.valeur,
            poidsPieceG = mesures.poidsPieceG?.valeur,
            conditionnementType = conditionnementType?.precise(),
        ),
        conservation = conservation.enConservation(),
        regimes = regimes.map { texte -> parCle<Regime>(texte) { it.cle } }.toSet(),
        allergenes = allergenes.map { texte -> parCle<Allergene>(texte) { it.cle } }.toSet(),
        origine = Origine.REFERENTIEL,
    )
}

/** L'identifiant d'un aliment du référentiel, le même sur tous les appareils : l'UUID v5 (RFC 9562) de sa clé. */
internal fun idDuReferentiel(cle: String): Uuid {
    val octets = sha1(ESPACE_DE_NOMS.toByteArray() + cle.encodeToByteArray()).copyOf(Uuid.SIZE_BYTES)
    octets[6] = (octets[6].toInt() and 0x0f or 0x50).toByte()
    octets[8] = (octets[8].toInt() and 0x3f or 0x80).toByte()
    return Uuid.fromByteArray(octets)
}

internal expect fun sha1(octets: ByteArray): ByteArray
