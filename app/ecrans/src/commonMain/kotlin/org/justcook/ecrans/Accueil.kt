package org.justcook.ecrans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.VueDuStock
import org.justcook.domaine.dontLeNom
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.accueil_a_finir
import org.justcook.ecrans.ressources.accueil_ajouter
import org.justcook.ecrans.ressources.accueil_chercher
import org.justcook.ecrans.ressources.accueil_menu
import org.justcook.ecrans.ressources.accueil_ouverture
import org.justcook.ecrans.ressources.accueil_points
import org.justcook.ecrans.ressources.accueil_reprendre
import org.justcook.ecrans.ressources.accueil_scanner
import org.justcook.ecrans.ressources.accueil_stock_vide
import org.justcook.ecrans.ressources.accueil_titre
import org.justcook.ecrans.ressources.annuler
import org.justcook.ecrans.ressources.changements_titre
import org.justcook.ecrans.ressources.fermer
import org.justcook.ecrans.ressources.fiche_corriger
import org.justcook.ecrans.ressources.mises_a_jour_notees
import org.justcook.ecrans.ressources.ranges
import org.justcook.ecrans.ressources.reglages_titre
import org.justcook.ecrans.ressources.reste_a_valider
import org.justcook.ecrans.ressources.reste_jai_utilise
import org.justcook.ecrans.ressources.reste_question
import org.justcook.ecrans.ressources.stock_chercher_un_produit
import org.justcook.ecrans.ressources.stock_deplier
import org.justcook.ecrans.ressources.stock_replier
import org.justcook.ecrans.ressources.stock_rien_trouve

/** Le premier écran : le stock, d'abord ce qui périme bientôt (docs/specs/vue-du-stock.md). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Accueil(saisie: Saisie) {
    var cherche by rememberSaveable { mutableStateOf<String?>(null) }
    var replies by rememberSaveable { mutableStateOf(emptyList<String>()) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.accueil_titre)) },
                actions = {
                    TextButton(onClick = { cherche = if (cherche == null) "" else null }) {
                        Text(stringResource(if (cherche == null) Res.string.accueil_chercher else Res.string.fermer))
                    }
                    Menu(saisie)
                },
            )
        },
        snackbarHost = { SnackbarHost(messages(saisie)) },
        bottomBar = { EnBas(saisie) },
    ) { marges ->
        val ouverture = saisie.ouverture ?: return@Scaffold
        val vue = saisie.monStock.stock.vue
        val texte = cherche
        val teintes = couleurs
        LazyColumn(Modifier.fillMaxSize().padding(marges), contentPadding = PaddingValues(16.dp)) {
            val enCours = saisie.liste.lignes.size
            if (enCours > 0) {
                item {
                    FilledTonalButton(onClick = saisie::scanner, Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Text(pluralStringResource(Res.plurals.accueil_reprendre, enCours, enCours))
                    }
                }
            }
            val demandees = saisie.monStock.stock.demandees.size
            if (demandees > 0) item { IlEnReste(demandees, saisie::direCeQuIlReste) }
            if (texte != null) item { Recherche(texte) { cherche = it } }
            if (vue.lignes.isEmpty()) item { Text(stringResource(Res.string.accueil_stock_vide), Modifier.padding(bottom = 16.dp)) }
            blocs(if (texte == null) vue else vue.dontLeNom(texte), teintes, saisie, replies) { cle ->
                replies = if (cle in replies) replies - cle else replies + cle
            }
            if (texte != null && vue.lignes.dontLeNom(texte).isEmpty()) item { Text(stringResource(Res.string.stock_rien_trouve)) }
            item { Text(stringResource(Res.string.accueil_ouverture, ouverture.inWholeMilliseconds.toInt()), style = MaterialTheme.typography.bodySmall) }
        }
    }
}

private fun VueDuStock.dontLeNom(texte: String) =
    VueDuStock(aFinir.dontLeNom(texte), parEmplacement.mapValues { it.value.dontLeNom(texte) }.filterValues { it.isNotEmpty() })

/** Le message d'un rangement ou d'une saisie, tant qu'il s'annule d'un appui. */
@Composable
private fun messages(saisie: Saisie): SnackbarHostState {
    val messages = remember { SnackbarHostState() }
    val annuler = stringResource(Res.string.annuler)
    val rangee = saisie.rangee
    val note = saisie.monStock.note
    val texte = when {
        rangee != null -> pluralStringResource(Res.plurals.ranges, rangee.paquets, rangee.paquets)
        note != null -> pluralStringResource(Res.plurals.mises_a_jour_notees, note.nombre, note.nombre)
        else -> return messages
    }
    LaunchedEffect(rangee, note) {
        // L'état compte le temps, et retire le message : un détour par un autre écran n'en rend pas.
        val annule = messages.showSnackbar(texte, annuler, duration = SnackbarDuration.Indefinite) == SnackbarResult.ActionPerformed
        when {
            rangee != null -> if (annule) saisie.annuler(rangee) else saisie.oublier(rangee)
            note != null -> if (annule) saisie.monStock.annuler(note) else saisie.monStock.oublier(note)
        }
    }
    return messages
}

