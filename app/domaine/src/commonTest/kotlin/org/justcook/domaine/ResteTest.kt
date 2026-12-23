package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Ce que les cas en données de docs/specs/reste-affiche.cas.json ne disent pas. */
class ResteTest {
    private val plein = Quantite.EnNiveau(Niveau.PLEIN)

    private fun portions(nombre: Int?) = tailleDUnePiece(Dimension.MASSE, grammes(600.0), nombre)

    @Test
    fun seul_un_paquet_de_deux_a_douze_portions_se_compte() {
        assertEquals(300.0, portions(2))
        assertEquals(50.0, portions(12))
        for (autre in listOf(null, 1, 13)) assertNull(portions(autre))
        assertNull(tailleDUnePiece(Dimension.MASSE, plein, 4))
    }

    @Test
    fun une_salade_seule_s_entame_et_deux_se_comptent() {
        assertNull(tailleDUnePiece(Dimension.PIECE, pieces(1.0), null))
        assertEquals(1.0, tailleDUnePiece(Dimension.PIECE, pieces(2.0), null))
        assertEquals(Reste.EnEtat(EtatDuPaquet.ENTAME), resteAffiche(Dimension.PIECE, pieces(1.0), pieces(0.5), ouvert = false))
    }

    @Test
    fun une_piece_se_compte_des_qu_elle_n_est_plus_seule() {
        assertEquals(1.0, tailleDUnePiece(Dimension.PIECE, pieces(1.0), null, seule = false))
        // Rangée seule, puis corrigée à deux.
        assertEquals(Reste.Compte(2), resteAffiche(Dimension.PIECE, pieces(1.0), pieces(2.0), ouvert = false))
        assertEquals(Reste.EnEtat(EtatDuPaquet.FERME), resteAffiche(Dimension.PIECE, pieces(1.0), pieces(1.0), ouvert = false))
        // Une seule des trente-six biscottes reste : le paquet ne se compte pas pour autant.
        assertNull(tailleDUnePiece(Dimension.PIECE, pieces(36.0), null, seule = false))
    }

    @Test
    fun trente_six_oeufs_ne_se_comptent_pas_meme_en_trois_boites() {
        assertEquals(1.0, tailleDUnePiece(Dimension.PIECE, pieces(12.0), 2))
        assertNull(tailleDUnePiece(Dimension.PIECE, pieces(36.0), 3))
    }

    @Test
    fun l_arrondi_du_calcul_n_ajoute_pas_de_piece() {
        // Trois pots de 100 / 3 g, dont deux sont sortis.
        assertEquals(1, grammes(100.0 - 2 * (100.0 / 3)).enPieces(100.0 / 3))
        assertEquals(2, pieces(1.01).enPieces(1.0))
        assertEquals(0, pieces(0.0).enPieces(1.0))
    }

    @Test
    fun un_paquet_est_entame_des_qu_il_en_manque() {
        assertFalse(estEntame(grammes(500.0), grammes(500.0)))
        assertFalse(estEntame(grammes(500.0), grammes(500.0 - 1e-6)))
        assertTrue(estEntame(grammes(500.0), grammes(499.0)))
        assertFalse(estEntame(plein, plein))
        assertTrue(estEntame(plein, Quantite.EnNiveau(Niveau.ENTAME)))
    }

    @Test
    fun l_arrondi_du_calcul_ne_fait_pas_finir_un_paquet() {
        val limite = resteAffiche(Dimension.MASSE, grammes(1000.0), grammes(325.0 - 1e-6), ouvert = false)
        assertEquals(Reste.EnEtat(EtatDuPaquet.ENTAME), limite)
    }

    @Test
    fun plus_que_ce_qui_a_ete_range_reste_un_paquet_ferme() {
        val etat = resteAffiche(Dimension.MASSE, grammes(500.0), grammes(700.0), ouvert = false)
        assertEquals(Reste.EnEtat(EtatDuPaquet.FERME), etat)
    }
}
