package org.justcook.domaine

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Instant
import kotlin.uuid.Uuid

// De quoi écrire un stock d'exemple, la veille de Noël 2026.

internal val paris = TimeZoneContext.System.get("Europe/Paris")
internal val aujourdhui = LocalDate(2026, 12, 23)
internal val maintenant = Instant.parse("2026-12-23T18:00:00Z")

internal fun decembre(jour: Int) = LocalDate(2026, 12, jour)

internal fun uuid(rang: Int) = Uuid.fromLongs(0, rang.toLong())

private val creation = Versions(Instant.DISTANT_PAST, Instant.DISTANT_PAST)

internal fun aliment(nom: String, dimension: Dimension = Dimension.MASSE) = Aliment(
    id = Uuid.fromLongs(1, nom.hashCode().toLong()),
    versions = creation,
    cle = null,
    noms = mapOf("fr" to nom),
    categorie = "laitage",
    rayon = "",
    dimension = dimension,
    origine = Origine.REFERENTIEL,
)

internal fun produit(rang: Int, marque: String? = null, portions: Int? = null) =
    Produit(uuid(rang), creation, alimentId = uuid(0), marque = marque, unitesParPaquet = portions)

internal fun grammes(valeur: Double) = Quantite.Precise(valeur, UniteDeBase.GRAMME)

internal fun pieces(valeur: Double) = Quantite.Precise(valeur, UniteDeBase.PIECE)

internal fun lue(jour: LocalDate, etat: EtatDlc = EtatDlc.OK) = Peremption(Dlc(jour, NatureDlc.REELLE), etat)

internal fun estimee(jour: LocalDate, etat: EtatDlc = EtatDlc.OK) = Peremption(Dlc(jour, NatureDlc.ESTIMEE), etat)

/** Un paquet fermé de 500 g, sûr et sans date, sauf ce qu'on en dit. */
internal fun paquet(
    rang: Int,
    aliment: Aliment = aliment("beurre"),
    produit: Produit? = null,
    range: Quantite = grammes(500.0),
    reste: Quantite? = range,
    peremption: Peremption? = null,
    confiance: Double = 1.0,
    emplacement: Emplacement = Emplacement.FRIGO,
    demiVieJours: Double = 7.0,
    cher: Boolean = false,
    acheteLe: LocalDate? = decembre(17),
    ouvertLe: LocalDate? = null,
    questionLe: LocalDate? = null,
    confirmeLe: Instant = Instant.parse("2026-12-17T10:00:00Z"),
) = Paquet(
    lot = Lot(
        id = uuid(rang),
        versions = creation,
        alimentId = aliment.id,
        produitId = produit?.id,
        emplacement = emplacement,
        forme = if (range is Quantite.Precise) FormeDuLot.PRECIS else FormeDuLot.NIVEAU,
        acheteLe = acheteLe,
        ouvertLe = ouvertLe,
        questionLe = questionLe,
        confirmeLe = confirmeLe,
        confirmePar = Source.SAISIE,
    ),
    aliment = aliment,
    produit = produit,
    range = range,
    reste = reste,
    peremption = peremption,
    confiance = Confiance(confiance),
    demiVieJours = demiVieJours,
    cher = cher,
)

internal fun oeufs(rang: Int, reste: Double, range: Double = 6.0, confiance: Double = 1.0, questionLe: LocalDate? = null, peremption: Peremption? = null) =
    paquet(rang, aliment("œuf", Dimension.PIECE), range = pieces(range), reste = pieces(reste), confiance = confiance, questionLe = questionLe, peremption = peremption)

internal fun ligne(vararg paquets: Paquet) = listOf(*paquets).vueDuStock("fr").lignes.single()
