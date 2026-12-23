package org.justcook.stockage

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.runner.RunWith
import org.justcook.domaine.ChangementDit
import org.justcook.domaine.Degre
import org.justcook.domaine.Dimension
import org.justcook.domaine.Dlc
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emballage
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.Geste
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reponse
import org.justcook.domaine.Reste
import org.justcook.domaine.Source
import org.justcook.domaine.StockDuJour
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.ecritures
import org.justcook.domaine.versEtat
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Voir le stock, dire ce qu'il en reste, corriger et annuler, sur le SQLite d'Android. */
@RunWith(RobolectricTestRunner::class)
class VueDuStockTest {
    private val fuseau = TimeZone.of("Europe/Paris")
    private val categories = Referentiel(
        "[]",
        """[{"cle": "cremerie", "noms": {"fr": "crèmerie"}, "demi_vie_jours": 7, "chere": false, "aliment_type": "creme-fraiche"},
            {"cle": "surgele", "noms": {"fr": "surgelés"}, "demi_vie_jours": 90, "chere": false, "aliment_type": "petits-pois"}]""",
    )
    private val oeuf = creme.copy(id = uuid(60), noms = mapOf("fr" to "œuf"), dimension = Dimension.PIECE, mesures = MesuresDeLAliment())
    private val beurre = creme.copy(id = uuid(61), noms = mapOf("fr" to "beurre"), dimension = Dimension.MASSE, mesures = MesuresDeLAliment())

    private val lundiSoir = LocalDate(2026, 12, 21)
    private val jeudi = lundi + 3.days
    private val samedi = lundi + 5.days

    private fun <T> stockage(suite: Stockage.() -> T): T = avecStockage(categories) {
        for (aliment in listOf(creme, oeuf, beurre)) enregistrer(aliment)
        suite()
    }

    private fun Stockage.ranger(vararg lignes: LigneARanger): List<Uuid> = ranger(ListeARanger(listOf(*lignes)), lundi).lots.map { it.lotId }

    private fun pots(nombre: Int, code: String = "3017620422003") =
        LigneARanger(Uuid.generateV7(), creme.id, Emballage(code, libelle = "Crème", conditionnement = Precise(200.0, ml)), lundiSoir, nombre)

    private fun oeufs(nombre: Int) = LigneARanger(Uuid.generateV7(), oeuf.id, acheteLe = lundiSoir, nombre = nombre)

    private fun Stockage.vue(heure: Instant): StockDuJour = stockDuJour("fr", heure, fuseau)

    private fun Stockage.ligne(heure: Instant): LigneDeStock = vue(heure).vue.lignes.single()

    private fun Stockage.dire(heure: Instant, reponse: Reponse) = noter(ligne(heure).ecritures(reponse), heure, fuseau)

    /** Ce qui, d'un lot, change quand on le touche, et que l'annulation rend. */
    private fun Lot.etat() = copy(versions = versions.copy(modifieLe = lundi))

    @Test
    fun le_stock_se_lit_en_lignes_avec_la_confiance_et_la_date() {
        stockage {
            ranger(pots(2), oeufs(6))
            val vue = vue(jeudi).vue
            val (cremes, oeufs) = vue.parEmplacement.getValue(Emplacement.FRIGO)
            assertEquals("crème fraîche" to 2, cremes.nom to cremes.paquets.size)
            assertEquals(Reste.EnEtat(EtatDuPaquet.FERME) to Degre.PROBABLE, cremes.reste to cremes.degre)
            assertEquals(Dlc(LocalDate(2027, 1, 10), NatureDlc.ESTIMEE), cremes.peremption?.dlc)
            assertEquals(Reste.Compte(6), oeufs.reste)
        }
    }

    @Test
    fun entame_ouvre_le_paquet_et_l_annuler_rend_tout_ce_qui_etait_trente_jours_apres() {
        stockage {
            val lot = ranger(pots(1)).single()
            val avant = checkNotNull(lot(lot))

            val note = dire(mardi, Reponse.Entame)

            val ouvert = checkNotNull(lot(lot))
            assertEquals(LocalDate(2026, 12, 22), ouvert.ouvertLe)
            assertEquals(mardi to Source.SAISIE, ouvert.confirmeLe to ouvert.confirmePar)
            assertEquals(Precise(100.0, ml), ligne(mardi).premier.reste)

            annuler(note, mardi + 30.days, fuseau)
            assertEquals(avant.etat(), lot(lot)?.etat())
            assertEquals(Precise(200.0, ml), ligne(mardi + 30.days).premier.reste)
        }
    }

    @Test
    fun plus_la_finit_un_paquet_et_l_annuler_le_rend() {
        stockage {
            ranger(pots(3))
            val note = dire(mardi, Reponse.PlusLa(2))
            assertEquals(2 to 1, note.size to ligne(mardi).paquets.size)

            annuler(note, mardiSoir, fuseau)
            assertEquals(3, ligne(mardiSoir).paquets.size)
        }
    }

