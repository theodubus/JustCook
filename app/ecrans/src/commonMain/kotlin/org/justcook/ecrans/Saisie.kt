package org.justcook.ecrans

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.getString
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Categorie
import org.justcook.domaine.CodesVus
import org.justcook.domaine.Emballage
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Reglages
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.emballage
import org.justcook.domaine.estPropreAuMagasin
import org.justcook.domaine.lireCodeBarres
import org.justcook.domaine.proposer
import org.justcook.domaine.rangement
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.langue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTimedValue
import kotlin.uuid.Uuid

/** Où en est l'utilisateur. */
internal sealed interface Ecran {
    data object Accueil : Ecran

    data object Liste : Ecran

    /** Choisir l'aliment de [ligne], ou d'une ligne neuve. */
    data class Recherche(val ligne: Uuid? = null, val texte: String = "", val retour: Ecran = Accueil) : Ecran

    /** Dire de quelle famille est l'aliment que [recherche] n'a pas trouvé. */
    data class Creation(val nom: String, val recherche: Recherche) : Ecran

    data object Reglages : Ecran
}

/** Ce qu'un produit que personne n'a nommé attend de la base de produits. */
internal enum class Attente { REPONSE, RESEAU }

/** Le temps qu'un rangement s'annule d'un appui. */
private val POUR_ANNULER = 10.seconds

/** Le temps qu'une fiche touchée reste ouverte, quoi que lise la caméra. */
private val FICHE_TOUCHEE = 3.seconds

/** Le temps avant de redemander une fiche restée sans réponse. */
private val AVANT_DE_REDEMANDER = 30.seconds

/**
 * Ce que l'app montre, et ce que fait chaque geste. L'écran change aussitôt ;
 * la réserve suit dans l'ordre des gestes, dans [fond]. [portee] est celle de
 * l'app entière : tourner le téléphone ne perd rien.
 */
