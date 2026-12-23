package org.justcook.android

import android.provider.Settings
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** La vraie caméra, dont l'accès n'est pas donné. Son image, elle, ne s'essaie que sur un téléphone. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp")
class CameraDuTelephoneTest {
    @get:Rule
    val regle = createAndroidComposeRule<ActivitePrincipale>()

    @Test
    fun refusee_elle_garde_la_saisie_sans_code_barres_et_se_rend_par_les_reglages_d_android() {
        regle.attendre(texte("accueil_stock_vide"))
        regle.onNodeWithText(texte("accueil_scanner")).performClick()

        regle.onNodeWithText(texte("camera_refusee")).assertIsDisplayed()
        regle.onNodeWithText(texte("liste_sans_code_barres")).assertIsDisplayed()
        assertEquals(
            listOf(android.Manifest.permission.CAMERA),
            shadowOf(regle.activity).lastRequestedPermission.requestedPermissions.toList(),
        )

        regle.onNodeWithText(texte("camera_autoriser")).performClick()
        val ouverte = shadowOf(regle.activity).nextStartedActivity
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS to "package:org.justcook", ouverte.action to ouverte.dataString)
    }
}
