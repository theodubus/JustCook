package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RechercheTest {
    private val hier = Instant.parse("2026-12-22T18:00:00Z")

    private fun aliment(nom: String, vararg synonymes: String, anglais: String? = null) = Aliment(
        id = Uuid.NIL,
        versions = Versions(hier, hier),
        cle = null,
        noms = listOfNotNull("fr" to nom, anglais?.let { "en" to it }).toMap(),
        synonymes = mapOf("fr" to synonymes.toList()),
        categorie = "laitage",
        rayon = "frais",
        dimension = Dimension.MASSE,
        origine = Origine.REFERENTIEL,
    )

    private val aliments = listOf(
        aliment("huile d'olive"),
        aliment("œuf"),
        aliment("olive"),
        aliment("bœuf haché", "steak haché", "viande hachée"),
        aliment("échalote"),
        aliment("lait demi-écrémé", "lait", anglais = "milk"),
        aliment("chocolat au lait"),
        aliment("steak"),
    )

    private fun trouves(texte: String, langue: String = "fr") =
        aliments.chercher(texte, langue).map { it.aliment.nom(langue) to it.synonyme }

    private fun noms(texte: String) = trouves(texte).map { it.first }

    @Test
    fun les_noms_qui_commencent_par_le_texte_passent_d_abord() {
        assertEquals(listOf("lait demi-écrémé", "chocolat au lait"), noms("lait"))
        assertEquals(listOf("olive", "huile d'olive"), noms("Oli"))
        assertEquals(listOf("olive", "huile d'olive"), noms("- oli"))
    }

    @Test
    fun les_synonymes_viennent_ensuite_et_se_disent() {
        assertEquals(listOf("steak" to null, "bœuf haché" to "steak haché"), trouves("steak"))
        assertEquals(listOf("bœuf haché" to "viande hachée"), trouves("viande"))
    }

    @Test
    fun ni_les_accents_ni_les_ligatures_ne_comptent() {
        assertEquals(listOf("œuf"), noms("oeu"))
        assertEquals(listOf("échalote"), noms("ECHA"))
        assertEquals(listOf("lait demi-écrémé"), noms("ecreme"))
        assertEquals("aaaceeeeiioouuuoeae", "àâäçéèêëîïôöùûüœæ".sansAccent())
    }

    @Test
    fun chaque_mot_tape_doit_ouvrir_un_mot_du_meme_nom() {
        assertEquals(listOf("bœuf haché"), noms("hache boe"))
        assertEquals(listOf("lait demi-écrémé"), noms("lait de"))
        assertEquals(emptyList(), noms("lait bio"))
        assertEquals(emptyList(), noms("steak viande"))
    }

    @Test
    fun sans_texte_tous_se_rangent_par_ordre_alphabetique() {
        assertEquals(
            listOf("bœuf haché", "chocolat au lait", "échalote", "huile d'olive", "lait demi-écrémé", "œuf", "olive", "steak"),
            noms(" "),
        )
    }

    @Test
    fun une_langue_sans_nom_prend_le_francais() {
        assertEquals(listOf("milk" to null), trouves("mil", "en"))
        assertEquals(listOf("steak" to null), trouves("steak", "en"))
    }

    @Test
    fun une_ligne_du_stock_se_trouve_par_le_debut_de_ses_mots() {
        val lignes = listOf(ligne(paquet(1, aliment("œuf"))), ligne(paquet(2, aliment("lait demi-écrémé"))), ligne(paquet(3)))
        assertEquals(listOf("lait demi-écrémé"), lignes.dontLeNom("ecr la").map { it.nom })
        assertEquals(listOf("œuf"), lignes.dontLeNom("oe").map { it.nom })
        assertEquals(lignes, lignes.dontLeNom(" "))
        assertEquals(emptyList(), lignes.dontLeNom("rem"))
    }
}
