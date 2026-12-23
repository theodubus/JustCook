package org.justcook.domaine

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Ce que les cas en données de docs/specs/dlc.cas.json ne disent pas. */
class PeremptionTest {
    private val paris = TimeZoneContext.System.get("Europe/Paris")
    private val le10 = Instant.parse("2026-11-10T10:00:00Z")
    private val creeLe = Instant.parse("2026-11-09T08:00:00Z")
    private val troisACinqJours = Resultat.Valeur(Conservation(3, 5, 2))

    /** Un lot sans date d'achat. */
    private val lot = Lot(
        id = Uuid.NIL,
        versions = Versions(creeLe, creeLe),
        alimentId = Uuid.NIL,
        emplacement = Emplacement.FRIGO,
        forme = FormeDuLot.NIVEAU,
        confirmeLe = creeLe,
        confirmePar = Source.TICKET,
    )

    private fun ajout(id: String, le: String) = Mouvement.Ajout(id, Instant.parse(le), Quantite.EnNiveau(Niveau.PLEIN))

    private fun Lot.dateEstimee(vararg journal: Mouvement, heure: Instant = le10): LocalDate {
        val rendue = peremption(setOf(*journal), troisACinqJours, heure, paris) as Resultat.Valeur
        assertEquals(NatureDlc.ESTIMEE, rendue.valeur.dlc.nature)
        return rendue.valeur.dlc.date
    }

    @Test
    fun sans_date_d_achat_le_premier_ajout_la_donne_dans_le_fuseau() {
        val premier = ajout("b", "2026-11-05T23:30:00Z") // le 6 à Paris
        val second = ajout("a", "2026-11-08T10:00:00Z")
        val constat = Mouvement.Ajustement("c", Instant.parse("2026-11-01T10:00:00Z"), Quantite.EnNiveau(Niveau.PLEIN))

        assertEquals(LocalDate(2026, 11, 9), lot.dateEstimee(second, premier, constat))
        assertEquals(LocalDate(2026, 11, 4), lot.copy(acheteLe = LocalDate(2026, 11, 1)).dateEstimee(second, premier))
    }

    @Test
    fun un_ajout_annule_ou_a_venir_ne_date_pas_le_lot() {
        val annule = ajout("a", "2026-11-02T10:00:00Z")
        val annulation = Mouvement.Annulation("b", Instant.parse("2026-11-02T11:00:00Z"), annuleId = "a")
        val compte = ajout("c", "2026-11-07T10:00:00Z")

        assertEquals(LocalDate(2026, 11, 10), lot.dateEstimee(annule, annulation, compte))
        // Le 6, ni l'un ni l'autre ne compte : reste la création du lot.
        val le6 = Instant.parse("2026-11-06T10:00:00Z")
        assertEquals(LocalDate(2026, 11, 12), lot.dateEstimee(annule, annulation, compte, heure = le6))
    }

    @Test
    fun une_date_estimee_que_le_lot_garde_se_recalcule() {
        val garde = lot.copy(acheteLe = LocalDate(2026, 11, 8), dlc = Dlc(LocalDate(2027, 1, 1), NatureDlc.ESTIMEE))
        val refus = Resultat.Refuse(Refus.CONSERVATION_INCONNUE)

        assertEquals(LocalDate(2026, 11, 11), garde.dateEstimee())
        assertEquals(refus, garde.peremption(emptySet(), refus, le10, paris))
    }

    @Test
    fun le_jour_ou_l_ouverture_rejoint_le_doute_ne_change_rien() {
        val lue = Dlc(LocalDate(2026, 11, 12), NatureDlc.REELLE)
        val ouvert = lot.copy(dlc = lue, ouvertLe = LocalDate(2026, 11, 10))

        assertEquals(
            Resultat.Valeur(Peremption(lue, EtatDlc.PRESSE)),
            ouvert.peremption(emptySet(), troisACinqJours, le10, paris),
        )
    }

    @Test
    fun congele_ou_decongele_le_lot_se_garde_a_compter_de_ce_jour() {
        val sorti = lot.copy(acheteLe = LocalDate(2026, 10, 1), gardeDepuis = LocalDate(2026, 11, 9))
        assertEquals(LocalDate(2026, 11, 12), sorti.dateEstimee())
    }
}
