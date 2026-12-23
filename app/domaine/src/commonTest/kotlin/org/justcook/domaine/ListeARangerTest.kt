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
    fun deux_codes_propres_au_magasin_font_deux_lignes_a_nommer() {
        fun pesee(rang: Int) = LigneARanger(id(rang), alimentId = null, acheteLe = aujourdhui)

        assertEquals(listOf(id(11) to 1, id(10) to 1), ListeARanger().lire(pesee(10)).lire(pesee(11)).enBref())
    }

    private fun neuve(rang: Int, code: String) =
        LigneARanger(id(rang), alimentId = null, emballage = Emballage(code), acheteLe = aujourdhui, aChercher = true)

    private val fiche = ReponseSurUnProduit.Trouve(
        Emballage("1", "Une marque", "Beurre de baratte", Precise(250.0, gramme), off = FicheOpenFoodFacts("1", hier)),
        ProduitNomme("Beurre de baratte"),
    )

    @Test
    fun les_codes_se_cherchent_une_fois_chacun_le_plus_ancien_d_abord() {
        val datee = neuve(12, "2").copy(dateCorrigee = aujourdhui)
        val liste = ListeARanger(listOf(neuve(13, "3"), neuve(14, "2"), plaquette(15, "4"), datee, neuve(11, "1")))

        assertEquals(listOf("1", "2", "3"), liste.codesAChercher)
        assertEquals(listOf("1", "3"), liste.sansFiche("2").codesAChercher)
        assertEquals(liste.lignes.map { it.id }, liste.sansFiche("2").lignes.map { it.id })
    }

    @Test
    fun une_fiche_trouvee_complete_ses_lignes_et_elles_seules() {
        val datee = neuve(12, "1").copy(dateCorrigee = aujourdhui)
        val liste = ListeARanger(listOf(neuve(11, "1"), datee, neuve(13, "2")))

        val certaine = liste.completer(fiche, AlimentsProposes(listOf(beurre.aliment.id), certain = true))
        assertEquals(listOf(beurre.aliment.id, beurre.aliment.id, null), certaine.lignes.map { it.alimentId })
        assertEquals(listOf(fiche.emballage, fiche.emballage, Emballage("2")), certaine.lignes.map { it.emballage })
        assertEquals(listOf("2"), certaine.codesAChercher)
        assertEquals(aujourdhui, certaine.lignes[1].dateCorrigee)

        val choix = listOf(beurre.aliment.id, lait.aliment.id)
        val hesitante = liste.completer(fiche, AlimentsProposes(choix, certain = false)).lignes.first()
        assertEquals(null to choix, hesitante.alimentId to hesitante.choix)
        assertEquals("Beurre de baratte", fiche.noms.nom)
    }

    @Test
    fun une_fiche_trouvee_ne_change_pas_l_aliment_donne_par_l_utilisateur() {
        val nommee = ListeARanger(listOf(neuve(11, "1").copy(alimentId = lait.aliment.id)))
        val proposes = AlimentsProposes(listOf(beurre.aliment.id), certain = true)

        val completee = nommee.completer(fiche, proposes)
        assertEquals(lait.aliment.id to fiche.emballage, completee.lignes.single().let { it.alimentId to it.emballage })

        // Une réponse arrivée deux fois, ou après une autre, ne change plus rien.
        assertEquals(completee, completee.completer(fiche.copy(emballage = Emballage("1")), proposes))
    }

    @Test
    fun un_paquet_de_plus_prend_le_nom_que_la_liste_connait_deja() {
        val nommee = plaquette(10).copy(dateCorrigee = LocalDate(2027, 1, 5), choix = listOf(lait.aliment.id))

        val seconde = ListeARanger(listOf(nommee)).lire(neuve(11, "1")).lignes.first()
        assertEquals(plaquette(11).copy(choix = listOf(lait.aliment.id)), seconde)
    }

    @Test
    fun nommer_une_ligne_nomme_celles_du_meme_code_qui_attendent() {
        val pesee = LigneARanger(id(14), alimentId = null, acheteLe = aujourdhui)
        val liste = ListeARanger(listOf(neuve(11, "1"), neuve(12, "1"), plaquette(13, "1"), neuve(15, "2"), pesee, pesee.copy(id = id(16))))

        fun nommes(id: Int) = liste.nommer(id(id), lait.aliment.id).lignes.map { it.alimentId }
        val (l, b) = lait.aliment.id to beurre.aliment.id
        assertEquals(listOf(l, l, b, null, null, null), nommes(11))
        assertEquals(listOf(l, l, l, null, null, null), nommes(13))
        assertEquals(listOf(null, null, b, null, l, null), nommes(14))
        assertEquals(liste, liste.nommer(id(99), lait.aliment.id))
    }

    @Test
    fun annuler_garde_le_nom_donne_entre_temps_et_ne_rend_pas_une_ligne_retiree() {
        val rangee = plaquette(10)
        val avant = ListeARanger(listOf(neuve(11, "1"), rangee, neuve(12, "2")), ouverte = id(10))
        val depuis = avant.rangee().nommer(id(11), lait.aliment.id).retirer(id(12)).lire(neuve(13, "3"))

        val rendue = depuis.reprendre(avant)

        assertEquals(listOf(neuve(13, "3"), neuve(11, "1").copy(alimentId = lait.aliment.id), rangee), rendue.lignes)
        assertEquals(id(10), rendue.ouverte)
    }

    @Test
    fun un_produit_range_rend_son_emballage() {
        val versions = Versions(hier, hier)

        assertEquals(fiche.emballage, fiche.emballage.enProduit(id(20), versions, beurre.aliment.id).emballage())
        assertEquals(null, Produit(id(21), versions, beurre.aliment.id).emballage())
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
