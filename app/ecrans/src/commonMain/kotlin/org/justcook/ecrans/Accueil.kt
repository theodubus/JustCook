package org.justcook.ecrans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Emplacement
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.accueil_question
import org.justcook.ecrans.ressources.accueil_stock_vide
import org.justcook.ecrans.ressources.accueil_titre

/** Le premier écran. Tout texte vient du catalogue (ADR-0011). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Accueil() {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(Res.string.accueil_titre)) }) },
    ) { marges ->
        Column(
            modifier = Modifier.fillMaxSize().padding(marges).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(Res.string.accueil_question), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(Res.string.accueil_stock_vide))
            Emplacement.entries.forEach { emplacement -> Text(stringResource(emplacement.nom())) }
        }
    }
}