@Stable
class Saisie(
    ouvrir: () -> Reserve,
    private val base: BaseDeProduits,
    private val portee: CoroutineScope,
    fond: CoroutineDispatcher,
    private val langue: suspend () -> String = { getString(Res.string.langue) },
    private val horloge: Clock = Clock.System,
    private val fuseau: () -> TimeZone = TimeZone::currentSystemDefault,
) {
    private val file = fond.limitedParallelism(1)
    private val reserve by lazy(ouvrir)

    /** Un produit vient d'être lu. */
    private val lecture = Channel<Unit>(Channel.CONFLATED)
    private var recherche: Job? = null

    private var vus = CodesVus()
    private var touchee = Instant.DISTANT_PAST

    /** Le temps qu'a pris l'ouverture de la base ; aucun tant qu'elle n'est pas ouverte. */
    internal var ouverture by mutableStateOf<Duration?>(null)
        private set
    internal var ecran by mutableStateOf<Ecran>(Ecran.Accueil)
        private set
    internal var aliments by mutableStateOf<List<Aliment>>(emptyList())
        private set
    internal var categories by mutableStateOf<List<Categorie>>(emptyList())
        private set
    internal var stock by mutableStateOf<List<EnStock>>(emptyList())
        private set
    internal var liste by mutableStateOf(ListeARanger())
        private set

    /** Ce que l'app sait des aliments de la liste. */
    internal var connus by mutableStateOf<Map<Uuid, AlimentARanger>>(emptyMap())
        private set

    internal var reglages by mutableStateOf(Reglages())
        private set

    /** La dernière fiche demandée est restée sans réponse. */
    private var horsLigne by mutableStateOf(false)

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
            Depart(duree, tous, categories(), stock(), enCours, connus.associateBy { it.aliment.id }, reglages())
        }) { depart ->
            aliments = depart.aliments
            categories = depart.categories
            stock = depart.stock
            connus = depart.connus
            // Un aliment qui n'existe plus se redemande : sa ligne ne se rangerait pas.
            liste = depart.liste.copy(lignes = depart.liste.lignes.map { if (it.alimentId in connus) it else it.copy(alimentId = null) })
            reglages = depart.reglages
            ouverture = depart.duree
            chercherLesProduits()
        }
    }

    private class Depart(
        val duree: Duration,
        val aliments: List<Aliment>,
        val categories: List<Categorie>,
        val stock: List<EnStock>,
        val liste: ListeARanger,
        val connus: Map<Uuid, AlimentARanger>,
        val reglages: Reglages,
    )

    internal fun ajouter() {
        ecran = if (liste.lignes.isEmpty()) Ecran.Recherche() else Ecran.Liste
    }

    /** Ouvre la caméra, et la liste qu'elle remplit. */
    internal fun scanner() {
        ecran = Ecran.Liste
    }

    internal fun chercher(ligne: Uuid? = null) {
        ecran = Ecran.Recherche(ligne, retour = ecran)
    }

    internal fun ouvrirReglages() {
        ecran = Ecran.Reglages
    }

    internal fun regler(nouveaux: Reglages) {
        reglages = nouveaux
        enFond({ regler(nouveaux) }) {}
        // Une demande qui attend son tour ne part plus, une fois la base coupée.
        if (!nouveaux.openFoodFacts) recherche?.cancel()
        chercherLesProduits()
    }

    val peutRevenir: Boolean get() = ecran != Ecran.Accueil

    fun revenir() {
        val quitte = ecran
        ecran = when {
            quitte is Ecran.Creation -> quitte.recherche
            quitte is Ecran.Recherche -> if (liste.lignes.isEmpty()) quitte.retour else Ecran.Liste
            else -> Ecran.Accueil
        }
    }

    /** Donne [aliment] à la ligne cherchée, ou à une ligne neuve. */
    internal fun choisir(aliment: Aliment) {
        nommer((ecran as? Ecran.Recherche)?.ligne) { aliment }
        ecran = Ecran.Liste
    }

    /** Donne à cette ligne l'un des aliments entre lesquels l'app hésite. */
    internal fun trancher(ligne: Uuid, aliment: Aliment) = nommer(ligne) { aliment }

    /** Aucun aliment ne va : celui de ce [nom] se crée, une fois sa famille dite. */
    internal fun creer(nom: String) {
        val recherche = ecran as? Ecran.Recherche ?: return
        ecran = Ecran.Creation(nom, recherche.copy(texte = nom))
    }

    /** Crée l'aliment, et le donne à la ligne cherchée. */
    internal fun creerDans(categorie: Categorie) {
        val (nom, recherche) = ecran as? Ecran.Creation ?: return
        val contenu = liste.lignes.firstOrNull { it.id == recherche.ligne }?.let { it.contenuCorrige ?: it.emballage?.conditionnement }
        portee.launch {
            val langue = langue()
            nommer(recherche.ligne) { creerAliment(nom, langue, categorie, contenu) }
        }
        ecran = Ecran.Liste
    }

    private fun nommer(ligne: Uuid?, aliment: Reserve.() -> Aliment) {
        enFond({ aliment().let { it to alimentARanger(it.id) } }) { (choisi, connu) ->
            if (connu == null) return@enFond
            connaitre(connu)
            if (aliments.none { it.id == choisi.id }) aliments = aliments + choisi
            changer(
                when (ligne) {
                    null -> liste.lire(LigneARanger(Uuid.generateV7(), choisi.id, acheteLe = aujourdhui))
                    else -> liste.nommer(ligne, choisi.id)
                },
            )
        }
    }

    /** Les codes d'une image de la caméra, même sans aucun ; rend combien comptent. */
    internal fun voir(image: Set<String>): Int {
        val codes = image.mapNotNull(::lireCodeBarres).toSet()
        val heure = horloge.now()
        val neufs = vus.neufs(codes, heure)
        vus = vus.apres(codes, heure)
        neufs.forEach(::lire)
        return neufs.size
    }

    /** L'utilisateur touche la fiche : une lecture ne la refermera pas sous son doigt. */
    internal fun toucherLaFiche() {
        touchee = horloge.now()
    }

    /** Un code que la caméra a lu ; mal lu, il ne compte pas. Chaque lecture est un paquet de plus. */
    fun lire(lu: String) {
        val code = lireCodeBarres(lu) ?: return
        val ligne = LigneARanger(Uuid.generateV7(), alimentId = null, acheteLe = aujourdhui)
        val garderLaFiche = horloge.now() - touchee < FICHE_TOUCHEE
        if (estPropreAuMagasin(code)) return changer(liste.lire(ligne, garderLaFiche))
        enFond({ produitParCode(code)?.let { produit -> alimentARanger(produit.alimentId)?.let { produit.emballage() to it } } }) { range ->
            val lue = when (range) {
                null -> ligne.copy(emballage = Emballage(code), aChercher = true)
                else -> ligne.copy(emballage = range.first, alimentId = connaitre(range.second))
            }
            changer(liste.lire(lue, garderLaFiche))
            lecture.trySend(Unit)
        }
    }

    internal fun attente(ligne: LigneARanger): Attente? = when {
        !ligne.aChercher || !reglages.openFoodFacts -> null
        horsLigne -> Attente.RESEAU
        else -> Attente.REPONSE
    }

    /** Demande les fiches qui manquent, une à une, jusqu'à la dernière. */
    private fun chercherLesProduits() {
        if (recherche?.isActive == true) return
        recherche = portee.launch {
            val echecs = mutableMapOf<String, Int>()
            while (reglages.openFoodFacts) {
                // Une fiche qui échoue laisse passer les autres.
                val code = liste.codesAChercher.minByOrNull { echecs[it] ?: 0 } ?: break
                lecture.tryReceive()
                val reponse = base.chercher(code, langue())
                horsLigne = reponse == ReponseSurUnProduit.SansReponse
                when (reponse) {
                    is ReponseSurUnProduit.Trouve -> completer(reponse)
                    ReponseSurUnProduit.Inconnu -> changer(liste.sansFiche(code))
                    ReponseSurUnProduit.SansReponse -> {
                        echecs[code] = (echecs[code] ?: 0) + 1
                        // Un produit de plus vaut un nouvel essai : le réseau est peut-être revenu.
                        withTimeoutOrNull(AVANT_DE_REDEMANDER) { lecture.receive() }
                    }
                }
            }
        }
    }

    private suspend fun completer(trouve: ReponseSurUnProduit.Trouve) {
        val langue = langue()
        val (proposes, sur) = withContext(file) {
            val proposes = aliments.proposer(trouve.noms, langue)
            proposes to proposes.sur?.let(reserve::alimentARanger)
        }
        sur?.let(::connaitre)
        changer(liste.completer(trouve, proposes))
    }

    private fun connaitre(connu: AlimentARanger): Uuid {
        connus = connus + (connu.aliment.id to connu)
        return connu.aliment.id
    }

    internal fun corriger(ligne: Uuid, correction: (LigneARanger) -> LigneARanger) {
        toucherLaFiche()
        changer(liste.corriger(ligne, correction))
    }

    internal fun ouvrir(ligne: Uuid) {
        toucherLaFiche()
        changer(liste.ouvrir(ligne))
    }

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
            // Une fiche peut être arrivée pendant l'annulation.
            changer(liste.reprendre(rendue))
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
        chercherLesProduits()
    }

    private fun <T> enFond(travail: Reserve.() -> T, suite: (T) -> Unit) {
        portee.launch { suite(withContext(file) { reserve.travail() }) }
    }
}
