package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals

class EmplacementTest {
    @Test
    fun les_cles_sont_celles_du_modele_de_donnees() {
        assertEquals(listOf("frigo", "placard", "congelateur"), Emplacement.entries.map { it.cle })
    }
}
