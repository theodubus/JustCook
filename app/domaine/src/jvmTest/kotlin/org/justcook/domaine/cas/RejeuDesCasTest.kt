package org.justcook.domaine.cas

import org.junit.jupiter.api.Assumptions
import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Les règles écrites, chacune sous le nom de son fichier de cas. */
private val reglesEcrites: Map<String, Regle> = mapOf(
    "aliment-propose" to alimentPropose,
    "confiance" to confiance,
    "contenu-lu" to contenuLu,
    "conversions" to conversions,
    "dlc" to dlc,
    "ligne-proposee" to ligneProposee,
    "questions-du-jour" to questionsDuJour,
    "stock-journal" to stockJournal,
)

/**
 * Les règles spécifiées mais pas encore écrites, avec leur besoin au backlog.
 * Une règle écrite passe de cette liste à la précédente.
 */
private val reglesAEcrire: Map<String, String> = mapOf(
    "deplacement" to "B-0036",
    "ordre-des-sorties" to "B-0036",
    "portions-lues" to "B-0036",
    "reponse-probable" to "B-0036",
    "reste-affiche" to "B-0036",
    "sortie-proposee" to "B-0036",
    "vue-du-stock" to "B-0036",
)

/** Le domaine rejoue tous les cas en données (ADR-0003). */
class RejeuDesCasTest {
    private val fichiers = lireFichiersDeCas(File(System.getProperty("justcook.cas")))

    @Test
    fun chaque_fichier_de_cas_a_sa_regle_ecrite_ou_a_ecrire() {
        assertEquals(fichiers.map { it.nom }.toSet(), reglesEcrites.keys + reglesAEcrire.keys)
        assertEquals(emptySet(), reglesEcrites.keys intersect reglesAEcrire.keys)
    }

    @Test
    fun aucun_cas_ne_manque() {
        // Un cas ne se retire pas sans l'accord de Théo : leur nombre ne baisse pas.
        assertTrue(fichiers.sumOf { it.cas.size } >= 111, fichiers.joinToString { "${it.nom} : ${it.cas.size}" })
    }

    /** Un test par cas. Une règle pas encore écrite interrompt le sien : il est compté à part, jamais juste. */
    @TestFactory
    fun rejouer(): List<DynamicContainer> = fichiers.map { fichier ->
        val regle = reglesEcrites[fichier.nom]
        DynamicContainer.dynamicContainer(
            fichier.nom,
            fichier.cas.map { cas ->
                DynamicTest.dynamicTest("${fichier.nom} / ${cas.id}") {
                    if (regle == null) Assumptions.abort<Unit>("règle pas encore écrite (${reglesAEcrire[fichier.nom]})")
                    assertNull(cas.ecart(regle!!(cas.entree, cas.heure)))
                }
            },
        )
    }
}
