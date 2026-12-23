package org.justcook.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.justcook.ecrans.App

/** Le point d'entrée d'Android : il ne fait qu'afficher l'app commune, et lui rendre le bouton « retour ». */
class ActivitePrincipale : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as JustCook
        val saisie = app.saisie
        setContent {
            BackHandler(enabled = saisie.peutRevenir) { saisie.revenir() }
            App(saisie, app.camera)
        }
    }

    override fun onStart() {
        super.onStart()
        (application as JustCook).saisie.reprendre()
    }

    override fun onStop() {
        (application as JustCook).saisie.suspendre()
        super.onStop()
    }
}
