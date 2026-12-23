package org.justcook.android

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.justcook.domaine.Emplacement
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Quantite.Precise
import org.justcook.stockage.ouvrirStockage
import org.justcook.stockage.ranger
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.uuid.Uuid

/** Un aliment livré avec l'app, par sa clé, à ranger sans passer par l'écran. */
internal data class ARanger(val cle: String, val emplacement: Emplacement, val nombre: Int = 1, val contenu: Precise? = null)

/** Range ces aliments comme l'app l'aurait fait il y a quelque temps ([depuis]), dans la base de l'essai. */
internal fun remplirLeStock(vararg produits: ARanger, depuis: Duration = 0.days) {
    val heure = Clock.System.now() - depuis
    val jour = heure.toLocalDateTime(TimeZone.currentSystemDefault()).date
    ouvrirStockage(ApplicationProvider.getApplicationContext<Application>(), heure).run {
        val aliments = aliments().associateBy { it.cle }
        ranger(
            ListeARanger(
                produits.map {
                    LigneARanger(
                        id = Uuid.generateV7(),
                        alimentId = aliments.getValue(it.cle).id,
                        acheteLe = jour,
                        nombre = it.nombre,
                        emplacementCorrige = it.emplacement,
                        contenuCorrige = it.contenu,
                    )
                },
            ),
            heure,
        )
    }
}

/** L'app passe au second plan, puis revient : elle relit son stock. */
internal fun ActivityScenario<*>.quitterEtRevenir() {
    moveToState(Lifecycle.State.CREATED)
    moveToState(Lifecycle.State.RESUMED)
}
