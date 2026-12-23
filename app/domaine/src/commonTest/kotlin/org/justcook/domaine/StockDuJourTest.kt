package org.justcook.domaine

import org.justcook.domaine.Mouvement.Ajout
import org.justcook.domaine.Mouvement.Ajustement
import org.justcook.domaine.Mouvement.Annulation
import org.justcook.domaine.Mouvement.Confirmation
import org.justcook.domaine.Mouvement.Consommation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

/** Ce que l'accueil lit : un paquet d'après son journal, et le stock d'une heure donnée. */
class StockDuJourTest {
    private val categories = listOf(Categorie("laitage", emptyMap(), 7.0, chere = true), Categorie("surgele", emptyMap(), 90.0, chere = false))
    private val beurre = aliment("beurre")
    private val lot = paquet(1, beurre).lot
    private val inconnue = Resultat.Refuse(Refus.CONSERVATION_INCONNUE)
    private val ajout = Ajout("a", maintenant - 7.days, grammes(500.0))

    private fun Lot.paquet(vararg journal: Mouvement, conservation: Resultat<Conservation> = inconnue, aliment: Aliment = beurre) =
        enPaquet(aliment, null, setOf(*journal), conservation, categories, maintenant, paris)

    @Test
    fun un_paquet_se_calcule_depuis_son_journal() {
        val pris = Consommation("b", maintenant - 1.days, grammes(100.0))
        val paquet = checkNotNull(lot.copy(confirmeLe = maintenant - 7.days, confirmePar = Source.RECONCILIATION).paquet(ajout, pris, conservation = Resultat.Valeur(Conservation(10, 20))))
        assertEquals(grammes(500.0) to grammes(400.0), paquet.range to paquet.reste)
        assertEquals(0.5, paquet.confiance.valeur)
        assertEquals(7.0 to true, paquet.demiVieJours to paquet.cher)
        assertEquals(Dlc(decembre(27), NatureDlc.ESTIMEE), paquet.peremption?.dlc)
        assertEquals(90.0, lot.copy(emplacement = Emplacement.CONGELATEUR).paquet(ajout)?.demiVieJours)
        assertEquals(false, lot.paquet(ajout, aliment = beurre.copy(categorie = "surgele"))?.cher)
        assertEquals(false, lot.paquet(ajout, aliment = beurre.copy(categorie = "inconnue"))?.cher)
    }

    @Test
    fun ce_qui_a_ete_range_additionne_les_ajouts_qui_comptent() {
        val second = Ajout("b", maintenant - 6.days, grammes(250.0))
        assertEquals(grammes(750.0), lot.paquet(ajout, second)?.range)
        assertEquals(grammes(500.0), lot.paquet(ajout, second, Annulation("c", maintenant, "b"))?.range)
        assertNull(lot.paquet(ajout, Annulation("c", maintenant, "a")))
        assertNull(lot.paquet())
    }

    @Test
    fun un_paquet_fini_n_a_plus_de_reste_et_un_journal_faux_ne_fait_pas_de_paquet() {
        assertNull(checkNotNull(lot.paquet(ajout, Consommation("b", maintenant))).reste)
        assertNull(lot.paquet(ajout)?.peremption)
        assertNull(lot.paquet(ajout, Ajustement("b", maintenant, pieces(1.0))))
        assertNull(lot.paquet(Ajout("a", maintenant, pieces(1.0))))
    }

    @Test
    fun le_stock_du_jour_reunit_la_vue_les_questions_et_l_usage() {
        val demande = paquet(1, aliment("salade"), confiance = 0.2, questionLe = aujourdhui)
        val fini = paquet(2, aliment("riz"), reste = null)
        val riz = paquet(3, aliment("riz"))
        val ail = paquet(4, aliment("ail"))
        val stock = listOf(
            PaquetEtJournal(ail, emptySet()),
            PaquetEtJournal(demande, emptySet()),
            // Le riz est sorti d'un paquet fini depuis : il sert souvent.
            PaquetEtJournal(fini, setOf(Consommation("b", maintenant - 1.days))),
            PaquetEtJournal(riz, emptySet()),
        ).stockDuJour("fr", maintenant, paris)
        assertEquals(listOf("ail", "riz", "salade"), stock.vue.lignes.map { it.nom })
        assertEquals(listOf("salade"), stock.demandees.map { it.nom })
        assertEquals(listOf("riz", "ail", "salade"), stock.parUsage.map { it.nom })
    }

    @Test
    fun les_changements_vont_du_dernier_au_premier_et_oublient_les_paquets_finis_depuis_trente_jours() {
        val vieux = maintenant - 30.days
        val journal = setOf(
            Ajout("a", vieux, grammes(500.0)),
            Ajustement("b", vieux + 1.seconds, grammes(250.0)),
            Consommation("c", maintenant),
            Confirmation("d", maintenant),
            Confirmation("e", maintenant + 1.seconds),
        )
        fun ids(paquet: Paquet, journal: Set<Mouvement>) =
            listOf(PaquetEtJournal(paquet, journal)).stockDuJour("fr", maintenant, paris).changements.map { it.mouvementId }
        assertEquals(listOf("d", "c", "b"), ids(paquet(1, reste = null), journal))
        assertEquals(listOf("d", "c", "b", "a"), ids(paquet(1), journal))
        assertEquals(listOf("d", "b", "a"), ids(paquet(1), journal + Annulation("f", maintenant, "c")))

        val seul = listOf(PaquetEtJournal(paquet(1, reste = null), setOf(Consommation("c", maintenant)))).stockDuJour("fr", maintenant, paris).changements.single()
        assertEquals(Changement(uuid(1), "c", "beurre", maintenant, ChangementDit.PlusLa), seul)
        assertEquals("beurre", seul.nom)
        assertEquals(30.days, CHANGEMENTS_RECENTS)
        // L'heure range les changements, et non l'ordre où ils ont été écrits.
        assertEquals(listOf("a", "b"), ids(paquet(1), setOf(Confirmation("a", maintenant), Confirmation("b", maintenant - 1.seconds))))
    }

    @Test
    fun chaque_mouvement_se_dit() {
        val yaourts = paquet(1, produit = produit(1, portions = 4))
        val ferme = Reste.EnEtat(EtatDuPaquet.FERME)
        assertEquals(ChangementDit.Range(ferme), paquet(1).dire(ajout))
        assertEquals(ChangementDit.Range(Reste.Compte(4)), yaourts.dire(ajout))
        // Un paquet ouvert depuis était bien fermé quand il est entré.
        assertEquals(ChangementDit.Range(ferme), paquet(1, ouvertLe = decembre(20)).dire(ajout))
        assertEquals(ChangementDit.IlEnReste(Reste.EnEtat(EtatDuPaquet.PRESQUE_FINI)), paquet(1).dire(Ajustement("b", maintenant, grammes(75.0))))
        val deux = yaourts.dire(Consommation("b", maintenant, grammes(250.0))) as ChangementDit.DeMoins
        assertEquals(grammes(250.0) to 2, deux.quantite to deux.pieces)
        assertEquals(ChangementDit.DeMoins(grammes(80.0), null), paquet(1).dire(Consommation("b", maintenant, grammes(80.0))))
        assertEquals(ChangementDit.EncoreLa, paquet(1).dire(Confirmation("b", maintenant)))
        assertNull(paquet(1).dire(Annulation("b", maintenant, "a")))
    }
}
