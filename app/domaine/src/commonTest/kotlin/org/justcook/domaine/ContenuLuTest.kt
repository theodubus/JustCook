package org.justcook.domaine

import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.UniteDeBase.GRAMME
import org.justcook.domaine.UniteDeBase.MILLILITRE
import org.justcook.domaine.UniteDeBase.PIECE
import kotlin.test.Test
import kotlin.test.assertEquals

/** Ce que les cas en données ne disent pas du contenu lu. */
class ContenuLuTest {
    private val inconnu = Resultat.Refuse(Refus.CONTENU_INCONNU)

    @Test
    fun chaque_ecriture_d_une_unite_se_lit() {
        val lus = mapOf(
            "250 gr" to Precise(250.0, GRAMME),
            "500 grammes" to Precise(500.0, GRAMME),
            "2 Kilos" to Precise(2000.0, GRAMME),
            "5 dl" to Precise(500.0, MILLILITRE),
            "200 mL" to Precise(200.0, MILLILITRE),
            "2 litres" to Precise(2000.0, MILLILITRE),
            "6 oeufs" to Precise(6.0, PIECE),
            "3 pièces" to Precise(3.0, PIECE),
            "2 unités" to Precise(2.0, PIECE),
            " 6*33cl" to Precise(1980.0, MILLILITRE),
        )
        for ((texte, contenu) in lus) assertEquals(Resultat.Valeur(contenu), lireContenu(texte), texte)
    }

    @Test
    fun un_nombre_demesure_ne_se_lit_pas() {
        assertEquals(inconnu, lireContenu("9".repeat(400) + " g"))
        assertEquals(inconnu, lireContenu("9".repeat(20) + " x 1 g"))
    }

    @Test
    fun un_texte_a_zero_laisse_parler_le_chiffre() {
        assertEquals(Resultat.Valeur(Precise(75.0, GRAMME)), lireContenu("0 g", Precise(75.0, GRAMME)))
        assertEquals(inconnu, lireContenu(null))
    }

    @Test
    fun deux_portions_au_moins_font_un_paquet_de_portions() {
        assertEquals(2, lirePortions(" 2 X 50 g"))
        assertEquals(null, lirePortions("0 x 50 g"))
        assertEquals(null, lirePortions("sans contenu"))
    }
}