    @Test
    fun plusieurs_reponses_s_ecrivent_ensemble_ou_pas_du_tout() {
        stockage {
            val lot = ranger(pots(1)).single()
            val avant = lot(lot)
            val fausse = Ecriture(lot, Geste.Ajuster(Precise(3.0, UniteDeBase.PIECE)))

            assertFailsWith<IllegalStateException> { noter(listOf(Ecriture(lot, Geste.Consommer()), fausse), mardi, fuseau) }

            assertEquals(avant, lot(lot))
            assertEquals(1, journal(lot).size)
        }
    }

    @Test
    fun annuler_l_ajout_ote_un_paquet_range_par_erreur() {
        stockage {
            val lots = ranger(pots(2))
            val ajout = journal(lots.first()).single().mouvement.id
            annuler(listOf(MouvementNote(lots.first(), ajout)), mardi, fuseau)
            assertEquals(listOf(lots.last()), ligne(mardi).paquets.map { it.lot.id })
        }
    }

    @Test
    fun une_saisie_s_annule_encore_quand_son_paquet_vient_d_etre_ote() {
        stockage {
            val lot = ranger(pots(1)).single()
            val note = dire(mardi, Reponse.Entame)
            val ajout = journal(lot).single { it.mouvement is Mouvement.Ajout }.mouvement.id
            annuler(listOf(MouvementNote(lot, ajout)), mardi, fuseau)
            annuler(note, mardi, fuseau)
            assertEquals(emptyList(), vue(mardi).vue.lignes)
            assertEquals(mardi, lot(lot)?.versions?.supprimeLe)
        }
    }

    @Test
    fun la_liste_du_jour_se_fait_une_fois_et_ce_qui_change_en_sort() {
        stockage {
            ranger(pots(1), oeufs(6))
            assertEquals(emptyList(), vue(mardi).demandees)

            // Trois jours après, l'app n'est plus sûre ni de l'un ni de l'autre.
            val demandees = vue(jeudi).demandees
            assertEquals(setOf("crème fraîche", "œuf"), demandees.map { it.nom }.toSet())
            assertEquals(demandees.map { it.cle }, vue(jeudi).demandees.map { it.cle })

            val oeufs = demandees.single { it.nom == "œuf" }
            val note = noter(oeufs.ecritures(Reponse.IlEnReste(4), Source.RECONCILIATION), jeudi, fuseau)
            assertEquals(listOf("crème fraîche"), vue(jeudi).demandees.map { it.nom })
            assertEquals(Source.RECONCILIATION, lot(note.single().lotId)?.confirmePar)

            // Annulée, la réponse se redemande : la confiance est celle d'avant.
            annuler(note, jeudi, fuseau)
            assertEquals(2, vue(jeudi).demandees.size)
        }
    }

    @Test
    fun la_liste_du_jour_ne_se_refait_pas_quand_elle_se_vide_et_attend_trois_jours() {
        stockage {
            val lots = ranger(pots(1)) + ranger(oeufs(6))
            assertEquals(2, vue(jeudi).demandees.size)
            val ajout = journal(lots.first()).single().mouvement.id
            annuler(listOf(MouvementNote(lots.first(), ajout)), jeudi, fuseau)
            dire(jeudi, Reponse.PlusLa(1))

            ranger(pots(1, code = "96385074"))
            assertEquals(emptyList(), vue(jeudi).demandees)
            assertEquals(listOf("crème fraîche"), vue(samedi).demandees.map { it.nom })
            assertEquals(emptyList(), vue(samedi + 2.days).demandees)
            assertEquals(1, vue(samedi + 3.days).demandees.size)
        }
    }

    @Test
    fun deplacer_et_dater_confirment_le_paquet_et_se_defont() {
        stockage {
            val lots = ranger(pots(2))
            val avant = lots.map { lot(it) }

            val rendus = deplacer(lots, Emplacement.CONGELATEUR, jeudi, fuseau)
            val congele = checkNotNull(lot(lots.first()))
            assertEquals(Emplacement.CONGELATEUR to LocalDate(2026, 12, 24), congele.emplacement to congele.gardeDepuis)
            assertEquals(jeudi to Source.SAISIE, congele.confirmeLe to congele.confirmePar)
            assertEquals(LocalDate(2027, 2, 22), ligne(jeudi).peremption?.dlc?.date)
            remettre(rendus, jeudi)
            assertEquals(avant.map { it?.etat() }, lots.map { lot(it)?.etat() })

            val date = LocalDate(2027, 1, 4)
            dater(listOf(lots.first()), date, jeudi)
            assertEquals(Dlc(date, NatureDlc.REELLE), lot(lots.first())?.dlc)
            dater(listOf(lots.first()), null, jeudi)
            assertNull(lot(lots.first())?.dlc)
        }
    }

