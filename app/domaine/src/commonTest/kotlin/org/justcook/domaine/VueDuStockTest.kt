package org.justcook.domaine

import org.justcook.domaine.Mouvement.Annulation
import org.justcook.domaine.Mouvement.Consommation
import org.justcook.domaine.Mouvement.Perte
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** Ce que les cas en données de docs/specs/vue-du-stock.cas.json ne disent pas. */
class VueDuStockTest {
    private fun VueDuStock.rangs() = lignes.map { ligne -> ligne.paquets.map { it.lot.id } }

    private fun rangs(vararg lignes: List<Int>) = lignes.map { ligne -> ligne.map(::uuid) }

    @Test
    fun un_paquet_est_entame_ouvert_ou_quand_il_en_manque() {
        assertEquals(false, paquet(1).entame)
        assertEquals(true, paquet(1, ouvertLe = decembre(20)).entame)
        assertEquals(true, paquet(1, reste = grammes(400.0)).entame)
        assertEquals(false, paquet(1, reste = null).entame)
        assertEquals(Reste.EnEtat(EtatDuPaquet.FERME), paquet(1).affiche)
        assertEquals(Reste.EnEtat(EtatDuPaquet.ENTAME), paquet(1, ouvertLe = decembre(20)).affiche)
        assertEquals(Reste.Compte(4), paquet(1, produit = produit(1, portions = 4)).affiche)
        assertFailsWith<IllegalStateException> { paquet(1, reste = null).affiche }
    }

    @Test
    fun une_ligne_qui_se_compte_additionne_ses_paquets_et_les_autres_disent_l_etat_du_premier() {
        val boites = ligne(oeufs(1, 6.0), oeufs(2, 2.0))
        assertEquals(true, boites.seCompte)
        assertEquals(Reste.Compte(8), boites.reste)
        assertEquals(uuid(2), boites.premier.lot.id)

        val laits = ligne(paquet(1), paquet(2, reste = grammes(100.0)))
        assertEquals(false, laits.seCompte)
        assertEquals(Reste.EnEtat(EtatDuPaquet.PRESQUE_FINI), laits.reste)

        // Un seul paquet qui ne se compte pas, et le total ne voudrait rien dire.
        val melees = ligne(oeufs(1, 6.0), oeufs(2, 36.0, range = 36.0))
        assertEquals(false, melees.seCompte)
        assertEquals(Reste.Compte(6), melees.reste)
    }

    @Test
    fun une_piece_seule_a_un_etat_et_se_compte_a_cote_de_celles_d_un_filet() {
        fun avocats(rang: Int, range: Double, reste: Double = range) = paquet(rang, aliment("avocat", Dimension.PIECE), range = pieces(range), reste = pieces(reste))
        val quatre = ligne(avocats(1, 1.0), avocats(2, 3.0))
        assertEquals(true to Reste.Compte(4), quatre.seCompte to quatre.reste)
        assertEquals(listOf(Reste.Compte(1), Reste.Compte(3)), quatre.paquets.map { it.affiche })
        // Entamé, il compte encore pour un, et part le premier.
        val entame = ligne(avocats(1, 1.0, reste = 0.5), avocats(2, 3.0))
        assertEquals(Reste.Compte(4), entame.reste)
        assertEquals(listOf(Geste.Consommer(), Geste.Confirmer), entame.ecritures(Reponse.IlEnReste(3)).map { it.geste })

        // Deux salades achetées une à une restent deux paquets, chacun son état.
        val salades = ligne(avocats(1, 1.0), avocats(2, 1.0))
        assertEquals(false to Reste.EnEtat(EtatDuPaquet.FERME), salades.seCompte to salades.reste)
        assertEquals(listOf(true, true, false, false), (salades.paquets + quatre.paquets).map { it.seul })
        // Une seule, corrigée à deux dans sa fiche, se compte aussi.
        assertEquals(true to Reste.Compte(2), ligne(avocats(1, 1.0, reste = 2.0)).let { it.seCompte to it.reste })
    }

    @Test
    fun le_doute_est_celui_de_ce_que_la_ligne_montre() {
        // Règle 6 : « probablement entamé », « peut-être 3 ».
        assertEquals(Degre.SUR, ligne(paquet(1, confiance = 0.8)).degre)
        assertEquals(Degre.PROBABLE, ligne(paquet(1, confiance = 0.6, ouvertLe = decembre(20)), paquet(2, confiance = 0.1)).degre)
        assertEquals(Degre.INCERTAIN, ligne(oeufs(1, 3.0, confiance = 0.9), oeufs(2, 6.0, confiance = 0.4)).degre)
    }