@Composable
private fun Menu(saisie: Saisie) {
    var ouvert by remember { mutableStateOf(false) }
    val nom = stringResource(Res.string.accueil_menu)
    Box {
        TextButton(onClick = { ouvert = true }, Modifier.semantics { contentDescription = nom }) { Text(stringResource(Res.string.accueil_points)) }
        DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
            DropdownMenuItem(text = { Text(stringResource(Res.string.changements_titre)) }, onClick = saisie::ouvrirChangements)
            DropdownMenuItem(text = { Text(stringResource(Res.string.reglages_titre)) }, onClick = saisie::ouvrirReglages)
        }
    }
}

/** La carte du jour : elle dit quoi faire, et ne bloque rien. */
@Composable
private fun IlEnReste(nombre: Int, ouvrir: () -> Unit) {
    Button(
        onClick = ouvrir,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.reste_question), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(pluralStringResource(Res.plurals.reste_a_valider, nombre, nombre), style = MaterialTheme.typography.bodyLarge)
        }
        Icon(Dessins.suivant, contentDescription = null, Modifier.size(22.dp))
    }
}

/** Ce qui entre et ce qui sort. Un stock vide propose aussi d'ajouter sans caméra. */
@Composable
private fun EnBas(saisie: Saisie) {
    val ouverte = saisie.ouverture != null
    val vide = saisie.stock.isEmpty()
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val moitie = Modifier.weight(1f).heightIn(min = 54.dp)
            if (vide) {
                Button(onClick = saisie::scanner, enabled = ouverte, modifier = moitie) { Text(stringResource(Res.string.accueil_scanner)) }
            } else {
                OutlinedButton(
                    onClick = saisie::scanner,
                    enabled = ouverte,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = moitie,
                ) { Text(stringResource(Res.string.accueil_scanner)) }
                Button(onClick = saisie::direCeQuIlReste, modifier = moitie) { Text(stringResource(Res.string.reste_jai_utilise)) }
            }
        }
        if (vide && saisie.liste.lignes.isEmpty()) {
            TextButton(onClick = saisie::ajouter, enabled = ouverte, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.accueil_ajouter))
            }
        }
    }
}

