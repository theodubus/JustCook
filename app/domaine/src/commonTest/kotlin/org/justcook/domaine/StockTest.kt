package org.justcook.domaine

import org.justcook.domaine.Mouvement.Ajout
import org.justcook.domaine.Mouvement.Ajustement
import org.justcook.domaine.Mouvement.Annulation
import org.justcook.domaine.Mouvement.Confirmation
import org.justcook.domaine.Mouvement.Consommation
import org.justcook.domaine.Mouvement.Perte
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.UniteDeBase.GRAMME
import org.justcook.domaine.UniteDeBase.MILLILITRE
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/** Ce que les cas en données de docs/specs/stock-journal.cas.json ne disent pas. */
class StockTest {
    private val enGrammes = ModeDuLot.Precis(GRAMME)
    private val soir = le(30)

    private fun le(jour: Int, heure: Int = 10) =
        Instant.parse("2026-11-${jour.toString().padStart(2, '0')}T${heure.toString().padStart(2, '0')}:00:00Z")

    private fun g(valeur: Double) = Precise(valeur, GRAMME)

    private fun niveau(niveau: Niveau) = Quantite.EnNiveau(niveau)

    private fun stock(quantite: Quantite?) = Resultat.Valeur(Stock(quantite))

    private fun calculer(lot: ModeDuLot, vararg journal: Mouvement) = calculerStock(lot, journal.toSet(), soir)

    @Test
    fun deux_journaux_reunis_dans_n_importe_quel_ordre_donnent_le_meme_stock() {
        // Deux téléphones, chacun hors ligne : l'heure ordonne, l'identifiant départage.
        val cuisine = listOf(
            Ajout("a1", le(1), g(500.0)),
            Consommation("a2", le(2), g(120.0)),
            Consommation("a3", le(4), g(80.0)),
            Annulation("a4", le(6), "b2"),
            Consommation("a5", le(8), g(30.0)),
        )
        val courses = listOf(
            Ajout("b1", le(3), g(250.0)),
            Consommation("b2", le(5)),
            Ajustement("b3", le(4), g(400.0)),
            Perte("b4", le(7), g(50.0)),
        )
        val attendu = stock(g(320.0))
        assertEquals(attendu, calculerStock(enGrammes, (cuisine + courses).toSet(), soir))
        assertEquals(attendu, calculerStock(enGrammes, (courses + cuisine).toSet(), soir))
        val hasard = Random(24)
        repeat(100) {
            assertEquals(attendu, calculerStock(enGrammes, (cuisine + courses).shuffled(hasard).toSet(), soir))
        }
        // Ce que les deux journaux ont déjà en commun ne compte qu'une fois.
        assertEquals(attendu, calculerStock(enGrammes, (cuisine + courses.take(2)).toSet() + courses, soir))
    }

    @Test
    fun deux_annulations_du_meme_mouvement_comptent_pour_une() {
        val journal = arrayOf(
            Ajout("m1", le(1), g(250.0)),
            Consommation("m2", le(2), g(100.0)),
            Annulation("m3", le(3), "m2"),
            Annulation("m4", le(4), "m2"),
        )
        assertEquals(stock(g(250.0)), calculer(enGrammes, *journal))
    }

    @Test
    fun une_annulation_ne_compte_qu_a_partir_de_son_heure() {
        val journal = setOf(
            Ajout("m1", le(1), g(250.0)),
            Consommation("m2", le(2), g(100.0)),
            Annulation("m3", le(4), "m2"),
        )
        assertEquals(stock(g(150.0)), calculerStock(enGrammes, journal, le(3)))
        assertEquals(stock(g(250.0)), calculerStock(enGrammes, journal, le(4)))
    }

    @Test
    fun une_annulation_dont_la_cible_vient_apres_l_heure_est_refusee() {
        val journal = setOf(
            Ajout("m1", le(1), g(250.0)),
            Annulation("m2", le(2), "m3"),
            Consommation("m3", le(20), g(100.0)),
        )
        assertEquals(Resultat.Refuse(Refus.ANNULATION_INVALIDE), calculerStock(enGrammes, journal, le(3)))
        assertEquals(stock(g(250.0)), calculerStock(enGrammes, journal, soir))
    }

    @Test
    fun annuler_un_mouvement_refuse_repare_le_lot() {
        val faux = arrayOf(Ajout("m1", le(1), g(250.0)), Ajout("m2", le(2), Precise(1.0, MILLILITRE)))
        assertEquals(Resultat.Refuse(Refus.UNITE_INCOMPATIBLE), calculer(enGrammes, *faux))
        assertEquals(stock(g(250.0)), calculer(enGrammes, *faux, Annulation("m3", le(3), "m2")))
    }

