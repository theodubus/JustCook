package org.justcook.ecrans

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.datetime.LocalDate
import org.justcook.domaine.Aliment
import org.justcook.domaine.CeQuIlReste
import org.justcook.domaine.Changement
import org.justcook.domaine.CleDeLigne
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.Geste
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.Paquet
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reponse
import org.justcook.domaine.Reste
import org.justcook.domaine.StockDuJour
import org.justcook.domaine.ceQuIlReste
import org.justcook.domaine.ecritures
import org.justcook.domaine.versEtat
import org.justcook.domaine.versQuantite
import kotlin.time.Duration.Companion.seconds

/** Le temps qu'une saisie s'annule d'un appui. */
internal val POUR_ANNULER = 10.seconds

/** Une correction qui se règle cran à cran s'écrit une fois le doigt arrêté. */
private val DOIGT_ARRETE = 1.seconds

/** Ce qui vient de s'écrire, tant qu'il s'annule d'un appui ; [nombre] mises à jour. */
internal class Note(val nombre: Int, val defaire: Defaire)

/** Une correction encore en train de se régler, dans la fiche. */
internal sealed interface Reglage {
    data class Compte(val nombre: Int) : Reglage

    /** La date de l'emballage ; aucune : l'estimation. */
    data class Date(val date: LocalDate?) : Reglage
}

/**
 * Le stock que l'accueil montre, sa fiche ouverte, et ce que fait chaque geste
 * (docs/specs/vue-du-stock.md). [prendreLaPlace] retire le message qu'une autre saisie montrait.
 */
@Stable
class MonStock internal constructor(private val atelier: Atelier, private val prendreLaPlace: () -> Unit) {
    internal var stock by mutableStateOf(StockDuJour())
        private set

    /** La langue des noms ; le catalogue la dit au démarrage. */
    internal var langue = "fr"

    internal var note by mutableStateOf<Note?>(null)
        private set

    /** La ligne dépliée en fiche, et le paquet dont elle parle. */
    private var ouverte by mutableStateOf<CleDeLigne?>(null)
    private var choisi by mutableStateOf<Paquet?>(null)

    internal var reglage by mutableStateOf<Reglage?>(null)
        private set
    private var aEcrire: Job? = null

    /** Une réponse s'écrit : la même, touchée deux fois, ne compte qu'une. */
    private var occupe = false

    /** L'écran « Ce qu'il reste » : quitté sans valider, il garde ses réponses jusqu'à la fermeture de l'app. */
    internal var reste by mutableStateOf(CeQuIlReste())
        private set

    internal fun montrer(nouveau: StockDuJour) {
        stock = nouveau
        reste = ceQuIlReste(nouveau.demandees, nouveau.parUsage, reste)
    }

    internal fun repondre(reponse: (CeQuIlReste) -> CeQuIlReste) {
        reste = reponse(reste)
    }

    /** Écrit toutes les réponses, d'un seul tenant. */
    internal fun valider() {
        val nombre = reste.reponses.size
        ecrire(reste.ecritures(), nombre)
    }

    /** L'heure a passé, ou le jour a changé. */
    internal fun relire() = atelier.faire({ stock(langue) }, ::montrer)

    internal fun estOuverte(ligne: LigneDeStock) = ligne.cle == ouverte

    /** Déplie une ligne, ou la referme. */
    internal fun toucher(ligne: LigneDeStock) {
        finirDeRegler()
        ouverte = ligne.cle.takeIf { it != ouverte }
        choisi = null
    }

    internal fun paquetChoisi(ligne: LigneDeStock): Paquet = ligne.paquets.firstOrNull { it.lot.id == choisi?.lot?.id } ?: ligne.premier

    internal fun choisir(paquet: Paquet) {
        finirDeRegler()
        choisi = paquet
    }

    internal fun dire(paquet: Paquet, etat: EtatDuPaquet) = ecrire(listOf(Ecriture(paquet.lot.id, paquet.versEtat(etat))))

    internal fun dire(paquet: Paquet, quantite: Precise) = ecrire(listOf(Ecriture(paquet.lot.id, paquet.versQuantite(quantite))))

    internal fun plusLa(paquet: Paquet) {
        // Finir le paquet rend vain le nombre qu'on y réglait.
        oublierLeReglage()
        ecrire(listOf(Ecriture(paquet.lot.id, Geste.Consommer())))
    }

