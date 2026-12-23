package org.justcook.domaine

import kotlinx.datetime.LocalDate
import org.justcook.domaine.Quantite.Precise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ListeARangerTest {
    private val hier = Instant.parse("2026-12-22T18:00:00Z")
    private val aujourdhui = LocalDate(2026, 12, 23)
    private val gramme = UniteDeBase.GRAMME

    private fun id(rang: Int) = Uuid.parse("00000000-0000-7000-8000-" + rang.toString().padStart(12, '0'))

    private fun aliment(rang: Int, dimension: Dimension, mesures: MesuresDeLAliment = MesuresDeLAliment()) = Aliment(
        id = id(rang),
        versions = Versions(hier, hier),
        cle = null,
        noms = mapOf("fr" to "aliment $rang"),
        categorie = "laitage",
        rayon = "frais",
        dimension = dimension,
        mesures = mesures,
        origine = Origine.REFERENTIEL,
    )

    private val auFrigo = Emplacement.FRIGO to Conservation(30, 60)
    private val auCongelateur = Emplacement.CONGELATEUR to Conservation(180, 270)
    private val beurre = AlimentARanger(aliment(1, Dimension.MASSE), mapOf(auFrigo, auCongelateur))
    private val lait = AlimentARanger(
        aliment(2, Dimension.VOLUME, MesuresDeLAliment(densiteGParMl = 1.25)),
        mapOf(Emplacement.PLACARD to Conservation(60, 90)),
    )
    private val poireau = AlimentARanger(aliment(3, Dimension.PIECE), mapOf(auFrigo))

    private fun plaquette(rang: Int, code: String = "1", aliment: AlimentARanger? = beurre) = LigneARanger(
        id = id(rang),
        alimentId = aliment?.aliment?.id,
        emballage = Emballage(code, conditionnement = Precise(250.0, gramme)),
        acheteLe = aujourdhui,
    )

    private fun sansCode(rang: Int, aliment: AlimentARanger) =
        LigneARanger(id(rang), aliment.aliment.id, acheteLe = aujourdhui)

    private fun ListeARanger.enBref() = lignes.map { it.id to it.nombre }

    @Test
    fun le_dernier_produit_lu_s_ouvre_en_tete() {
        val liste = ListeARanger().lire(plaquette(10)).lire(plaquette(11, code = "2"))

        assertEquals(listOf(id(11) to 1, id(10) to 1), liste.enBref())
        assertEquals(id(11), liste.ouverte)
    }

    @Test
    fun un_produit_relu_ajoute_un_a_sa_ligne_et_revient_en_tete() {
        val liste = ListeARanger().lire(plaquette(10)).lire(plaquette(11, code = "2")).lire(plaquette(12))

        assertEquals(listOf(id(10) to 2, id(11) to 1), liste.enBref())
        assertEquals(id(10), liste.ouverte)
    }

    @Test
    fun un_produit_relu_garde_ce_qui_a_ete_corrige() {
        val liste = ListeARanger().lire(plaquette(10))
            .corriger(id(10)) { it.copy(alimentId = lait.aliment.id, emplacementCorrige = Emplacement.PLACARD) }
            .lire(plaquette(11))

        assertEquals(lait.aliment.id, liste.lignes.single().alimentId)
        assertEquals(Emplacement.PLACARD, liste.lignes.single().emplacementCorrige)
    }

    @Test
    fun un_produit_relu_ouvre_une_ligne_neuve_si_la_date_a_ete_changee() {
        val liste = ListeARanger().lire(plaquette(10))
            .corriger(id(10)) { it.copy(dateCorrigee = LocalDate(2027, 1, 5)) }
            .lire(plaquette(11)).lire(plaquette(12))

        assertEquals(listOf(id(11) to 2, id(10) to 1), liste.enBref())
    }

    @Test
    fun une_lecture_ne_referme_pas_la_fiche_qu_on_touche() {
        val liste = ListeARanger().lire(plaquette(10)).lire(plaquette(11, code = "2"))

        val autre = liste.lire(plaquette(12, code = "3"), garderLaFiche = true)
        assertEquals(listOf(id(11) to 1, id(12) to 1, id(10) to 1), autre.enBref())
        assertEquals(id(11), autre.ouverte)

        val ancien = liste.lire(plaquette(12), garderLaFiche = true)
        assertEquals(listOf(id(11) to 1, id(10) to 2), ancien.enBref())

        val meme = liste.ouvrir(id(10)).lire(plaquette(12), garderLaFiche = true)
        assertEquals(listOf(id(11) to 1, id(10) to 2), meme.enBref())
        assertEquals(id(10), meme.ouverte)

        assertEquals(id(12), ListeARanger().lire(plaquette(12), garderLaFiche = true).ouverte)
    }

    @Test
    fun sans_code_barres_les_lignes_se_reunissent_par_leur_aliment() {
        val liste = ListeARanger().lire(sansCode(10, poireau)).lire(sansCode(11, lait)).lire(sansCode(12, poireau))
            .lire(plaquette(13, aliment = poireau))

        assertEquals(listOf(id(13) to 1, id(10) to 2, id(11) to 1), liste.enBref())
    }

    @Test
    fun a_un_moins_ne_fait_rien() {
        val ligne = plaquette(10)

        assertEquals(1, ligne.compter(-1).nombre)
        assertEquals(1, ligne.compter(1).compter(-1).nombre)
        assertFailsWith<IllegalArgumentException> { ligne.copy(nombre = 0) }
    }

    @Test
    fun retirer_ote_la_ligne_et_ne_referme_que_la_sienne() {
        val liste = ListeARanger().lire(plaquette(10)).lire(plaquette(11, code = "2"))

        assertEquals(ListeARanger(liste.lignes.take(1), ouverte = id(11)), liste.retirer(id(10)))
        assertEquals(ListeARanger(liste.lignes.drop(1), ouverte = null), liste.retirer(id(11)))
    }

    @Test
    fun une_ligne_sans_aliment_reste_quand_les_autres_se_rangent() {
        val inconnue = plaquette(11, code = "2", aliment = null)
        val liste = ListeARanger().lire(plaquette(10)).lire(inconnue)

        assertEquals(listOf(plaquette(10)), liste.pretes)
        assertEquals(ListeARanger(listOf(inconnue)), liste.rangee())
    }

    @Test
    fun une_ligne_range_un_paquet_par_produit() {
        val dlc = Dlc(LocalDate(2027, 1, 22), NatureDlc.ESTIMEE)

        assertEquals(
            Rangement(Emplacement.FRIGO, Precise(250.0, gramme), paquets = 3, dlc),
            plaquette(10).compter(2).rangement(beurre),
        )
    }

    @Test
    fun la_date_suit_l_emplacement_tant_qu_elle_n_est_pas_changee() {
        val congelee = plaquette(10).copy(emplacementCorrige = Emplacement.CONGELATEUR)
        val changee = congelee.copy(dateCorrigee = LocalDate(2026, 12, 1))

        assertEquals(Dlc(LocalDate(2027, 6, 21), NatureDlc.ESTIMEE), congelee.rangement(beurre).dlc)
        assertEquals(Dlc(LocalDate(2026, 12, 1), NatureDlc.REELLE), changee.rangement(beurre).dlc)
        assertEquals(congelee.rangement(beurre), changee.copy(dateCorrigee = null).rangement(beurre))
        assertEquals(null, plaquette(10).copy(emplacementCorrige = Emplacement.PLACARD).rangement(beurre).dlc)
    }

    @Test
    fun changer_l_aliment_propose_de_nouveau_ce_qui_n_a_pas_ete_corrige() {
        val ligne = plaquette(10)

        assertEquals(
            Rangement(Emplacement.PLACARD, Precise(200.0, UniteDeBase.MILLILITRE), 1, Dlc(LocalDate(2027, 2, 21), NatureDlc.ESTIMEE)),
            ligne.rangement(lait),
        )
        assertEquals(Emplacement.FRIGO, ligne.copy(emplacementCorrige = Emplacement.FRIGO).rangement(lait).emplacement)
        assertEquals(
            Precise(400.0, UniteDeBase.MILLILITRE),
            ligne.copy(contenuCorrige = Precise(500.0, gramme)).rangement(lait).quantite,
        )
        assertEquals(Emplacement.CONGELATEUR, ligne.rangement(beurre.copy(dernierEmplacement = Emplacement.CONGELATEUR)).emplacement)
    }

    @Test
    fun sans_code_barres_des_pieces_font_un_seul_lot() {
        val trois = sansCode(10, poireau).compter(2)

        assertEquals(Precise(3.0, UniteDeBase.PIECE) to 1, trois.rangement(poireau).let { it.quantite to it.paquets })
        assertEquals(Quantite.EnNiveau(Niveau.PLEIN) to 3, trois.rangement(beurre).let { it.quantite to it.paquets })
        assertEquals(
            Precise(6.0, UniteDeBase.PIECE) to 3,
            trois.copy(contenuCorrige = Precise(6.0, UniteDeBase.PIECE)).rangement(poireau).let { it.quantite to it.paquets },
        )
        // Une boîte scannée se compte en boîtes, même si son contenu manque.
        val boites = plaquette(11, aliment = poireau).copy(emballage = Emballage("1")).compter(1)
        assertEquals(Quantite.EnNiveau(Niveau.PLEIN) to 2, boites.rangement(poireau).let { it.quantite to it.paquets })
    }

    @Test
    fun la_source_dit_si_un_code_barres_a_ete_lu() {
        assertEquals(Source.CODE_BARRES, plaquette(10).source)
        assertEquals(Source.SAISIE, sansCode(11, poireau).source)
    }

    @Test
    fun le_produit_garde_tout_ce_que_dit_son_emballage() {
        val versions = Versions(hier, hier)
        val fiche = FicheOpenFoodFacts("3017620422003", hier)
        val emballage = Emballage("3017620422003", "Une marque", "Beurre de baratte", Precise(250.0, gramme), 2, fiche)

        assertEquals(
            Produit(
                id = id(20),
                versions = versions,
                alimentId = beurre.aliment.id,
                codeBarres = "3017620422003",
                marque = "Une marque",
                libelle = "Beurre de baratte",
                conditionnement = Precise(250.0, gramme),
                unitesParPaquet = 2,
                off = fiche,
            ),
            emballage.enProduit(id(20), versions, beurre.aliment.id),
        )
        assertEquals("Une marque" to "Beurre de baratte", emballage.marque to emballage.libelle)
        assertEquals(2 to fiche, emballage.unitesParPaquet to emballage.off)
    }
}
