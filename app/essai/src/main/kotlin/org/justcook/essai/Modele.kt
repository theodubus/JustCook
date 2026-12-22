package org.justcook.essai

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.SpeculativeDecodingConfig
import com.google.ai.edge.litertlm.SpeculativeDecodingMode
import kotlinx.coroutines.CancellationException

/** Ce qu'une question au modèle a rendu, et en combien de temps. */
data class Reponse(val texte: String, val secondes: Double, val premiere: Double?, val jetons: Int?)

/** Une question : un texte, avec une photo ou un son. */
class Question(val texte: String, val photo: ByteArray? = null, val son: ByteArray? = null)

/** Ce que l'app demande à un modèle. Une seule question à la fois : l'appelant s'en charge. */
interface Questions : AutoCloseable {
    /** Pose une question ; `surTexte` reçoit la réponse à mesure, et rend faux pour l'arrêter. */
    suspend fun demander(
        question: Question,
        regle: String? = null,
        exemple: Pair<String, String>? = null,
        surTexte: (String) -> Boolean = { true },
    ): Reponse
}

/** Gemma 4 E2B par LiteRT-LM. */
class Modele(chemin: String, cache: String, reglage: Reglage) : Questions {
    private val moteur = Engine(
        EngineConfig(
            modelPath = chemin,
            backend = if (reglage == Reglage.PROCESSEUR) Backend.CPU() else Backend.GPU(),
            visionBackend = if (reglage == Reglage.PROCESSEUR) Backend.CPU() else Backend.GPU(),
            audioBackend = Backend.CPU(),
            maxNumTokens = 4096,
            maxNumImages = 1,
            cacheDir = cache,
            speculativeDecodingConfig = SpeculativeDecodingConfig(
                if (reglage == Reglage.GPU_ACCELERE) SpeculativeDecodingMode.ON else SpeculativeDecodingMode.OFF,
            ),
        ),
    ).apply { initialize() }

    override suspend fun demander(
        question: Question,
        regle: String?,
        exemple: Pair<String, String>?,
        surTexte: (String) -> Boolean,
    ): Reponse {
        val config = ConversationConfig(
            systemInstruction = regle?.let { Contents.of(it) },
            initialMessages = exemple?.let { (demande, reponse) -> listOf(Message.user(demande), Message.model(reponse)) }.orEmpty(),
            samplerConfig = SamplerConfig(topK = 1, topP = 1.0, temperature = 0.0, seed = 1),
        )
        val contenu = Contents.of(
            listOfNotNull(question.photo?.let { Content.ImageBytes(it) }, question.son?.let { Content.AudioBytes(it) }, Content.Text(question.texte)),
        )
        return moteur.createConversation(config).use { conversation ->
            val debut = System.nanoTime()
            fun ecoule() = (System.nanoTime() - debut) / 1e9
            val texte = StringBuilder()
            var premiere: Double? = null
            var morceaux = 0
            var arretee = false
            try {
                conversation.sendMessageStream(contenu).collect { message ->
                    for (morceau in message.contents.contents) if (morceau is Content.Text) texte.append(morceau.text)
                    morceaux++
                    if (premiere == null && texte.trimStart().contains('\n')) premiere = ecoule()
                    if (!surTexte(texte.toString()) && !arretee) {
                        arretee = true
                        conversation.cancelProcess()
                    }
                }
            } catch (e: CancellationException) {
                // Le moteur finit ainsi une réponse que l'on arrête : ce qui est lu reste.
                if (!arretee) throw e
            }
            Reponse(texte.toString().trim(), ecoule(), premiere, morceaux)
        }
    }

    override fun close() = moteur.close()
}
