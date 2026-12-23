package org.justcook.ecrans

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertTrue

/** Tout texte contraste avec son fond d'au moins 4,5 pour 1 (docs/specs/vue-du-stock.md). */
class CouleursTest {
    private fun contraste(un: Color, autre: Color): Float {
        val (clair, sombre) = listOf(un.luminance(), autre.luminance()).sortedDescending()
        return (clair + 0.05f) / (sombre + 0.05f)
    }

    @Test
    fun chaque_encre_se_lit_sur_son_fond_le_jour_comme_la_nuit() {
        for ((nom, couleurs) in listOf("jour" to COULEURS_CLAIRES, "nuit" to COULEURS_SOMBRES)) {
            couleurs.toutes.forEachIndexed { rang, teinte ->
                val mesure = contraste(teinte.fond, teinte.encre)
                assertTrue(mesure >= 4.5f, "$nom, teinte $rang : $mesure")
            }
        }
    }

    @Test
    fun les_trois_emplacements_ont_chacun_leur_dessin_et_leur_couleur() {
        val lieux = org.justcook.domaine.Emplacement.entries
        for (couleurs in listOf(COULEURS_CLAIRES, COULEURS_SOMBRES)) assertTrue(lieux.map { couleurs.de(it) }.distinct().size == lieux.size)
        assertTrue(lieux.map { Dessins.de(it).name }.distinct().size == lieux.size)
    }
}
