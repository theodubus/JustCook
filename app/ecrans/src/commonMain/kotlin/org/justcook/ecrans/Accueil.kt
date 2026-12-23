package org.justcook.ecrans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Emplacement
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.accueil_ajouter
import org.justcook.ecrans.ressources.accueil_ouverture
import org.justcook.ecrans.ressources.accueil_question
import org.justcook.ecrans.ressources.accueil_reprendre
import org.justcook.ecrans.ressources.accueil_scanner
import org.justcook.ecrans.ressources.accueil_stock_vide
import org.justcook.ecrans.ressources.accueil_titre
import org.justcook.ecrans.ressources.aliment_en_nombre
import org.justcook.ecrans.ressources.annuler
import org.justcook.ecrans.ressources.ranges
import org.justcook.ecrans.ressources.reglages_titre

/** Le premier écran. Tout texte vient du catalogue (ADR-0011). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Accueil(saisie: Saisie) {
    val messages = remember { SnackbarHostState() }
    saisie.rangee?.let { rangee ->
        val texte = pluralStringResource(Res.plurals.ranges, rangee.paquets, rangee.paquets)
        val annuler = stringResource(Res.string.annuler)
        LaunchedEffect(rangee) {
            // La saisie compte le temps, et retire le message : un détour par un autre écran n'en rend pas.
            val reponse = messages.showSnackbar(texte, annuler, duration = SnackbarDuration.Indefinite)
            if (reponse == SnackbarResult.ActionPerformed) saisie.annuler(rangee) else saisie.oublier(rangee)
        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.accueil_titre)) },
                actions = { TextButton(onClick = saisie::ouvrirReglages) { Text(stringResource(Res.string.reglages_titre)) } },
            )
        },
        snackbarHost = { SnackbarHost(messages) },
        bottomBar = {
            val enCours = saisie.liste.lignes.size
            val ouverte = saisie.ouverture != null
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                Button(onClick = saisie::scanner, enabled = ouverte, modifier = Modifier.fillMaxWidth()) {
                    Text(if (enCours == 0) stringResource(Res.string.accueil_scanner) else pluralStringResource(Res.plurals.accueil_reprendre, enCours, enCours))
                }
                if (enCours == 0) {
                    TextButton(onClick = saisie::ajouter, enabled = ouverte, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.accueil_ajouter))
                    }
                }
            }
        },
    ) { marges ->
        Column(
            modifier = Modifier.fillMaxSize().padding(marges).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(Res.string.accueil_question), style = MaterialTheme.typography.headlineSmall)
            val ouverture = saisie.ouverture ?: return@Column
            if (saisie.stock.isEmpty()) Text(stringResource(Res.string.accueil_stock_vide))
            // En attendant la vue du stock (B-0036) : ce qui vient d'être rangé, par emplacement.
            Emplacement.entries.forEach { emplacement ->
                Text(stringResource(emplacement.nom()), style = MaterialTheme.typography.titleMedium)
                for (reste in saisie.stock.filter { it.emplacement == emplacement }) {
                    val titre = reste.aliment.titre()
                    Text(if (reste.paquets == 1) titre else stringResource(Res.string.aliment_en_nombre, titre, reste.paquets))
                }
            }
            Text(stringResource(Res.string.accueil_ouverture, ouverture.inWholeMilliseconds.toInt()), style = MaterialTheme.typography.bodySmall)
        }
    }
}
