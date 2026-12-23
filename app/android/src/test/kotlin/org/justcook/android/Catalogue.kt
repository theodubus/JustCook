package org.justcook.android

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Le catalogue français, lu à sa source : les textes simples, et les pluriels par `clé.one` et `clé.other`. */
internal val catalogue: Map<String, String> = DocumentBuilderFactory.newInstance().newDocumentBuilder()
    .parse(File("../ecrans/src/commonMain/composeResources/values/strings.xml"))
    .let { document ->
        fun elements(balise: String) = document.getElementsByTagName(balise).let { liste -> List(liste.length) { liste.item(it) as Element } }
        val simples = elements("string").associate { it.getAttribute("name") to it.textContent }
        val pluriels = elements("item").filter { it.hasAttribute("quantity") }
            .associate { "${(it.parentNode as Element).getAttribute("name")}.${it.getAttribute("quantity")}" to it.textContent }
        simples + pluriels
    }

/** Un texte du catalogue, ses valeurs posées. */
internal fun texte(cle: String, vararg valeurs: Any): String = String.format(catalogue.getValue(cle), *valeurs)

/** Attend qu'un texte s'affiche : la base s'ouvre et s'écrit hors du fil de l'écran. */
internal fun ComposeTestRule.attendre(texte: String, parSonNom: Boolean = false) =
    waitUntil(timeoutMillis = 10_000) { onAllNodes(if (parSonNom) hasContentDescription(texte) else hasText(texte)).fetchSemanticsNodes().isNotEmpty() }
