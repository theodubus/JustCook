package org.justcook.essai

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val CADENCE = 16_000

/** Un son en fichier WAV, avec une demi-seconde de silence de chaque côté :
 * sans elle, le modèle perd la fin des phrases courtes. */
fun enWav(son: ByteArray): ByteArray {
    val silence = CADENCE // une demi-seconde, à deux octets par échantillon
    val taille = son.size + 2 * silence
    return ByteBuffer.allocate(44 + taille).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray()).putInt(36 + taille).put("WAVEfmt ".toByteArray())
        putInt(16).putShort(1).putShort(1).putInt(CADENCE).putInt(CADENCE * 2).putShort(2).putShort(16)
        put("data".toByteArray()).putInt(taille)
        position(44 + silence)
        put(son)
    }.array()
}

/** Le micro, vers un son en mémoire : rien ne s'écrit sur le disque. */
class Enregistreur {
    @Volatile private var actif = true

    /** Bloque jusqu'à `arreter`, ou vingt secondes. */
    @SuppressLint("MissingPermission")
    fun enregistrer(): ByteArray {
        val tampon = AudioRecord.getMinBufferSize(CADENCE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val micro = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION, CADENCE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, tampon * 2,
        )
        check(micro.state == AudioRecord.STATE_INITIALIZED) { "le micro ne s'ouvre pas" }
        val son = ByteArrayOutputStream()
        val morceau = ByteArray(tampon)
        try {
            micro.startRecording()
            while (actif && son.size() < CADENCE * 2 * 20) {
                val lus = micro.read(morceau, 0, morceau.size)
                if (lus < 0) break
                son.write(morceau, 0, lus)
            }
            micro.stop()
        } finally {
            micro.release()
        }
        return enWav(son.toByteArray())
    }

    fun arreter() { actif = false }
}

/** La reconnaissance vocale de l'appareil, sans réseau. À appeler sur le fil principal. */
class Reconnaissance(private val contexte: Context, private val fini: (texte: String?, secondes: Double, erreur: String?) -> Unit) {
    private var reconnaisseur: SpeechRecognizer? = null
    private var silence = 0L

    fun demarrer() {
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(contexte)) {
            return fini(null, 0.0, "ce téléphone n'a pas de reconnaissance vocale locale")
        }
        reconnaisseur = SpeechRecognizer.createOnDeviceSpeechRecognizer(contexte).apply {
            setRecognitionListener(ecoute)
            startListening(demande())
        }
        garde.postDelayed(muette, 25_000)
    }

    /** La phrase est dite : inutile d'attendre que le téléphone entende le silence. */
    fun finir() {
        if (silence == 0L) silence = System.nanoTime()
        reconnaisseur?.stopListening()
        garde.removeCallbacks(muette)
        garde.postDelayed(muette, 10_000)
    }

    fun fermer() {
        garde.removeCallbacks(muette)
        reconnaisseur?.destroy()
        reconnaisseur = null
    }

    private val garde = Handler(Looper.getMainLooper())
    private val muette = Runnable { rendre(null, "la reconnaissance du téléphone ne répond pas") }

    private fun rendre(texte: String?, erreur: String?) {
        // Le temps qui compte part de la fin de la phrase.
        val secondes = if (silence == 0L) 0.0 else (System.nanoTime() - silence) / 1e9
        fermer()
        fini(texte, secondes, erreur)
    }

    private val ecoute = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() { if (silence == 0L) silence = System.nanoTime() }
        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
        override fun onError(error: Int) = rendre(null, erreurVocale(error))
        override fun onResults(results: Bundle?) {
            val texte = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (texte.isNullOrBlank()) rendre(null, "rien n'a été compris") else rendre(texte, null)
        }
    }

    companion object {
        private fun demande() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")

        /** Demande au téléphone d'installer le français de sa reconnaissance locale. */
        fun installerFrancais(contexte: Context) {
            if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(contexte)) return
            SpeechRecognizer.createOnDeviceSpeechRecognizer(contexte).triggerModelDownload(demande())
        }

        fun erreurVocale(code: Int): String = when (code) {
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "le français n'est pas encore installé : appuie sur « Installer le français », attends quelques minutes"
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> "la reconnaissance locale ne connaît pas le français"
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "rien n'a été compris"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "le micro n'est pas autorisé"
            else -> "erreur $code de la reconnaissance vocale"
        }
    }
}
