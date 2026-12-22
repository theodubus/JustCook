package org.justcook.essai

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Une lecture mesurée. Elle ne porte que des durées et des décomptes : le
 * contenu d'un ticket ou d'une phrase n'y entre pas, faute de champ pour le
 * recevoir. `quoi` est une clé de l'app, jamais un texte lu.
 */
data class Mesure(
    val essai: Int,
    val quoi: Cle,
    val secondes: Double,
    val premiere: Double? = null,
    val jetons: Int? = null,
    val lignes: Int = 0,
    val fausses: Int = 0,
    val oubliees: Int = 0,
    val jugee: Boolean = false,
    val arretee: Boolean = false,
    val moteur: Reglage? = null,
)

enum class Cle(val titre: String) {
    OCR("lecture du texte"),
    TICKET_TEXTE("ticket, texte d'abord"),
    TICKET_PHOTO("ticket, photo"),
    TICKET_JSON("ticket, JSON"),
    VOIX_TELEPHONE("phrase, téléphone"),
    VOIX_MODELE("phrase, Gemma"),
    MOUVEMENTS("phrase en mouvements"),
}

/** Où tourne le modèle. */
enum class Reglage(val titre: String) { GPU("GPU"), GPU_ACCELERE("GPU accéléré"), PROCESSEUR("processeur") }

/** Le chargement du modèle, sur un réglage. */
data class Chargement(val reglage: Reglage, val secondes: Double, val memoireMo: Int)

data class Releve(
    val chargements: List<Chargement> = emptyList(),
    val mesures: List<Mesure> = emptyList(),
) {
    /** Le texte que Théo colle dans la conversation. */
    fun texte(appareil: String): String = buildString {
        appendLine("Relevé JustCook essai 1 — $appareil")
        for (c in chargements) appendLine("modèle : ${c.reglage.titre}, chargé en ${s(c.secondes)}, mémoire ${c.memoireMo} Mo")
        for ((essai, groupe) in mesures.groupBy { it.essai }) {
            appendLine("essai $essai")
            for (m in groupe) {
                append("- ${m.quoi.titre} : ${s(m.secondes)}")
                m.premiere?.let { append(", première ligne ${s(it)}") }
                m.jetons?.let { append(", $it jetons") }
                m.moteur?.let { append(", ${it.titre}") }
                if (m.quoi in JUGEES) {
                    if (m.quoi in TICKETS) append(", ${m.lignes} aliments")
                    append(if (m.jugee) verdict(m) else ", non jugé")
                }
                if (m.arretee) append(", arrêté avant la fin")
                appendLine()
            }
        }
    }.trimEnd()

    private fun verdict(m: Mesure) = when (m.quoi) {
        in TICKETS -> " dont ${m.fausses} faux, ${m.oubliees} oubliés"
        else -> if (m.fausses == 0) ", juste" else ", faux"
    }

    fun enJson(): String = JSONObject().apply {
        put("chargements", JSONArray(chargements.map { JSONObject().put("r", it.reglage.name).put("s", it.secondes).put("m", it.memoireMo) }))
        put("mesures", JSONArray(mesures.map {
            JSONObject().put("e", it.essai).put("q", it.quoi.name).put("s", it.secondes).putOpt("p", it.premiere)
                .putOpt("j", it.jetons).put("l", it.lignes).put("f", it.fausses).put("o", it.oubliees)
                .put("g", it.jugee).put("a", it.arretee).putOpt("m", it.moteur?.name)
        }))
    }.toString()

    companion object {
        val TICKETS = setOf(Cle.TICKET_TEXTE, Cle.TICKET_PHOTO, Cle.TICKET_JSON)
        val JUGEES = TICKETS + Cle.VOIX_TELEPHONE + Cle.VOIX_MODELE + Cle.MOUVEMENTS

        private fun s(v: Double) = String.format(Locale.FRENCH, "%.1f s", v)

        fun deJson(texte: String): Releve = JSONObject(texte).let { o ->
            Releve(
                o.getJSONArray("chargements").objets().map { Chargement(Reglage.valueOf(it.getString("r")), it.getDouble("s"), it.getInt("m")) },
                o.getJSONArray("mesures").objets().map {
                    Mesure(
                        it.getInt("e"), Cle.valueOf(it.getString("q")), it.getDouble("s"),
                        if (it.has("p")) it.getDouble("p") else null, if (it.has("j")) it.getInt("j") else null,
                        it.getInt("l"), it.getInt("f"), it.getInt("o"), it.getBoolean("g"), it.getBoolean("a"),
                        if (it.has("m")) Reglage.valueOf(it.getString("m")) else null,
                    )
                },
            )
        }

        private fun JSONArray.objets() = (0 until length()).map { getJSONObject(it) }
    }
}
