package org.justcook.ecrans

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Defileur
import org.justcook.domaine.Dlc
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.tourner
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.defileur_annee
import org.justcook.ecrans.ressources.defileur_annee_apres
import org.justcook.ecrans.ressources.defileur_annee_avant
import org.justcook.ecrans.ressources.defileur_jour
import org.justcook.ecrans.ressources.defileur_jour_apres
import org.justcook.ecrans.ressources.defileur_jour_avant
import org.justcook.ecrans.ressources.defileur_mois
import org.justcook.ecrans.ressources.defileur_mois_apres
import org.justcook.ecrans.ressources.defileur_mois_avant
import org.justcook.ecrans.ressources.fiche_estime
import org.justcook.ecrans.ressources.fiche_pas_d_estimation
import org.justcook.ecrans.ressources.jours
import org.justcook.ecrans.ressources.mois
import kotlin.math.abs
import kotlin.math.roundToInt

// La date d'une fiche, par trois défileurs qui tournent chacun à part
// (docs/specs/ecran-de-validation.md).

/** Les noms d'un défileur, pour le lecteur d'écran. */
private class Noms(val nom: StringResource, val avant: StringResource, val apres: StringResource)

private fun Defileur.noms() = when (this) {
    Defileur.JOUR -> Noms(Res.string.defileur_jour, Res.string.defileur_jour_avant, Res.string.defileur_jour_apres)
    Defileur.MOIS -> Noms(Res.string.defileur_mois, Res.string.defileur_mois_avant, Res.string.defileur_mois_apres)
    Defileur.ANNEE -> Noms(Res.string.defileur_annee, Res.string.defileur_annee_avant, Res.string.defileur_annee_apres)
}

/**
 * Le geste en cours, un seul pour les trois défileurs : en toucher un arrête
 * l'élan d'un autre, là où il en est.
 */
private class Geste(private val portee: CoroutineScope) {
    var defileur by mutableStateOf<Defileur?>(null)
        private set

    /** De combien le doigt, puis l'élan, a fait glisser le défileur, en pixels. */
    var glisse by mutableFloatStateOf(0f)
    private var elan: Job? = null

    fun commencer(touche: Defileur) {
        arreter()
        defileur = touche
    }

    fun lancer(mouvement: suspend () -> Unit) {
        elan = portee.launch {
            mouvement()
            arreter()
        }
    }

    fun arreter() {
        elan?.cancel()
        glisse = 0f
        defileur = null
    }
}

/**
 * Montre la date [dlc], ou celle du jour, grisée, là où rien ne l'estime.
 * [changer] est appelé à chaque cran : ce qui s'affiche est toujours ce qui se
 * range, même si l'écran se ferme pendant l'élan. Revenu à son départ, un
 * défileur rend la date [corrigee] d'avant le geste, qu'il y en ait une ou non.
 */
@Composable
internal fun DateParDefileurs(dlc: Dlc?, corrigee: LocalDate?, aujourdhui: LocalDate, changer: (LocalDate?) -> Unit) {
    val date = dlc?.date ?: aujourdhui
    val portee = rememberCoroutineScope()
    val geste = remember { Geste(portee) }
    var depart by remember { mutableStateOf(date) }
    var avant by remember { mutableStateOf(corrigee) }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (dlc == null) "" else stringArrayResource(Res.array.jours).getOrElse(date.dayOfWeek.ordinal) { "" })
            Text(
                when (dlc?.nature) {
                    null -> stringResource(Res.string.fiche_pas_d_estimation)
                    NatureDlc.ESTIMEE -> stringResource(Res.string.fiche_estime, echeance(date, aujourdhui))
                    NatureDlc.REELLE -> echeance(date, aujourdhui)
                },
            )
        }
        Row(Modifier.fillMaxWidth().alpha(if (dlc == null) 0.5f else 1f)) {
            for (defileur in Defileur.entries) {
                Roue(
                    defileur = defileur,
                    date = date,
                    aujourdhui = aujourdhui,
                    geste = geste,
                    modifier = Modifier.weight(1f),
                    commencer = {
                        depart = date
                        avant = corrigee
                    },
                    // Toujours depuis le départ : passer sur février ne perd pas le 31.
                    tourner = { crans ->
                        val tournee = depart.tourner(defileur, crans, aujourdhui)
                        val voulue = if (tournee == depart) avant else tournee
                        if (voulue != corrigee) changer(voulue)
                    },
                    avancer = { crans -> changer(date.tourner(defileur, crans, aujourdhui)) },
                )
            }
        }
    }
}

