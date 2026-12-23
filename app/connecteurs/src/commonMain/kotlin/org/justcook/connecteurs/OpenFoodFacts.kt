package org.justcook.connecteurs

import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.justcook.domaine.Emballage
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.ProduitNomme
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.Resultat
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.lireContenu
import org.justcook.domaine.lirePortions
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource

/** Ce qu'un serveur a répondu. */
class Page(val statut: Int, val corps: String)

/** Lit une adresse en se nommant [agent] ; rien si le réseau manque ou casse. */
typealias Telecharger = suspend (adresse: String, agent: String) -> Page?

/** Le dépôt de l'app, que la base demande pour savoir qui la lit. */
private const val DEPOT = "https://github.com/theodubus/JustCook"

/** La base limite un téléphone à quinze lectures par minute ; une seconde de marge pour le trajet. */
private const val LECTURES = 15
private val MINUTE = 61.seconds

private val PATIENCE = 10.seconds

private const val TROUVE = 200
private const val ABSENT = 404

/**
 * Open Food Facts, lu sans compte (docs/specs/code-barres.md) : seul le
 * code-barres sort du téléphone, avec le nom de l'app, sa [version] et
 * l'adresse de son dépôt.
 */
class OpenFoodFacts(
    private val version: String,
    private val telecharger: Telecharger,
    private val serveur: String = "https://world.openfoodfacts.org",
    private val horloge: Clock = Clock.System,
    temps: TimeSource = TimeSource.Monotonic,
) {
    private val quota = Quota(LECTURES, MINUTE, temps)

    /** Cherche le produit de ce [code], ses textes dans [langue]. Attend son tour, puis dix secondes au plus. */
    suspend fun chercher(code: String, langue: String): ReponseSurUnProduit {
        quota.attendreSonTour()
        val champs = listOf(
            "product_name", "product_name_$langue", "generic_name_$langue", "categories_tags_$langue",
            "brands", "quantity", "product_quantity", "product_quantity_unit",
        )
        val adresse = "$serveur/api/v2/product/$code?fields=${champs.joinToString(",")}&lc=$langue"
        val page = withTimeoutOrNull(PATIENCE) { telecharger(adresse, "JustCook/$version ($DEPOT)") }
        return page?.lire(code, langue, horloge.now()) ?: ReponseSurUnProduit.SansReponse
    }
}

/** Ce que dit la page ; rien si elle n'a pas la forme attendue, et la demande se refera. */
private fun Page.lire(code: String, langue: String, luLe: Instant): ReponseSurUnProduit? {
    if (statut == ABSENT) return ReponseSurUnProduit.Inconnu
    if (statut != TROUVE) return null
    val reponse = try {
        Json.parseToJsonElement(corps) as? JsonObject
    } catch (_: IllegalArgumentException) {
        null
    }
    return when (reponse?.texte("status")) {
        "0" -> ReponseSurUnProduit.Inconnu
        "1" -> (reponse["product"] as? JsonObject)?.fiche(code, langue, luLe)
        else -> null
    }
}

private fun JsonObject.fiche(code: String, langue: String, luLe: Instant): ReponseSurUnProduit {
    val nom = texte("product_name_$langue")
    val emballage = Emballage(
        codeBarres = code,
        // La base en liste parfois plusieurs, la première d'abord.
        marque = texte("brands")?.substringBefore(',')?.trim(),
        libelle = nom ?: texte("product_name"),
        conditionnement = (lireContenu(texte("quantity"), chiffre()) as? Resultat.Valeur)?.valeur,
        unitesParPaquet = lirePortions(texte("quantity")),
    )
    val noms = ProduitNomme(nom, texte("generic_name_$langue"), categories(langue))
    // Une fiche vide ne dit rien de plus qu'un produit inconnu, et ne se cite pas.
    if (emballage == Emballage(code) && noms == ProduitNomme()) return ReponseSurUnProduit.Inconnu
    return ReponseSurUnProduit.Trouve(emballage.copy(off = FicheOpenFoodFacts(code, luLe)), noms)
}

/** Une catégorie sans traduction garde le code de sa langue devant elle : `en:cheddars`. */
private val SANS_TRADUCTION = Regex("^[a-z]{2,3}:")

private fun JsonObject.categories(langue: String): List<String> =
    (this["categories_tags_$langue"] as? JsonArray).orEmpty().mapNotNull { it.texte() }
        .filterNot { SANS_TRADUCTION.containsMatchIn(it) }

/** Le contenu que la base calcule, quand elle en dit l'unité. */
private fun JsonObject.chiffre(): Precise? {
    val valeur = texte("product_quantity")?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 } ?: return null
    val unite = UniteDeBase.entries.firstOrNull { it.cle == texte("product_quantity_unit") } ?: return null
    return Precise(valeur, unite)
}

private fun JsonObject.texte(cle: String): String? = this[cle]?.texte()

/** Un texte ou un nombre, que la base écrit tantôt l'un, tantôt l'autre ; rien s'il est vide. */
private fun JsonElement.texte(): String? =
    (this as? JsonPrimitive)?.contentOrNull?.replace("&quot;", "\"")?.trim()?.takeIf { it.isNotEmpty() }
