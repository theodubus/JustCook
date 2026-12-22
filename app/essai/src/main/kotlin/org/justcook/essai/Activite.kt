package org.justcook.essai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

/** Le point d'entrée : l'écran d'essai, allumé tant qu'il est devant. */
class Activite : ComponentActivity() {
    private val essai: Essai by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val avant = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { fil, e ->
            getSharedPreferences("essai", MODE_PRIVATE).edit()
                .putString("plantage", "${e.javaClass.simpleName} ${e.stackTrace.firstOrNull { "justcook" in it.className } ?: ""}").commit()
            avant?.uncaughtException(fil, e)
        }
        enableEdgeToEdge()
        setContent { Ecran(essai) }
        val voulues = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (voulues.any { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }) requestPermissions(voulues, 1)
    }
}
