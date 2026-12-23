package org.justcook.connecteurs

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.justcook.domaine.ReponseSurUnProduit
import java.net.InetAddress
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Le vrai client HTTP, contre un faux Open Food Facts sur cette machine. */
class TelechargementTest {
    private val recues = mutableListOf<HttpExchange>()
    private val serveur = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    private val adresse get() = "http://${serveur.address.hostString}:${serveur.address.port}"

    private fun repondre(statut: Int, corps: String) {
        serveur.createContext("/") { echange ->
            recues += echange
            val octets = corps.encodeToByteArray()
            echange.sendResponseHeaders(statut, octets.size.toLong())
            echange.responseBody.use { it.write(octets) }
        }
        serveur.start()
    }

    @AfterTest
    fun fermer() = serveur.stop(0)

    @Test
    fun seul_le_code_sort_du_telephone_avec_le_nom_de_l_app() {
        repondre(200, """{"status": 1, "product": {"product_name_fr": "Crème fraîche"}}""")

        val reponse = runBlocking { OpenFoodFacts("0.1", ::telecharger, adresse).chercher("3017620422003", "fr") }

        assertEquals("Crème fraîche", assertIs<ReponseSurUnProduit.Trouve>(reponse).emballage.libelle)
        val recue = recues.single()
        assertEquals("GET", recue.requestMethod)
        assertEquals("/api/v2/product/3017620422003", recue.requestURI.path)
        assertEquals("JustCook/0.1 (https://github.com/theodubus/JustCook)", recue.requestHeaders.getFirst("User-Agent"))
        assertEquals(emptySet(), recue.requestHeaders.keys - setOf("Accept", "Accept-encoding", "Connection", "Host", "User-agent"))
        assertEquals(setOf("fields", "lc"), recue.requestURI.query.split("&").map { it.substringBefore("=") }.toSet())
    }

    @Test
    fun une_erreur_du_serveur_garde_son_statut_et_son_texte() {
        repondre(404, """{"status": 0}""")

        val page = runBlocking { telecharger("$adresse/absent", "essai") }

        assertEquals(404 to """{"status": 0}""", page?.let { it.statut to it.corps })
    }

    @Test
    fun un_serveur_injoignable_ne_rend_rien() {
        serveur.start()
        val ferme = adresse
        serveur.stop(0)

        assertNull(runBlocking { telecharger(ferme, "essai") })
    }
}
