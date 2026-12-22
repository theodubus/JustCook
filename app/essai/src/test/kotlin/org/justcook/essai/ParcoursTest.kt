package org.justcook.essai

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.speech.SpeechRecognizer
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowAudioRecord
import org.robolectric.shadows.ShadowSpeechRecognizer
import java.io.File
import java.util.concurrent.TimeUnit

/** Le parcours de Théo, de bout en bout, avec un faux modèle : ni l'écran ni le relevé ne plantent. */
@RunWith(RobolectricTestRunner::class)
class ParcoursTest {
    @get:Rule
    val regle = createEmptyComposeRule()

    private class Faux : Questions {
        override suspend fun demander(question: Question, regle: String?, exemple: Pair<String, String>?, surTexte: (String) -> Boolean): Reponse {
            val reponse = when {
                question.son != null -> "J'ai fini le kombucha."
                question.texte.startsWith(Textes.MOUVEMENTS) -> "fini;kombucha;?"
                question.photo != null -> "rutabaga;1;1kg\ntopinambour;2;?"
                else -> "1;rutabaga\n2;topinambour"
            }
            surTexte(reponse.take(12))
            surTexte(reponse)
            return Reponse(reponse, 2.0, 1.0, 9)
        }
        override fun close() = Unit
    }

    @Test
    fun un_ticket_puis_une_phrase_donnent_un_releve_sans_leur_contenu() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        File(app.noBackupFilesDir, "gemma-4-E2B-it.litertlm").writeText("faux")
        Essai.fabrique = { _, _, _ -> Faux() }
        Essai.lecteur = { listOf(Morceau("RUTABAG 1KG", 10f, 10f, 20f), Morceau("TOPINAMB", 10f, 60f, 20f)) }
        ShadowAudioRecord.setSourceProvider {
            object : ShadowAudioRecord.AudioRecordSource {
                override fun readInByteArray(son: ByteArray, debut: Int, taille: Int, attend: Boolean): Int = taille.also { Thread.sleep(20) }
            }
        }
        val photo = File(app.cacheDir, "photo.png").also { f -> f.outputStream().use { Bitmap.createBitmap(60, 90, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 90, it) } }
        lateinit var essai: Essai
        ActivityScenario.launch(Activite::class.java).use { scene ->
            attendre("Charger (GPU)")
            regle.onNodeWithText("Charger (GPU)").performClick()
            attendre("Modèle prêt sur GPU.")
            scene.onActivity { essai = androidx.lifecycle.ViewModelProvider(it)[Essai::class.java] }

            scene.onActivity { essai.lireTicket(Uri.fromFile(photo)) }
            attendre("rutabaga   (RUTABAG 1KG)")
            attendre("topinambour   (2)")
            regle.onNodeWithText("topinambour   (TOPINAMB)").performScrollTo().performClick()
            regle.onAllNodesWithText("+")[0].performScrollTo().performClick()
            regle.onNodeWithText("Aliments oubliés : 1").assertIsDisplayed()
            assertTrue(essai.texteDuReleve(), "2 aliments dont 1 faux, 1 oubliés" in essai.texteDuReleve())

            regle.onNodeWithText("Dire à Gemma").performScrollTo().performClick()
            attendre("J'ai fini de parler")
            regle.onNodeWithText("J'ai fini de parler").performScrollTo().performClick()
            attendre("fini;kombucha;?")
            regle.onAllNodesWithText("Juste")[0].performScrollTo().performClick()
            val releve = essai.texteDuReleve()
            assertTrue(releve, "phrase, Gemma : 2,0 s, 9 jetons, GPU, juste" in releve)
            assertTrue(releve, "ticket, photo : 2,0 s" in releve || "ticket, photo : 2,1 s" in releve)
            for (lu in listOf("rutaba", "topinamb", "kombucha", "1KG")) assertFalse(lu, releve.contains(lu, ignoreCase = true))
            regle.onNodeWithText("Tout effacer").performScrollTo().performClick()
            regle.onNodeWithText("Dire au téléphone").performScrollTo().performClick()
            attendre("J'écoute…")
            scene.onActivity {
                val oreille = Shadow.extract<ShadowSpeechRecognizer>(ShadowSpeechRecognizer.getLatestSpeechRecognizer())
                oreille.triggerOnEndOfSpeech()
                oreille.triggerOnResults(Bundle().apply { putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, arrayListOf("j'ai fini le kombucha")) })
            }
            attendre("j'ai fini le kombucha")
            assertTrue(essai.texteDuReleve(), "phrase, téléphone : 0,0 s, non jugé" in essai.texteDuReleve())

            // Une reconnaissance muette ne bloque pas l'app.
            regle.onNodeWithText("Dire au téléphone").performScrollTo().performClick()
            attendre("J'ai fini de parler")
            regle.onNodeWithText("J'ai fini de parler").performScrollTo().performClick()
            shadowOf(Looper.getMainLooper()).idleFor(11, TimeUnit.SECONDS)
            attendre("la reconnaissance du téléphone ne répond pas")

            // Un téléphone sans reconnaissance locale laisse la phrase à Gemma.
            ShadowSpeechRecognizer.setIsOnDeviceRecognitionAvailable(false)
            regle.onNodeWithText("Dire au téléphone").performScrollTo().performClick()
            attendre("ce téléphone n'a pas de reconnaissance vocale locale")
            regle.onNodeWithText("Dire à Gemma").performScrollTo().performClick()
            attendre("J'ai fini de parler")
            regle.onNodeWithText("J'ai fini de parler").performScrollTo().performClick()
            attendre("J'ai fini le kombucha.")
        }
    }

    private fun attendre(texte: String) = try {
        regle.waitUntil(10_000) { regle.onAllNodesWithText(texte).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: Throwable) {
        throw AssertionError("« $texte » n'est pas à l'écran :\n" + regle.onAllNodes(isRoot()).printToString(12), e)
    }
}
