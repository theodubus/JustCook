package org.justcook.ecrans

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.CHANGEMENTS_RECENTS
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.changements_aucun
import org.justcook.ecrans.ressources.changements_titre
import org.justcook.ecrans.ressources.fermer

/** Les mouvements des trente derniers jours, ceux des produits finis compris : chacun s'y annule. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChangementsEcran(saisie: Saisie) {
    val depuis = saisie.maintenant - CHANGEMENTS_RECENTS
    val recents = saisie.monStock.stock.changements.filter { it.le > depuis }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.changements_titre)) },
                actions = { TextButton(onClick = saisie::revenir) { Text(stringResource(Res.string.fermer)) } },
            )
        },
    ) { marges ->
        if (recents.isEmpty()) Text(stringResource(Res.string.changements_aucun), Modifier.padding(marges).padding(16.dp))
        LazyColumn(Modifier.fillMaxSize().padding(marges), contentPadding = PaddingValues(16.dp)) {
            items(recents, key = { it.mouvementId }) { changement ->
                LigneDeChangement(changement, saisie, avecLeNom = true)
                HorizontalDivider()
            }
        }
    }
}
