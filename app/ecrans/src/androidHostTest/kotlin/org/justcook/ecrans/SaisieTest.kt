package org.justcook.ecrans

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Categorie
import org.justcook.domaine.Changement
import org.justcook.domaine.Confiance
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emballage
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.Geste
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.Origine
import org.justcook.domaine.Paquet
import org.justcook.domaine.Produit
import org.justcook.domaine.ProduitNomme
import org.justcook.domaine.Quantite
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.Source
import org.justcook.domaine.StockDuJour
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.justcook.domaine.vueDuStock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

/** Ce que fait chaque geste, sans écran ni base. */
class SaisieTest {
    private val maintenant = Instant.parse("2026-12-23T23:30:00Z")

    private fun aliment(nom: String) = Aliment(
        id = Uuid.generateV7(),
        versions = Versions(maintenant, maintenant),
        cle = null,
        noms = mapOf("fr" to nom),
        categorie = "laitage",
        rayon = "frais",
        dimension = Dimension.MASSE,
        conservation = mapOf(Emplacement.FRIGO to Conservation(30, 60)),
        origine = Origine.REFERENTIEL,
    )

    private val beurre = aliment("beurre")
    private val creme = aliment("crème")
    private val fromages = Categorie("fromage", mapOf("fr" to "fromage"), demiVieJours = 7.0, chere = true)

    private fun paquet(rang: Int): Paquet {
        val plein = Precise(250.0, UniteDeBase.GRAMME)
        val lot = Lot(
            id = Uuid.fromLongs(0, rang.toLong()),
            versions = Versions(maintenant, maintenant),
            alimentId = beurre.id,
            emplacement = Emplacement.FRIGO,
            forme = FormeDuLot.PRECIS,
            confirmeLe = maintenant,
            confirmePar = Source.SAISIE,
        )
        return Paquet(lot, beurre, range = plein, reste = plein, peremption = null, confiance = Confiance(1.0), demiVieJours = 7.0, cher = false)
    }

    /** Une réserve en mémoire, qui note ce qu'on lui demande d'écrire. */
    private inner class Memoire(var gardee: ListeARanger = ListeARanger()) : Reserve {
        val ecrits = mutableListOf<ListeARanger>()
        var rangements = 0
        val produits = mutableMapOf<String, Produit>()
        var regles = Reglages()

        val crees = mutableListOf<Aliment>()

        override fun aliments() = listOf(beurre, creme) + crees

        override fun categories() = listOf(fromages)

        override fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?) =
            aliment(nom).copy(categorie = categorie.cle, dimension = if (contenu == null) Dimension.PIECE else Dimension.MASSE).also { crees += it }

        override fun alimentARanger(id: Uuid) = aliments().firstOrNull { it.id == id }?.let { AlimentARanger(it, it.conservation) }

        override fun produitParCode(code: String) = produits[code]

        override fun reglages() = regles

        override fun regler(reglages: Reglages) {
            regles = reglages
        }

        /** Un beurre par rangement, moins ce qui en est noté. */
        override fun stock(langue: String): StockDuJour {
            val paquets = List(rangements) { rang -> paquet(rang) }.map { it.copy(reste = restes[it.lot.id] ?: it.reste, lot = it.lot.copy(emplacement = lieux[it.lot.id] ?: Emplacement.FRIGO)) }
            return StockDuJour(vue = paquets.filter { it.lot.id !in finis }.vueDuStock(langue))
        }

        val notees = mutableListOf<List<Ecriture>>()
        val annules = mutableListOf<Changement>()
        val dates = mutableListOf<LocalDate?>()
        val remplaces = mutableListOf<Pair<List<Uuid>, Uuid>>()
        private val restes = mutableMapOf<Uuid, Quantite>()
        private val finis = mutableSetOf<Uuid>()
        private val lieux = mutableMapOf<Uuid, Emplacement>()

        override fun noter(ecritures: List<Ecriture>): Defaire {
            notees += ecritures
            for ((lot, geste) in ecritures) {
                when (geste) {
                    is Geste.Ajuster -> restes[lot] = geste.quantite
                    is Geste.Consommer -> if (geste.quantite == null) finis += lot
                    Geste.Confirmer -> Unit
                }
            }
            return Defaire {
                for ((lot, _) in ecritures) {
                    restes -= lot
                    finis -= lot
                }
            }
        }

