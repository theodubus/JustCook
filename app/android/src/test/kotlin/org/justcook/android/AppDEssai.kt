package org.justcook.android

import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.ecrans.BaseDeProduits

/** L'app, dont la base de produits répond ce que l'essai lui a dit, et rien au-dehors. */
class AppDEssai : JustCook() {
    val reponses = mutableMapOf<String, ReponseSurUnProduit>()

    override fun baseDeProduits() = BaseDeProduits { code, _ -> reponses[code] ?: ReponseSurUnProduit.SansReponse }
}
