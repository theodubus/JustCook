package org.justcook.domaine

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Le lot, passé [vers] un autre emplacement (docs/specs/vue-du-stock.md, règles
 * 18 à 20). Congelé ou décongelé, il se garde à compter de ce jour, et la date
 * lue sur l'emballage ne vaut plus ; le jour de l'achat, c'est une erreur qui se
 * corrige, et rien ne s'efface.
 */
fun Lot.deplacer(vers: Emplacement, heure: Instant, fuseau: TimeZone): Lot {
    val aujourdhui = heure.toLocalDateTime(fuseau).date
    val changeDeFroid = vers != emplacement && Emplacement.CONGELATEUR in listOf(vers, emplacement)
    val deplace = copy(emplacement = vers)
    if (!changeDeFroid || acheteLe == aujourdhui) return deplace
    return deplace.copy(dlc = null, gardeDepuis = aujourdhui, ouvertLe = ouvertLe?.let { aujourdhui })
}
