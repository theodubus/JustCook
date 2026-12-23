package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

/** Règles 8, 9 et 11 de docs/specs/vue-du-stock.md : ce que l'app demande, et pourquoi. */
class IlEnResteTest {
    private val cinqDouteux = (1..6).map { ligne(paquet(it, aliment("aliment $it"), confiance = it / 10.0)) }

    private fun List<LigneDeStock>.rangs() = map { it.premier.lot.id }

    @Test
    fun la_liste_du_jour_prend_cinq_lignes_les_moins_sures_d_abord() {
        assertEquals((1..5).map(::uuid), cinqDouteux.reversed().aDemander(maintenant, paris).rangs())
        assertEquals(emptyList(), listOf(ligne(paquet(1, confiance = 0.8))).aDemander(maintenant, paris))
    }

    @Test
    fun une_ligne_se_demande_pour_le_premier_a_finir() {
        val sur = paquet(1, ouvertLe = decembre(20), peremption = lue(decembre(30)))
        val douteux = paquet(2, confiance = 0.2, peremption = lue(decembre(24), EtatDlc.PRESSE))
        assertEquals(emptyList(), listOf(ligne(sur, douteux)).aDemander(maintenant, paris))
        val entame = ligne(paquet(1, ouvertLe = decembre(20), confiance = 0.7, demiVieJours = 90.0), paquet(2))
        assertEquals(listOf(entame), listOf(entame).aDemander(maintenant, paris))
        assertEquals(listOf(entame.premier), entame.paquetsDemandes)
    }

    @Test
    fun ce_qui_se_compte_se_demande_pour_toutes_ses_pieces() {
        val boites = ligne(oeufs(1, 3.0, confiance = 0.9), oeufs(2, 6.0, confiance = 0.4))
        assertEquals(boites.paquets, boites.paquetsDemandes)
        assertEquals(listOf(boites), listOf(boites).aDemander(maintenant, paris))
        // La date la plus proche de ses paquets le fait passer devant.
        val presse = ligne(oeufs(3, 3.0, confiance = 0.7, peremption = lue(decembre(30))), oeufs(4, 6.0, peremption = lue(decembre(24), EtatDlc.PRESSE)))
        val autre = ligne(paquet(5, confiance = 0.1))
        assertEquals(listOf(presse, autre), listOf(autre, presse).aDemander(maintenant, paris))
        val entame = ligne(paquet(6, confiance = 0.7, ouvertLe = decembre(20)), paquet(7, peremption = lue(decembre(24), EtatDlc.PRESSE)))
        assertEquals(listOf(autre, entame), listOf(entame, autre).aDemander(maintenant, paris))
        val seul = ligne(paquet(8, confiance = 0.7, peremption = lue(decembre(24), EtatDlc.PRESSE)))
        assertEquals(listOf(seul, autre), listOf(autre, seul).aDemander(maintenant, paris))
    }

    @Test
    fun un_produit_cher_se_demande_meme_s_il_se_garde() {
        val lignes = listOf(ligne(paquet(1, confiance = 0.5, demiVieJours = 90.0, cher = true)))
        assertEquals(lignes, lignes.aDemander(maintenant, paris))
        assertEquals(emptyList(), listOf(ligne(paquet(1, confiance = 0.5, demiVieJours = 90.0))).aDemander(maintenant, paris))
    }

    @Test
    fun une_ligne_demandee_attend_trois_jours() {
        fun demandee(jour: Int) = listOf(ligne(paquet(1, confiance = 0.2, questionLe = decembre(jour))))
        assertEquals(emptyList(), demandee(21).aDemander(maintenant, paris))
        assertEquals(1, demandee(20).aDemander(maintenant, paris).size)
        // Toutes ses pièces comptent : la dernière question fait foi.
        val boites = ligne(oeufs(1, 3.0, confiance = 0.2, questionLe = decembre(10)), oeufs(2, 6.0, confiance = 0.2, questionLe = decembre(22)))
        assertEquals(emptyList(), listOf(boites).aDemander(maintenant, paris))
    }

    @Test
    fun la_liste_du_jour_reste_la_meme_et_perd_ce_qui_change() {
        val hier = Instant.parse("2026-12-22T10:00:00Z")
        fun demandee(rang: Int, confiance: Double, confirmeLe: Instant = hier, questionLe: Int = 23) =
            ligne(paquet(rang, aliment("aliment $rang"), confiance = confiance, questionLe = decembre(questionLe), confirmeLe = confirmeLe))
        val lignes = listOf(
            demandee(1, 0.6),
            demandee(2, 0.3),
            // Confirmé à minuit passé, à Paris : ce produit a changé aujourd'hui.
            demandee(3, 0.1, confirmeLe = Instant.parse("2026-12-22T23:30:00Z")),
            demandee(4, 0.1, questionLe = 22),
        )
        assertEquals(listOf(uuid(2), uuid(1)), lignes.demandeesLe(aujourdhui, paris).rangs())
        // Une boîte de plus, et la question ne porte plus sur les mêmes pièces.
        val boites = ligne(oeufs(1, 3.0, questionLe = aujourdhui), oeufs(2, 6.0))
        assertEquals(emptyList(), listOf(boites).demandeesLe(aujourdhui, paris))
    }

    @Test
    fun chaque_question_dit_pourquoi() {
        fun raison(ligne: LigneDeStock) = ligne.raison(maintenant, paris)
        assertEquals(Raison.Achete(decembre(17)), raison(ligne(paquet(1, peremption = lue(decembre(20), EtatDlc.DOUTEUX)))))
        assertEquals(Raison.Achete(decembre(18)), raison(ligne(paquet(1, acheteLe = null, confirmeLe = Instant.parse("2026-12-17T23:30:00Z")))))
        assertEquals(Raison.Ouvert(decembre(19)), raison(ligne(paquet(1, ouvertLe = decembre(19), peremption = lue(decembre(24), EtatDlc.PRESSE)))))
        assertEquals(Raison.AFinirAujourdhui, raison(ligne(paquet(1, ouvertLe = decembre(19), peremption = estimee(aujourdhui, EtatDlc.PRESSE)))))
        assertEquals(Raison.Achete(decembre(17)), raison(ligne(paquet(1, peremption = estimee(aujourdhui, EtatDlc.DOUTEUX)))))
        val yaourts = ligne(oeufs(1, 2.0), oeufs(2, 4.0).let { it.copy(lot = it.lot.copy(confirmeLe = maintenant)) })
        val restait = raison(yaourts) as Raison.Restait
        assertEquals(6 to decembre(17), restait.nombre to restait.date)
    }
}
