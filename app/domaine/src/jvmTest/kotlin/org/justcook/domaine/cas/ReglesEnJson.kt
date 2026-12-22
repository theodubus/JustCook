package org.justcook.domaine.cas

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Niveau
import org.justcook.domaine.Quantite
import org.justcook.domaine.QuantiteSaisie
import org.justcook.domaine.Resultat
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.convertir

// Chaque règle du domaine, vue des cas : son entrée lue du JSON, sa sortie
// rendue en JSON. Un champ inconnu lève une erreur : un cas qu'on ne lit pas
// en entier ne prouverait rien.

internal val conversions: Regle = { entree, _ ->
    entree.champs("quantite", "vers", "aliment", "conditionnement")
    convertir(
        quantite = entree.objet("quantite").quantiteSaisie(),
        vers = uniteDeBase(entree.texte("vers")),
        aliment = entree["aliment"]?.jsonObject?.mesuresDeLAliment() ?: MesuresDeLAliment(),
        conditionnement = entree["conditionnement"]?.jsonObject?.quantitePrecise(),
    ).enSortie { it.enJson() }
}

private fun <T> Resultat<T>.enSortie(enJson: (T) -> JsonElement): Sortie = when (this) {
    is Resultat.Valeur -> Sortie.Valeur(enJson(valeur))
    is Resultat.Refuse -> Sortie.Refus(refus.cle)
}

private fun JsonObject.quantiteSaisie(): QuantiteSaisie {
    if ("niveau" in this) return QuantiteSaisie.EnNiveau(niveau())
    champs("valeur", "unite")
    return QuantiteSaisie.Chiffree(nombre("valeur"), texte("unite"))
}

private fun JsonObject.mesuresDeLAliment(): MesuresDeLAliment {
    champs("densite_g_par_ml", "poids_piece_g", "equivalences", "conditionnement_type")
    return MesuresDeLAliment(
        densiteGParMl = this["densite_g_par_ml"]?.jsonPrimitive?.double,
        poidsPieceG = this["poids_piece_g"]?.jsonPrimitive?.double,
        equivalences = this["equivalences"]?.jsonArray.orEmpty().map { it.jsonObject }.associate {
            it.champs("mesure", "quantite")
            it.texte("mesure") to it.objet("quantite").quantitePrecise()
        },
        conditionnementType = this["conditionnement_type"]?.jsonObject?.quantitePrecise(),
    )
}

private fun JsonObject.quantitePrecise(): Quantite.Precise {
    champs("valeur", "unite")
    return Quantite.Precise(nombre("valeur"), uniteDeBase(texte("unite")))
}

private fun JsonObject.niveau(): Niveau {
    champs("niveau")
    return Niveau.entries.single { it.cle == texte("niveau") }
}

private fun uniteDeBase(cle: String): UniteDeBase = UniteDeBase.entries.single { it.cle == cle }

private fun Quantite?.enJson(): JsonElement = when (this) {
    null -> JsonNull
    is Quantite.Precise -> JsonObject(mapOf("valeur" to JsonPrimitive(valeur), "unite" to JsonPrimitive(unite.cle)))
    is Quantite.EnNiveau -> JsonObject(mapOf("niveau" to JsonPrimitive(niveau.cle)))
}

private fun JsonObject.champs(vararg connus: String) =
    check(connus.toSet().containsAll(keys)) { "champs inconnus : ${keys - connus.toSet()}" }

private fun JsonObject.objet(nom: String): JsonObject = getValue(nom).jsonObject

private fun JsonObject.nombre(nom: String): Double = getValue(nom).jsonPrimitive.double

private fun JsonObject.texte(nom: String): String = getValue(nom).jsonPrimitive.content
