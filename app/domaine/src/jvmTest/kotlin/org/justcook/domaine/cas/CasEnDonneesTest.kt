package org.justcook.domaine.cas

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/** Le lanceur lui-même : il lit tout ou échoue, et ne donne pas pour juste une sortie fausse. */
class CasEnDonneesTest {
    private fun fichier(vararg cas: String) =
        """{"format": 1, "nom": "essai", "specification": "essai.md", "cas": [${cas.joinToString()}]}"""

    private fun cas(attendu: String) =
        """{"id": "un", "regle": "Un.", "heure": "2026-11-02T18:00:00Z", "entree": {"x": 1}, $attendu}"""

    private fun lire(attendu: String) = lireFichierDeCas("essai.cas.json", fichier(cas(attendu))).cas.single()

    private fun valeur(json: String) = Sortie.Valeur(Json.parseToJsonElement(json))

    @Test
    fun un_cas_se_lit_avec_son_heure_et_son_entree() {
        val lu = lire(""""attendu": 2""")
        assertEquals("un", lu.id)
        assertEquals(Instant.parse("2026-11-02T18:00:00Z"), lu.heure)
        assertEquals(Json.parseToJsonElement("""{"x": 1}""").jsonObject, lu.entree)
    }

    @Test
    fun un_cas_illisible_echoue_et_dit_lequel() {
        val sansSortie = """{"id": "deux", "regle": "Deux.", "heure": "2026-11-02T18:00:00Z", "entree": {}}"""
        val heureFausse = cas(""""attendu": 1""").replace("2026-11-02T18:00:00Z", "hier")
        for (faux in listOf(sansSortie, heureFausse, "3")) {
            val erreur = assertFailsWith<IllegalStateException> {
                lireFichierDeCas("essai.cas.json", fichier(cas(""""attendu": 1"""), faux))
            }
            assertContains(assertNotNull(erreur.message), "essai.cas.json : cas[1] ne se lit pas")
        }
    }

    @Test
    fun un_fichier_illisible_vide_ou_d_un_autre_format_echoue() {
        for (faux in listOf("{", fichier(), fichier(cas(""""attendu": 1""")).replace("\"format\": 1", "\"format\": 2"))) {
            assertFailsWith<Exception> { lireFichierDeCas("essai.cas.json", faux) }
        }
    }

    @Test
    fun un_dossier_se_lit_en_entier_et_son_absence_echoue() {
        val dossier = createTempDirectory("cas").toFile()
        try {
            File(dossier, "b.cas.json").writeText(fichier(cas(""""attendu": 1""")).replace("essai", "b"))
            File(dossier, "a.cas.json").writeText(fichier(cas(""""attendu": 1"""), cas(""""attendu": 2""")).replace("essai", "a"))
            File(dossier, "a.md").writeText("pas un fichier de cas")
            assertEquals(listOf("a" to 2, "b" to 1), lireFichiersDeCas(dossier).map { it.nom to it.cas.size })
        } finally {
            dossier.deleteRecursively()
        }
        assertFailsWith<IllegalStateException> { lireFichiersDeCas(dossier) }
    }

    @Test
    fun une_sortie_egale_est_juste() {
        val lu = lire(""""attendu": {"a": [1, "deux", null, true], "b": {"c": 2.50}}""")
        assertNull(lu.ecart(valeur("""{"b": {"c": 2.5}, "a": [1.0, "deux", null, true]}""")))
    }

    @Test
    fun une_sortie_differente_ne_l_est_pas() {
        val lu = lire(""""attendu": {"a": [1, "2"], "b": null}""")
        val fausses = listOf(
            """{"a": [1, "2"]}""",
            """{"a": [1, "2"], "b": null, "c": 0}""",
            """{"a": ["2", 1], "b": null}""",
            """{"a": [1], "b": null}""",
            """{"a": [1.001, "2"], "b": null}""",
            """{"a": [1, 2], "b": null}""",
            """{"a": [1, "2"], "b": false}""",
            """{"a": [1, "2"], "b": {}}""",
        )
        for (fausse in fausses) assertNotNull(lu.ecart(valeur(fausse)), fausse)
        assertContains(assertNotNull(lu.ecart(valeur(fausses[4]))), "sortie.a[0]")
        assertNotNull(lu.ecart(Sortie.Refus("refus")))
    }

    @Test
    fun un_nombre_est_juste_a_la_tolerance_pres() {
        val lu = lire(""""attendu": [0.3], "tolerance": 0.01""")
        assertNull(lu.ecart(valeur("[0.31]")))
        assertNull(lu.ecart(valeur("[0.29]")))
        assertNotNull(lu.ecart(valeur("[0.311]")))
    }

    @Test
    fun un_refus_n_est_juste_que_pour_ce_refus_precis() {
        val lu = lire(""""erreur": "unite-incompatible"""")
        assertNull(lu.ecart(Sortie.Refus("unite-incompatible")))
        assertNotNull(lu.ecart(Sortie.Refus("autre")))
        assertNotNull(lu.ecart(valeur("\"unite-incompatible\"")))
    }
}
