package org.justcook.essai

import android.content.ClipData
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun Ecran(essai: Essai) = MaterialTheme {
    var camera by remember { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize()) {
        if (camera) {
            Camera(surPhoto = { camera = false; essai.lireTicket(it) }, surRetour = { camera = false })
        } else {
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("JustCook essai", style = MaterialTheme.typography.headlineSmall)
                essai.erreur?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                PartieModele(essai)
                if (essai.reglage != null) {
                    PartieTicket(essai) { camera = true }
                    PartiePhrase(essai)
                }
                if (essai.occupe && !essai.ecoute) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (essai.reglage != null) OutlinedButton(essai::arreter) { Text("Arrêter") }
                }
                essai.vues.forEachIndexed { place, vue -> CarteDeLecture(essai, place, vue) }
                PartieReleve(essai)
            }
        }
    }
}

@Composable
private fun Partie(titre: String, corps: @Composable ColumnScope.() -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(titre, style = MaterialTheme.typography.titleMedium)
    corps()
}

@Composable
private fun PartieModele(essai: Essai) = Partie("1. Le modèle") {
    Text(essai.etat)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!essai.telecharge) {
            Button(essai::telecharger, enabled = !essai.occupe) { Text("Télécharger") }
        } else {
            for (choix in Reglage.entries) {
                if (choix == essai.reglage) continue
                val texte = "Charger (${choix.titre})"
                if (choix == Reglage.GPU) Button({ essai.charger(choix) }, enabled = !essai.occupe) { Text(texte) }
                else OutlinedButton({ essai.charger(choix) }, enabled = !essai.occupe) { Text(texte) }
            }
        }
    }
}

@Composable
private fun PartieTicket(essai: Essai, surCamera: () -> Unit) = Partie("2. Un ticket") {
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { it?.let(essai::lireTicket) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(surCamera, enabled = !essai.occupe) { Text("Photographier") }
        OutlinedButton({ galerie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, enabled = !essai.occupe) { Text("Choisir une photo") }
        if (essai.aUnePhoto) OutlinedButton(essai::lireEnJson, enabled = !essai.occupe) { Text("Relire en JSON (une minute)") }
    }
}

@Composable
private fun PartiePhrase(essai: Essai) = Partie("3. Une phrase") {
    if (essai.ecoute) Text("J'écoute…")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (essai.ecoute) Button(essai::finirPhrase) { Text("J'ai fini de parler") }
        Button(essai::direAuTelephone, enabled = !essai.occupe) { Text("Dire au téléphone") }
        Button(essai::direAuModele, enabled = !essai.occupe) { Text("Dire à Gemma") }
        OutlinedButton(essai::installerFrancais, enabled = !essai.occupe) { Text("Installer le français") }
    }
}

@Composable
private fun CarteDeLecture(essai: Essai, place: Int, vue: Vue) = Card(Modifier.fillMaxWidth()) {
    val mesure = essai.releve.mesures.getOrNull(vue.rang)
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(vue.titre, style = MaterialTheme.typography.titleSmall)
        if (mesure != null) Text("%.1f s".format(mesure.secondes) + (mesure.premiere?.let { " · première ligne à %.1f s".format(it) } ?: ""))
        if (vue.texte.isNotEmpty()) Text(vue.texte, style = MaterialTheme.typography.bodyLarge)
        vue.lignes.forEachIndexed { i, ligne ->
            Text(
                if (ligne.detail.isEmpty()) ligne.aliment else "${ligne.aliment}   (${ligne.detail})",
                Modifier.fillMaxWidth().clickable(enabled = mesure != null) { essai.basculer(place, i) }.padding(vertical = 6.dp),
                textDecoration = if (i in vue.fausses) TextDecoration.LineThrough else null,
                color = if (i in vue.fausses) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (mesure == null || vue.enCours) return@Column
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            if (mesure.quoi in Releve.TICKETS) {
                Text("Aliments oubliés : ${mesure.oubliees}")
                OutlinedButton({ essai.oublier(place, -1) }) { Text("−") }
                OutlinedButton({ essai.oublier(place, 1) }) { Text("+") }
                Button({ essai.valider(place) }) { Text(if (mesure.jugee) "Jugé" else "Valider") }
            } else {
                Button({ essai.valider(place, true) }) { Text("Juste") }
                OutlinedButton({ essai.valider(place, false) }) { Text("Faux") }
                if (mesure.jugee) Text(if (mesure.fausses == 0) "noté juste" else "noté faux")
            }
        }
    }
}

@Composable
private fun PartieReleve(essai: Essai) = Partie("4. Le relevé") {
    val presse = LocalClipboard.current
    val fil = rememberCoroutineScope()
    val texte = essai.texteDuReleve()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ fil.launch { presse.setClipEntry(ClipEntry(ClipData.newPlainText("relevé", texte))) } }) { Text("Copier le relevé") }
        OutlinedButton(essai::effacer, enabled = !essai.occupe) { Text("Tout effacer") }
    }
    Text(texte, style = MaterialTheme.typography.bodySmall)
}

/** L'appareil photo dans l'app : ouvrir celui du téléphone ferait fermer l'app, lourde du modèle. */
@Composable
private fun Camera(surPhoto: (Uri) -> Unit, surRetour: () -> Unit) {
    val contexte = LocalContext.current
    val cycle = LocalLifecycleOwner.current
    val controle = remember { LifecycleCameraController(contexte).apply { bindToLifecycle(cycle) } }
    var probleme by remember { mutableStateOf<String?>(null) }
    BackHandler(onBack = surRetour)
    Box(Modifier.fillMaxSize()) {
        AndroidView({ PreviewView(it).apply { controller = controle } }, Modifier.fillMaxSize())
        Column(Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            probleme?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button({
                val fichier = File(contexte.cacheDir, "ticket.jpg")
                controle.takePicture(
                    ImageCapture.OutputFileOptions.Builder(fichier).build(), contexte.mainExecutor,
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(sortie: ImageCapture.OutputFileResults) { controle.unbind(); surPhoto(Uri.fromFile(fichier)) }
                        override fun onError(e: ImageCaptureException) { probleme = "La photo a échoué, réessaie." }
                    },
                )
            }) { Text("Prendre la photo") }
        }
    }
}
