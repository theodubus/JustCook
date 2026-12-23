package org.justcook.stockage

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.runner.RunWith
import org.justcook.domaine.Aliment
import org.justcook.domaine.Allergene
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Emplacement
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Origine
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Refus
import org.justcook.domaine.Regime
import org.justcook.domaine.Resultat
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

/** Les aliments livrés avec l'app, dans sa base. */
@RunWith(RobolectricTestRunner::class)
class ReferentielTest {
    /** Un référentiel d'essai : la clé et le nom de chaque aliment. */
    private fun referentiel(vararg noms: Pair<String, String>) = Referentiel(
        aliments = noms.joinToString(",", "[", "]") { (cle, nom) ->
            """{"cle": "$cle", "noms": {"fr": "$nom"}, "synonymes": {"fr": []}, "categorie": "legume",
                "rayon": "fruits-et-legumes", "dimension": "masse", "conservation": {}, "mesures": {},
                "etiquettes_regime": [], "allergenes": []}"""
        },
        categories = "[]",
    )

    private fun Stockage.duReferentiel(cle: String): Aliment = checkNotNull(aliment(idDuReferentiel(cle)))

    private fun sauceMaison(conservation: Map<Emplacement, Conservation> = emptyMap()) = Aliment(
        id = uuid(50),
        versions = Versions(lundi, lundi),
        cle = null,
        noms = mapOf("fr" to "sauce de mamie"),
        categorie = "conserve",
        rayon = "epicerie-salee",
        dimension = Dimension.MASSE,
        conservation = conservation,
        origine = Origine.UTILISATEUR,
    )

    @Test
    fun une_base_neuve_porte_chaque_aliment_livre_sous_son_identifiant() {
        val livres = contexte.assets.open("aliments.json").use { it.readBytes().decodeToString() }
        val cles = Json.parseToJsonElement(livres).jsonArray.map { it.jsonObject.getValue("cle").jsonPrimitive.content }

        val aliments = ouvrirStockage(contexte, lundi).aliments()

        assertEquals(241, cles.size)
        assertEquals(cles.associateWith(::idDuReferentiel), aliments.associate { it.cle.orEmpty() to it.id })
        assertEquals(cles.size, aliments.size)
    }

    @Test
    fun l_identifiant_d_un_aliment_est_l_uuid_v5_de_sa_cle() {
        // Calculés par Python : uuid.uuid5(espace, clé).
        assertEquals(Uuid.parse("eda1f81d-5f04-54c7-a376-4b1abe85b537"), idDuReferentiel("beurre-doux"))
        assertEquals(Uuid.parse("accd9779-f767-50b2-b3b2-381f70e92433"), idDuReferentiel("oeuf"))
    }

    @Test
    fun un_aliment_livre_garde_tout_ce_que_son_fichier_en_dit() {
        val stockage = ouvrirStockage(contexte, lundi)

        assertEquals(
            Aliment(
                id = idDuReferentiel("oeuf"),
                versions = Versions(lundi, lundi),
                cle = "oeuf",
                noms = mapOf("fr" to "œuf"),
                synonymes = mapOf("fr" to listOf("œufs", "oeuf", "oeufs", "œuf de poule")),
                categorie = "oeuf",
                rayon = "cremerie",
                dimension = Dimension.PIECE,
                mesures = MesuresDeLAliment(poidsPieceG = 50.0, conditionnementType = Precise(6.0, UniteDeBase.PIECE)),
                conservation = mapOf(
                    Emplacement.FRIGO to Conservation(14, 28),
                    Emplacement.PLACARD to Conservation(14, 21),
                ),
                regimes = setOf(
                    Regime.VEGETARIEN, Regime.SANS_GLUTEN, Regime.SANS_LACTOSE, Regime.HALAL, Regime.CASHER,
                ),
                allergenes = setOf(Allergene.OEUFS),
                origine = Origine.REFERENTIEL,
            ),
            stockage.duReferentiel("oeuf"),
        )
        val soja = stockage.duReferentiel("boisson-au-soja")
        assertEquals(1.03, soja.mesures.densiteGParMl)
        assertEquals(Conservation(90, 180, 5), soja.conservation[Emplacement.PLACARD])
    }

    @Test
    fun un_aliment_livre_sans_duree_quelque_part_ne_prend_pas_celle_de_sa_categorie() {
        ouvrirStockage(contexte, lundi).run {
            val anchois = duReferentiel("anchois")
            val conserve = Resultat.Valeur(Conservation(730, 1825, 3))

            assertEquals(Resultat.Refuse(Refus.CONSERVATION_INCONNUE), conservation(anchois, Emplacement.PLACARD))
            assertEquals(Resultat.Valeur(Conservation(90, 180, 3)), conservation(anchois, Emplacement.FRIGO))
            // La sauce de l'utilisateur, de la même catégorie, prend celle de l'aliment type.
            assertEquals(conserve, conservation(sauceMaison(), Emplacement.PLACARD))
            // La catégorie d'un aliment créé à la main peut n'être d'aucun référentiel.
            assertEquals(
                Resultat.Refuse(Refus.CONSERVATION_INCONNUE),
                conservation(sauceMaison().copy(categorie = "potion"), Emplacement.PLACARD),
            )
        }
    }

    @Test
    fun une_version_plus_recente_change_ses_aliments_et_pas_ceux_de_l_utilisateur() {
        avecStockage(referentiel("tomate" to "tomate", "radis" to "radis")) {
            chargerReferentiel(lundi)
            enregistrer(sauceMaison())
        }

        avecStockage(referentiel("tomate" to "tomate ronde", "radis" to "radis", "navet" to "navet")) {
            chargerReferentiel(mardi)

            assertEquals(mapOf("fr" to "tomate ronde"), duReferentiel("tomate").noms)
            assertEquals(Versions(lundi, mardi), duReferentiel("tomate").versions)
            assertEquals(Versions(lundi, lundi), duReferentiel("radis").versions)
            assertEquals(Versions(mardi, mardi), duReferentiel("navet").versions)
            assertEquals(sauceMaison(), aliment(sauceMaison().id))
            assertEquals(4, aliments().size)
        }
    }

    @Test
    fun rouvrir_l_app_ne_change_ni_ne_double_aucun_aliment() {
        val avant = ouvrirStockage(contexte, lundi).aliments()

        assertEquals(avant.toSet(), ouvrirStockage(contexte, mardi).aliments().toSet())
    }

    @Test
    fun un_aliment_retire_reste_pour_les_lots_qui_le_citent() {
        val lot = lotPrecis.copy(alimentId = idDuReferentiel("tomate"))
        avecStockage(referentiel("tomate" to "tomate", "radis" to "radis")) {
            chargerReferentiel(lundi)
            enregistrer(lot)
        }

        avecStockage(referentiel("radis" to "radis")) {
            chargerReferentiel(mardi)
            chargerReferentiel(mardiSoir) // déjà retiré : sa date ne bouge plus

            assertEquals(listOf("radis"), aliments().map { it.cle })
            val tomate = assertNotNull(aliment(checkNotNull(lot(lot.id)).alimentId))
            assertEquals(mapOf("fr" to "tomate"), tomate.noms)
            assertEquals(Versions(lundi, mardi, supprimeLe = mardi), tomate.versions)
        }

        // Une version suivante peut le reprendre.
        avecStockage(referentiel("tomate" to "tomate")) {
            chargerReferentiel(mardiSoir)
            assertNull(duReferentiel("tomate").versions.supprimeLe)
            assertEquals(listOf("tomate"), aliments().map { it.cle })
        }
    }
}
