package org.justcook.android

import androidx.compose.runtime.SideEffect
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.ecrans.BaseDeProduits
import org.justcook.ecrans.Camera

/** L'app, dont la caméra voit et la base de produits répond ce que l'essai leur dit, et rien au-dehors. */
class AppDEssai : JustCook() {
    val reponses = mutableMapOf<String, ReponseSurUnProduit>()

    /** Montre une image à l'app ; rien tant que la caméra n'est pas à l'écran. */
    var montrer: ((Set<String>) -> Unit)? = null
        private set

    override val camera: Camera = { voir, _ -> SideEffect { montrer = voir } }

    override fun baseDeProduits() = BaseDeProduits { code, _ -> reponses[code] ?: ReponseSurUnProduit.SansReponse }
}
