package org.justcook.essai

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Debug
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.hypot

/** Une lecture à l'écran : son contenu n'est que là, jamais dans le relevé. */
data class Vue(
    val rang: Int,
    val titre: String,
    val lignes: List<Ligne> = emptyList(),
    val texte: String = "",
    val fausses: Set<Int> = emptySet(),
    val enCours: Boolean = false,
)

/** L'état de l'app d'essai et ses actions. */
class Essai(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("essai", Context.MODE_PRIVATE)
    private val cible = File(app.noBackupFilesDir, "gemma-4-E2B-it.litertlm")
    private var modele: Questions? = null
    private var enregistreur: Enregistreur? = null
    private var photo: Bitmap? = null
    private var numero = 0

    @Volatile private var stop = false

    var releve by mutableStateOf(lireReleve())
        private set
    val vues = mutableStateListOf<Vue>()
    var etat by mutableStateOf(if (cible.exists()) "Modèle téléchargé, à charger." else "Modèle à télécharger (2,5 Go, en Wi-Fi).")
        private set
    var telecharge by mutableStateOf(cible.exists())
        private set
    var reglage by mutableStateOf<Reglage?>(null)
        private set
    var occupe by mutableStateOf(false)
        private set
    var ecoute by mutableStateOf(false)
        private set
    var aUnePhoto by mutableStateOf(false)
        private set
    var erreur by mutableStateOf(prefs.getString("plantage", null)?.let { "L'app s'est fermée la dernière fois : $it" })
        private set

    init {
        prefs.edit().remove("plantage").apply()
        numero = releve.mesures.maxOfOrNull { it.essai } ?: 0
    }

    fun telecharger() = travail {
        telecharger(GEMMA, cible) { octets -> etat = "Téléchargement : ${octets * 100 / GEMMA.taille} %" }
        telecharge = true
        etat = "Modèle téléchargé, à charger."
    }

    fun charger(voulu: Reglage) = travail {
        etat = "Chargement sur ${voulu.titre}, jusqu'à une minute la première fois…"
        modele?.close()
        modele = null
        reglage = null
        val debut = System.nanoTime()
        try {
            modele = fabrique(cible.path, getApplication<Application>().cacheDir.path, voulu)
        } catch (e: Exception) {
            etat = "Le modèle ne se charge pas sur ${voulu.titre}."
            throw e
        }
        val secondes = (System.nanoTime() - debut) / 1e9
        changer { copy(chargements = chargements + Chargement(voulu, secondes, (Debug.getPss() / 1024).toInt())) }
        reglage = voulu
        etat = "Modèle prêt sur ${voulu.titre}."
    }

    /** Un nouveau ticket : les deux lectures courtes s'enchaînent. */
    fun lireTicket(source: Uri) = travail {
        val octets = getApplication<Application>().contentResolver.openInputStream(source)?.use { it.readBytes() } ?: error("la photo ne s'ouvre pas")
        val image = ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(octets))) { d, info, _ ->
            d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val grand = maxOf(info.size.width, info.size.height)
            if (grand > 3000) d.setTargetSize(info.size.width * 3000 / grand, info.size.height * 3000 / grand)
        }
        photo = image
        aUnePhoto = true
        nouvelEssai()
        lire(Consigne.TEXTE, image)
        if (!stop) lire(Consigne.PHOTO, image)
    }

    /** La lecture longue, sur le ticket en place. */
    fun lireEnJson() = travail { photo?.let { lire(Consigne.JSON, it) } }

    private suspend fun lire(consigne: Consigne, image: Bitmap) {
        val outil = modele ?: return
        val debut = System.nanoTime()
        val texte = if (consigne == Consigne.TEXTE) {
            sansDetails(enLignes(lecteur(image))).also { noter(Cle.OCR, (System.nanoTime() - debut) / 1e9) }
        } else {
            emptyList()
        }
        if (consigne == Consigne.TEXTE && texte.isEmpty()) error("aucun texte lu sur la photo")
        val avant = (System.nanoTime() - debut) / 1e9
        val place = ajouter(Vue(-1, consigne.titre, enCours = true))
        val surTexte = { t: String -> vues[place] = vues[place].copy(lignes = consigne.lire(t, texte)); !stop }
        val reponse = when (consigne) {
            Consigne.TEXTE -> outil.demander(
                Question(numeroter(texte)), Textes.TICKET_REGLE,
                Textes.TICKET_EXEMPLE to Textes.TICKET_EXEMPLE_REPONSE, surTexte,
            )
            Consigne.PHOTO -> outil.demander(Question(Textes.TICKET_PHOTO, photo = image.enJpeg()), surTexte = surTexte)
            Consigne.JSON -> outil.demander(Question(Textes.TICKET_JSON, photo = image.enJpeg()), surTexte = surTexte)
        }
        val lignes = consigne.lire(reponse.texte, texte)
        val cle = when (consigne) {
            Consigne.TEXTE -> Cle.TICKET_TEXTE
            Consigne.PHOTO -> Cle.TICKET_PHOTO
            Consigne.JSON -> Cle.TICKET_JSON
        }
        // La durée compte tout, lecture du texte comprise.
        val rang = noter(cle, avant + reponse.secondes, reponse.premiere?.plus(avant), reponse.jetons, lignes.size)
        vues[place] = vues[place].copy(rang = rang, lignes = lignes, enCours = false)
    }

    // --- La phrase dite ---

    private var reconnaissance: Reconnaissance? = null

    /** La phrase, par la reconnaissance du téléphone. Sur le fil principal. */
    fun direAuTelephone() {
        if (occupe) return
        occupe = true
        ecoute = true
        erreur = null
        val oreille = Reconnaissance(getApplication()) { texte, secondes, probleme ->
            occupe = false
            ecoute = false
            reconnaissance = null
            if (texte == null) erreur = probleme else travail { comprendre(Cle.VOIX_TELEPHONE, texte, secondes) }
        }
        reconnaissance = oreille // avant de démarrer : l'échec peut être immédiat
        oreille.demarrer()
    }

    fun installerFrancais() = Reconnaissance.installerFrancais(getApplication())

    /** La phrase, par le modèle : un appui commence, `finirPhrase` finit. */
    fun direAuModele() = travail {
        val outil = modele ?: return@travail
        val micro = Enregistreur().also { enregistreur = it }
        ecoute = true
        val son = try { micro.enregistrer() } finally { ecoute = false }
        val lu = outil.demander(Question(Textes.TRANSCRIRE, son = son))
        comprendre(Cle.VOIX_MODELE, lu.texte, lu.secondes, lu.jetons)
    }

    fun finirPhrase() {
        reconnaissance?.finir() ?: enregistreur?.arreter()
    }

    /** Le texte d'une phrase devient des mouvements ; les deux temps se notent. */
    private suspend fun comprendre(cle: Cle, texte: String, secondes: Double, jetons: Int? = null) {
        nouvelEssai()
        photo = null
        aUnePhoto = false
        val rang = noter(cle, secondes, jetons = jetons)
        ajouter(Vue(rang, cle.titre, texte = texte))
        val outil = modele ?: return
        val reponse = outil.demander(Question(Textes.MOUVEMENTS + texte))
        ajouter(Vue(noter(Cle.MOUVEMENTS, reponse.secondes, jetons = reponse.jetons), Cle.MOUVEMENTS.titre, texte = reponse.texte))
    }

    // --- Le jugement ---

    fun basculer(place: Int, ligne: Int) {
        val vue = vues[place]
        val fausses = if (ligne in vue.fausses) vue.fausses - ligne else vue.fausses + ligne
        vues[place] = vue.copy(fausses = fausses)
        juger(vue.rang) { copy(fausses = fausses.size) }
    }

    fun oublier(place: Int, ecart: Int) = juger(vues[place].rang) { copy(oubliees = (oubliees + ecart).coerceAtLeast(0)) }

    fun valider(place: Int, juste: Boolean? = null) =
        juger(vues[place].rang) { if (juste == null) this else copy(fausses = if (juste) 0 else 1) }

    private fun juger(rang: Int, geste: Mesure.() -> Mesure) {
        if (rang !in releve.mesures.indices) return
        changer { copy(mesures = mesures.mapIndexed { i, m -> if (i == rang) m.geste().copy(jugee = true) else m }) }
    }

    // --- Le relevé ---

    fun texteDuReleve() = releve.texte("${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}")

    fun effacer() {
        vues.clear()
        numero = 0
        changer { Releve() }
    }

    fun arreter() { stop = true; enregistreur?.arreter() }

    private fun noter(cle: Cle, secondes: Double, premiere: Double? = null, jetons: Int? = null, lignes: Int = 0): Int {
        val moteur = reglage.takeIf { cle != Cle.OCR && cle != Cle.VOIX_TELEPHONE }
        changer { copy(mesures = mesures + Mesure(numero, cle, secondes, premiere, jetons, lignes, arretee = stop, moteur = moteur)) }
        return releve.mesures.lastIndex
    }

    private fun nouvelEssai() { numero++; vues.clear() }

    private fun ajouter(vue: Vue): Int { vues += vue; return vues.lastIndex }

    /** Chaque changement va sur le disque : Android peut fermer l'app à tout moment. */
    @Synchronized
    private fun changer(geste: Releve.() -> Releve) {
        releve = releve.geste()
        prefs.edit().putString("releve", releve.enJson()).apply()
    }

    private fun lireReleve(): Releve =
        prefs.getString("releve", null)?.let { runCatching { Releve.deJson(it) }.getOrNull() } ?: Releve()

    /** Un travail à la fois, hors du fil principal ; son échec s'affiche. */
    private fun travail(corps: suspend () -> Unit) {
        if (occupe) return
        occupe = true
        stop = false
        erreur = null
        viewModelScope.launch {
            try {
                withContext(Dispatchers.Default) { corps() }
            } catch (e: Throwable) {
                if (!stop) erreur = e.message ?: e.javaClass.simpleName
            } finally {
                for (i in vues.indices) if (vues[i].enCours) vues[i] = vues[i].copy(enCours = false)
                occupe = false
                ecoute = false
            }
        }
    }

    override fun onCleared() {
        reconnaissance?.fermer()
        modele?.close()
    }

    companion object {
        /** Ce que les tests remplacent : le modèle et le lecteur de texte n'ont pas de version pour eux. */
        internal var fabrique: (String, String, Reglage) -> Questions = ::Modele
        internal var lecteur: suspend (Bitmap) -> List<Morceau> = ::texteDe
    }
}

