package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ConservationTest {
    private val hier = Instant.parse("2026-12-21T18:00:00Z")
    private val auPlacard = Conservation(730, 1825, 3)
    private val auFrigo = Conservation(90, 180, 3)

    private fun aliment(origine: Origine, vararg durees: Pair<Emplacement, Conservation>) = Aliment(
        id = Uuid.parse("00000000-0000-5000-8000-000000000001"),
        versions = Versions(hier, hier),
        cle = null,
        noms = mapOf("fr" to "un aliment"),
        categorie = "conserve",
        rayon = "epicerie-salee",
        dimension = Dimension.MASSE,
        conservation = mapOf(*durees),
        origine = origine,
    )

    private val typeDeLaCategorie = aliment(Origine.REFERENTIEL, Emplacement.PLACARD to auPlacard)
    private val inconnue = Resultat.Refuse(Refus.CONSERVATION_INCONNUE)

    @Test
    fun un_aliment_du_referentiel_n_a_que_ses_propres_durees() {
        val anchois = aliment(Origine.REFERENTIEL, Emplacement.FRIGO to auFrigo)

        assertEquals(Resultat.Valeur(auFrigo), anchois.conservationA(Emplacement.FRIGO, typeDeLaCategorie))
        assertEquals(inconnue, anchois.conservationA(Emplacement.PLACARD, typeDeLaCategorie))
        assertEquals(inconnue, aliment(Origine.REFERENTIEL).conservationA(Emplacement.PLACARD, typeDeLaCategorie))
    }

    @Test
    fun un_aliment_de_l_utilisateur_sans_duree_prend_celles_de_sa_categorie() {
        val sauce = aliment(Origine.UTILISATEUR)

        assertEquals(Resultat.Valeur(auPlacard), sauce.conservationA(Emplacement.PLACARD, typeDeLaCategorie))
        assertEquals(inconnue, sauce.conservationA(Emplacement.CONGELATEUR, typeDeLaCategorie))
        assertEquals(inconnue, sauce.conservationA(Emplacement.PLACARD, alimentType = null))
    }

    @Test
    fun une_duree_donnee_par_l_utilisateur_ecarte_toutes_celles_de_la_categorie() {
        val sauce = aliment(Origine.UTILISATEUR, Emplacement.FRIGO to auFrigo)

        assertEquals(Resultat.Valeur(auFrigo), sauce.conservationA(Emplacement.FRIGO, typeDeLaCategorie))
        assertEquals(inconnue, sauce.conservationA(Emplacement.PLACARD, typeDeLaCategorie))
    }
}
