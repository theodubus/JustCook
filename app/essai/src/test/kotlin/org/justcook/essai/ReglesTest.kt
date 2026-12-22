package org.justcook.essai

import com.sun.net.httpserver.HttpServer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
class ReglesTest {
    @Test
    fun une_reponse_se_lit_meme_coupee() {
        val texte = listOf("LIDL", "LAIT 1/2 ECR 1L 1,25")
        assertEquals(listOf(Ligne("lait demi-écrémé", "LAIT 1/2 ECR 1L 1,25")), Consigne.TEXTE.lire("2;lait demi-écrémé\n3", texte))
        assertEquals(listOf(Ligne("lait", "2 × 1l"), Ligne("banane")), Consigne.PHOTO.lire("lait;2;1l\nbanane;?;?\nbeur"))
        assertEquals(
            listOf(Ligne("lait"), Ligne("(non reconnu)")),
            Consigne.JSON.lire("""```json {"lignes": [{"aliment": "lait", "nombre": 1}, {"aliment": null}, {"alim"""),
        )
        assertEquals(emptyList<Ligne>(), Consigne.TEXTE.lire("Veuillez fournir les lignes ; merci"))
    }

    @Test
    fun le_prix_rejoint_son_libelle_meme_sur_une_photo_penchee() {
        // Trois lignes espacées de 40, penchées de 5 degrés.
        val penche = Math.toRadians(5.0)
        fun pose(texte: String, x: Double, y: Double) = Morceau(
            texte,
            (x * Math.cos(penche) - y * Math.sin(penche)).toFloat(),
            (x * Math.sin(penche) + y * Math.cos(penche)).toFloat(), 26f, 5f,
        )
        val morceaux = listOf(pose("LAIT", 100.0, 40.0), pose("BEURRE", 110.0, 80.0), pose("TOTAL", 90.0, 120.0), pose("1,25", 600.0, 40.0), pose("2,89", 600.0, 80.0), pose("4,14", 600.0, 120.0))
        assertEquals(listOf("LAIT 1,25", "BEURRE 2,89", "TOTAL 4,14"), enLignes(morceaux))
        assertEquals("1 LAIT 1,25\n2 BEURRE 2,89", numeroter(enLignes(morceaux).take(2)))
    }

    @Test
    fun les_lignes_de_detail_ne_vont_pas_au_modele() {
        val lignes = listOf("COURGETTES 1,53", "0,614 kg x 2,49 EUR/kg", "2 x 0,55", "3X93G THON", "6 OEUFS", "4 x 1,25 5,00")
        assertEquals(listOf("COURGETTES 1,53", "3X93G THON", "6 OEUFS"), sansDetails(lignes))
    }

    @Test
    fun le_releve_ne_porte_que_des_durees_et_des_decomptes() {
        val releve = Releve(
            listOf(Chargement(Reglage.GPU, 37.0, 1789)),
            listOf(
                Mesure(1, Cle.OCR, 0.42),
                Mesure(1, Cle.TICKET_TEXTE, 9.25, 3.0, 73, lignes = 11, fausses = 2, oubliees = 1, jugee = true, moteur = Reglage.GPU),
                Mesure(1, Cle.TICKET_PHOTO, 15.0, lignes = 12, moteur = Reglage.GPU),
                Mesure(2, Cle.VOIX_TELEPHONE, 0.6, jugee = true),
            ),
        )
        assertEquals(
            """
            Relevé JustCook essai 1 — un téléphone
            modèle : GPU, chargé en 37,0 s, mémoire 1789 Mo
            essai 1
            - lecture du texte : 0,4 s
            - ticket, texte d'abord : 9,3 s, première ligne 3,0 s, 73 jetons, GPU, 11 aliments dont 2 faux, 1 oubliés
            - ticket, photo : 15,0 s, GPU, 12 aliments, non jugé
            essai 2
            - phrase, téléphone : 0,6 s, juste
            """.trimIndent(),
            releve.texte("un téléphone"),
        )
        assertEquals(releve, Releve.deJson(releve.enJson()))
        // Aucun champ d'une mesure ne peut recevoir un texte lu.
        assertFalse(Mesure::class.java.declaredFields.any { it.type == String::class.java || Collection::class.java.isAssignableFrom(it.type) })
    }

    @Test
    fun le_son_est_un_wav_entoure_de_silence() {
        val wav = enWav(byteArrayOf(1, 2, 3, 4))
        assertEquals(44 + 16_000 + 4 + 16_000, wav.size)
        assertEquals("RIFF", String(wav, 0, 4))
        assertArrayEquals(byteArrayOf(0, 1, 2, 3, 4, 0), wav.copyOfRange(44 + 15_999, 44 + 16_005))
    }

    @Test
    fun un_telechargement_coupe_reprend_ou_il_en_etait() {
        val contenu = ByteArray(300_000) { (it % 251).toByte() }
        val demandes = mutableListOf<String?>()
        val serveur = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        serveur.createContext("/m") { e ->
            val plage = e.requestHeaders.getFirst("Range").also { demandes += it }
            val debut = plage?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
            e.sendResponseHeaders(if (plage == null) 200 else 206, (contenu.size - debut).toLong())
            e.responseBody.use { it.write(contenu, debut, contenu.size - debut) }
        }
        serveur.start()
        try {
            val somme = MessageDigest.getInstance("SHA-256").digest(contenu).joinToString("") { "%02x".format(it) }
            val fichier = Fichier("http://127.0.0.1:${serveur.address.port}/m", contenu.size.toLong(), somme)
            val cible = File.createTempFile("modele", "").also { it.delete() }
            File(cible.path + ".partiel").writeBytes(contenu.copyOf(100_000))
            telecharger(fichier, cible) {}
            assertEquals(listOf<String?>("bytes=100000-"), demandes)
            assertArrayEquals(contenu, cible.readBytes())
            telecharger(fichier, cible) {}
            assertEquals("un fichier complet ne se redemande pas", 1, demandes.size)
            val abime = File.createTempFile("modele", "").also { it.delete() }
            assertThrows(IOException::class.java) { telecharger(fichier.copy(sha256 = "00"), abime) {} }
            assertFalse(abime.exists())
            assertTrue("le fichier abîmé est retiré", !File(abime.path + ".partiel").exists())
        } finally {
            serveur.stop(0)
        }
    }
}
