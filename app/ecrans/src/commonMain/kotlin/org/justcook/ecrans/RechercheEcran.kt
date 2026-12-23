package org.justcook.ecrans

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Aliment
import org.justcook.domaine.chercher
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.fermer
import org.justcook.ecrans.ressources.recherche_aliment
import org.justcook.ecrans.ressources.recherche_rien

/** Choisir un aliment par son nom ou un synonyme, pendant que les lettres se tapent. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RechercheEcran(aliments: List<Aliment>, choisir: (Aliment) -> Unit, fermer: () -> Unit) {
    var texte by rememberSaveable { mutableStateOf("") }
    val langue = langue()
    val trouves = remember(aliments, texte, langue) { aliments.chercher(texte, langue) }
    val clavier = remember { FocusRequester() }
    LaunchedEffect(Unit) { clavier.requestFocus() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.recherche_aliment)) },
                actions = { TextButton(onClick = fermer) { Text(stringResource(Res.string.fermer)) } },
            )
        },
    ) { marges ->
        Column(Modifier.fillMaxSize().padding(marges).imePadding()) {
            OutlinedTextField(
                value = texte,
                onValueChange = { texte = it },
                singleLine = true,
                label = { Text(stringResource(Res.string.recherche_aliment)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).focusRequester(clavier),
            )
            if (trouves.isEmpty()) Text(stringResource(Res.string.recherche_rien), Modifier.padding(16.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                items(trouves, key = { it.aliment.id.toString() }) { (aliment, synonyme) ->
                    ListItem(
                        headlineContent = { Text(aliment.titre()) },
                        supportingContent = synonyme?.let { { Text(it) } },
                        modifier = Modifier.clickable { choisir(aliment) },
                    )
                }
            }
        }
    }
}