    @Test
    fun un_autre_aliment_remplace_les_paquets_sans_rien_perdre_de_leur_histoire() {
        stockage {
            val lots = ranger(pots(2))
            noter(ligne(mardi).ecritures(Reponse.Entame), mardi, fuseau)

            // La crème pèse 1,01 g par ml, mais le beurre ne sait pas se convertir : reste l'état.
            val remplaces = changerAliment(lots, beurre.id, jeudi, fuseau)

            val ligne = ligne(jeudi)
            assertEquals("beurre" to remplaces.neufs.toSet(), ligne.nom to ligne.paquets.map { it.lot.id }.toSet())
            assertEquals(listOf(EtatDuPaquet.ENTAME, EtatDuPaquet.FERME).map { Reste.EnEtat(it) }, ligne.paquets.map { it.affiche })
            assertEquals(listOf(LocalDate(2026, 12, 22), null), ligne.paquets.map { it.lot.ouvertLe })
            assertEquals(setOf(lundiSoir), ligne.paquets.map { it.lot.acheteLe }.toSet())
            assertEquals(FormeDuLot.NIVEAU to jeudi, ligne.premier.lot.forme to ligne.premier.lot.confirmeLe)
            assertEquals(lots.map { jeudi }, lots.map { lot(it)?.versions?.supprimeLe })
            assertEquals(beurre.id, produitParCode("3017620422003")?.alimentId)

            // Le stock se calcule toujours, et s'annule encore sans perdre l'ouverture.
            val fini = noter(ligne.ecritures(Reponse.PlusLa(1)), jeudi, fuseau)
            annuler(fini, samedi, fuseau)
            assertEquals(LocalDate(2026, 12, 22), lot(ligne.premier.lot.id)?.ouvertLe)
        }
    }

    @Test
    fun un_autre_aliment_compte_dans_la_meme_unite_garde_les_quantites() {
        stockage {
            val lait = creme.copy(id = uuid(62), noms = mapOf("fr" to "lait"))
            enregistrer(lait)
            val lots = ranger(pots(1))
            noter(listOf(Ecriture(lots.single(), Geste.Ajuster(Precise(30.0, ml)))), mardi, fuseau)

            changerAliment(lots, lait.id, jeudi, fuseau)

            val paquet = ligne(jeudi).premier
            assertEquals(Precise(200.0, ml) to Precise(30.0, ml), paquet.range to paquet.reste)
        }
    }

    @Test
    fun un_autre_aliment_garde_ce_qui_depasse_ce_qui_a_ete_range_et_l_annuler_aussi() {
        stockage {
            enregistrer(oeuf.copy(id = uuid(63), noms = mapOf("fr" to "œuf de caille")))
            val lots = ranger(oeufs(3))
            dire(mardi, Reponse.IlEnReste(5))

            val remplaces = changerAliment(lots, uuid(63), jeudi, fuseau)
            assertEquals("œuf de caille" to Reste.Compte(5), ligne(jeudi).let { it.nom to it.reste })

            annuler(remplaces, jeudi, fuseau)
            assertEquals("œuf" to Reste.Compte(5), ligne(jeudi).let { it.nom to it.reste })
        }
    }

    @Test
    fun annuler_le_changement_d_aliment_rend_les_paquets_et_le_produit() {
        stockage {
            val lots = ranger(pots(2))
            noter(ligne(mardi).ecritures(Reponse.Entame), mardi, fuseau)
            val avant = ligne(jeudi)

            annuler(changerAliment(lots, beurre.id, jeudi, fuseau), jeudi, fuseau)

            val apres = ligne(jeudi)
            fun LigneDeStock.contenu() = nom to paquets.map { paquet ->
                listOf(paquet.range, paquet.reste, paquet.confiance, paquet.lot.ouvertLe, paquet.lot.acheteLe, paquet.lot.confirmeLe, paquet.lot.confirmePar)
            }
            assertEquals(avant.contenu(), apres.contenu())
            assertNotEquals(lots.toSet(), apres.paquets.map { it.lot.id }.toSet())
            assertEquals(creme.id to Precise(200.0, ml), produitParCode("3017620422003")?.let { it.alimentId to it.conditionnement })
        }
    }

    @Test
    fun les_derniers_changements_gardent_les_produits_finis() {
        stockage {
            ranger(pots(1))
            dire(mardi, Reponse.PlusLa(1))
            val dits = vue(jeudi).changements
            assertEquals(ChangementDit.PlusLa, dits.first().dit)
            assertEquals(ChangementDit.Range(Reste.EnEtat(EtatDuPaquet.FERME)), dits.last().dit)
            assertEquals(emptyList(), vue(mardi + 31.days).changements)
        }
    }

    @Test
    fun la_fiche_dit_un_paquet_presque_fini() {
        stockage {
            ranger(pots(1))
            val paquet = ligne(mardi).premier
            noter(listOf(Ecriture(paquet.lot.id, paquet.versEtat(EtatDuPaquet.PRESQUE_FINI))), mardi, fuseau)
            assertEquals(Precise(30.0, ml), ligne(mardi).premier.reste)
        }
    }
}
