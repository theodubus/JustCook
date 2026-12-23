package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReglagesTest {
    @Test
    fun un_produit_neuf_se_cherche_tant_que_l_utilisateur_ne_l_a_pas_coupe() {
        assertTrue(Reglages().openFoodFacts)
        assertFalse(Reglages(openFoodFacts = false).openFoodFacts)
    }
}
