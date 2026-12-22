package org.justcook.domaine.cas

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.math.BigDecimal
import kotlin.time.Instant

// Les cas d'essai en données du domaine (ADR-0003), au format de
// docs/specs/cas-d-essai.md. Leur forme est vérifiée par src/cas_essai ; ici,
// un fichier ou un cas qui ne se lit pas lève une erreur, jamais ignorée.

/** Ce qu'une règle rend : une valeur, ou un refus nommé par sa clé. */
sealed interface Sortie {
    data class Valeur(val json: JsonElement) : Sortie
    data class Refus(val cle: String) : Sortie
}

/** Une règle du domaine, vue des cas : l'entrée en JSON, et l'heure qu'on lui donne. */
typealias Regle = (entree: JsonObject, heure: Instant) -> Sortie

data class Cas(
    val id: String,
    val heure: Instant,
    val entree: JsonObject,
    val attendu: Sortie,
    val tolerance: BigDecimal,
)

data class FichierDeCas(val nom: String, val cas: List<Cas>)

fun lireFichiersDeCas(dossier: File): List<FichierDeCas> =
    checkNotNull(dossier.listFiles { fichier -> fichier.name.endsWith(".cas.json") }) { "dossier introuvable : $dossier" }
        .sorted()
        .map { lireFichierDeCas(it.name, it.readText()) }

fun lireFichierDeCas(fichier: String, texte: String): FichierDeCas {
    val document = Json.parseToJsonElement(texte).jsonObject
    check(document.champ("format").jsonPrimitive.int == 1) { "$fichier : seul le format 1 se lit" }
    val cas = document.champ("cas").jsonArray.mapIndexed { rang, element ->
        try {
            lireCas(element.jsonObject)
        } catch (erreur: RuntimeException) {
            throw IllegalStateException("$fichier : cas[$rang] ne se lit pas : ${erreur.message}", erreur)
        }
    }
    check(cas.isNotEmpty()) { "$fichier : aucun cas" }
    return FichierDeCas(document.champ("nom").texte(), cas)
}

private fun lireCas(cas: JsonObject): Cas {
    check(("attendu" in cas) != ("erreur" in cas)) { "un cas a soit attendu, soit erreur" }
    return Cas(
        id = cas.champ("id").texte(),
        heure = Instant.parse(cas.champ("heure").texte()),
        entree = cas.champ("entree").jsonObject,
        attendu = cas["erreur"]?.let { Sortie.Refus(it.texte()) } ?: Sortie.Valeur(cas.champ("attendu")),
        tolerance = cas["tolerance"]?.jsonPrimitive?.content?.toBigDecimal() ?: BigDecimal.ZERO,
    )
}

private fun JsonObject.champ(nom: String): JsonElement = checkNotNull(this[nom]) { "champ absent : $nom" }

private fun JsonElement.texte(): String = jsonPrimitive.also { check(it.isString) { "un texte est attendu : $it" } }.content

/** Le premier écart entre la sortie d'une règle et ce que le cas attend, ou `null` si elle est juste. */
fun Cas.ecart(obtenu: Sortie): String? = when {
    attendu is Sortie.Valeur && obtenu is Sortie.Valeur -> ecart("sortie", attendu.json, obtenu.json, tolerance)
    attendu == obtenu -> null
    else -> "attendu $attendu, obtenu $obtenu"
}

private fun ecart(ou: String, attendu: JsonElement, obtenu: JsonElement, tolerance: BigDecimal): String? {
    val juste = when {
        attendu is JsonObject && obtenu is JsonObject -> {
            if (attendu.keys != obtenu.keys) return "$ou : clés attendues ${attendu.keys}, obtenues ${obtenu.keys}"
            return attendu.keys.firstNotNullOfOrNull { ecart("$ou.$it", attendu.getValue(it), obtenu.getValue(it), tolerance) }
        }
        attendu is JsonArray && obtenu is JsonArray -> {
            if (attendu.size != obtenu.size) return "$ou : ${attendu.size} éléments attendus, ${obtenu.size} obtenus"
            return attendu.indices.firstNotNullOfOrNull { ecart("$ou[$it]", attendu[it], obtenu[it], tolerance) }
        }
        attendu is JsonPrimitive && obtenu is JsonPrimitive -> {
            val nombres = attendu.nombre() to obtenu.nombre()
            val (a, o) = nombres
            if (a != null && o != null) (a - o).abs() <= tolerance else attendu == obtenu
        }
        else -> false
    }
    return if (juste) null else "$ou : attendu $attendu, obtenu $obtenu"
}

private fun JsonPrimitive.nombre(): BigDecimal? = if (isString) null else content.toBigDecimalOrNull()
