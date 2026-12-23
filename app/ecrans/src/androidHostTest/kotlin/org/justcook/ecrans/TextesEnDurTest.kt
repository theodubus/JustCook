package org.justcook.ecrans

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** Les chaînes des écrans qui ne sont pas des textes affichés, fichier par fichier : la liste d'ADR-0036. */
private val PAS_DES_TEXTES = mapOf(
    "Accueil.kt" to setOf("a-finir"), // la clé d'un bloc
    "CameraDuTelephone.kt" to setOf("package"), // l'adresse des réglages d'Android
    "ListeEcran.kt" to setOf(
        "https://world.openfoodfacts.org/product/",
        "https://opendatacommons.org/licenses/odbl/1-0/",
        ",", ".", // ce qu'un nombre tapé peut porter
    ),
    "MonStock.kt" to setOf("fr"), // une langue
    "RechercheEcran.kt" to setOf("fr"),
    "Textes.kt" to setOf("0"), // les zéros inutiles d'un nombre
)

/** Le chemin d'un dessin : « M9 2a7 7 0 1 0 0 14z ». Sans retour en arrière, qui durerait sur un long chemin mal écrit. */
private val TRACE = Regex("""M(?:[ ,]*-?[\d.]++)++(?:[LHVCSQTAM](?:[ ,]*-?[\d.]++)++|Z)++""", RegexOption.IGNORE_CASE)

private const val DESSINS = "Dessins.kt"

/** Une chaîne ou un caractère du code : ce qui s'y écrit hors des gabarits, et le code qui la précède. */
private class Chaine(val ligne: Int, val texte: String, val avant: String)

/** Lit du Kotlin juste assez pour en sortir les chaînes, sans se tromper sur les commentaires ni les gabarits. */
private class Lecteur(private val source: String) {
    private var ici = 0
    private val lues = mutableListOf<Chaine>()

    fun chaines(): List<Chaine> {
        code(gabarit = false)
        return lues.sortedBy { it.ligne }
    }

    private fun passe(debut: String) = source.startsWith(debut, ici).also { if (it) ici += debut.length }

    /** Du code, jusqu'au bout, ou jusqu'à l'accolade qui ferme le gabarit. */
    private fun code(gabarit: Boolean) {
        var accolades = 0
        while (ici < source.length) {
            when {
                passe("//") -> while (ici < source.length && source[ici] != '\n') ici++
                passe("/*") -> commentaire()
                passe("\"\"\"") -> chaine("\"\"\"")
                passe("\"") -> chaine("\"")
                passe("'") -> chaine("'")
                passe("`") -> ici = source.indexOf('`', ici) + 1
                passe("$") -> error("Une chaîne à plusieurs « $ » ne se lit pas ici : l'écrire sans.")
                passe("{") -> accolades++
                passe("}") -> if (gabarit && accolades-- == 0) return
                else -> ici++
            }
        }
    }

    private fun commentaire() {
        while (!passe("*/")) if (passe("/*")) commentaire() else ici++
    }

    private fun chaine(guillemets: String) {
        val debut = ici - guillemets.length
        val brute = guillemets.length == 3
        val texte = StringBuilder()
        // Un guillemet de trop, à la fin d'une chaîne brute, en fait partie.
        while (!source.startsWith(guillemets, ici) || brute && source.startsWith("\"", ici + 3)) {
            when {
                !brute && passe("\\") -> texte.append(echappe())
                guillemets != "'" && passe("\${") -> code(gabarit = true)
                guillemets != "'" && NOM.matchAt(source, ici)?.also { ici = it.range.last + 1 } != null -> Unit
                else -> texte.append(source[ici++])
            }
        }
        ici += guillemets.length
        val avant = source.substring(0, debut)
        lues += Chaine(avant.count { it == '\n' } + 1, texte.toString(), avant)
    }

    private fun echappe(): Char = when (val signe = source[ici++]) {
        'n', 't', 'r', 'b' -> ' '
        'u' -> source.substring(ici, ici + 4).toInt(16).toChar().also { ici += 4 }
        else -> signe
    }

    private companion object {
        /** « $nom », dans une chaîne. */
        val NOM = Regex("""\$(?:[\p{L}_][\p{L}\p{Nd}_]*|`[^`]+`)""")
    }
}

/** Ce que [source] affiche peut-être sans passer par le catalogue. */
private fun textesEnDur(fichier: String, source: String): List<Chaine> = Lecteur(source).chaines().filterNot {
    it.texte.isBlank() ||
        it.texte in PAS_DES_TEXTES[fichier].orEmpty() ||
        // Un dessin a un nom et un tracé, que rien n'affiche ni ne lit.
        fichier == DESSINS && (TRACE.matches(it.texte) || it.avant.trimEnd().endsWith("dessin("))
}