    @Test
    fun le_premier_refus_arrete_le_calcul() {
        val refus = calculer(
            enGrammes,
            Ajout("m1", le(1), niveau(Niveau.PLEIN)),
            Ajout("m2", le(2), Precise(1.0, MILLILITRE)),
            Ajout("m3", le(3), g(250.0)),
        )
        assertEquals(Resultat.Refuse(Refus.FORME_INCOMPATIBLE), refus)
    }

    @Test
    fun un_ajustement_en_niveau_suit_l_unite_du_conditionnement() {
        val lot = ModeDuLot.Precis(GRAMME, conditionnement = Precise(200.0, MILLILITRE))
        assertEquals(
            Resultat.Refuse(Refus.UNITE_INCOMPATIBLE),
            calculer(lot, Ajustement("m1", le(1), niveau(Niveau.ENTAME))),
        )
    }

    @Test
    fun l_arrondi_du_calcul_ne_laisse_pas_de_reste() {
        val achat = convertir(QuantiteSaisie.Chiffree(2.007, "kg"), GRAMME) as Resultat.Valeur
        val journal = arrayOf(Ajout("m1", le(1), achat.valeur), Consommation("m2", le(2), g(2007.0)))
        assertEquals(stock(null), calculer(enGrammes, *journal))
        // Un millionième d'unité n'est plus de l'arrondi.
        assertEquals(stock(g(1e-6)), calculer(enGrammes, Ajout("m1", le(1), g(1e-6))))
    }

    @Test
    fun l_arrondi_du_calcul_ne_fait_pas_manquer_un_seuil() {
        // 0,45 - 0,1575 vaut 0,2925, le seuil exact, mais tombe juste en dessous en virgule flottante.
        val lot = ModeDuLot.EnNiveau(g(0.9))
        val journal = arrayOf(Ajout("m1", le(1), niveau(Niveau.ENTAME)), Consommation("m2", le(2), g(0.1575)))
        assertEquals(stock(niveau(Niveau.ENTAME)), calculer(lot, *journal))
    }

    @Test
    fun un_lot_en_niveau_epuise_le_reste_jusqu_au_prochain_ajout() {
        val lot = ModeDuLot.EnNiveau(g(200.0))
        val fini = arrayOf(
            Ajout("m1", le(1), niveau(Niveau.PLEIN)),
            Consommation("m2", le(2)),
            Confirmation("m3", le(3)),
            Perte("m4", le(4), g(10.0)),
        )
        assertEquals(stock(null), calculer(lot, *fini))
        assertEquals(stock(niveau(Niveau.PLEIN)), calculer(lot, *fini, Ajout("m5", le(5), niveau(Niveau.PLEIN))))
    }

    @Test
    fun un_lot_en_niveau_se_lit_a_un_millionieme_pres() {
        val lot = ModeDuLot.EnNiveau(g(1.0))
        fun resteApres(reste: Double) =
            calculer(lot, Ajout("m1", le(1), niveau(Niveau.PLEIN)), Consommation("m2", le(2), g(1.0 - reste)))
        assertEquals(stock(niveau(Niveau.PLEIN)), resteApres(0.75 - 1e-6))
        assertEquals(stock(niveau(Niveau.ENTAME)), resteApres(0.75 - 2e-6))
        assertEquals(stock(niveau(Niveau.PRESQUE_FINI)), resteApres(2e-6))
        assertEquals(stock(null), resteApres(5e-7))
        val infime = ModeDuLot.EnNiveau(g(1e-6))
        val journal = arrayOf(Ajout("m1", le(1), niveau(Niveau.PLEIN)), Consommation("m2", le(2), g(0.0)))
        assertEquals(stock(niveau(Niveau.PLEIN)), calculer(infime, *journal))
    }

    @Test
    fun tout_mouvement_porte_son_identifiant() {
        val journal = listOf(
            Ajout("m1", le(1), g(250.0)),
            Consommation("m2", le(2)),
            Perte("m3", le(3)),
            Ajustement("m4", le(4), g(100.0)),
            Confirmation("m5", le(5)),
            Annulation("m6", le(6), "m5"),
        )
        assertEquals(listOf("m1", "m2", "m3", "m4", "m5", "m6"), journal.map { it.id })
    }

    @Test
    fun un_stock_est_epuise_quand_il_n_a_pas_de_quantite() {
        assertEquals(true, Stock(null).epuise)
        assertEquals(false, Stock(g(1.0)).epuise)
    }
}
