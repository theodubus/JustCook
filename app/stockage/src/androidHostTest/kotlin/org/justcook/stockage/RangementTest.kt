package org.justcook.stockage

import kotlinx.datetime.LocalDate
import org.junit.runner.RunWith
import org.justcook.domaine.Aliment
import org.justcook.domaine.Dimension
import org.justcook.domaine.Dlc
import org.justcook.domaine.Emballage
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Niveau
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Resultat
import org.justcook.domaine.Source
import org.justcook.domaine.Stock
import org.justcook.domaine.UniteDeBase
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/** Ranger, annuler, et garder une liste en cours, sur le SQLite d'Android. */
@RunWith(RobolectricTestRunner::class)
class RangementTest {
    private val jour = LocalDate(2026, 12, 21)
    private val fiche = FicheOpenFoodFacts("3017620422003", lundi)
    private val emballage = Emballage("3017620422003", "Une marque", "Crème 30 %", Precise(200.0, ml), 2, fiche)

    /** Trois pots de crème, dont l'utilisateur a changé la date et l'emplacement. */
    private val troisPots = LigneARanger(
        id = uuid(30),
        alimentId = creme.id,
        emballage = emballage,
        acheteLe = jour,
        nombre = 3,
        emplacementCorrige = Emplacement.PLACARD,
        contenuCorrige = Precise(250.0, ml),
        dateCorrigee = LocalDate(2027, 1, 4),
    )
    private val inconnue = LigneARanger(uuid(31), alimentId = null, emballage = Emballage("96385074"), acheteLe = jour)
    private val liste = ListeARanger(listOf(troisPots, inconnue), ouverte = troisPots.id)

    private val poireau: Aliment =
        creme.copy(id = uuid(40), noms = mapOf("fr" to "poireau"), dimension = Dimension.PIECE, mesures = MesuresDeLAliment())

    private fun Stockage.stocks() = lots().map { stock(it.id, mardi) }

    @Test
    fun trois_paquets_d_une_ligne_donnent_trois_lots_et_trois_ajouts() {
        val fait = avecStockage {
            enregistrer(creme)
            ranger(liste, mardi)
        }

        avecStockage {
            assertEquals(3, fait.lots.map { it.lotId }.toSet().size)
            assertEquals(fait.lots.map { it.lotId }.toSet(), lots().map { it.id }.toSet())
            assertEquals(List(3) { Resultat.Valeur(Stock(Precise(250.0, ml))) }, stocks())
            for ((lotId, ajoutId) in fait.lots) {
                val entree = journal(lotId).single()
                assertEquals(Mouvement.Ajout(ajoutId, mardi, Precise(250.0, ml)), entree.mouvement)
                assertEquals(Source.CODE_BARRES, entree.source)
                assertEquals(auteur(mardi), Auteur(entree.auteurId, entree.appareilId))
            }
            val lot = lots().first()
            assertEquals(Emplacement.PLACARD to FormeDuLot.PRECIS, lot.emplacement to lot.forme)
            assertEquals(jour to Dlc(LocalDate(2027, 1, 4), NatureDlc.REELLE), lot.acheteLe to lot.dlc)
            assertEquals(mardi to Source.CODE_BARRES, lot.confirmeLe to lot.confirmePar)
        }
    }

    @Test
    fun le_produit_garde_l_aliment_et_le_contenu_de_sa_ligne() {
        avecStockage {
            enregistrer(creme)
            assertNull(produitParCode("3017620422003"))
            ranger(liste, mardi)

            val produit = checkNotNull(produitParCode("3017620422003"))
            assertEquals(setOf(produit.id), lots().map { it.produitId }.toSet())
            assertEquals(emballage.copy(conditionnement = Precise(250.0, ml)).enProduit(produit.id, produit.versions, creme.id), produit)
        }
    }

    @Test
    fun une_ligne_sans_aliment_reste_en_cours() {
        avecStockage {
            enregistrer(creme)
            ranger(liste, mardi)

            assertEquals(ListeARanger(listOf(inconnue)), listeEnCours())
        }
    }

    @Test
    fun un_echec_au_milieu_n_ecrit_rien() {
        avecStockage {
            enregistrer(creme)
            garder(liste)
            val impossible = liste.copy(lignes = liste.lignes + troisPots.copy(id = uuid(32), alimentId = uuid(99)))

            assertFailsWith<IllegalStateException> { ranger(impossible, mardi) }

            assertEquals(emptyList(), lots())
            assertEquals(emptyList(), produits())
            assertEquals(liste, listeEnCours())
        }
    }

    @Test
    fun annuler_rend_le_stock_d_avant_et_la_liste() {
        avecStockage {
            enregistrer(creme)
            val fait = ranger(liste, mardi)
            val lue = LigneARanger(uuid(33), creme.id, acheteLe = jour)
            garder(ListeARanger(listOf(lue, inconnue)))

            val rendue = annuler(fait, mardiSoir)

            assertEquals(ListeARanger(listOf(lue) + liste.lignes, ouverte = troisPots.id), rendue)
            assertEquals(rendue, listeEnCours())
            assertEquals(emptyList(), lots())
            for ((lotId, ajoutId) in fait.lots) {
                assertEquals(Resultat.Valeur(Stock(null)), stock(lotId, mardiSoir))
                val annulation = journal(lotId).map { it.mouvement }.filterIsInstance<Mouvement.Annulation>().single()
                assertEquals(ajoutId to mardiSoir, annulation.annuleId to annulation.horodatage)
                assertEquals(mardiSoir, lot(lotId)?.versions?.supprimeLe)
            }
        }
    }