/** La photo telle que le modèle la reçoit : il la réduit lui-même davantage. */
private fun Bitmap.enJpeg(): ByteArray {
    val grand = maxOf(width, height)
    val petite = if (grand > 1600) Bitmap.createScaledBitmap(this, width * 1600 / grand, height * 1600 / grand, true) else this
    return ByteArrayOutputStream().also { petite.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
}

/** Le texte de la photo, par ML Kit, sur l'appareil. */
internal suspend fun texteDe(image: Bitmap): List<Morceau> = suspendCancellableCoroutine { suite ->
    val lecteur = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    lecteur.process(InputImage.fromBitmap(image, 0))
        .addOnSuccessListener { lu ->
            suite.resume(lu.textBlocks.flatMap { it.lines }.mapNotNull { l ->
                // Par les coins : la boîte droite d'une ligne penchée est bien plus haute qu'elle.
                l.cornerPoints?.let { c ->
                    val hauteur = hypot((c[3].x - c[0].x).toFloat(), (c[3].y - c[0].y).toFloat())
                    Morceau(l.text, c.map { it.x }.average().toFloat(), c.map { it.y }.average().toFloat(), hauteur, l.angle)
                }
            })
        }
        .addOnFailureListener { suite.resumeWithException(it) }
        .addOnCompleteListener { lecteur.close() }
}