@Composable
private fun LocalDate.valeur(defileur: Defileur): String = when (defileur) {
    Defileur.JOUR -> day.toString()
    Defileur.MOIS -> stringArrayResource(Res.array.mois).getOrElse(month.number - 1) { "" }
    Defileur.ANNEE -> year.toString()
}

private val HAUTEUR = 48.dp

/** Un défileur : trois valeurs, celle du milieu choisie. Toucher celle du dessus ou du dessous avance d'un cran. */
@Composable
private fun Roue(
    defileur: Defileur,
    date: LocalDate,
    aujourdhui: LocalDate,
    geste: Geste,
    commencer: () -> Unit,
    tourner: (Int) -> Unit,
    avancer: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val noms = defileur.noms()
    val pas = with(LocalDensity.current) { HAUTEUR.toPx() }
    val auCran by rememberUpdatedState(tourner)
    val glisse = if (geste.defileur == defileur) geste.glisse else 0f

    fun glisserA(total: Float) {
        geste.glisse = total
        auCran(-(total / pas).roundToInt())
    }

    Box(
        modifier
            .height(HAUTEUR * 3)
            .clipToBounds()
            .draggable(
                state = rememberDraggableState { delta -> if (geste.defileur == defileur) glisserA(geste.glisse + delta) },
                orientation = Orientation.Vertical,
                onDragStarted = {
                    geste.commencer(defileur)
                    commencer()
                },
                onDragStopped = { vitesse ->
                    if (geste.defileur == defileur) {
                        geste.lancer {
                            AnimationState(geste.glisse, vitesse).animateDecay(exponentialDecay(frictionMultiplier = 2f)) { glisserA(value) }
                            animate(geste.glisse, (geste.glisse / pas).roundToInt() * pas) { valeur, _ -> geste.glisse = valeur }
                        }
                    }
                },
            ),
    ) {
        val reste = glisse + (-(glisse / pas).roundToInt()) * pas
        // Cinq valeurs, pour qu'aucun bord ne reste vide pendant que le doigt glisse.
        Column(Modifier.wrapContentHeight(Alignment.CenterVertically, unbounded = true).graphicsLayer { translationY = reste }) {
            for (rang in -2..2) {
                val voisine = date.tourner(defileur, rang, aujourdhui)
                val texte = voisine.valeur(defileur)
                // Au bout des années, il n'y a pas de voisine.
                val absente = rang != 0 && voisine == date
                val nom = stringResource(if (rang < 0) noms.avant else noms.apres, texte)
                val titre = stringResource(noms.nom)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().height(HAUTEUR).then(
                        when {
                            absente || abs(rang) > 1 -> Modifier.clearAndSetSemantics {}
                            rang == 0 -> Modifier.semantics(mergeDescendants = true) {
                                contentDescription = titre
                                stateDescription = texte
                            }
                            else -> Modifier.clickable {
                                geste.arreter()
                                avancer(rang)
                            }.semantics { contentDescription = nom }
                        },
                    ),
                ) {
                    if (!absente) {
                        Text(
                            texte,
                            maxLines = 1,
                            fontWeight = if (rang == 0) FontWeight.Bold else null,
                            color = if (rang == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        HorizontalDivider(Modifier.graphicsLayer { translationY = pas })
        HorizontalDivider(Modifier.graphicsLayer { translationY = 2 * pas })
    }
}
