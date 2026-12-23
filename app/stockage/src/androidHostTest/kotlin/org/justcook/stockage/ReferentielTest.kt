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
import org.justcook.domaine.Mouvement
import org.justcook.domaine.Niveau
import org.justcook.domaine.Origine
import org.justcook.domaine.Quantite.EnNiveau
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Refus
import org.justcook.domaine.Regime
import org.justcook.domaine.Resultat
import org.justcook.domaine.Stock
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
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

    /** Des données d'essai : celles du dépôt se corrigent en une ligne, sans toucher à un test. */
    private val sirop = Referentiel(
        aliments = """[{"cle": "sirop", "noms": {"fr": "sirop d’érable"}, "synonymes": {"fr": ["érable"]},
            "categorie": "condiment", "rayon": "epicerie-sucree", "dimension": "volume",
            "conservation": {
                "frigo": {"ferme_jours_min": 10, "ferme_jours_max": 20, "ouvert_jours": 5, "source": "foodkeeper:1"},
                "placard": {"ferme_jours_min": 30, "ferme_jours_max": 40, "source": "projet", "raison": "r", "borne": "b"}
            },
            "mesures": {"densite_g_par_ml": {"valeur": 1.3, "source": "projet"}, "poids_piece_g": {"valeur": 7}},
            "etiquettes_regime": ["vegan", "sans-gluten"], "allergenes": ["sulfites"],
            "conditionnement_type": {"valeur": 250, "unite": "ml"}}]""",
        categories = "[]",
    )

    private fun Stockage.duReferentiel(cle: String): Aliment = checkNotNull(aliment(idDuReferentiel(cle)))

    private fun sauceMaison() = Aliment(
        id = uuid(50),
        versions = Versions(lundi, lundi),
        cle = null,
        noms = mapOf("fr" to "sauce de mamie"),
        categorie = "conserve",
        rayon = "epicerie-salee",
        dimension = Dimension.MASSE,
        origine = Origine.UTILISATEUR,
    )

    @Test
    fun une_base_neuve_porte_chaque_aliment_livre_sous_son_identifiant() {
        val livres = contexte.assets.open("aliments.json").use { it.readBytes().decodeToString() }
        val cles = Json.parseToJsonElement(livres).jsonArray.map { it.jsonObject.getValue("cle").jsonPrimitive.content }

        val aliments = ouvrirStockage(contexte, lundi).aliments()

        assertTrue(cles.isNotEmpty())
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
        avecStockage(sirop) { chargerReferentiel(lundi) }

        val attendu = Aliment(
            id = idDuReferentiel("sirop"),
            versions = Versions(lundi, lundi),
            cle = "sirop",
            noms = mapOf("fr" to "sirop d’érable"),
            synonymes = mapOf("fr" to listOf("érable")),
            categorie = "condiment",
            rayon = "epicerie-sucree",
            dimension = Dimension.VOLUME,
            mesures = MesuresDeLAliment(densiteGParMl = 1.3, poidsPieceG = 7.0, conditionnementType = Precise(250.0, ml)),
            conservation = mapOf(
                Emplacement.FRIGO to Conservation(10, 20, 5),
                Emplacement.PLACARD to Conservation(30, 40),
            ),
            regimes = setOf(Regime.VEGAN, Regime.SANS_GLUTEN),
            allergenes = setOf(Allergene.SULFITES),
            origine = Origine.REFERENTIEL,
        )
        avecStockage { assertEquals(listOf(attendu), aliments()) }
    }

    @Test
    fun un_aliment_livre_sans_duree_quelque_part_ne_prend_pas_celle_de_sa_categorie() {
        ouvrirStockage(contexte, lundi).run {
            val anchois = duReferentiel("anchois")
            val sauce = sauceMaison().copy(categorie = anchois.categorie)

            assertEquals(Resultat.Refuse(Refus.CONSERVATION_INCONNUE), conservation(anchois, Emplacement.PLACARD))
            // Leur catégorie en a pourtant une, que prend un aliment de l'utilisateur.
            assertIs<Resultat.Valeur<Conservation>>(conservation(sauce, Emplacement.PLACARD))
            // La catégorie d'un aliment créé à la main peut n'être d'aucun référentiel.
            assertEquals(
                Resultat.Refuse(Refus.CONSERVATION_INCONNUE),
                conservation(sauce.copy(categorie = "potion"), Emplacement.PLACARD),
            )
        }
    }

    @Test
    fun un_aliment_cree_se_garde_et_se_conserve_comme_ceux_de_sa_categorie() {
        val cree = ouvrirStockage(contexte, lundi).run {
            assertEquals(27, categories().size)
            val fromage = categories().single { it.cle == "fromage" }
            assertEquals("fromages", fromage.noms["fr"])
            creerAliment("cheddar", "fr", fromage, Precise(200.0, UniteDeBase.GRAMME), mardi)
        }

        // Une ouverture de plus remet le référentiel à jour, et ne touche pas à cet aliment.
        ouvrirStockage(contexte, mardiSoir).run {
            assertEquals(cree, aliment(cree.id))
            assertEquals(Versions(mardi, mardi), cree.versions)
            val type = duReferentiel("camembert")
            assertEquals(conservation(type, Emplacement.FRIGO), conservation(cree, Emplacement.FRIGO))
            assertEquals(type.conservation, alimentARanger(cree.id)?.durees)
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

    /** Le référentiel d'une version : un seul aliment, compté dans [dimension], et son achat type. */
    private fun fromage(nom: String, dimension: String, achat: String?) = Referentiel(
        aliments = """[{"cle": "feta", "noms": {"fr": "$nom"}, "synonymes": {"fr": []}, "categorie": "fromage",
            "rayon": "frais", "dimension": "$dimension", "conservation": {}, "mesures": {},
            "etiquettes_regime": [], "allergenes": [] ${achat?.let { """, "conditionnement_type": $it""" }.orEmpty()}}]""",
        categories = "[]",
    )

    @Test
    fun une_version_qui_compte_autrement_un_aliment_laisse_ses_lots_calculables() {
        val pese = lotPrecis.copy(alimentId = idDuReferentiel("feta"))
        val entame = lotEnNiveau.copy(alimentId = pese.alimentId)
        val grammes = { valeur: Double -> Precise(valeur, UniteDeBase.GRAMME) }
        avecStockage(fromage("feta", "masse", """{"valeur": 200, "unite": "g"}""")) {
            chargerReferentiel(lundi)
            val auteur = auteur(lundi)
            listOf(pese, entame).forEach(::enregistrer)
            assertNull(ajouter(Mouvement.Ajout(uuid(60).toString(), lundi, grammes(300.0)).duLot(pese, auteur)))
            assertNull(ajouter(Mouvement.Ajout(uuid(61).toString(), lundi, EnNiveau(Niveau.PLEIN)).duLot(entame, auteur)))
            assertNull(ajouter(Mouvement.Consommation(uuid(62).toString(), mardi, grammes(100.0)).duLot(entame, auteur)))
        }

        val suivantes = listOf(
            fromage("feta grecque", "piece", """{"valeur": 1, "unite": "piece"}"""),
            fromage("feta grecque", "piece", achat = null),
            fromage("feta grecque", "masse", achat = null),
        )
        for (suivante in suivantes) {
            avecStockage(suivante) {
                chargerReferentiel(mardi)

                assertEquals(Resultat.Valeur(Stock(grammes(300.0))), stock(pese.id, mardiSoir))
                assertEquals(Resultat.Valeur(Stock(EnNiveau(Niveau.ENTAME))), stock(entame.id, mardiSoir))
                assertEquals(mapOf("fr" to "feta grecque"), duReferentiel("feta").noms)
            }
        }
    }

    @Test
    fun un_achat_type_corrige_ou_ajoute_suit_la_version() {
        val achats = listOf(null, 200.0, 150.0)
        for (achat in achats) {
            avecStockage(fromage("feta", "masse", achat?.let { """{"valeur": $it, "unite": "g"}""" })) {
                chargerReferentiel(lundi)
                assertEquals(
                    achat?.let { Precise(it, UniteDeBase.GRAMME) },
                    duReferentiel("feta").mesures.conditionnementType,
                )
            }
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
