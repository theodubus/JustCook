package org.justcook.ecrans

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration

/** Ce qui touche à la réserve se fait hors du fil de l'écran, un geste après l'autre, dans leur ordre. */
internal class Atelier(ouvrir: () -> Reserve, private val portee: CoroutineScope, fond: CoroutineDispatcher) {
    private val file = fond.limitedParallelism(1)
    private val reserve by lazy(ouvrir)

    fun <T> faire(travail: Reserve.() -> T, suite: (T) -> Unit = {}) {
        portee.launch { suite(attendre(travail)) }
    }

    suspend fun <T> attendre(travail: Reserve.() -> T): T = withContext(file) { reserve.travail() }

    fun plusTard(delai: Duration, action: () -> Unit): Job = portee.launch {
        delay(delai)
        action()
    }
}
