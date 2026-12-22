package org.justcook.essai

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** L'app s'ouvre : la première version d'un prototype de novembre plantait au lancement (J-2026-11-08-D). */
@RunWith(RobolectricTestRunner::class)
class LancementTest {
    @get:Rule
    val regle = createAndroidComposeRule<Activite>()

    @Test
    fun l_app_s_ouvre_et_propose_de_telecharger_le_modele() {
        regle.onNodeWithText("Télécharger").assertIsDisplayed().assertIsEnabled()
        regle.onNodeWithText("Copier le relevé").performScrollTo().assertIsDisplayed()
    }
}
