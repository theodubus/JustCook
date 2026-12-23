package org.justcook.stockage

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.justcook.domaine.Allergene
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Niveau
import org.justcook.domaine.Origine
import org.justcook.domaine.Quantite
import org.justcook.domaine.Regime
import org.justcook.domaine.Source
import org.justcook.domaine.UniteDeBase
import org.justcook.stockage.base.Aliment
import org.justcook.stockage.base.Appareil
import org.justcook.stockage.base.Base
import org.justcook.stockage.base.Foyer
import org.justcook.stockage.base.Lot
import org.justcook.stockage.base.Membre
import org.justcook.stockage.base.Mouvement
import org.justcook.stockage.base.Produit
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Comment chaque valeur du domaine s'écrit dans une colonne de texte, sous la
// forme que donne docs/specs/modele-de-donnees.md : un instant en ISO 8601,
// une énumération par sa clé, une quantité ou une liste en JSON.

private val json = Json { explicitNulls = false }

private inline fun <T : Any> enTexte(
    crossinline ecrire: (T) -> String,
    crossinline lire: (String) -> T,
) = object : ColumnAdapter<T, String> {
    override fun encode(value: T) = ecrire(value)

    override fun decode(databaseValue: String) = lire(databaseValue)
}

/** Une valeur du domaine en JSON, par sa forme [J] dans la base. */
private inline fun <T : Any, reified J> enJson(
    crossinline versJson: (T) -> J,
    crossinline depuisJson: (J) -> T,
) = enTexte<T>({ json.encodeToString(versJson(it)) }, { depuisJson(json.decodeFromString<J>(it)) })

internal inline fun <reified E : Enum<E>> parCle(texte: String, cle: (E) -> String): E =
    enumValues<E>().firstOrNull { cle(it) == texte } ?: error("clé inconnue de ${E::class.simpleName} : $texte")

private inline fun <reified E : Enum<E>> enCle(crossinline cle: (E) -> String) =
    enTexte<E>({ cle(it) }, { texte -> parCle(texte) { cle(it) } })

private inline fun <reified E : Enum<E>> enCles(crossinline cle: (E) -> String) =
    enJson<Set<E>, List<String>>({ ens -> ens.map { cle(it) } }, { cles -> cles.map { texte -> parCle<E>(texte) { cle(it) } }.toSet() })

@Serializable
internal data class QuantiteEnBase(val valeur: Double? = null, val unite: String? = null, val niveau: String? = null) {
    constructor(precise: Quantite.Precise) : this(valeur = precise.valeur, unite = precise.unite.cle)

    internal fun precise() = Quantite.Precise(
        checkNotNull(valeur) { "quantité sans valeur" },
        parCle<UniteDeBase>(checkNotNull(unite) { "quantité sans unité" }) { it.cle },
    )
}

@Serializable
private data class EquivalenceEnBase(val mesure: String, val quantite: QuantiteEnBase)

@Serializable
internal data class ConservationEnBase(
    @SerialName("ferme_jours_min") val fermeJoursMin: Int,
    @SerialName("ferme_jours_max") val fermeJoursMax: Int,
    @SerialName("ouvert_jours") val ouvertJours: Int? = null,
)

/** Les durées par emplacement, depuis leur forme en JSON. */
internal fun Map<String, ConservationEnBase>.enConservation(): Map<Emplacement, Conservation> =
    entries.associate { (lieu, duree) ->
        parCle<Emplacement>(lieu) { it.cle } to Conservation(duree.fermeJoursMin, duree.fermeJoursMax, duree.ouvertJours)
    }

private val uuid = enTexte(Uuid::toString, Uuid::parse)
private val instant = enTexte(Instant::toString, Instant::parse)
private val date = enTexte<LocalDate>({ it.toString() }, { LocalDate.parse(it) })
private val source = enCle<Source> { it.cle }
private val emplacement = enCle<Emplacement> { it.cle }
private val regimes = enCles<Regime> { it.cle }
private val allergenes = enCles<Allergene> { it.cle }
private val uuids = enJson<Set<Uuid>, List<String>>({ ens -> ens.map { it.toString() } }, { it.map(Uuid::parse).toSet() })

