package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid

class EntitesTest {
    private val hier = Instant.parse("2026-12-21T18:00:00Z")
    private val creme = Aliment(
        id = Uuid.parse("00000000-0000-5000-8000-000000000001"),
        versions = Versions(hier, hier),
        cle = "creme-fraiche",
        noms = mapOf("fr" to "crème fraîche"),
        categorie = "cremerie",
        rayon = "frais",
        dimension = Dimension.VOLUME,
        mesures = MesuresDeLAliment(conditionnementType = Precise(200.0, UniteDeBase.MILLILITRE)),
        origine = Origine.REFERENTIEL,
    )
    private val grandPot = Produit(
        id = Uuid.parse("00000000-0000-7000-8000-000000000002"),
        versions = Versions(hier, hier),
        alimentId = creme.id,
        conditionnement = Precise(500.0, UniteDeBase.MILLILITRE),
    )

    private fun lot(forme: FormeDuLot) = Lot(
        id = Uuid.parse("00000000-0000-7000-8000-000000000003"),
        versions = Versions(hier, hier),
        alimentId = creme.id,
        emplacement = Emplacement.FRIGO,
        forme = forme,
        confirmeLe = hier,
        confirmePar = Source.SAISIE,
    )

    @Test
    fun un_lot_precis_se_compte_dans_l_unite_de_son_aliment() {
        assertEquals(
            ModeDuLot.Precis(UniteDeBase.MILLILITRE, Precise(200.0, UniteDeBase.MILLILITRE)),
            lot(FormeDuLot.PRECIS).mode(creme),
        )
    }

    @Test
    fun le_conditionnement_du_produit_passe_avant_celui_de_l_aliment() {
        assertEquals(ModeDuLot.EnNiveau(grandPot.conditionnement), lot(FormeDuLot.NIVEAU).mode(creme, grandPot))
        assertEquals(
            ModeDuLot.EnNiveau(creme.mesures.conditionnementType),
            lot(FormeDuLot.NIVEAU).mode(creme, grandPot.copy(conditionnement = null)),
        )
    }

    @Test
    fun chaque_dimension_a_son_unite_de_base() {
        assertEquals(UniteDeBase.entries, Dimension.entries.map { it.unite })
    }

    /** Elles s'écrivent dans la base de l'utilisateur : en changer une rendrait ses données illisibles. */
    @Test
    fun les_cles_sont_celles_du_modele_de_donnees() {
        assertEquals("masse volume piece", Dimension.entries.joinToString(" ") { it.cle })
        assertEquals("precis niveau", FormeDuLot.entries.joinToString(" ") { it.cle })
        assertEquals("reelle estimee", NatureDlc.entries.joinToString(" ") { it.cle })
        assertEquals("referentiel utilisateur", Origine.entries.joinToString(" ") { it.cle })
        assertEquals(
            "vegetarien vegan sans-gluten sans-lactose halal casher",
            Regime.entries.joinToString(" ") { it.cle },
        )
        assertEquals(
            "gluten crustaces oeufs poissons arachides soja lait fruits-a-coque celeri moutarde sesame sulfites " +
                "lupin mollusques",
            Allergene.entries.joinToString(" ") { it.cle },
        )
    }

    @Test
    fun un_aliment_sans_nom_francais_est_refuse() {
        assertFailsWith<IllegalArgumentException> { creme.copy(noms = mapOf("en" to "cream")) }
    }
}
