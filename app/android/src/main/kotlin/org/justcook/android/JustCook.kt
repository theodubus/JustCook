package org.justcook.android

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import org.justcook.connecteurs.OpenFoodFacts
import org.justcook.connecteurs.telecharger
import org.justcook.ecrans.BaseDeProduits
import org.justcook.ecrans.Camera
import org.justcook.ecrans.Saisie
import org.justcook.stockage.ouvrirStockage
import kotlin.time.Clock

/** L'app sur Android. Elle garde la saisie en cours : tourner le téléphone recrée l'activité, pas elle. */
open class JustCook : Application() {
    /** La base de produits, que les essais remplacent. */
    protected open fun baseDeProduits(): BaseDeProduits {
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        return BaseDeProduits(OpenFoodFacts(version, ::telecharger)::chercher)
    }

    /** La caméra, que les essais remplacent. */
    open val camera: Camera = CameraDuTelephone().let { telephone -> { voir, refusee -> telephone.Montrer(voir, refusee) } }

    val saisie by lazy {
        Saisie(
            ouvrir = { ReserveDeLAppareil(ouvrirStockage(this, Clock.System.now()), Clock.System) },
            base = baseDeProduits(),
            portee = MainScope(),
            fond = Dispatchers.IO,
        ).apply { demarrer() }
    }
}
