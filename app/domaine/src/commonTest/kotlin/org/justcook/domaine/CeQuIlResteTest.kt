package org.justcook.domaine

import org.justcook.domaine.Reponse.EncoreLa
import org.justcook.domaine.Reponse.Entame
import org.justcook.domaine.Reponse.IlEnReste
import org.justcook.domaine.Reponse.PlusLa
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Règles 9, 10 et 13 à 15 de docs/specs/vue-du-stock.md : l'écran « Ce qu'il reste ». */
class CeQuIlResteTest {
    private val salade = ligne(paquet(1, aliment("salade"), confiance = 0.3))
    private val yaourts = ligne(paquet(2, aliment("yaourt"), produit(1, portions = 6), confiance = 0.7))
    private val beurre = ligne(paquet(3))
    private val oeufs = ligne(oeufs(4, 8.0, range = 12.0))
    private val laits = ligne(paquet(5, aliment("lait")), paquet(6, aliment("lait")), paquet(7, aliment("lait")))
    private val ecran = ceQuIlReste(listOf(salade, yaourts), listOf(beurre, salade, oeufs, laits, yaourts))

    @Test
    fun la_reponse_probable_est_choisie_la_ou_l_app_demande_et_nulle_part_ailleurs() {
        assertEquals(mapOf(salade.cle to PlusLa(), yaourts.cle to IlEnReste(4)), ecran.reponses)
        assertEquals(listOf(salade, yaourts), ecran.demandees)
        assertEquals(listOf(beurre, oeufs, laits), ecran.autres)
        assertEquals(EncoreLa, ligne(paquet(1, confiance = 0.5), paquet(2, confiance = 0.1)).reponseProbable())
        // Un paquet qui ne se compte pas ne propose pas un nombre, même d'œufs.
        assertEquals(EncoreLa, ligne(oeufs(1, 6.0), oeufs(2, 36.0, range = 36.0)).reponseProbable())
    }

    @Test
    fun un_appui_repond_et_le_meme_l_enleve() {
        val dit = ecran.repondre(beurre, Entame)
        assertEquals(Entame, dit.reponse(beurre))
        assertEquals(PlusLa(), dit.repondre(beurre, PlusLa()).reponse(beurre))
        assertNull(dit.repondre(beurre, Entame).reponse(beurre))
        // Régler le nombre de paquets ne change pas le bouton choisi.
        assertNull(ecran.repondre(laits, PlusLa()).compterLesPaquets(laits, 1).repondre(laits, PlusLa()).reponse(laits))
    }

    @Test
    fun la_ou_l_app_demande_une_reponse_se_change_mais_ne_s_enleve_pas() {
        assertEquals(PlusLa(), ecran.repondre(salade, PlusLa()).reponse(salade))
        assertEquals(EncoreLa, ecran.repondre(salade, EncoreLa).reponse(salade))
        // Six yaourts, comme au stock : c'est une réponse, pas une absence de réponse.
        assertEquals(IlEnReste(6), ecran.compter(yaourts, 2).reponse(yaourts))
    }

    @Test
    fun moins_et_plus_partent_de_ce_que_dit_le_stock() {
        val sept = ecran.compter(oeufs, -1)
        assertEquals(IlEnReste(7), sept.reponse(oeufs))
        assertNull(sept.compter(oeufs, 1).reponse(oeufs))
        assertEquals(IlEnReste(9), sept.compter(oeufs, 2).reponse(oeufs))
        assertEquals(IlEnReste(0), sept.compter(oeufs, -9).reponse(oeufs))
    }

    @Test
    fun plus_la_ote_un_paquet_puis_autant_qu_on_en_dit() {
        val un = ecran.repondre(laits, PlusLa())
        assertEquals(PlusLa(2), un.compterLesPaquets(laits, 1).reponse(laits))
        assertEquals(PlusLa(3), un.compterLesPaquets(laits, 5).reponse(laits))
        assertEquals(PlusLa(1), un.compterLesPaquets(laits, -1).reponse(laits))
        assertEquals(ecran, ecran.compterLesPaquets(laits, 1))
    }

    @Test
    fun ce_qui_sort_du_stock_se_nomme_et_seul_ce_qui_finit_se_barre() {
        assertEquals(listOf(salade), ecran.sortent)
        val dits = ecran.repondre(salade, EncoreLa).repondre(laits, PlusLa()).compter(yaourts, -4).repondre(beurre, Entame).compter(oeufs, -1)
        assertEquals(listOf(yaourts, laits), dits.sortent)
        assertEquals(listOf(yaourts), listOf(salade, yaourts, beurre, oeufs, laits).filter(dits::finit))
        assertEquals(true, dits.compterLesPaquets(laits, 2).finit(laits))
        assertEquals(true, ecran.finit(salade))
        assertEquals(false, ecran.finit(beurre))
        assertEquals(5, dits.reponses.size)
    }

    @Test
    fun les_reponses_deja_donnees_restent_tant_que_leur_ligne_ne_change_pas() {
        val dits = ecran.repondre(salade, EncoreLa).repondre(beurre, Entame).repondre(laits, PlusLa())
        val rouvert = ceQuIlReste(listOf(salade), listOf(beurre, salade), dits)
        assertEquals(mapOf(salade.cle to EncoreLa, beurre.cle to Entame), rouvert.reponses)

        // Le lendemain, la salade ne se demande plus : rien n'y est coché d'avance.
        assertEquals(mapOf(beurre.cle to Entame), ceQuIlReste(emptyList(), listOf(beurre, salade), dits).reponses)
        // Le beurre se demande à son tour : l'app répond de nouveau.
        assertEquals(mapOf(beurre.cle to EncoreLa), ceQuIlReste(listOf(beurre), listOf(beurre), dits).reponses)
        // Corrigé dans sa fiche, il perd ce qui s'en disait.
        val corrige = ligne(paquet(3).let { it.copy(lot = it.lot.copy(confirmeLe = maintenant)) })
        assertEquals(emptyMap(), ceQuIlReste(emptyList(), listOf(corrige), dits).reponses)
    }
}