    @Test
    fun annuler_garde_l_aliment_donne_entre_temps_a_une_ligne_restee_en_cours() {
        avecStockage {
            enregistrer(creme)
            val fait = ranger(liste, mardi)
            garder(listeEnCours().nommer(inconnue.id, creme.id))

            val rendue = annuler(fait, mardiSoir)

            assertEquals(listOf(troisPots, inconnue.copy(alimentId = creme.id)), rendue.lignes)
            assertEquals(rendue, listeEnCours())
        }
    }

    @Test
    fun une_liste_en_cours_survit_a_la_fermeture_de_l_app() {
        val nue = LigneARanger(uuid(34), creme.id, acheteLe = jour)
        val entiere = liste.copy(lignes = liste.lignes + nue)

        avecStockage {
            assertEquals(ListeARanger(), listeEnCours())
            garder(liste)
            garder(entiere)
        }

        avecStockage { assertEquals(entiere, listeEnCours()) }
    }

    @Test
    fun un_aliment_se_repropose_ou_il_a_ete_range_la_derniere_fois() {
        avecStockage {
            assertNull(alimentARanger(creme.id))
            enregistrer(creme)
            assertNull(checkNotNull(alimentARanger(creme.id)).dernierEmplacement)

            ranger(ListeARanger(listOf(troisPots)), lundi)
            val fait = ranger(ListeARanger(listOf(troisPots.copy(emplacementCorrige = Emplacement.CONGELATEUR))), mardi)
            assertEquals(Emplacement.CONGELATEUR, alimentARanger(creme.id)?.dernierEmplacement)

            annuler(fait, mardiSoir)
            assertEquals(Emplacement.PLACARD, alimentARanger(creme.id)?.dernierEmplacement)
        }
    }

    /** L'écran montre les deux lignes ensemble : ranger la première ne change pas la seconde. */
    @Test
    fun deux_lignes_du_meme_aliment_gardent_chacune_leur_emplacement() {
        avecStockage {
            enregistrer(creme)
            val corrigee = LigneARanger(uuid(36), creme.id, acheteLe = jour, emplacementCorrige = Emplacement.CONGELATEUR)
            val proposee = LigneARanger(uuid(37), creme.id, acheteLe = jour, dateCorrigee = LocalDate(2027, 1, 4))

            val fait = ranger(ListeARanger(listOf(corrigee, proposee)), mardi)

            assertEquals(listOf(Emplacement.CONGELATEUR, Emplacement.FRIGO), fait.lots.map { lot(it.lotId)?.emplacement })
        }
    }

    @Test
    fun une_estimation_ne_se_garde_pas_et_un_contenu_inconnu_entre_plein() {
        avecStockage {
            enregistrer(creme)
            ranger(ListeARanger(listOf(LigneARanger(uuid(35), creme.id, acheteLe = jour))), mardi)

            val lot = lots().single()
            assertNull(lot.dlc)
            assertNull(lot.produitId)
            assertEquals(FormeDuLot.NIVEAU to Source.SAISIE, lot.forme to lot.confirmePar)
            assertEquals(listOf<Resultat<Stock>>(Resultat.Valeur(Stock(Quantite.EnNiveau(Niveau.PLEIN)))), stocks())
        }
    }

    @Test
    fun un_produit_compte_autrement_laisse_l_ancien_a_ses_lots() {
        avecStockage {
            enregistrer(creme)
            enregistrer(poireau)
            val boite = troisPots.copy(nombre = 1)
            ranger(ListeARanger(listOf(boite)), lundi)
            val ancien = checkNotNull(produitParCode("3017620422003"))

            // Le même contenu, corrigé dans la même unité : le même produit.
            ranger(ListeARanger(listOf(boite.copy(contenuCorrige = Precise(300.0, ml)))), mardi)
            assertEquals(ancien.id, produitParCode("3017620422003")?.id)
            assertEquals(lundi to mardi, produitParCode("3017620422003")?.versions?.let { it.creeLe to it.modifieLe })

            // Un autre aliment, compté en pièces : un autre produit.
            val enPieces = boite.copy(alimentId = poireau.id, contenuCorrige = Precise(6.0, UniteDeBase.PIECE))
            ranger(ListeARanger(listOf(enPieces)), mardiSoir)
            val nouveau = checkNotNull(produitParCode("3017620422003"))
            assertNotEquals(ancien.id, nouveau.id)
            assertEquals(poireau.id, nouveau.alimentId)
            assertEquals(mardiSoir, produit(ancien.id)?.versions?.supprimeLe)
            assertEquals(Precise(300.0, ml), produit(ancien.id)?.conditionnement)
        }
    }
}
