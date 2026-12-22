package org.justcook.essai

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Un gros fichier à télécharger, dont la taille et l'empreinte sont connues d'avance. */
data class Fichier(val adresse: String, val taille: Long, val sha256: String)

/** Gemma 4 E2B, à une version figée. */
val GEMMA = Fichier(
    "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/c6a1202a829ddd234650c1adaebfa7215c935c8b/gemma-4-E2B-it.litertlm",
    2_481_831_936,
    "3bbd6af6e175fec302cf1a0ebbbf13a0dd15a446215e20abec980042d9f27415",
)

/**
 * Télécharge `fichier` vers `cible`, en reprenant là où une coupure l'a
 * laissé. `cible` n'existe qu'une fois complète et son empreinte vérifiée.
 */
fun telecharger(fichier: Fichier, cible: File, progres: (Long) -> Unit) {
    if (cible.length() == fichier.taille) return
    val partiel = File(cible.path + ".partiel")
    if (partiel.length() > fichier.taille) partiel.delete()
    if (partiel.length() < fichier.taille) {
        val deja = partiel.length()
        val lien = URL(fichier.adresse).openConnection() as HttpURLConnection
        lien.connectTimeout = 20_000
        lien.readTimeout = 30_000
        if (deja > 0) lien.setRequestProperty("Range", "bytes=$deja-")
        try {
            val code = lien.responseCode
            if (code != 200 && code != 206) throw IOException("le serveur répond $code")
            RandomAccessFile(partiel, "rw").use { sortie ->
                // Un serveur qui ignore la reprise renvoie tout : on repart de zéro.
                if (code == 206) sortie.seek(deja) else sortie.setLength(0)
                val tampon = ByteArray(1 shl 18)
                lien.inputStream.use { entree ->
                    while (true) {
                        val lus = entree.read(tampon)
                        if (lus < 0) break
                        sortie.write(tampon, 0, lus)
                        progres(sortie.filePointer)
                    }
                }
            }
        } finally {
            lien.disconnect()
        }
    }
    if (partiel.length() < fichier.taille) throw IOException("téléchargement coupé, à reprendre")
    if (empreinte(partiel) != fichier.sha256) {
        partiel.delete()
        throw IOException("fichier abîmé, à retélécharger")
    }
    if (!partiel.renameTo(cible)) throw IOException("le fichier ne se range pas")
}

private fun empreinte(fichier: File): String {
    val calcul = MessageDigest.getInstance("SHA-256")
    fichier.inputStream().use { entree ->
        val tampon = ByteArray(1 shl 20)
        while (true) {
            val lus = entree.read(tampon)
            if (lus < 0) break
            calcul.update(tampon, 0, lus)
        }
    }
    return calcul.digest().joinToString("") { "%02x".format(it) }
}
