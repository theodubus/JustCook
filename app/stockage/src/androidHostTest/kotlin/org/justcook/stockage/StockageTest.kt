package org.justcook.stockage

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabaseCorruptException
import org.junit.runner.RunWith
import org.justcook.domaine.Allergene
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.Foyer
import org.justcook.domaine.Membre
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.Niveau
import org.justcook.domaine.Produit
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Refus
import org.justcook.domaine.Regime
import org.justcook.domaine.Resultat
import org.justcook.domaine.Source
import org.justcook.domaine.Stock
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** Le stockage sur le SQLite d'Android, sans téléphone. */
@RunWith(RobolectricTestRunner::class)
class StockageTest {
    @Test
    fun le_journal_rouvert_rend_le_meme_stock() {
        val auteur = avecStockage { remplir() }

        avecStockage {
            assertEquals(Resultat.Valeur(Stock(Precise(170.0, ml))), stock(lotPrecis.id, mardiSoir))
            assertEquals(Resultat.Valeur(Stock(Quantite.EnNiveau(Niveau.PRESQUE_FINI))), stock(lotEnNiveau.id, mardiSoir))
            // Au moment de l’achat : le passé se recalcule aussi.
            assertEquals(Resultat.Valeur(Stock(Precise(600.0, ml))), stock(lotPrecis.id, lundi))
            assertEquals(mouvementsDuLotPrecis.map { it.duLot(lotPrecis, auteur) }.toSet(), journal(lotPrecis.id).toSet())
            assertEquals(auteur, auteur(mardi))
        }
    }

    @Test
    fun la_base_refuse_de_modifier_ou_de_retirer_un_mouvement() {
        avecStockage { remplir() }

        val ordres = listOf(
            "UPDATE mouvement SET horodatage = '2026-12-01T00:00:00Z'",
            "DELETE FROM mouvement",
            "DELETE FROM lot",
            "INSERT OR REPLACE INTO mouvement SELECT * FROM mouvement",
        )
        for (ordre in ordres) {
            assertFailsWith<SQLiteConstraintException>(ordre) { avecPilote { it.execute(null, ordre, 0).value } }
        }

        avecStockage { assertEquals(mouvementsDuLotPrecis.toSet(), journal(lotPrecis.id).map { it.mouvement }.toSet()) }
    }

    @Test
    fun deux_mouvements_de_meme_identifiant_sont_refuses() {
        avecStockage {
            val auteur = remplir()
            val autre = Mouvement.Ajout(mouvementsDuLotPrecis.first().id, mardi, Precise(1.0, ml))

            assertFailsWith<SQLiteConstraintException> { ajouter(autre.duLot(lotPrecis, auteur)) }
            assertFailsWith<SQLiteConstraintException> { ajouter(mouvementsDuLotPrecis.first().duLot(lotPrecis, auteur)) }
            assertEquals(mouvementsDuLotPrecis.size, journal(lotPrecis.id).size)
        }
    }

    @Test
    fun un_mouvement_que_le_lot_ne_peut_pas_compter_ne_s_ecrit_pas() {
        avecStockage {
            val auteur = remplir()
            fun annulation(cible: Int) = Mouvement.Annulation(uuid(30).toString(), mardiSoir, uuid(cible).toString())
            fun essayer(mouvement: Mouvement) = ajouter(mouvement.duLot(lotPrecis, auteur))

            assertEquals(Refus.ANNULATION_INVALIDE, essayer(annulation(99))) // aucun mouvement
            assertEquals(Refus.ANNULATION_INVALIDE, essayer(annulation(20))) // celui d'un autre lot
            assertEquals(Refus.ANNULATION_INVALIDE, essayer(annulation(14))) // une annulation
            assertEquals(Refus.ANNULATION_INVALIDE, essayer(annulation(17).copy(horodatage = lundi))) // avant sa cible
            assertEquals(
                Refus.UNITE_INCOMPATIBLE,
                essayer(Mouvement.Ajout(uuid(31).toString(), mardi, Precise(1.0, UniteDeBase.GRAMME))),
            )
            assertEquals(mouvementsDuLotPrecis.size, journal(lotPrecis.id).size)

            assertNull(essayer(annulation(17)))
            assertEquals(Resultat.Valeur(Stock(Precise(320.0, ml))), stock(lotPrecis.id, mardiSoir))
        }
    }

