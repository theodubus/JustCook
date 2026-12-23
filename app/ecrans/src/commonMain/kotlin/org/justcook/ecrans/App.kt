package org.justcook.ecrans

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** L'app entière, commune à toutes les plateformes : son thème et ses écrans. */
@Composable
fun App(saisie: Saisie) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        when (val ecran = saisie.ecran) {
            Ecran.Accueil -> Accueil(saisie)
            Ecran.Liste -> ListeEcran(saisie)
            is Ecran.Recherche -> RechercheEcran(saisie.aliments, ecran.texte, saisie::choisir, saisie::creer, saisie::revenir)
            is Ecran.Creation -> CreationEcran(ecran.nom, saisie.categories, saisie::creerDans, saisie::revenir)
            Ecran.Reglages -> ReglagesEcran(saisie.reglages, saisie::regler, saisie::revenir)
        }
    }
}
