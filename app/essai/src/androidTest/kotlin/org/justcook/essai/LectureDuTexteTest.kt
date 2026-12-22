package org.justcook.essai

import android.graphics.BitmapFactory
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Le vrai lecteur de texte, sur des tickets fictifs : les libellés retrouvent leur prix. */
@RunWith(AndroidJUnit4::class)
class LectureDuTexteTest {
    @Test
    fun les_libelles_se_lisent_avec_leur_prix() = runBlocking {
        val images = InstrumentationRegistry.getInstrumentation().context.assets
        for (nom in listOf("super-u", "lidl", "carrefour", "intermarche")) {
            val lignes = enLignes(texteDe(images.open("$nom.jpg").use { BitmapFactory.decodeStream(it) }))
            lignes.forEach { Log.i("LECTURE", "$nom|$it") }
            assertTrue("$nom : $lignes", lignes.count { Regex(""".*[A-Za-z]{3}.*\d[,.]\d\d$""").matches(it) } >= 9)
        }
    }
}