    @Test
    fun a_dates_egales_la_plus_urgente_place_la_ligne() {
        val laits = ligne(paquet(1, peremption = estimee(decembre(22), EtatDlc.PRESSE)), paquet(2, peremption = lue(decembre(22), EtatDlc.DOUTEUX)))
        assertEquals(EtatDlc.DOUTEUX, laits.etatDlc)
        val entamePuisPresse = ligne(paquet(1, ouvertLe = decembre(20), peremption = lue(decembre(25), EtatDlc.PRESSE)), paquet(2, peremption = lue(decembre(24), EtatDlc.PRESSE)))
        assertEquals(decembre(24), entamePuisPresse.peremption?.dlc?.date)
        assertEquals(EtatDlc.OK, ligne(paquet(1)).etatDlc)
        assertNull(ligne(paquet(1)).peremption)
    }

    @Test
    fun a_egalite_le_plus_ancien_puis_l_ordre_de_creation() {
        val paquets = listOf(paquet(3), paquet(1), paquet(4, acheteLe = decembre(2)), paquet(2, acheteLe = null))
        for (ordre in listOf(paquets, paquets.reversed())) {
            assertEquals(rangs(listOf(2, 4, 1, 3)), ordre.vueDuStock("fr").rangs())
        }
    }

    @Test
    fun a_nom_egal_la_date_la_plus_proche_d_abord_et_la_marque_se_montre() {
        val paquets = listOf(
            paquet(1, produit = produit(1, "Elle"), peremption = lue(decembre(30))),
            paquet(2, produit = produit(2, "Lui"), peremption = lue(decembre(28))),
            paquet(3, peremption = null),
            paquet(4, aliment("ail"), produit(3, "Eux")),
        )
        for (ordre in listOf(paquets, paquets.reversed())) {
            val vue = ordre.vueDuStock("fr")
            assertEquals(rangs(listOf(4), listOf(2), listOf(1), listOf(3)), vue.rangs())
            assertEquals(listOf(null, "Lui", "Elle", null), vue.lignes.map { it.marque })
        }
    }

    @Test
    fun a_date_et_nom_egaux_l_ordre_ne_depend_pas_de_l_arrivee() {
        fun trois(etat: EtatDlc) = listOf(
            paquet(2, aliment("riz"), peremption = lue(decembre(24), etat)),
            paquet(3, aliment("ail"), peremption = lue(decembre(24), etat)),
            paquet(1, aliment("riz"), produit(1), peremption = lue(decembre(24), etat)),
        )
        for (etat in EtatDlc.entries) {
            for (ordre in listOf(trois(etat), trois(etat).reversed())) {
                assertEquals(rangs(listOf(3), listOf(1), listOf(2)), ordre.vueDuStock("fr").rangs(), etat.cle)
            }
        }
    }

    @Test
    fun ce_qui_sort_autant_se_range_par_creation_a_nom_egal() {
        val paquets = listOf(paquet(2), paquet(1, produit = produit(1)))
        for (ordre in listOf(paquets, paquets.reversed())) {
            assertEquals(listOf(uuid(1), uuid(2)), ordre.vueDuStock("fr").ordreDesSorties(emptyMap()).map { it.premier.lot.id })
        }
    }

    @Test
    fun les_jours_de_sortie_se_comptent_sur_soixante_jours_et_dans_le_fuseau() {
        fun jours(vararg mouvements: Mouvement) = joursDeSortie(listOf(setOf(*mouvements)), maintenant, paris)
        val limite = maintenant - 60.days
        assertEquals(0, jours(Consommation("a", limite)))
        assertEquals(1, jours(Consommation("a", limite + 1.seconds)))
        // 23 h 30 UTC, c'est déjà le lendemain à Paris.
        val soir = Instant.parse("2026-12-20T23:30:00Z")
        assertEquals(1, jours(Consommation("a", soir), Perte("b", Instant.parse("2026-12-21T12:00:00Z"))))
        assertEquals(2, jours(Consommation("a", soir), Perte("b", Instant.parse("2026-12-20T12:00:00Z"))))
        // Ni ce qui est annulé, ni ce qui n'a pas quitté le stock.
        assertEquals(0, jours(Consommation("a", soir), Annulation("b", soir + 1.seconds, "a"), Mouvement.Confirmation("c", soir)))
        assertEquals(2, joursDeSortie(listOf(setOf(Consommation("a", soir)), setOf(Consommation("b", soir - 3.days))), maintenant, paris))
    }

    @Test
    fun une_ligne_a_au_moins_un_paquet() {
        assertFailsWith<IllegalArgumentException> { LigneDeStock("riz", emptyList()) }
        assertEquals(VueDuStock(), emptyList<Paquet>().vueDuStock("fr"))
    }
}
