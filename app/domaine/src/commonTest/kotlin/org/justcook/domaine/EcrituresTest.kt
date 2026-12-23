package org.justcook.domaine

import kotlinx.datetime.LocalDate
import org.justcook.domaine.Geste.Ajuster
import org.justcook.domaine.Geste.Confirmer
import org.justcook.domaine.Geste.Consommer
import org.justcook.domaine.Mouvement.Ajout
import org.justcook.domaine.Mouvement.Ajustement
import org.justcook.domaine.Mouvement.Annulation
import org.justcook.domaine.Mouvement.Consommation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Instant

/** « Ce qui s'écrit », de docs/specs/vue-du-stock.md : une ligne du tableau par test. */
class EcrituresTest {
    private fun LigneDeStock.gestes(reponse: Reponse) = ecritures(reponse).map { it.lotId to it.geste }

    private val plein = Quantite.EnNiveau(Niveau.PLEIN)
    private val laits = ligne(paquet(1), paquet(2), paquet(3))

    @Test
    fun entame_et_presque_fini_ajustent_a_la_moitie_ou_a_quinze_pour_cent() {
        assertEquals(listOf(uuid(1) to Ajuster(grammes(250.0))), laits.gestes(Reponse.Entame))
        assertEquals(Ajuster(grammes(75.0)), paquet(1).versEtat(EtatDuPaquet.PRESQUE_FINI))
        val auNiveau = paquet(1, range = plein)
        assertEquals(Ajuster(Quantite.EnNiveau(Niveau.ENTAME)), auNiveau.versEtat(EtatDuPaquet.ENTAME))
        assertEquals(Ajuster(Quantite.EnNiveau(Niveau.PRESQUE_FINI)), auNiveau.versEtat(EtatDuPaquet.PRESQUE_FINI))
    }

    @Test
    fun ce_qui_ne_change_rien_confirme() {
        assertEquals(listOf(uuid(1) to Confirmer), laits.gestes(Reponse.EncoreLa))
        assertEquals(Confirmer, paquet(1).versEtat(EtatDuPaquet.FERME))
        assertEquals(Confirmer, paquet(1).versQuantite(grammes(500.0)))
        assertEquals(listOf(uuid(1) to Confirmer), ligne(paquet(1, ouvertLe = decembre(20))).gestes(Reponse.Entame))
        // « J'ai utilisé » d'un paquet presque fini ne le remplit pas à moitié ; la fiche, si on le lui dit.
        val presqueFini = paquet(1, reste = grammes(50.0))
        assertEquals(listOf(uuid(1) to Confirmer), ligne(presqueFini).gestes(Reponse.Entame))
        assertEquals(Ajuster(grammes(250.0)), presqueFini.versEtat(EtatDuPaquet.ENTAME))
        assertEquals(listOf(uuid(1) to Confirmer, uuid(2) to Confirmer), ligne(oeufs(1, 3.0), oeufs(2, 6.0)).gestes(Reponse.IlEnReste(9)))
    }

    @Test
    fun plus_la_sort_tout_ce_qui_reste_du_premier_a_finir() {
        assertEquals(listOf(uuid(1) to Consommer()), laits.gestes(Reponse.PlusLa()))
        assertEquals(listOf(uuid(1) to Consommer(), uuid(2) to Consommer()), laits.gestes(Reponse.PlusLa(2)))
        assertEquals(Consommer(), paquet(1).versQuantite(grammes(0.0)))
        assertEquals(Ajuster(grammes(1e-6)), paquet(1).versQuantite(grammes(1e-6)))
    }

    @Test
    fun un_nombre_plus_petit_sort_du_premier_paquet_puis_des_suivants() {
        // Règle 14 : trois œufs dans la boîte entamée, douze dans les deux autres.
        val boites = ligne(oeufs(1, 3.0), oeufs(2, 6.0), oeufs(3, 6.0))
        assertEquals(listOf(uuid(1) to Consommer(pieces(1.0)), uuid(2) to Confirmer, uuid(3) to Confirmer), boites.gestes(Reponse.IlEnReste(14)))
        assertEquals(listOf(uuid(1) to Consommer(), uuid(2) to Consommer(pieces(2.0)), uuid(3) to Confirmer), boites.gestes(Reponse.IlEnReste(10)))
        assertEquals(listOf(uuid(1) to Consommer(), uuid(2) to Confirmer, uuid(3) to Confirmer), boites.gestes(Reponse.IlEnReste(12)))
        assertEquals(List(3) { uuid(it + 1) to Consommer() }, boites.gestes(Reponse.IlEnReste(0)))
        assertFailsWith<IllegalStateException> { laits.gestes(Reponse.IlEnReste(1)) }
    }

    @Test
    fun une_piece_ou_une_portion_entamee_sort_pour_ce_qu_il_en_reste() {
        assertEquals(listOf(uuid(1) to Consommer(pieces(0.5))), ligne(oeufs(1, 2.5)).gestes(Reponse.IlEnReste(2)))
        val yaourts = paquet(1, produit = produit(1, portions = 4), reste = grammes(375.0))
        assertEquals(listOf(uuid(1) to Consommer(grammes(125.0))), ligne(yaourts).gestes(Reponse.IlEnReste(2)))
    }

