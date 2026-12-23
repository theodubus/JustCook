package org.justcook.connecteurs

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

private const val PATIENCE_MS = 10_000

/** Une lecture ne s'interrompt pas : celui qui n'attend plus la laisse finir seule. */
private val lectures = CoroutineScope(SupervisorJob() + Dispatchers.IO)

/** Lit une page par le client HTTP d'Android, qui ne garde ni cookie ni cache. */
suspend fun telecharger(adresse: String, agent: String): Page? = lectures.async { lirePage(adresse, agent) }.await()

private fun lirePage(adresse: String, agent: String): Page? = try {
    val connexion = URL(adresse).openConnection() as HttpURLConnection
    try {
        connexion.connectTimeout = PATIENCE_MS
        connexion.readTimeout = PATIENCE_MS
        // Sans cet en-tête, Android enverrait le modèle du téléphone et sa version.
        connexion.setRequestProperty("User-Agent", agent)
        connexion.setRequestProperty("Accept", "application/json")
        val statut = connexion.responseCode
        val flux = if (statut < HttpURLConnection.HTTP_BAD_REQUEST) connexion.inputStream else connexion.errorStream
        Page(statut, flux?.use { it.readBytes().decodeToString() }.orEmpty())
    } finally {
        connexion.disconnect()
    }
} catch (_: IOException) {
    null
}
