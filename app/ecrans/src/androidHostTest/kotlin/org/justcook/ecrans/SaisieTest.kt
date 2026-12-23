package org.justcook.ecrans

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Emplacement
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Origine
import org.justcook.domaine.Versions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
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

    /** Une réserve en mémoire, qui note ce qu'on lui demande d'écrire. */
    private inner class Memoire(var gardee: ListeARanger = ListeARanger()) : Reserve {
        val ecrits = mutableListOf<ListeARanger>()
        var rangements = 0

        override fun aliments() = listOf(beurre, creme)

        override fun alimentARanger(id: Uuid) = aliments().firstOrNull { it.id == id }?.let { AlimentARanger(it, it.conservation) }

        override fun stock() = List(rangements) { EnStock(beurre, Emplacement.FRIGO, 1) }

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

    private fun TestScope.saisie(reserve: Reserve): Saisie {
        val horloge = object : Clock {
            override fun now() = maintenant
        }
        return Saisie({ reserve }, this, StandardTestDispatcher(testScheduler), horloge) { TimeZone.of("Europe/Paris") }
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
}
