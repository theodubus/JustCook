package org.justcook.stockage

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabaseCorruptException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import org.junit.runner.RunWith
import org.justcook.domaine.Allergene
import org.justcook.domaine.Dimension
import org.justcook.domaine.Dlc
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDlc
import org.justcook.domaine.Foyer
import org.justcook.domaine.Membre
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Niveau
import org.justcook.domaine.Peremption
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
import kotlin.time.Instant

/** Le stockage sur le SQLite d'Android, sans téléphone. */
@RunWith(RobolectricTestRunner::class)
class StockageTest {
    private val paris = TimeZoneContext.System.get("Europe/Paris")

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
    fun un_journal_devenu_incalculable_ne_recoit_plus_de_mouvement() {
        avecStockage {
            val auteur = remplir()
            enregistrer(creme.copy(dimension = Dimension.PIECE))
            fun essayer(mouvement: Mouvement) = ajouter(mouvement.duLot(lotPrecis, auteur))
            val deuxPieces = Precise(2.0, UniteDeBase.PIECE)

            assertEquals(Refus.UNITE_INCOMPATIBLE, essayer(Mouvement.Ajustement(uuid(30).toString(), mardiSoir, deuxPieces)))
            // Daté d'avant tout le journal, il s'y calculerait seul.
            val avant = Mouvement.Ajout(uuid(31).toString(), Instant.parse("2026-12-20T18:00:00Z"), deuxPieces)
            assertEquals(Refus.UNITE_INCOMPATIBLE, essayer(avant))
            assertEquals(mouvementsDuLotPrecis.size, journal(lotPrecis.id).size)
        }
    }

    @Test
    fun la_date_d_un_lot_sans_achat_part_de_son_premier_ajout() {
        avecStockage {
            remplir()
            enregistrer(lotEnNiveau.copy(emplacement = Emplacement.FRIGO, versions = Versions(mardi, mardi)))
            fun date(fuseau: TimeZone) = peremption(lotEnNiveau.id, mardiSoir, fuseau)
            fun estimee(jour: Int) = Resultat.Valeur(Peremption(Dlc(LocalDate(2027, 1, jour), NatureDlc.ESTIMEE), EtatDlc.OK))

            assertEquals(estimee(10), date(paris))
            assertEquals(estimee(11), date(TimeZoneContext.System.get("Pacific/Auckland"))) // là-bas, déjà mardi
        }
    }

    @Test
    fun un_lot_perime_est_douteux_et_reste_dans_la_liste() {
        avecStockage {
            remplir()
            val finOuvert = Dlc(LocalDate(2026, 12, 25), NatureDlc.ESTIMEE)
            fun le(jour: Int) = peremption(lotPrecis.id, Instant.parse("2026-12-${jour}T12:00:00Z"), paris)

            assertEquals(Resultat.Valeur(Peremption(finOuvert, EtatDlc.PRESSE)), le(25))
            assertEquals(Resultat.Valeur(Peremption(finOuvert, EtatDlc.DOUTEUX)), le(26))
            assertEquals(setOf(lotPrecis, lotEnNiveau), lots().toSet())
        }
    }

    @Test
    fun sans_duree_connue_la_ou_il_est_un_lot_n_a_que_sa_date_lue() {
        avecStockage {
            remplir() // la crème n'a pas de durée au placard
            val lue = Dlc(LocalDate(2027, 1, 10), NatureDlc.REELLE)

            assertEquals(Resultat.Refuse(Refus.CONSERVATION_INCONNUE), peremption(lotEnNiveau.id, mardiSoir, paris))
            enregistrer(lotEnNiveau.copy(dlc = lue))
            assertEquals(Resultat.Valeur(Peremption(lue, EtatDlc.OK)), peremption(lotEnNiveau.id, mardiSoir, paris))
        }
    }

    @Test
    fun chaque_entite_se_relit_telle_qu_elle_s_est_ecrite() {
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
            assertEquals(pot, produit(pot.id))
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
    fun l_app_rouvre_sa_propre_base() {
        val auteur = ouvrirStockage(contexte, lundi).remplir()
        val rouvert = ouvrirStockage(contexte, mardi)

        assertEquals(auteur, rouvert.auteur(mardi))
        assertEquals(setOf(lotPrecis, lotEnNiveau), rouvert.lots().toSet())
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