private val precise = enJson<Quantite.Precise, QuantiteEnBase>({ QuantiteEnBase(it) }, { it.precise() })

private val quantite = enJson<Quantite, QuantiteEnBase>(
    { if (it is Quantite.EnNiveau) QuantiteEnBase(niveau = it.niveau.cle) else QuantiteEnBase(it as Quantite.Precise) },
    { lue -> lue.niveau?.let { niveau -> Quantite.EnNiveau(parCle<Niveau>(niveau) { it.cle }) } ?: lue.precise() },
)

private val equivalences = enJson<Map<String, Quantite.Precise>, List<EquivalenceEnBase>>(
    { mesures -> mesures.map { (mesure, vaut) -> EquivalenceEnBase(mesure, QuantiteEnBase(vaut)) } },
    { lues -> lues.associate { it.mesure to it.quantite.precise() } },
)

private val conservation = enJson<Map<Emplacement, Conservation>, Map<String, ConservationEnBase>>(
    { durees ->
        durees.entries.associate { (lieu, duree) ->
            lieu.cle to ConservationEnBase(duree.fermeJoursMin, duree.fermeJoursMax, duree.ouvertJours)
        }
    },
    { it.enConservation() },
)

/** La base générée depuis le schéma, avec la forme de chaque colonne. */
internal fun ouvrirBase(pilote: SqlDriver) = Base(
    pilote,
    alimentAdapter = Aliment.Adapter(
        idAdapter = uuid,
        cree_leAdapter = instant,
        modifie_leAdapter = instant,
        supprime_leAdapter = instant,
        nomsAdapter = enJson({ it }, { it }),
        synonymesAdapter = enJson({ it }, { it }),
        dimensionAdapter = enCle<Dimension> { it.cle },
        equivalencesAdapter = equivalences,
        conditionnement_typeAdapter = precise,
        conservationAdapter = conservation,
        etiquettes_regimeAdapter = regimes,
        allergenesAdapter = allergenes,
        origineAdapter = enCle<Origine> { it.cle },
    ),
    appareilAdapter = Appareil.Adapter(uuid, uuid),
    foyerAdapter = Foyer.Adapter(uuid, instant, instant, instant),
    lotAdapter = Lot.Adapter(
        idAdapter = uuid,
        cree_leAdapter = instant,
        modifie_leAdapter = instant,
        supprime_leAdapter = instant,
        aliment_idAdapter = uuid,
        produit_idAdapter = uuid,
        emplacementAdapter = emplacement,
        modeAdapter = enCle<FormeDuLot> { it.cle },
        achete_leAdapter = date,
        dlcAdapter = date,
        dlc_natureAdapter = enCle<NatureDlc> { it.cle },
        ouvert_leAdapter = date,
        confirme_leAdapter = instant,
        confirme_parAdapter = source,
    ),
    membreAdapter = Membre.Adapter(
        idAdapter = uuid,
        cree_leAdapter = instant,
        modifie_leAdapter = instant,
        supprime_leAdapter = instant,
        foyer_idAdapter = uuid,
        aversionsAdapter = uuids,
        regimesAdapter = regimes,
        allergiesAdapter = allergenes,
    ),
    mouvementAdapter = Mouvement.Adapter(
        idAdapter = uuid,
        lot_idAdapter = uuid,
        quantiteAdapter = quantite,
        annule_idAdapter = uuid,
        sourceAdapter = source,
        auteur_idAdapter = uuid,
        appareil_idAdapter = uuid,
        horodatageAdapter = instant,
        enregistre_leAdapter = instant,
        realisation_idAdapter = uuid,
    ),
    produitAdapter = Produit.Adapter(
        idAdapter = uuid,
        cree_leAdapter = instant,
        modifie_leAdapter = instant,
        supprime_leAdapter = instant,
        aliment_idAdapter = uuid,
        conditionnementAdapter = precise,
        off_lu_leAdapter = instant,
    ),
)