    /** « – » et « + » d'un paquet qui se compte : des appuis répétés ne font qu'une correction. */
    internal fun compter(paquet: Paquet, deplus: Int) {
        val avant = (reglage as? Reglage.Compte)?.nombre ?: (paquet.affiche as? Reste.Compte)?.nombre ?: return
        regler(Reglage.Compte((avant + deplus).coerceAtLeast(0))) { compte ->
            ecrire(LigneDeStock("", listOf(paquet)).ecritures(Reponse.IlEnReste(compte.nombre)))
        }
    }

    /** Chaque cran des défileurs passe ici ; seule la dernière date s'écrit. */
    internal fun dater(paquet: Paquet, date: LocalDate?) =
        regler(Reglage.Date(date)) { corriger { dater(listOf(paquet.lot.id), it.date) } }

    private var ecrireLeReglage: (() -> Unit)? = null

    private fun <R : Reglage> regler(nouveau: R, ecrire: (R) -> Unit) {
        // Le nombre, puis la date : le premier s'écrit avant que l'autre se règle.
        if (reglage?.let { it::class } != nouveau::class) finirDeRegler()
        reglage = nouveau
        ecrireLeReglage = { ecrire(nouveau) }
        aEcrire?.cancel()
        aEcrire = atelier.plusTard(DOIGT_ARRETE, ::finirDeRegler)
    }

    /** Écrit ce qui se réglait encore : la fiche se ferme, ou l'app passe au second plan. */
    internal fun finirDeRegler() {
        val ecrire = ecrireLeReglage ?: return
        ecrireLeReglage = null
        aEcrire?.cancel()
        ecrire()
    }

    private fun oublierLeReglage() {
        aEcrire?.cancel()
        ecrireLeReglage = null
        reglage = null
    }

    internal fun deplacer(ligne: LigneDeStock, paquet: Paquet, vers: Emplacement) {
        if (vers == ligne.emplacement) return
        finirDeRegler()
        // La fiche suit son paquet.
        ouverte = ligne.cle.copy(emplacement = vers)
        choisi = paquet
        corriger { deplacer(listOf(paquet.lot.id), vers) }
    }

    /** « Ce n'est pas le bon aliment » : [aliment] prend la place, dans tous les paquets de la ligne. */
    internal fun changerAliment(ligne: LigneDeStock, aliment: Reserve.() -> Aliment, suite: (Aliment) -> Unit) {
        ouverte = null
        atelier.faire({
            val choisi = aliment()
            Triple(choisi, changerAliment(ligne.paquets.map { it.lot.id }, choisi.id), stock(langue))
        }) { (choisi, defaire, nouveau) ->
            suite(choisi)
            montrerEcrit(Note(1, defaire), nouveau)
        }
    }

    private fun ecrire(ecritures: List<Ecriture>, nombre: Int = 1) {
        if (occupe || ecritures.isEmpty()) return
        occupe = true
        atelier.faire({ noter(ecritures) to stock(langue) }) { (defaire, nouveau) ->
            occupe = false
            montrerEcrit(Note(nombre, defaire), nouveau)
        }
    }

    private fun corriger(correction: Reserve.() -> Defaire) =
        atelier.faire({ correction() to stock(langue) }) { (defaire, nouveau) -> montrerEcrit(Note(1, defaire), nouveau) }

    private fun montrerEcrit(ecrite: Note, nouveau: StockDuJour) {
        if (ecrireLeReglage == null) reglage = null
        montrer(nouveau)
        prendreLaPlace()
        note = ecrite
        atelier.plusTard(POUR_ANNULER) { oublier(ecrite) }
    }

    internal fun annuler(faite: Note) {
        oublier(faite)
        atelier.faire({
            faite.defaire.defaire()
            stock(langue)
        }, ::montrer)
    }

    /**
     * Annule un mouvement passé, depuis la fiche ou « Derniers changements ». Le
     * message de la dernière saisie s'en va : il rendrait un état d'avant.
     */
    internal fun annuler(changement: Changement) {
        finirDeRegler()
        oublier()
        atelier.faire({
            annuler(changement)
            stock(langue)
        }) { nouveau ->
            // Ce qui se réglait encore vient de s'écrire, et de se dire.
            oublier()
            montrer(nouveau)
        }
    }

    /** Le temps d'annuler est passé. */
    internal fun oublier(faite: Note? = note) {
        if (note === faite) note = null
    }
}