        override fun annuler(changement: Changement) {
            annules += changement
        }

        override fun deplacer(lots: List<Uuid>, vers: Emplacement): Defaire {
            for (lot in lots) lieux[lot] = vers
            return Defaire { for (lot in lots) lieux -= lot }
        }

        override fun dater(lots: List<Uuid>, date: LocalDate?): Defaire {
            dates += date
            return Defaire { dates.removeLast() }
        }

        override fun changerAliment(lots: List<Uuid>, alimentId: Uuid): Defaire {
            remplaces += lots to alimentId
            return Defaire { remplaces.removeLast() }
        }

        override fun listeEnCours() = gardee

        override fun garder(liste: ListeARanger) {
            gardee = liste
            ecrits += liste
        }

        override fun ranger(liste: ListeARanger): Rangee {
            rangements++
            gardee = liste.rangee()
            return object : Rangee {
                override val paquets = liste.pretes.size

                override fun annuler(): ListeARanger {
                    rangements--
                    return liste.also { gardee = it }
                }
            }
        }
    }

    /** Une base de produits qui note ce qu'on lui demande, et répond ce qu'on lui a dit. */
    private class Base : BaseDeProduits {
        val demandes = mutableListOf<String>()
        val reponses = mutableMapOf<String, ReponseSurUnProduit>()

        override suspend fun chercher(code: String, langue: String): ReponseSurUnProduit {
            demandes += code
            return reponses[code] ?: ReponseSurUnProduit.SansReponse
        }
    }

    /** L'heure du téléphone avance avec le temps de l'essai. */
    private fun TestScope.saisie(reserve: Reserve, base: BaseDeProduits = Base()): Saisie {
        val horloge = object : Clock {
            override fun now() = maintenant + currentTime.milliseconds
        }
        // Une recherche sans réponse recommence sans fin : l'essai ne l'attend pas.
        return Saisie({ reserve }, base, backgroundScope, StandardTestDispatcher(testScheduler), { "fr" }, horloge) { TimeZone.of("Europe/Paris") }
            .apply { demarrer() }
            .also { runCurrent() }
    }

    private fun TestScope.ajouter(saisie: Saisie, aliment: Aliment) {
        saisie.chercher()
        saisie.choisir(aliment)
        runCurrent()
    }

    @Test
    fun demarrer_reprend_la_liste_et_redemande_un_aliment_disparu() {
        runTest {
            val avant = Memoire()
            saisie(avant).let {
                ajouter(it, beurre)
                ajouter(it, creme)
            }
            val disparu = aliment("disparu")
            val liste = avant.gardee.corriger(avant.gardee.lignes.first().id) { it.copy(alimentId = disparu.id) }

            val reprise = saisie(Memoire(liste))

            assertEquals(listOf(null, beurre.id), reprise.liste.lignes.map { it.alimentId })
            assertEquals(1, reprise.paquetsPrets)
            assertEquals(Ecran.Accueil, reprise.ecran)
            assertTrue(reprise.ouverture != null)
        }
    }

    @Test
    fun revenir_ne_perd_rien() {
        runTest {
            val reserve = Memoire()
            val saisie = saisie(reserve)
            assertFalse(saisie.peutRevenir)

            // Rien dans la liste : ajouter cherche aussitôt, et revenir rend l'accueil.
            saisie.ajouter()
            assertEquals(Ecran.Recherche(), saisie.ecran)
            assertTrue(saisie.peutRevenir)
            saisie.revenir()
            assertEquals(Ecran.Accueil, saisie.ecran)

            ajouter(saisie, beurre)
            saisie.chercher()
            saisie.revenir()
            assertEquals(Ecran.Liste, saisie.ecran)
            saisie.revenir()
            assertEquals(Ecran.Accueil, saisie.ecran)
            assertEquals(1, saisie.liste.lignes.size)
            saisie.ajouter()
            assertEquals(Ecran.Liste, saisie.ecran)
        }
    }

    @Test
    fun chaque_correction_se_garde_dans_l_ordre_des_gestes() {
        runTest {
            val reserve = Memoire()
            val saisie = saisie(reserve)
            ajouter(saisie, beurre)
            val ligne = saisie.liste.lignes.single().id

            saisie.corriger(ligne) { it.compter(1) }
            saisie.corriger(ligne) { it.compter(1) }
            saisie.corriger(ligne) { it.compter(-1) }
            runCurrent()

            assertEquals(listOf(1, 2, 3, 2), reserve.ecrits.map { it.lignes.single().nombre })
            assertEquals(saisie.liste, reserve.gardee)
        }
    }

    @Test
    fun une_ligne_porte_le_jour_du_telephone() {
        runTest {
            val saisie = saisie(Memoire())

            ajouter(saisie, beurre)

            // 23 h 30 UTC, le 23, est déjà le 24 à Paris.
            assertEquals("2026-12-24", saisie.liste.lignes.single().acheteLe.toString())
        }
    }

    @Test
    fun deux_appuis_sur_ranger_ne_rangent_qu_une_fois() {
        runTest {
            val reserve = Memoire()
            val saisie = saisie(reserve)
            ajouter(saisie, beurre)

            saisie.ranger()
            saisie.ranger()
            runCurrent()

            assertEquals(1, reserve.rangements)
            assertEquals(1, saisie.stock.size)
            assertEquals(1, saisie.rangee?.paquets)
        }
    }

    @Test
    fun annuler_rend_la_liste_et_oublier_ne_touche_que_le_sien() {
        runTest {
            val saisie = saisie(Memoire())
            ajouter(saisie, beurre)
            val liste = saisie.liste
            saisie.ranger()
            runCurrent()
            val premiere = checkNotNull(saisie.rangee)

            saisie.annuler(premiere)
            runCurrent()
            assertEquals(liste, saisie.liste)
            assertEquals(Ecran.Liste, saisie.ecran)
            assertEquals(emptyList(), saisie.stock)

            saisie.ranger()
            runCurrent()
            val seconde = saisie.rangee
            saisie.oublier(premiere)
            assertEquals(seconde, saisie.rangee)
            saisie.oublier(checkNotNull(seconde))
            assertNull(saisie.rangee)
        }
    }

    @Test
    fun vider_et_retirer_effacent_aussi_ce_qui_est_garde() {
        runTest {
            val reserve = Memoire()
            val saisie = saisie(reserve)
            ajouter(saisie, beurre)
            ajouter(saisie, creme)

            saisie.retirer(saisie.liste.lignes.first().id)
            saisie.ouvrir(saisie.liste.lignes.single().id)
            runCurrent()
            assertEquals(beurre.id, reserve.gardee.lignes.single().alimentId)

            saisie.vider()
            runCurrent()
            assertEquals(ListeARanger(), reserve.gardee)
            assertEquals(Ecran.Accueil, saisie.ecran)
        }
    }

    @Test
    fun un_rangement_s_annule_pendant_dix_secondes_quel_que_soit_l_ecran() {
        runTest {
            val saisie = saisie(Memoire())
            ajouter(saisie, beurre)
            saisie.ranger()
            runCurrent()

            saisie.ajouter()
            advanceTimeBy(9_999)
            saisie.revenir()
            assertTrue(saisie.rangee != null)

            advanceTimeBy(2)
            assertNull(saisie.rangee)
        }
    }

    private val code = "3017620422003"
    private val autre = "96385074"

    private fun trouve(code: String, nom: String) =
        ReponseSurUnProduit.Trouve(Emballage(code, "Une marque", nom, off = FicheOpenFoodFacts(code, maintenant)), ProduitNomme(nom))

    private fun TestScope.lire(saisie: Saisie, vararg codes: String) {
        codes.forEach(saisie::lire)
        runCurrent()
    }

    private val Saisie.lignes get() = liste.lignes

    @Test
    fun un_produit_deja_range_entre_sans_reseau_avec_son_aliment() {
        runTest {
            val base = Base()
            val emballage = Emballage(code, "Une marque", "Plaquette")
            val reserve = Memoire().apply { produits[code] = emballage.enProduit(Uuid.generateV7(), beurre.versions, beurre.id) }
            val saisie = saisie(reserve, base)

            lire(saisie, code, code)

            assertEquals(beurre.id to emballage, saisie.lignes.single().let { it.alimentId to it.emballage })
            assertEquals(2, saisie.paquetsPrets)
            assertEquals(emptyList(), base.demandes)
        }
    }

    @Test
    fun un_code_faux_ne_compte_pas_et_un_code_du_magasin_ne_se_cherche_pas() {
        runTest {
            val base = Base()
            val saisie = saisie(Memoire(), base)

            lire(saisie, "3017620422004", "2123456012347", "2123456012347")

            assertEquals(listOf(null, null), saisie.lignes.map { it.emballage })
            assertEquals(listOf(null, null), saisie.lignes.map { saisie.attente(it) })
            assertEquals(emptyList(), base.demandes)
        }
    }

    @Test
    fun un_produit_neuf_prend_sa_fiche_et_son_aliment() {
        runTest {
            val base = Base().apply { reponses += mapOf(code to trouve(code, "Beurre"), autre to ReponseSurUnProduit.Inconnu) }
            val saisie = saisie(Memoire(), base)

            lire(saisie, code, autre)

            assertEquals(listOf(null, beurre.id), saisie.lignes.map { it.alimentId })
            assertEquals(listOf(null, "Beurre"), saisie.lignes.map { it.emballage?.libelle })
            assertEquals(1, saisie.paquetsPrets)
            assertEquals(listOf(code, autre), base.demandes)
            assertEquals(listOf(null, null), saisie.lignes.map { saisie.attente(it) })
        }
    }

    @Test
    fun sans_reseau_la_ligne_attend_se_complete_seule_et_garde_son_jour() {
        runTest {
            val base = Base()
            val reserve = Memoire()
            val saisie = saisie(reserve, base)
            saisie.lire(code)
            assertEquals(emptyList(), saisie.lignes)
            runCurrent()
            assertEquals(Attente.RESEAU, saisie.attente(saisie.lignes.single()))

            // Le lendemain, dans une app rouverte.
            advanceTimeBy(24.hours)
            assertTrue(reserve.gardee.lignes.single().aChercher)
            base.reponses[code] = trouve(code, "Beurre")
            advanceTimeBy(30.seconds)

            val ligne = saisie.lignes.single()
            assertEquals(beurre.id to "2026-12-24", ligne.alimentId to ligne.acheteLe.toString())
            assertEquals("2026-12-25", saisie.aujourdhui.toString())
            assertEquals(saisie.liste, reserve.gardee)
        }
    }

    @Test
    fun une_recherche_laissee_en_cours_reprend_a_l_ouverture() {
        runTest {
            val reserve = Memoire()
            lire(saisie(reserve), code)
            val base = Base().apply { reponses[code] = trouve(code, "Beurre") }

            val reprise = saisie(Memoire(reserve.gardee), base)

            assertEquals(beurre.id, reprise.lignes.single().alimentId)
            assertEquals(1, reprise.paquetsPrets)
        }
    }

    @Test
    fun une_fiche_sans_reponse_laisse_passer_les_autres() {
        runTest {
            val base = Base().apply { reponses[autre] = trouve(autre, "Crème") }
            val saisie = saisie(Memoire(), base)

            lire(saisie, code)
            advanceTimeBy(1.seconds)
            assertEquals(listOf(code), base.demandes)

            // Un produit de plus n'attend pas les trente secondes, et l'autre se retente aussitôt.
            lire(saisie, autre)
            assertEquals(listOf(code, autre, code), base.demandes)
            assertEquals(creme.id, saisie.lignes.first().alimentId)

            advanceTimeBy(29.seconds)
            assertEquals(3, base.demandes.size)
            advanceTimeBy(2.seconds)
            assertEquals(4, base.demandes.size)
        }
    }

    @Test
    fun un_aliment_donne_sans_attendre_reste_quand_la_fiche_arrive() {
        runTest {
            val base = Base()
            val saisie = saisie(Memoire(), base)
            lire(saisie, code)

            saisie.chercher(saisie.lignes.single().id)
            saisie.choisir(creme)
            runCurrent()
            assertEquals(1, saisie.paquetsPrets)
            base.reponses[code] = trouve(code, "Beurre")
            advanceTimeBy(31.seconds)

            assertEquals(creme.id to "Beurre", saisie.lignes.single().let { it.alimentId to it.emballage?.libelle })
        }
    }

    @Test
    fun coupee_la_base_ne_recoit_rien_et_reprend_quand_on_la_rend() {
        runTest {
            val base = Base().apply { reponses[code] = trouve(code, "Beurre") }
            val reserve = Memoire().apply { regles = Reglages(openFoodFacts = false) }
            val saisie = saisie(reserve, base)
            lire(saisie, code)
            advanceTimeBy(60.seconds)
            assertEquals(emptyList(), base.demandes)
            assertNull(saisie.attente(saisie.lignes.single()))

            saisie.ouvrirReglages()
            assertEquals(Ecran.Reglages, saisie.ecran)
            saisie.regler(Reglages(openFoodFacts = true))
            runCurrent()

            assertEquals(Reglages(openFoodFacts = true), reserve.regles)
            assertEquals(beurre.id, saisie.lignes.single().alimentId)
            saisie.revenir()
            assertEquals(Ecran.Accueil, saisie.ecran)
        }
    }

    @Test
    fun coupee_pendant_une_attente_la_base_ne_recoit_plus_rien() {
        runTest {
            val envoyes = mutableListOf<String>()
            val base = BaseDeProduits { code, _ ->
                delay(1.minutes)
                envoyes += code
                trouve(code, "Beurre")
            }
            val saisie = saisie(Memoire(), base)
            lire(saisie, code)
            advanceTimeBy(20.seconds)

            saisie.regler(Reglages(openFoodFacts = false))
            advanceTimeBy(5.minutes)
            assertEquals(emptyList<String>(), envoyes)

            // Rendue, la base reçoit la demande restée en attente, une seule fois.
            saisie.regler(Reglages(openFoodFacts = true))
            advanceTimeBy(5.minutes)
            assertEquals(listOf(code), envoyes)
            assertEquals(beurre.id, saisie.lignes.single().alimentId)
        }
    }

    @Test
    fun vider_la_liste_arrete_les_recherches() {
        runTest {
            val base = Base()
            val saisie = saisie(Memoire(), base)
            lire(saisie, code)

            saisie.vider()
            advanceTimeBy(5.minutes)

            assertEquals(listOf(code), base.demandes)
        }
    }

    @Test
    fun un_appui_tranche_entre_les_aliments_proposes() {
        runTest {
            val base = Base().apply {
                reponses[code] = ReponseSurUnProduit.Trouve(Emballage(code, libelle = "Tartine"), ProduitNomme(categories = listOf("Beurre", "Crème")))
            }
            val saisie = saisie(Memoire(), base)
            lire(saisie, code)
            val ligne = saisie.lignes.single()
            assertEquals(null to listOf(creme.id, beurre.id), ligne.alimentId to ligne.choix)
            assertEquals(0, saisie.paquetsPrets)

            saisie.trancher(ligne.id, creme)
            runCurrent()

            // Un second paquet ne redemande rien.
            lire(saisie, code)
            assertEquals(creme.id, saisie.lignes.single().alimentId)
            assertEquals(2, saisie.paquetsPrets)
        }
    }

    @Test
    fun un_aliment_absent_se_cree_en_disant_sa_famille() {
        runTest {
            val base = Base().apply {
                reponses[code] = ReponseSurUnProduit.Trouve(
                    Emballage(code, libelle = "Cheddar", conditionnement = Precise(200.0, UniteDeBase.GRAMME)),
                    ProduitNomme("Cheddar"),
                )
            }
            val reserve = Memoire()
            val saisie = saisie(reserve, base)
            lire(saisie, code)
            saisie.chercher(saisie.lignes.single().id)

            saisie.creer("cheddar")
            assertEquals(Ecran.Creation("cheddar", Ecran.Recherche(saisie.lignes.single().id, "cheddar")), saisie.ecran)
            saisie.revenir()
            assertEquals(Ecran.Recherche(saisie.lignes.single().id, "cheddar"), saisie.ecran)
            saisie.creer("cheddar")
            saisie.creerDans(saisie.categories.single())
            assertEquals(Ecran.Liste, saisie.ecran)
            runCurrent()

            val cheddar = reserve.crees.single()
            assertEquals("fromage" to Dimension.MASSE, cheddar.categorie to cheddar.dimension)
            assertEquals(cheddar.id, saisie.lignes.single().alimentId)
            assertEquals(1, saisie.paquetsPrets)
            assertTrue(cheddar in saisie.aliments)
        }
    }

    @Test
    fun un_aliment_se_cree_aussi_sans_code_barres() {
        runTest {
            val reserve = Memoire()
            val saisie = saisie(reserve)
            saisie.chercher()
            saisie.creer("panais")
            saisie.creerDans(fromages)
            runCurrent()

            assertEquals(reserve.crees.single().id, saisie.lignes.single().alimentId)
            assertNull(saisie.lignes.single().emballage)
        }
    }

    @Test
    fun une_fiche_arrivee_pendant_l_annulation_ne_se_perd_pas() {
        runTest {
            val base = Base()
            val reserve = Memoire()
            val saisie = saisie(reserve, base)
            ajouter(saisie, beurre)
            lire(saisie, code)
            saisie.ranger()
            runCurrent()
            val inconnue = saisie.lignes.single().id

            // Nommée pendant que l'annulation s'écrit.
            saisie.annuler(checkNotNull(saisie.rangee))
            saisie.corriger(inconnue) { it.copy(alimentId = creme.id) }
            runCurrent()

            assertEquals(setOf(beurre.id, creme.id), saisie.lignes.map { it.alimentId }.toSet())
            assertEquals(saisie.liste, reserve.gardee)
        }
    }

    @Test
    fun un_code_tenu_devant_la_camera_ne_compte_qu_une_fois() {
        runTest {
            val saisie = saisie(Memoire())
            saisie.scanner()
            assertEquals(Ecran.Liste, saisie.ecran)

            // Quatre images par seconde pendant deux secondes, une seule floue.
            val comptes = List(8) { rang ->
                advanceTimeBy(250.milliseconds)
                saisie.voir(if (rang == 4) emptySet() else setOf(code, "illisible"))
            }
            assertEquals(listOf(1, 0, 0, 0, 0, 0, 0, 0), comptes)

            // Un second paquet du même produit, une seconde après.
            advanceTimeBy(1.seconds)
            assertEquals(1, saisie.voir(setOf(code)))
            runCurrent()
            assertEquals(2, saisie.lignes.single().nombre)
        }
    }

    @Test
    fun une_lecture_ne_referme_pas_la_fiche_touchee_depuis_moins_de_trois_secondes() {
        runTest {
            val saisie = saisie(Memoire())
            lire(saisie, code)
            val premiere = saisie.lignes.single().id

            saisie.toucherLaFiche()
            advanceTimeBy(2_999.milliseconds)
            lire(saisie, autre)
            assertEquals(premiere, saisie.liste.ouverte)
            assertEquals(listOf(code, autre), saisie.lignes.map { it.emballage?.codeBarres })

            saisie.corriger(premiere) { it.compter(1) }
            advanceTimeBy(1.seconds)
            lire(saisie, "2123456012347")
            assertEquals(premiere, saisie.liste.ouverte)

            advanceTimeBy(2.seconds)
            lire(saisie, "4006381333931")
            assertEquals("4006381333931", saisie.lignes.first().emballage?.codeBarres)
            assertEquals(saisie.lignes.first().id, saisie.liste.ouverte)
        }
    }

    @Test
    fun sans_code_barres_se_referme_sur_la_camera() {
        runTest {
            val saisie = saisie(Memoire())
            saisie.scanner()
            saisie.chercher()
            saisie.creer("panais")
            saisie.revenir()
            saisie.revenir()

            assertEquals(Ecran.Liste, saisie.ecran)
        }
    }
}