    @Test
    fun chaque_entite_se_relit_telle_qu_elle_s_est_ecrite() {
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
        val potNu = Produit(uuid(5), Versions(lundi, lundi), creme.id)
        val nu = creme.copy(
            id = uuid(6),
            cle = null,
            synonymes = emptyMap(),
            mesures = MesuresDeLAliment(),
            conservation = emptyMap(),
            regimes = emptySet(),
            allergenes = emptySet(),
        )
        val foyer = Foyer(uuid(7), Versions(lundi, mardi), "Maison", couvertsDefaut = 4)
        val membre = Membre(
            id = uuid(8),
            versions = Versions(lundi, mardi),
            foyerId = foyer.id,
            nom = "Camille",
            aversions = setOf(creme.id, nu.id),
            regimes = setOf(Regime.SANS_LACTOSE),
            allergies = setOf(Allergene.FRUITS_A_COQUE, Allergene.OEUFS),
        )
        val lot = lotPrecis.copy(produitId = pot.id)
        val cuisine = Mouvement.Consommation(uuid(40).toString(), lundi, Precise(100.0, ml))
            .duLot(lot, Auteur(membre.id, uuid(9)))
            .copy(source = Source.RECETTE, realisationId = uuid(41))

        avecStockage {
            listOf(creme, nu).forEach(::enregistrer)
            listOf(pot, potNu).forEach(::enregistrer)
            listOf(lot, lotEnNiveau).forEach(::enregistrer)
            enregistrer(foyer)
            enregistrer(membre)
            assertNull(ajouter(cuisine))
        }

        avecStockage {
            assertEquals(setOf(creme, nu), aliments().toSet())
            assertEquals(setOf(pot, potNu), produits().toSet())
            assertEquals(setOf(lot, lotEnNiveau), lots().toSet())
            assertEquals(foyer, foyer(foyer.id))
            assertEquals(membre, membre(membre.id))
            assertEquals(listOf(cuisine), journal(lot.id))
        }
    }

    @Test
    fun une_entite_modifiee_se_remplace_et_une_supprimee_garde_sa_trace() {
        avecStockage {
            remplir()
            val deplace = lotPrecis.copy(versions = Versions(lundi, mardi), emplacement = Emplacement.CONGELATEUR)
            val supprime = lotEnNiveau.copy(versions = Versions(lundi, mardi, supprimeLe = mardi))
            val renomme = creme.copy(noms = mapOf("fr" to "crème"))

            enregistrer(deplace)
            enregistrer(supprime)
            enregistrer(renomme)

            assertEquals(listOf(deplace), lots())
            assertEquals(supprime, lot(supprime.id))
            assertEquals(listOf(renomme), aliments())
            assertEquals(mouvementsDuLotPrecis.size, journal(lotPrecis.id).size)
        }
    }

    @Test
    fun la_premiere_ouverture_cree_un_foyer_d_un_membre() {
        avecStockage {
            val auteur = auteur(lundi)
            val membre = checkNotNull(membre(auteur.membreId))

            assertEquals(1, foyer(membre.foyerId)?.couvertsDefaut)
            assertEquals(auteur, auteur(mardi))
        }
    }

    @Test
    fun un_lot_d_un_aliment_inconnu_est_refuse() {
        avecStockage {
            assertFailsWith<SQLiteConstraintException> { enregistrer(lotPrecis) }
            assertEquals(emptyList(), lots())
        }
    }

    @Test
    fun une_base_abimee_ne_s_efface_pas() {
        avecStockage { remplir() }
        val fichier = contexte.getDatabasePath(FICHIER_D_ESSAI)
        val abime = ByteArray(fichier.length().toInt()) { 'x'.code.toByte() }
        fichier.writeBytes(abime)

        assertFailsWith<SQLiteDatabaseCorruptException> { avecStockage { lots() } }
        assertContentEquals(abime, fichier.readBytes())
    }
}
