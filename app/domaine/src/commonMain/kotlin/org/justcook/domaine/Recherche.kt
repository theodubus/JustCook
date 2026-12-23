package org.justcook.domaine

// Chercher un aliment par son nom ou un synonyme, pendant que les lettres se
// tapent (docs/specs/ecran-de-validation.md, docs/specs/code-barres.md).

/** Un aliment trouvé ; [synonyme] est ce qui l'a fait trouver, si ce n'est pas son nom. */
data class AlimentTrouve(val aliment: Aliment, val synonyme: String? = null)

/** Le nom de l'aliment dans [langue], à défaut en français. */
fun Aliment.nom(langue: String): String = noms[langue] ?: noms.getValue("fr")

/**
 * Les aliments dont chaque mot de [texte] ouvre un mot du nom, ou d'un même
 * synonyme : d'abord les noms qui commencent par [texte], puis les autres, puis
 * les synonymes, chacun par ordre alphabétique. Sans texte, tous.
 */
fun List<Aliment>.chercher(texte: String, langue: String): List<AlimentTrouve> {
    val premier = texte.mots().firstOrNull()
    fun String.convient() = repondA(texte)
    return mapNotNull { aliment ->
        val nom = aliment.nom(langue)
        val synonyme = aliment.synonymes[langue].orEmpty().firstOrNull { it.convient() }
        when {
            nom.convient() -> (if (premier != null && nom.sansAccent().startsWith(premier)) 0 else 1) to AlimentTrouve(aliment)
            synonyme != null -> 2 to AlimentTrouve(aliment, synonyme)
            else -> null
        }
    }.sortedWith(compareBy({ it.first }, { it.second.aliment.nom(langue).sansAccent() })).map { it.second }
}

/** Les lignes du stock dont le nom répond à ce [texte], dans leur ordre. */
fun List<LigneDeStock>.dontLeNom(texte: String): List<LigneDeStock> = filter { it.nom.repondA(texte) }

/** Chaque mot de [texte] ouvre un mot de ce nom. */
private fun String.repondA(texte: String) = texte.mots().all { cherche -> mots().any { it.startsWith(cherche) } }

private val ACCENTS = mapOf(
    'à' to "a", 'â' to "a", 'ä' to "a", 'ç' to "c", 'é' to "e", 'è' to "e", 'ê' to "e", 'ë' to "e", 'î' to "i",
    'ï' to "i", 'ô' to "o", 'ö' to "o", 'ù' to "u", 'û' to "u", 'ü' to "u", 'œ' to "oe", 'æ' to "ae",
)

/** Le texte en minuscules, sans accent ni ligature. */
internal fun String.sansAccent(): String = buildString {
    for (lettre in this@sansAccent) lettre.lowercaseChar().let { append(ACCENTS[it] ?: it) }
}

private val MOT = Regex("[a-z0-9]+")

/** Ses mots, sans accent ; l'apostrophe et le tiret les séparent. */
internal fun String.mots(): Sequence<String> = MOT.findAll(sansAccent()).map { it.value }
