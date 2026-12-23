package org.justcook.android

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import zxingcpp.BarcodeReader
import java.util.concurrent.Executors

/** La caméra d'Android : la permission, l'image, et les codes-barres qu'elle montre, lus sur l'appareil (ADR-0033). */
class CameraDuTelephone {
    /** L'app ne demande qu'une fois par lancement ; ensuite, c'est l'utilisateur qui change d'avis. */
    private var demandee = false

    @Composable
    fun Montrer(voir: (Set<String>) -> Unit, refusee: @Composable (autoriser: () -> Unit) -> Unit) {
        val contexte = LocalContext.current
        var permise by remember { mutableStateOf(contexte.permetLaCamera()) }
        val demande = rememberLauncherForActivityResult(RequestPermission()) { permise = it }
        LifecycleResumeEffect(Unit) {
            // De retour des réglages d'Android, la réponse a pu changer.
            permise = contexte.permetLaCamera()
            onPauseOrDispose {}
        }
        LaunchedEffect(Unit) {
            if (!permise && !demandee) {
                demandee = true
                demande.launch(Manifest.permission.CAMERA)
            }
        }
        if (permise) Image(voir) else refusee { contexte.ouvrirSesReglages() }
    }
}

private fun Context.permetLaCamera() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.ouvrirSesReglages() =
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

/** L'image de la caméra arrière, dont chaque vue rend ses codes sur le fil de l'écran. */
@Composable
private fun Image(voir: (Set<String>) -> Unit) {
    val contexte = LocalContext.current
    val proprietaire = LocalLifecycleOwner.current
    val dernierVoir by rememberUpdatedState(voir)
    var surface by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(proprietaire) {
        val fournisseur = ProcessCameraProvider.awaitInstance(contexte)
        if (!fournisseur.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) return@LaunchedEffect
        val lecture = Executors.newSingleThreadExecutor()
        val apercu = Preview.Builder().build().apply { setSurfaceProvider { surface = it } }
        val analyse = analyseDesCodes().apply { setAnalyzer(lecture, lecteur(this@LaunchedEffect) { dernierVoir(it) }) }
        try {
            fournisseur.bindToLifecycle(proprietaire, CameraSelector.DEFAULT_BACK_CAMERA, apercu, analyse)
            awaitCancellation()
        } finally {
            fournisseur.unbind(apercu, analyse)
            lecture.shutdown()
        }
    }
    surface?.let { CameraXViewfinder(it, Modifier.fillMaxSize()) }
}

/** Assez fin pour les barres d'un petit paquet ; une image en retard se saute. */
private fun analyseDesCodes(): ImageAnalysis {
    val finesse = ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)
    return ImageAnalysis.Builder()
        .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(finesse).build())
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
}

/** Lit les codes du commerce de chaque image, dans tous les sens. */
private fun lecteur(portee: CoroutineScope, voir: (Set<String>) -> Unit): ImageAnalysis.Analyzer {
    val lecteur = BarcodeReader(
        BarcodeReader.Options(
            formats = setOf(BarcodeReader.Format.EAN_13, BarcodeReader.Format.EAN_8, BarcodeReader.Format.UPC_A),
            tryHarder = true,
            tryRotate = true,
            textMode = BarcodeReader.TextMode.PLAIN,
        ),
    )
    return ImageAnalysis.Analyzer { image ->
        val codes = image.use { lecteur.read(it) }.mapNotNull { it.text }.toSet()
        portee.launch { voir(codes) }
    }
}
