package org.justcook.ecrans

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Categorie
import org.justcook.domaine.Changement
import org.justcook.domaine.ChangementDit
import org.justcook.domaine.Confiance
import org.justcook.domaine.Dimension
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.Geste
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.Origine
import org.justcook.domaine.Paquet
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.Reponse
import org.justcook.domaine.Source
import org.justcook.domaine.StockDuJour
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.justcook.domaine.vueDuStock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Ce que fait chaque geste sur le stock, sans écran ni base. */
class MonStockTest {
    private val hier = Instant.parse("2026-12-22T10:00:00Z")

    private fun aliment(nom: String, dimension: Dimension) = Aliment(
        id = Uuid.generateV7(),
        versions = Versions(hier, hier),
        cle = null,
        noms = mapOf("fr" to nom),
        categorie = "",
        rayon = "",
        dimension = dimension,
        origine = Origine.REFERENTIEL,
    )

    private fun paquet(aliment: Aliment, contenu: Double) = Precise(contenu, aliment.dimension.unite).let { plein ->
        Paquet(
            lot = Lot(
                id = Uuid.generateV7(),
                versions = Versions(hier, hier),
                alimentId = aliment.id,
                emplacement = Emplacement.FRIGO,
                forme = FormeDuLot.PRECIS,
                confirmeLe = hier,
                confirmePar = Source.SAISIE,
            ),
            aliment = aliment,
            range = plein,
            reste = plein,
            peremption = null,
            confiance = Confiance(0.4),
            demiVieJours = 7.0,
            cher = false,
        )
    }

    private val beurre = paquet(aliment("beurre", Dimension.MASSE), 250.0)
    private val oeufs = paquet(aliment("œuf", Dimension.PIECE), 6.0)
    private val fromages = Categorie("fromage", mapOf("fr" to "fromage"), demiVieJours = 7.0, chere = true)

    /** Un stock qui ne change pas, et note ce qu'on lui demande. */
    private inner class Memoire(var demandees: List<LigneDeStock> = emptyList()) : Reserve {
        val faits = mutableListOf<Any?>()
        private fun fait(quoi: Any?): Defaire {
            faits.add(quoi)
            return Defaire { faits.add("défait") }
        }

        override fun stock(langue: String): StockDuJour {
            val vue = listOf(beurre, oeufs).vueDuStock(langue)
            return StockDuJour(vue, demandees, vue.lignes)
        }

        override fun noter(ecritures: List<Ecriture>) = fait(ecritures)
        override fun annuler(changement: Changement) {
            faits.add(changement)
        }

        override fun deplacer(lots: List<Uuid>, vers: Emplacement) = fait(lots to vers)
        override fun dater(lots: List<Uuid>, date: LocalDate?) = fait(lots to date)
        override fun changerAliment(lots: List<Uuid>, alimentId: Uuid) = fait(lots to alimentId)

        override fun aliments() = listOf(beurre.aliment, oeufs.aliment)
        override fun alimentARanger(id: Uuid): AlimentARanger? = null
        override fun produitParCode(code: String) = null
        override fun categories() = listOf(fromages)
        override fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?) =
            aliment(nom, if (contenu?.unite == UniteDeBase.GRAMME) Dimension.MASSE else Dimension.PIECE)