@Composable
internal fun Recherche(texte: String, changer: (String) -> Unit) {
    OutlinedTextField(
        value = texte,
        onValueChange = changer,
        singleLine = true,
        label = { Text(stringResource(Res.string.stock_chercher_un_produit)) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
    )
}

/** Un bloc par partie, au bandeau de sa couleur ; une partie vide n'en a pas. */
private fun LazyListScope.blocs(vue: VueDuStock, teintes: Couleurs, saisie: Saisie, replies: List<String>, replier: (String) -> Unit) {
    if (vue.aFinir.isNotEmpty()) {
        bloc("a-finir", vue.aFinir, teintes.aFinir, saisie, "a-finir" in replies, replier) { Bandeau(stringResource(Res.string.accueil_a_finir), Dessins.horloge, teintes.aFinir, it) }
    }
    for ((lieu, lignes) in vue.parEmplacement) {
        val teinte = teintes.de(lieu)
        bloc(lieu.cle, lignes, teinte, saisie, lieu.cle in replies, replier) { Bandeau(stringResource(lieu.nom()), Dessins.de(lieu), teinte, it) }
    }
}

private fun LazyListScope.bloc(
    cle: String,
    lignes: List<LigneDeStock>,
    teinte: Teinte,
    saisie: Saisie,
    replie: Boolean,
    replier: (String) -> Unit,
    bandeau: @Composable (replie: Boolean) -> Unit,
) {
    item(key = cle) {
        val action = stringResource(if (replie) Res.string.stock_deplier else Res.string.stock_replier)
        val forme = if (replie) RoundedCornerShape(COIN) else RoundedCornerShape(topStart = COIN, topEnd = COIN)
        Box(Modifier.padding(bottom = if (replie) ENTRE_BLOCS else 0.dp).background(teinte.bord, forme).padding(TRAIT).background(teinte.fond, forme).clickable(onClickLabel = action) { replier(cle) }) {
            bandeau(replie)
        }
    }
    if (replie) return
    items(lignes, key = { "$cle ${it.cle}" }) { ligne ->
        val derniere = ligne === lignes.last()
        val forme = if (derniere) RoundedCornerShape(bottomStart = COIN, bottomEnd = COIN) else RoundedCornerShape(0.dp)
        Box(
            Modifier.padding(bottom = if (derniere) ENTRE_BLOCS else 0.dp).background(teinte.bord, forme)
                .padding(start = TRAIT, end = TRAIT, bottom = if (derniere) TRAIT else 1.dp)
                .background(MaterialTheme.colorScheme.surface, forme),
        ) {
            Ligne(ligne, saisie, ditLeLieu = cle == "a-finir")
        }
    }
}

private val COIN = 16.dp
private val TRAIT = 1.5.dp
private val ENTRE_BLOCS = 20.dp

@Composable
private fun Bandeau(titre: String, dessin: ImageVector, teinte: Teinte, replie: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 14.dp),
    ) {
        Icon(dessin, contentDescription = null, tint = teinte.encre, modifier = Modifier.size(20.dp))
        Text(titre, color = teinte.encre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).semantics { heading() })
        Icon(if (replie) Dessins.suivant else Dessins.ouvert, contentDescription = null, tint = teinte.encre, modifier = Modifier.size(16.dp))
    }
}

/** Une ligne du stock ; la toucher la déplie en fiche, sur place. */
@Composable
private fun Ligne(ligne: LigneDeStock, saisie: Saisie, ditLeLieu: Boolean) {
    val ouverte = saisie.monStock.estOuverte(ligne)
    val action = stringResource(if (ouverte) Res.string.fermer else Res.string.fiche_corriger)
    Column(Modifier.padding(horizontal = 14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClickLabel = action) { saisie.monStock.toucher(ligne) }.padding(vertical = 8.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(ligne.nom.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (ditLeLieu) Lieu(ligne)
                    Text(ligne.details(saisie.aujourdhui), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            ligne.nombre()?.let { Text(it, fontWeight = FontWeight.SemiBold) }
        }
        if (ouverte) FicheDuStock(ligne, saisie)
    }
}

/** L'emplacement d'une ligne, par son dessin et sa couleur. */
@Composable
private fun Lieu(ligne: LigneDeStock) {
    val teinte = couleurs.de(ligne.emplacement)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.background(teinte.fond, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 1.dp),
    ) {
        Icon(Dessins.de(ligne.emplacement), contentDescription = null, tint = teinte.encre, modifier = Modifier.size(14.dp))
        Text(stringResource(ligne.emplacement.nom()), color = teinte.encre, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}
