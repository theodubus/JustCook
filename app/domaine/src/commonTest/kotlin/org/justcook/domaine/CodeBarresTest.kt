package org.justcook.domaine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CodeBarresTest {
    @Test
    fun un_code_a_treize_ou_huit_chiffres_se_lit_tel_quel() {
        assertEquals("3017620422003", lireCodeBarres("3017620422003"))
        assertEquals("96385074", lireCodeBarres("96385074"))
    }

    @Test
    fun un_code_americain_se_ramene_a_treize_chiffres() {
        assertEquals("0036000291452", lireCodeBarres("036000291452"))
    }

    @Test
    fun un_dernier_chiffre_faux_ecarte_le_code() {
        for (faux in listOf("3017620422004", "96385075", "036000291453")) assertNull(lireCodeBarres(faux), faux)
        // Deux chiffres échangés : la somme simple ne le verrait pas.
        assertNull(lireCodeBarres("3017620422030"))
    }

    @Test
    fun ce_qui_n_est_pas_un_code_du_commerce_s_ecarte() {
        for (autre in listOf("", "0", "00000000000000", "30176204A2003", "301762042200:", "https://exemple.fr", "٣٠١٧٦٢٠٤٢٢٠٠٣")) {
            assertNull(lireCodeBarres(autre), autre)
        }
    }

    @Test
    fun un_code_imprime_par_le_magasin_se_reconnait() {
        assertTrue(estPropreAuMagasin("2123456012347"))
        assertTrue(estPropreAuMagasin("0212345012344"))
        assertFalse(estPropreAuMagasin("3017620422003"))
        assertFalse(estPropreAuMagasin("0036000291452"))
        assertFalse(estPropreAuMagasin("20123451"))
    }
}
