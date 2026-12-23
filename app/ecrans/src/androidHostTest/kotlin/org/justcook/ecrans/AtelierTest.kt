package org.justcook.ecrans

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.justcook.domaine.Reglages
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** Ce qui touche à la réserve : une fois ouverte, un geste après l'autre. */
class AtelierTest {
    private val faits = mutableListOf<String>()

    /** Une réserve qui ne sait que ses réglages. */
    private val reserve = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Reserve::class.java)) { _, methode, _ ->
        check(methode.name == "reglages") { "pas attendu : ${methode.name}" }
        Reglages()
    } as Reserve

    @Test
    fun faire_ouvre_la_reserve_une_fois_et_garde_l_ordre_des_gestes() = runTest {
        val atelier = Atelier({ reserve.also { faits += "ouverte" } }, backgroundScope, StandardTestDispatcher(testScheduler))
        assertEquals(emptyList(), faits)
        for (geste in listOf("un", "deux")) atelier.faire({ reglages().also { faits += geste } }) { faits += "suite $geste" }
        runCurrent()
        assertEquals(listOf("ouverte", "un", "deux"), faits.filterNot { it.startsWith("suite") })
        assertEquals(listOf("suite un", "suite deux"), faits.filter { it.startsWith("suite") })
    }

    @Test
    fun plusTard_attend_son_delai_et_s_annule() = runTest {
        val atelier = Atelier({ reserve }, backgroundScope, StandardTestDispatcher(testScheduler))
        atelier.plusTard(1.seconds) { faits += "fait" }
        atelier.plusTard(1.seconds) { faits += "annulé" }.cancel()
        advanceTimeBy(1.seconds)
        assertEquals(emptyList(), faits)
        advanceTimeBy(1.milliseconds)
        assertEquals(listOf("fait"), faits)
    }
}
