package org.justcook.stockage

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import kotlinx.datetime.LocalDate
import org.justcook.domaine.Aliment
import org.justcook.domaine.Allergene
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Dlc
import org.justcook.domaine.Emballage
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.MouvementDuJournal
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Niveau
import org.justcook.domaine.Origine
import org.justcook.domaine.Produit
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Regime
import org.justcook.domaine.Source
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.justcook.stockage.base.Base
import kotlin.time.Instant
import kotlin.uuid.Uuid

// De quoi remplir une base d'essai : une crème, deux lots, leurs journaux.

val contexte: Context get() = ApplicationProvider.getApplicationContext()

const val FICHIER_D_ESSAI = "essai.db"

/** Ouvre la base d'essai, puis la referme : ce qu'on y relit vient du fichier. */
fun <T> avecPilote(
    schema: SqlSchema<QueryResult.Value<Unit>> = Base.Schema,
    suite: (SqlDriver) -> T,
): T {
    val pilote = ouvrirPilote(contexte, FICHIER_D_ESSAI, schema)
    return try {
        suite(pilote)
    } finally {
        pilote.close()
    }
}

/** Un référentiel vide : l'essai écrit ses aliments lui-même. */
val sansAliment = Referentiel("[]", "[]")

fun <T> avecStockage(referentiel: Referentiel = sansAliment, suite: Stockage.() -> T): T =
    avecPilote { Stockage(it, referentiel).suite() }

val lundi = Instant.parse("2026-12-21T18:00:00Z")
val mardi = Instant.parse("2026-12-22T07:30:00.123456789Z")
val ml = UniteDeBase.MILLILITRE

fun uuid(rang: Int): Uuid = Uuid.parse("00000000-0000-7000-8000-" + rang.toString().padStart(12, '0'))

val creme = Aliment(
    id = uuid(1),
    versions = Versions(lundi, mardi),
    cle = "creme-fraiche",
    noms = mapOf("fr" to "crème fraîche", "en" to "crème fraîche"),
    synonymes = mapOf("fr" to listOf("crème épaisse", "CR FR EP")),
    categorie = "cremerie",
    rayon = "frais",
    dimension = Dimension.VOLUME,
    mesures = MesuresDeLAliment(
        densiteGParMl = 1.01,
        poidsPieceG = 202.0,
        equivalences = mapOf("cuillere-a-soupe" to Precise(15.5, ml)),
        conditionnementType = Precise(200.0, ml),
    ),
    conservation = mapOf(
        Emplacement.FRIGO to Conservation(20, 30, 3),
        Emplacement.CONGELATEUR to Conservation(60, 90),
    ),
    regimes = setOf(Regime.VEGETARIEN, Regime.SANS_GLUTEN),
    allergenes = setOf(Allergene.LAIT),
    origine = Origine.REFERENTIEL,
)

val lotPrecis = Lot(
    id = uuid(2),
    versions = Versions(lundi, lundi),
    alimentId = creme.id,
    emplacement = Emplacement.FRIGO,
    forme = FormeDuLot.PRECIS,
    acheteLe = LocalDate(2026, 12, 21),
    dlc = Dlc(LocalDate(2027, 1, 10), NatureDlc.REELLE),
    ouvertLe = LocalDate(2026, 12, 22),
    confirmeLe = lundi,
    confirmePar = Source.TICKET,
)

val lotEnNiveau = Lot(
    id = uuid(3),
    versions = Versions(lundi, lundi),
    alimentId = creme.id,
    emplacement = Emplacement.PLACARD,
    forme = FormeDuLot.NIVEAU,
    confirmeLe = lundi,
    confirmePar = Source.VOIX,
)

/** Un produit que ces lots ne nomment pas : ils se comptent par leur aliment. */
val pot = Produit(
    id = uuid(4),
    versions = Versions(lundi, lundi),
    alimentId = creme.id,
    codeBarres = "3017620422003",
    marque = "Une marque",
    libelle = "Crème 30 %",
    conditionnement = Precise(200.0, ml),
    unitesParPaquet = 2,
    off = FicheOpenFoodFacts("3017620422003", mardi),
)

