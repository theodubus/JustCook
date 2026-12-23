package org.justcook.stockage

import android.database.sqlite.SQLiteDatabase
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import kotlinx.datetime.LocalDate
import org.junit.runner.RunWith
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.Niveau
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.Resultat
import org.justcook.domaine.Stock
import org.justcook.stockage.base.Base
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Une base écrite par une version passée de l'app s'ouvre avec la suivante, et
 * garde tout. `base-v1.sql` est une base de la version 1, remplie par
 * [remplir] puis figée : elle ne se régénère pas. Une version neuve du schéma
 * ajoute la sienne à côté : `base-v2.sql` porte en plus [listeDEssai], et
 * `base-v3.sql` [listeEnRecherche] et un réglage changé, et `base-v4.sql` un lot
 * congelé, que l'app a demandé.
 */
@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    /** Reconstruit le fichier tel que l'app l'avait laissé : ses ordres, séparés par une ligne vide, et sa version. */
    private fun poserBase(version: Int) {
        val ordres = checkNotNull(javaClass.getResource("/base-v$version.sql")).readText().trim().split("\n\n")
        val fichier = contexte.getDatabasePath(FICHIER_D_ESSAI).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(fichier, null).use { base ->
            ordres.forEach(base::execSQL)
            base.version = version
        }
    }

    /** Le schéma de l'app, plus une version : une colonne et une table de plus. */
    private object Suivant : SqlSchema<QueryResult.Value<Unit>> by Base.Schema {
        override val version = Base.Schema.version + 1

        override fun migrate(
            driver: SqlDriver,
            oldVersion: Long,
            newVersion: Long,
            vararg callbacks: AfterVersion,
        ): QueryResult.Value<Unit> {
            Base.Schema.migrate(driver, oldVersion, Base.Schema.version, *callbacks)
            driver.execute(null, "ALTER TABLE lot ADD COLUMN note TEXT", 0)
            driver.execute(null, "CREATE TABLE recette (id TEXT NOT NULL PRIMARY KEY)", 0)
            return QueryResult.Unit
        }
    }

    private fun assertRienDePerdu(pilote: SqlDriver, precis: Lot = lotPrecis) = Stockage(pilote, sansAliment).run {
        assertEquals(Resultat.Valeur(Stock(Precise(170.0, ml))), stock(lotPrecis.id, mardiSoir))
        assertEquals(Resultat.Valeur(Stock(Quantite.EnNiveau(Niveau.PRESQUE_FINI))), stock(lotEnNiveau.id, mardiSoir))
        assertEquals(mouvementsDuLotPrecis.toSet(), journal(lotPrecis.id).map { it.mouvement }.toSet())
        assertEquals(setOf(precis, lotEnNiveau), lots().toSet())
        assertEquals(listOf(creme), aliments())
        assertEquals(listOf(pot), produits())
        assertEquals(1, membre(auteur(mardi).membreId)?.let { foyer(it.foyerId) }?.couvertsDefaut)
    }

    @Test
    fun une_base_de_la_version_1_s_ouvre_avec_le_schema_de_l_app() {
        poserBase(1)
        avecPilote { assertRienDePerdu(it) }
        avecStockage {
            assertEquals(ListeARanger(), listeEnCours())
            garder(listeDEssai)
        }
        avecStockage { assertEquals(listeDEssai, listeEnCours()) }
    }

    @Test
    fun une_base_de_la_version_2_garde_aussi_la_liste_en_cours() {
        poserBase(2)
        avecPilote(Suivant) { pilote ->
            assertRienDePerdu(pilote)
            assertEquals(listeDEssai, Stockage(pilote, sansAliment).listeEnCours())
        }
    }

    @Test
    fun une_base_de_la_version_2_prend_les_reglages_de_l_app() {
        poserBase(2)
        avecStockage {
            assertEquals(Reglages(), reglages())
            regler(Reglages(openFoodFacts = false))
        }
        avecStockage { assertEquals(Reglages(openFoodFacts = false), reglages()) }
    }

    @Test
    fun une_base_de_la_version_3_garde_aussi_les_reglages_et_les_recherches() {
        poserBase(3)
        avecPilote(Suivant) { pilote ->
            assertRienDePerdu(pilote)
            Stockage(pilote, sansAliment).run {
                assertEquals(listeEnRecherche, listeEnCours())
                assertEquals(Reglages(openFoodFacts = false), reglages())
            }
        }
    }

    @Test
    fun une_base_de_la_version_4_garde_aussi_le_congelateur_et_les_questions() {
        poserBase(4)
        avecPilote(Suivant) { pilote ->
            assertRienDePerdu(pilote, lotPrecis.copy(gardeDepuis = LocalDate(2026, 12, 22), questionLe = LocalDate(2026, 12, 20)))
        }
    }

    @Test
    fun une_base_de_la_version_1_passe_au_schema_suivant_sans_rien_perdre() {
        poserBase(1)
        avecPilote(Suivant) { pilote ->
            assertRienDePerdu(pilote)
            pilote.execute(null, "UPDATE lot SET note = 'la migration est passée'", 0)
            pilote.execute(null, "INSERT INTO recette VALUES ('une')", 0)
        }
        avecPilote(Suivant) { assertRienDePerdu(it) }
    }
}
