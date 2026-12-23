package org.justcook.connecteurs

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Jamais plus de [demandes] dans une même [fenetre], où qu'elle commence ; au-delà, chacune attend son tour. */
internal class Quota(private val demandes: Int, private val fenetre: Duration, private val temps: TimeSource) {
    private val file = Mutex()
    private val passees = ArrayDeque<TimeMark>()

    suspend fun attendreSonTour() = file.withLock {
        if (passees.size == demandes) delay(fenetre - passees.first().elapsedNow())
        // Retirée une fois l'attente finie : une demande abandonnée n'ouvre pas de place.
        if (passees.size == demandes) passees.removeFirst()
        passees.addLast(temps.markNow())
    }
}