/** Il en reste 170 ml mardi soir : 400 constatés, moins 80 et 150 ; l'autre perte est annulée. */
val mouvementsDuLotPrecis = listOf(
    Mouvement.Ajout(uuid(10).toString(), lundi, Precise(600.0, ml)),
    Mouvement.Consommation(uuid(11).toString(), Instant.parse("2026-12-21T19:00:00Z"), Precise(120.5, ml)),
    Mouvement.Ajustement(uuid(12).toString(), Instant.parse("2026-12-21T20:00:00Z"), Precise(400.0, ml)),
    Mouvement.Perte(uuid(13).toString(), Instant.parse("2026-12-21T21:00:00Z")),
    Mouvement.Annulation(uuid(14).toString(), Instant.parse("2026-12-21T21:05:00Z"), uuid(13).toString()),
    Mouvement.Perte(uuid(15).toString(), Instant.parse("2026-12-21T22:00:00Z"), Precise(80.0, ml)),
    Mouvement.Confirmation(uuid(16).toString(), mardi),
    Mouvement.Consommation(uuid(17).toString(), Instant.parse("2026-12-22T12:00:00Z"), Precise(150.0, ml)),
)

/** Entamé, moins un quart de pot : il en reste un quart, presque fini. */
val mouvementsDuLotEnNiveau = listOf(
    Mouvement.Ajout(uuid(20).toString(), lundi, Quantite.EnNiveau(Niveau.PLEIN)),
    Mouvement.Ajustement(uuid(21).toString(), mardi, Quantite.EnNiveau(Niveau.ENTAME)),
    Mouvement.Consommation(uuid(22).toString(), Instant.parse("2026-12-22T12:00:00Z"), Precise(50.0, ml)),
)

/** Une liste en cours : un produit que rien ne nomme encore, et un aliment corrigé. */
val listeDEssai = ListeARanger(
    lignes = listOf(
        LigneARanger(uuid(50), alimentId = null, emballage = Emballage("96385074", libelle = "Gaspacho"), acheteLe = LocalDate(2026, 12, 22)),
        LigneARanger(
            id = uuid(51),
            alimentId = creme.id,
            acheteLe = LocalDate(2026, 12, 21),
            nombre = 2,
            emplacementCorrige = Emplacement.FRIGO,
            contenuCorrige = Precise(200.0, ml),
            dateCorrigee = LocalDate(2027, 1, 4),
        ),
    ),
    ouverte = uuid(51),
)

/** La même, dont le premier produit se cherche encore, entre deux aliments possibles. */
val listeEnRecherche = listeDEssai.copy(
    lignes = listeDEssai.lignes.mapIndexed { rang, ligne -> if (rang == 0) ligne.copy(aChercher = true, choix = listOf(creme.id)) else ligne },
)

val mardiSoir = Instant.parse("2026-12-22T20:00:00Z")

fun Mouvement.duLot(lot: Lot, auteur: Auteur) = MouvementDuJournal(
    lotId = lot.id,
    mouvement = this,
    source = Source.VOIX,
    auteurId = auteur.membreId,
    appareilId = auteur.appareilId,
    enregistreLe = mardi,
)

/** Écrit la crème, son produit, ses deux lots et leurs journaux ; rend l'auteur des saisies. */
fun Stockage.remplir(): Auteur {
    enregistrer(creme)
    enregistrer(pot)
    val auteur = auteur(lundi)
    for ((lot, mouvements) in listOf(lotPrecis to mouvementsDuLotPrecis, lotEnNiveau to mouvementsDuLotEnNiveau)) {
        enregistrer(lot)
        for (mouvement in mouvements) check(ajouter(mouvement.duLot(lot, auteur)) == null)
    }
    return auteur
}