        override fun listeEnCours() = ListeARanger()
        override fun garder(liste: ListeARanger) = Unit
        override fun ranger(liste: ListeARanger): Rangee = error("rien à ranger")
        override fun reglages() = Reglages(openFoodFacts = false)
        override fun regler(reglages: Reglages) = Unit
    }

    private fun essai(reserve: Memoire = Memoire(), suite: TestScope.(Saisie, Memoire) -> Unit) = runTest {
        val saisie = Saisie({ reserve }, { _, _ -> error("rien à chercher") }, backgroundScope, StandardTestDispatcher(testScheduler), { "fr" })
        saisie.demarrer()
        runCurrent()
        suite(saisie, reserve)
    }

    private fun Saisie.ligne(paquet: Paquet) = stock.single { it.premier.lot.id == paquet.lot.id }

    @Test
    fun une_ligne_se_deplie_et_se_referme() = essai { saisie, _ ->
        val ligne = saisie.ligne(beurre)
        saisie.monStock.toucher(ligne)
        assertTrue(saisie.monStock.estOuverte(ligne))
        saisie.monStock.toucher(ligne)
        assertFalse(saisie.monStock.estOuverte(ligne))
    }

    @Test
    fun une_correction_s_ecrit_aussitot_et_s_annule_dix_secondes() = essai { saisie, reserve ->
        val monStock = saisie.monStock
        monStock.dire(beurre, EtatDuPaquet.ENTAME)
        // Touché deux fois avant que la première réponse soit écrite : une seule compte.
        monStock.dire(beurre, EtatDuPaquet.ENTAME)
        runCurrent()
        assertEquals(1, reserve.faits.size)
        assertEquals(1, monStock.note?.nombre)

        advanceTimeBy(9.seconds)
        monStock.annuler(checkNotNull(monStock.note))
        runCurrent()
        assertEquals("défait", reserve.faits.last())
        assertNull(monStock.note)

        monStock.dire(beurre, Precise(100.0, UniteDeBase.GRAMME))
        runCurrent()
        advanceTimeBy(10.seconds + 1.milliseconds)
        assertNull(monStock.note)
    }

    @Test
    fun des_appuis_repetes_ne_font_qu_une_correction() = essai { saisie, reserve ->
        repeat(3) {
            saisie.monStock.compter(oeufs, -1)
            advanceTimeBy(500.milliseconds)
        }
        assertEquals(Reglage.Compte(3), saisie.monStock.reglage)
        assertEquals(emptyList(), reserve.faits)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertEquals(listOf<Any?>(listOf(Ecriture(oeufs.lot.id, Geste.Consommer(Precise(3.0, UniteDeBase.PIECE))))), reserve.faits)
        assertNull(saisie.monStock.reglage)
    }

    @Test
    fun quitter_l_app_ou_la_fiche_ecrit_ce_qui_se_reglait() = essai { saisie, reserve ->
        val date = LocalDate(2027, 1, 4)
        saisie.monStock.dater(beurre, LocalDate(2027, 1, 3))
        saisie.monStock.dater(beurre, date)
        saisie.suspendre()
        runCurrent()
        assertEquals(listOf<Any?>(listOf(beurre.lot.id) to date), reserve.faits)
        advanceTimeBy(5.seconds)
        assertEquals(1, reserve.faits.size)

        saisie.monStock.compter(oeufs, 1)
        saisie.monStock.toucher(saisie.ligne(beurre))
        runCurrent()
        assertEquals(2, reserve.faits.size)
    }

    @Test
    fun le_nombre_et_la_date_regles_dans_la_meme_seconde_s_ecrivent_tous_les_deux() = essai { saisie, reserve ->
        val nombre = listOf(Ecriture(oeufs.lot.id, Geste.Consommer(Precise(1.0, UniteDeBase.PIECE))))
        val date = LocalDate(2027, 1, 3)
        saisie.monStock.compter(oeufs, -1)
        advanceTimeBy(500.milliseconds)
        saisie.monStock.dater(oeufs, date)
        advanceTimeBy(5.seconds)
        assertEquals(listOf<Any?>(nombre, listOf(oeufs.lot.id) to date), reserve.faits)

        saisie.monStock.dater(oeufs, date)
        advanceTimeBy(500.milliseconds)
        saisie.monStock.compter(oeufs, -1)
        advanceTimeBy(5.seconds)
        assertEquals(listOf<Any?>(listOf(oeufs.lot.id) to date, nombre), reserve.faits.drop(2))
    }

    /** Ce que le message rendrait n'est plus ce qui vient d'être annulé. */
    @Test
    fun annuler_dans_l_histoire_retire_le_message_de_la_derniere_saisie() = essai { saisie, reserve ->
        saisie.monStock.dire(beurre, EtatDuPaquet.ENTAME)
        runCurrent()
        assertEquals(1, saisie.monStock.note?.nombre)
        val ajout = Changement(beurre.lot.id, "ajout", "beurre", hier, ChangementDit.EncoreLa)
        saisie.monStock.annuler(ajout)
        assertNull(saisie.monStock.note)
        runCurrent()
        assertEquals(ajout, reserve.faits.last())

        // De même pour ce qui se réglait encore : écrit, puis annulé avec le reste.
        saisie.monStock.compter(oeufs, -1)
        saisie.monStock.annuler(ajout)
        runCurrent()
        assertEquals(4 to ajout, reserve.faits.size to reserve.faits.last())
        assertNull(saisie.monStock.note)
    }

    @Test
    fun plus_la_rend_vain_le_nombre_qui_se_reglait() = essai { saisie, reserve ->
        saisie.monStock.compter(oeufs, -1)
        saisie.monStock.plusLa(oeufs)
        advanceTimeBy(5.seconds)
        assertEquals(listOf<Any?>(listOf(Ecriture(oeufs.lot.id, Geste.Consommer()))), reserve.faits)
    }

    @Test
    fun un_paquet_deplace_garde_sa_fiche_ouverte() = essai { saisie, reserve ->
        val ligne = saisie.ligne(beurre)
        saisie.monStock.toucher(ligne)
        saisie.monStock.deplacer(ligne, beurre, Emplacement.FRIGO)
        runCurrent()
        assertEquals(emptyList(), reserve.faits)
        saisie.monStock.deplacer(ligne, beurre, Emplacement.CONGELATEUR)
        runCurrent()
        assertEquals(listOf<Any?>(listOf(beurre.lot.id) to Emplacement.CONGELATEUR), reserve.faits)
        assertFalse(saisie.monStock.estOuverte(ligne))
    }

    @Test
    fun un_autre_aliment_se_cherche_ou_se_cree_et_rend_l_accueil() = essai { saisie, reserve ->
        saisie.chercherPour(saisie.ligne(beurre))
        saisie.revenir()
        assertEquals(Ecran.Accueil, saisie.ecran)

        saisie.chercherPour(saisie.ligne(beurre))
        saisie.choisir(oeufs.aliment)
        assertEquals(Ecran.Accueil, saisie.ecran)
        runCurrent()
        assertEquals(listOf<Any?>(listOf(beurre.lot.id) to oeufs.aliment.id), reserve.faits)

        saisie.chercherPour(saisie.ligne(beurre))
        saisie.creer("tomme")
        saisie.creerDans(fromages)
        runCurrent()
        val cree = saisie.aliments.single { it.noms["fr"] == "tomme" }
        assertEquals(Dimension.MASSE, cree.dimension)
        assertEquals(listOf(beurre.lot.id) to cree.id, reserve.faits.last())
    }

    @Test
    fun quitter_sans_valider_garde_les_reponses_et_n_ecrit_rien() = essai { saisie, reserve ->
        saisie.direCeQuIlReste()
        saisie.monStock.repondre { it.repondre(saisie.ligne(beurre), Reponse.Entame).compter(saisie.ligne(oeufs), -1) }
        saisie.revenir()
        saisie.reprendre()
        runCurrent()
        assertEquals(emptyList(), reserve.faits)
        assertEquals(2, saisie.monStock.reste.reponses.size)

        saisie.valider()
        runCurrent()
        assertEquals(Ecran.Accueil, saisie.ecran)
        assertEquals(2, saisie.monStock.note?.nombre)
        assertEquals(1, reserve.faits.size)
    }

    @Test
    fun l_app_repond_d_avance_a_ce_qu_elle_demande() {
        val reserve = Memoire()
        reserve.demandees = reserve.stock("fr").vue.lignes.filter { it.nom == "beurre" }
        essai(reserve) { saisie, _ ->
            assertEquals(listOf<Reponse>(Reponse.PlusLa()), saisie.monStock.reste.reponses.values.toList())
            assertEquals(listOf("œuf"), saisie.monStock.reste.autres.map { it.nom })
        }
    }
}