    @Test
    fun un_nombre_plus_grand_ou_une_quantite_tapee_ajuste() {
        assertEquals(listOf(uuid(1) to Ajuster(pieces(5.0)), uuid(2) to Confirmer), ligne(oeufs(1, 3.0), oeufs(2, 6.0)).gestes(Reponse.IlEnReste(11)))
        assertEquals(Ajuster(grammes(320.0)), paquet(1).versQuantite(grammes(320.0)))
    }

    @Test
    fun pas_entame_rend_ce_qui_a_ete_range() {
        assertEquals(Ajuster(grammes(500.0)), paquet(1, reste = grammes(200.0)).versEtat(EtatDuPaquet.FERME))
        assertEquals(Ajuster(plein), paquet(1, range = plein, ouvertLe = decembre(20)).versEtat(EtatDuPaquet.FERME))
    }

    @Test
    fun la_source_dit_ce_que_l_app_a_demande() {
        val salade = ligne(paquet(1, aliment("salade"), confiance = 0.3))
        val beurre = ligne(paquet(2))
        val ecran = ceQuIlReste(listOf(salade), listOf(beurre, salade, ligne(paquet(3, aliment("riz"))))).repondre(beurre, Reponse.Entame)
        assertEquals(
            listOf(Ecriture(uuid(1), Consommer(), Source.RECONCILIATION), Ecriture(uuid(2), Ajuster(grammes(250.0)), Source.SAISIE)),
            ecran.ecritures(),
        )
    }

    @Test
    fun un_geste_devient_son_mouvement() {
        assertEquals(Consommation("a", maintenant, grammes(1.0)), Consommer(grammes(1.0)).enMouvement("a", maintenant))
        assertEquals(Ajustement("a", maintenant, plein), Ajuster(plein).enMouvement("a", maintenant))
        assertEquals(Mouvement.Confirmation("a", maintenant), Confirmer.enMouvement("a", maintenant))
    }

    private fun le(jour: Int, heure: Int = 10) = Instant.parse("2026-12-${jour.toString().padStart(2, '0')}T${heure.toString().padStart(2, '0')}:00:00Z")

    private fun journal(vararg mouvements: Pair<Mouvement, Source>) =
        mouvements.map { (mouvement, source) -> MouvementDuJournal(uuid(1), mouvement, source, uuid(0), uuid(0), maintenant) }

    private val range = Ajout("a", le(17), grammes(500.0)) to Source.CODE_BARRES

    @Test
    fun le_lot_relu_reprend_la_derniere_confirmation_et_la_premiere_ouverture() {
        val entame = Ajustement("b", le(19, heure = 23), grammes(250.0)) to Source.SAISIE
        val presqueFini = Ajustement("c", le(21), grammes(75.0)) to Source.VOIX
        val relu = paquet(1).lotRelu(journal(range, entame, presqueFini), maintenant, paris)
        // 23 h UTC, c'est minuit à Paris : le lendemain.
        assertEquals(decembre(20), relu.ouvertLe)
        assertEquals(le(21) to Source.VOIX, relu.confirmeLe to relu.confirmePar)
        assertEquals(maintenant, relu.versions.modifieLe)

        val annule = paquet(1).lotRelu(journal(range, entame, Annulation("d", le(22), "b") to Source.SAISIE), maintenant, paris)
        assertNull(annule.ouvertLe)
        assertEquals(le(17) to Source.CODE_BARRES, annule.confirmeLe to annule.confirmePar)
    }

    @Test
    fun pas_entame_referme_et_l_ouverture_suivante_compte() {
        val entame = Ajustement("b", le(18), grammes(250.0)) to Source.SAISIE
        val referme = Ajustement("c", le(19), grammes(500.0)) to Source.SAISIE
        val rouvert = Ajustement("d", le(21), grammes(250.0)) to Source.SAISIE
        assertNull(paquet(1).lotRelu(journal(range, entame, referme), maintenant, paris).ouvertLe)
        assertEquals(decembre(21), paquet(1).lotRelu(journal(range, entame, referme, rouvert), maintenant, paris).ouvertLe)
    }

    @Test
    fun congele_entame_un_lot_compte_son_ouverture_de_ce_jour() {
        val entame = Ajustement("b", le(18), grammes(250.0)) to Source.SAISIE
        fun relu(gardeDepuis: LocalDate, vararg mouvements: Pair<Mouvement, Source>) =
            paquet(1).let { it.copy(lot = it.lot.copy(gardeDepuis = gardeDepuis)) }.lotRelu(journal(range, *mouvements), maintenant, paris).ouvertLe
        assertEquals(decembre(20), relu(decembre(20), entame))
        assertEquals(decembre(18), relu(decembre(17), entame))
        assertNull(relu(decembre(20)))
    }

    @Test
    fun ce_qui_se_compte_ne_s_ouvre_pas_et_un_lot_sans_mouvement_ne_se_relit_pas() {
        val ajuste = Ajustement("b", le(18), pieces(4.0)) to Source.SAISIE
        assertNull(oeufs(1, 4.0).lotRelu(journal(Ajout("a", le(17), pieces(6.0)) to Source.SAISIE, ajuste), maintenant, paris).ouvertLe)
        assertFailsWith<IllegalStateException> { paquet(1).lotRelu(emptyList(), maintenant, paris) }
    }
}
