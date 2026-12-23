package org.justcook.ecrans

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.rangement
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue
import kotlin.uuid.Uuid

/** Où en est l'utilisateur. */
internal sealed interface Ecran {
    data object Accueil : Ecran

    data object Liste : Ecran

    /** Choisir l'aliment de [ligne], ou d'une ligne neuve. */
    data class Recherche(val ligne: Uuid? = null) : Ecran
}

/** Le temps qu'un rangement s'annule d'un appui. */
private val POUR_ANNULER = 10.seconds

/**
 * Ce que l'app montre, et ce que fait chaque geste. L'écran change aussitôt ;
 * la réserve suit dans l'ordre des gestes, dans [fond]. [portee] est celle de
 * l'app entière : tourner le téléphone ne perd rien.
 */
@Stable
class Saisie(
    ouvrir: () -> Reserve,
    private val portee: CoroutineScope,
    fond: CoroutineDispatcher,
    private val horloge: Clock = Clock.System,
    private val fuseau: () -> TimeZone = TimeZone::currentSystemDefault,
) {
    private val file = fond.limitedParallelism(1)
    private val reserve by lazy(ouvrir)

    /** Le temps qu'a pris l'ouverture de la base ; aucun tant qu'elle n'est pas ouverte. */
    internal var ouverture by mutableStateOf<Duration?>(null)
        private set
    internal var ecran by mutableStateOf<Ecran>(Ecran.Accueil)
        private set
    internal var aliments by mutableStateOf<List<Aliment>>(emptyList())
        private set
    internal var stock by mutableStateOf<List<EnStock>>(emptyList())
        private set
    internal var liste by mutableStateOf(ListeARanger())
        private set

    /** Ce que l'app sait des aliments de la liste. */
    internal var connus by mutableStateOf<Map<Uuid, AlimentARanger>>(emptyMap())
        private set

    /** Le dernier rangement, tant qu'il s'annule d'un appui. */
    internal var rangee by mutableStateOf<Rangee?>(null)
        private set

    internal val aujourdhui: LocalDate get() = horloge.todayIn(fuseau())

    /** Ce que le bouton « Ranger » compte. */
    internal val paquetsPrets: Int
        get() = liste.pretes.sumOf { ligne -> connus[ligne.alimentId]?.let { ligne.rangement(it).paquets } ?: 0 }

    /** Ouvre la base, et reprend la liste laissée en cours. */
    fun demarrer() {
        enFond({
            val (tous, duree) = measureTimedValue { aliments() }
            val enCours = listeEnCours()
            val connus = enCours.pretes.mapNotNull { it.alimentId }.distinct().mapNotNull { alimentARanger(it) }
            Depart(duree, tous, stock(), enCours, connus.associateBy { it.aliment.id })
        }) { depart ->
            aliments = depart.aliments
            stock = depart.stock
            connus = depart.connus
            // Un aliment qui n'existe plus se redemande : sa ligne ne se rangerait pas.
            liste = depart.liste.copy(lignes = depart.liste.lignes.map { if (it.alimentId in connus) it else it.copy(alimentId = null) })
            ouverture = depart.duree
        }
    }

    private class Depart(
        val duree: Duration,
        val aliments: List<Aliment>,
        val stock: List<EnStock>,
        val liste: ListeARanger,
        val connus: Map<Uuid, AlimentARanger>,
    )

    internal fun ajouter() {
        ecran = if (liste.lignes.isEmpty()) Ecran.Recherche() else Ecran.Liste
    }

    internal fun chercher(ligne: Uuid? = null) {
        ecran = Ecran.Recherche(ligne)
    }

    val peutRevenir: Boolean get() = ecran != Ecran.Accueil

    fun revenir() {
        ecran = if (ecran is Ecran.Recherche && liste.lignes.isNotEmpty()) Ecran.Liste else Ecran.Accueil
    }

    /** Donne [aliment] à la ligne cherchée, ou à une ligne neuve. */
    internal fun choisir(aliment: Aliment) {
        val ligne = (ecran as? Ecran.Recherche)?.ligne
        ecran = Ecran.Liste
        enFond({ alimentARanger(aliment.id) }) { connu ->
            if (connu == null) return@enFond
            connus = connus + (aliment.id to connu)
            changer(
                when (ligne) {
                    null -> liste.lire(LigneARanger(Uuid.generateV7(), aliment.id, acheteLe = aujourdhui))
                    else -> liste.corriger(ligne) { it.copy(alimentId = aliment.id) }
                },
            )
        }
    }

    internal fun corriger(ligne: Uuid, correction: (LigneARanger) -> LigneARanger) = changer(liste.corriger(ligne, correction))

    internal fun ouvrir(ligne: Uuid) = changer(liste.ouvrir(ligne))

    internal fun retirer(ligne: Uuid) = changer(liste.retirer(ligne))

    internal fun vider() {
        changer(ListeARanger())
        ecran = Ecran.Accueil
    }

    internal fun ranger() {
        val aRanger = liste
        if (aRanger.pretes.isEmpty()) return
        liste = aRanger.rangee()
        ecran = Ecran.Accueil
        enFond({ ranger(aRanger) to stock() }) { (faite, enStock) ->
            rangee = faite
            stock = enStock
            portee.launch {
                delay(POUR_ANNULER)
                oublier(faite)
            }
        }
    }

    internal fun annuler(faite: Rangee) {
        rangee = null
        ecran = Ecran.Liste
        enFond({ faite.annuler() to stock() }) { (rendue, enStock) ->
            liste = rendue
            stock = enStock
        }
    }

    /** Le temps d'annuler est passé. */
    internal fun oublier(faite: Rangee) {
        if (rangee === faite) rangee = null
    }

    private fun changer(nouvelle: ListeARanger) {
        liste = nouvelle
        enFond({ garder(nouvelle) }) {}
    }

    private fun <T> enFond(travail: Reserve.() -> T, suite: (T) -> Unit) {
        portee.launch { suite(withContext(file) { reserve.travail() }) }
    }
}
