package org.justcook.android

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import org.justcook.ecrans.Saisie
import org.justcook.stockage.ouvrirStockage
import kotlin.time.Clock

/** L'app sur Android. Elle garde la saisie en cours : tourner le téléphone recrée l'activité, pas elle. */
class JustCook : Application() {
    val saisie by lazy {
        Saisie(
            ouvrir = { ReserveDeLAppareil(ouvrirStockage(this, Clock.System.now()), Clock.System) },
            portee = MainScope(),
            fond = Dispatchers.IO,
        ).apply { demarrer() }
    }
}