/** Aucun texte affiché ne s'écrit hors du catalogue (ADR-0011) : toute chaîne des écrans est tenue pour un texte (ADR-0036). */
class TextesEnDurTest {
    /** Les sources des deux modules qui affichent, vues du dossier de ce module. */
    private val sources = listOf("src", "../android/src")
        .flatMap { File(it).listFiles().orEmpty().filter { source -> source.name.endsWith("main", ignoreCase = true) } }
        .flatMap { it.walk() }
        .filter { it.extension == "kt" }

    private fun vus(code: String, fichier: String = "Essai.kt") = textesEnDur(fichier, code).map { it.texte }

    @Test
    fun aucun_ecran_n_ecrit_un_texte_en_dur() {
        val enDur = sources.flatMap { source -> textesEnDur(source.name, source.readText()).map { "${source.name}:${it.ligne} : « ${it.texte} »" } }
        assertEquals(
            emptyList(),
            enDur,
            "Un texte affiché vient du catalogue, composeResources/values/strings.xml ; " +
                "une chaîne que personne ne lit s'ajoute à PAS_DES_TEXTES (ADR-0036).",
        )
    }

    @Test
    fun la_liste_ne_garde_que_ce_qui_sert() {
        val ecrites = sources.associate { source -> source.name to Lecteur(source.readText()).chaines().map { it.texte } }
        val inutiles = PAS_DES_TEXTES.flatMap { (fichier, textes) -> (textes - ecrites[fichier].orEmpty().toSet()).map { "$fichier : « $it »" } }
        assertEquals(emptyList(), inutiles, "À retirer de PAS_DES_TEXTES")
    }

    @Test
    fun un_texte_en_dur_se_voit_ou_qu_il_soit() {
        assertEquals(listOf("Ranger"), vus("""Text("Ranger")"""))
        assertEquals(listOf("Fermer"), vus("""Icon(Dessins.croix, contentDescription = "Fermer")"""))
        assertEquals(listOf("Ouvrir"), vus("""Modifier.clickable(onClickLabel = "Ouvrir") {}"""))
        assertEquals(listOf("Ranger"), vus("""private const val TITRE = "Ranger""""))
        assertEquals(listOf("Il reste  œufs"), vus("""Text("Il reste ${'$'}nombre œufs")"""))
        assertEquals(listOf(", "), vus("""Text("${'$'}nom, ${'$'}{ligne.marque}")"""))
        assertEquals(listOf("un", "deux", " ou "), vus("""Text("${'$'}{if (a) { "un" } else "deux"} ou ${'$'}b")"""))
        assertEquals(listOf("·"), vus("""texte.append('·')"""))
        assertEquals(listOf("é"), vus("""texte.append('\u00e9')"""))
        assertEquals(listOf("5 $"), vus("""Text("5 $")"""))
        assertEquals(listOf("\nDeux \"lignes\"\n"), vus("Text(\"\"\"\nDeux \"lignes\"\n\"\"\")"))
        assertEquals(listOf("dit \"oui\""), vus("Text(\"\"\"dit \"oui\"\"\"\")"))
    }

    @Test
    fun un_texte_se_voit_apres_ce_qui_ressemble_a_une_chaine() {
        assertEquals(listOf("vu"), vus("// l'app dit \"non\nText(\"vu\")"))
        assertEquals(listOf("vu"), vus("/* un \" /* dans l'autre */ \" */ Text(\"vu\")"))
        assertEquals(listOf("\"", "vu"), vus("""a('"'); Text("vu")"""))
        assertEquals(listOf("'", "vu"), vus("""a('\''); Text("vu")"""))
        assertEquals(listOf("dit \"oui\" \\", "vu"), vus("""a("dit \"oui\" \\"); Text("vu")"""))
        assertEquals(listOf("// pas un commentaire", "vu"), vus("""a("// pas un commentaire"); Text("vu")"""))
        assertEquals(listOf("vu"), vus("""fun `l'app dit "`() = Text("vu")"""))
    }

    @Test
    fun ce_qui_ne_s_affiche_pas_passe() {
        assertEquals(emptyList(), vus("""val vide = """""))
        assertEquals(emptyList(), vus("""cle("${'$'}cle ${'$'}{ligne.id}\n")"""))
        assertEquals(emptyList(), vus("/** Dit « \"Ranger\" ». */ // \"Ranger\""))
        assertEquals(emptyList(), vus("dessin(\n    \"croix\",\n    \"M4.5 4.5l9 9M13.5 4.5l-9 9z\",\n)", DESSINS))
    }

    @Test
    fun une_exception_ne_vaut_que_dans_son_fichier() {
        assertEquals(emptyList(), vus("""bloc("a-finir")""", "Accueil.kt"))
        assertEquals(listOf("a-finir"), vus("""Text("a-finir")"""))
        assertEquals(listOf("croix", "M4 4l9 9"), vus("""dessin("croix", "M4 4l9 9")"""))
        assertEquals(listOf("Fermer"), vus("""Icon(croix, contentDescription = "Fermer")""", DESSINS))
        val mauvais = "M9 2.5" + "a6.5 6.5 0 1 0 0 13.25".repeat(20) + " !"
        assertEquals(listOf(mauvais), vus("""val rond = "$mauvais"""", DESSINS))
    }
}
