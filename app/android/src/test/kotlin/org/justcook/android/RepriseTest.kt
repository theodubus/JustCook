package org.justcook.android

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.stockage.garder
import org.justcook.stockage.ouvrirStockage
import org.robolectric.RobolectricTestRunner
import kotlin.time.Clock
import kotlin.uuid.Uuid

/** L'app tuée par Android au milieu d'une liste la retrouve à l'ouverture suivante. */
@RunWith(RobolectricTestRunner::class)
class RepriseTest {
    @get:Rule
    val regle = createEmptyComposeRule()

    @Test
    fun une_liste_laissee_en_cours_se_reprend() {
        val contexte = ApplicationProvider.getApplicationContext<Application>()
        ouvrirStockage(contexte, Clock.System.now()).run {
            val beurre = aliments().single { it.cle == "beurre-doux" }
            fun ligne(aliment: Uuid) = LigneARanger(Uuid.generateV7(), aliment, acheteLe = LocalDate(2026, 12, 23))
            // Le second aliment n'existe plus : sa ligne le redemande.
            garder(ListeARanger(listOf(ligne(beurre.id), ligne(Uuid.generateV7()))))
        }

        ActivityScenario.launch(ActivitePrincipale::class.java)

        regle.attendre(texte("accueil_reprendre.other", 2))
        regle.onNodeWithText(texte("accueil_reprendre.other", 2)).performClick()
        regle.onNodeWithText("Beurre doux").assertIsDisplayed()
        regle.onNodeWithText(texte("fiche_quel_aliment")).assertIsDisplayed()
        regle.onNodeWithText(texte("liste_ranger.one", 1)).assertIsDisplayed()
    }
}
