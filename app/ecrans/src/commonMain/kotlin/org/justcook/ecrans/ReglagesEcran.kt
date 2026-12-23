package org.justcook.ecrans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Reglages
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.fermer
import org.justcook.ecrans.ressources.open_food_facts
import org.justcook.ecrans.ressources.reglages_open_food_facts_coupe
import org.justcook.ecrans.ressources.reglages_open_food_facts_envoi
import org.justcook.ecrans.ressources.reglages_sorties
import org.justcook.ecrans.ressources.reglages_titre

/** Les réglages : chaque service à qui l'app parle, ce qu'il reçoit, et de quoi le couper (ADR-0010). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReglagesEcran(reglages: Reglages, regler: (Reglages) -> Unit, fermer: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.reglages_titre)) },
                actions = { TextButton(onClick = fermer) { Text(stringResource(Res.string.fermer)) } },
            )
        },
    ) { marges ->
        Column(
            modifier = Modifier.fillMaxSize().padding(marges).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(Res.string.reglages_sorties), style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
                    .toggleable(reglages.openFoodFacts, role = Role.Switch) { regler(reglages.copy(openFoodFacts = it)) }
                    .padding(vertical = 8.dp),
            ) {
                Text(stringResource(Res.string.open_food_facts), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Switch(checked = reglages.openFoodFacts, onCheckedChange = null)
            }
            Text(stringResource(Res.string.reglages_open_food_facts_envoi))
            Text(stringResource(Res.string.reglages_open_food_facts_coupe))
        }
    }
}
