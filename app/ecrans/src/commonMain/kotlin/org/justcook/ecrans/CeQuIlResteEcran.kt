package org.justcook.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.CeQuIlReste
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.Raison
import org.justcook.domaine.Reponse
import org.justcook.domaine.Reste
import org.justcook.domaine.dontLeNom
import org.justcook.domaine.raison
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.etat_entame
import org.justcook.ecrans.ressources.etat_plus_la
import org.justcook.ecrans.ressources.fiche_moins
import org.justcook.ecrans.ressources.fiche_plus
import org.justcook.ecrans.ressources.fiche_un_de_moins
import org.justcook.ecrans.ressources.fiche_un_de_plus
import org.justcook.ecrans.ressources.raison_a_finir
import org.justcook.ecrans.ressources.raison_achete
import org.justcook.ecrans.ressources.raison_ouvert
import org.justcook.ecrans.ressources.raison_paquet_entame
import org.justcook.ecrans.ressources.raison_premier_a_finir
import org.justcook.ecrans.ressources.raison_restait
import org.justcook.ecrans.ressources.reste_combien_de_paquets
import org.justcook.ecrans.ressources.reste_corriger
import org.justcook.ecrans.ressources.reste_encore_la
import org.justcook.ecrans.ressources.reste_jai_aussi_utilise
import org.justcook.ecrans.ressources.reste_jai_utilise
import org.justcook.ecrans.ressources.reste_liste
import org.justcook.ecrans.ressources.reste_nombre
import org.justcook.ecrans.ressources.reste_paquets_partis
import org.justcook.ecrans.ressources.reste_paquets_sur
import org.justcook.ecrans.ressources.reste_question
import org.justcook.ecrans.ressources.reste_revenir
import org.justcook.ecrans.ressources.reste_rien_de_coche
import org.justcook.ecrans.ressources.reste_rien_ne_sort
import org.justcook.ecrans.ressources.reste_sort
import org.justcook.ecrans.ressources.reste_sortent
import org.justcook.ecrans.ressources.reste_titre
import org.justcook.ecrans.ressources.reste_touche
import org.justcook.ecrans.ressources.reste_valider
import org.justcook.ecrans.ressources.stock_plus_la
import org.justcook.ecrans.ressources.stock_rien_trouve

/**
 * Dire ce qu'il reste (docs/specs/vue-du-stock.md) : une carte que l'app a déjà
 * remplie, une liste à remplir soi-même, et un seul appui pour tout valider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CeQuIlResteEcran(saisie: Saisie) {
    val monStock = saisie.monStock
    val reste = monStock.reste
    var cherche by rememberSaveable { mutableStateOf("") }
    val autres = reste.autres.dontLeNom(cherche)
    val retour = stringResource(Res.string.reste_revenir)
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    TextButton(onClick = saisie::revenir, Modifier.semantics { contentDescription = retour }) { Icon(Dessins.precedent, contentDescription = null, Modifier.size(24.dp)) }
                },
                title = { Text(stringResource(Res.string.reste_titre)) },
            )
        },
        bottomBar = { Valider(reste, saisie::valider) },
    ) { marges ->
        LazyColumn(Modifier.fillMaxSize().padding(marges).imePadding(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
            if (reste.demandees.isNotEmpty()) item { Demandees(reste, saisie) }
            item {
                Column(Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        stringResource(if (reste.demandees.isEmpty()) Res.string.reste_jai_utilise else Res.string.reste_jai_aussi_utilise),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(stringResource(Res.string.reste_rien_de_coche), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
                    Recherche(cherche) { cherche = it }
                }
            }
            items(autres, key = { it.cle.toString() }) { ligne ->
                HorizontalDivider()
                LigneARepondre(ligne, reste, ligne.details(saisie.aujourdhui), Res.string.etat_entame, Reponse.Entame, monStock::repondre)
            }
            if (autres.isEmpty()) item { Text(stringResource(Res.string.stock_rien_trouve), Modifier.padding(8.dp)) }
        }
    }
}

/** La carte que l'app a remplie : une ligne par produit, sa réponse probable déjà choisie. */
@Composable
private fun Demandees(reste: CeQuIlReste, saisie: Saisie) {
    val plein = couleurs.plein
    val forme = RoundedCornerShape(18.dp)
    Column(Modifier.padding(bottom = 28.dp).background(plein.fond, forme).padding(2.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(stringResource(Res.string.reste_question), color = plein.encre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            Text(stringResource(Res.string.reste_corriger), color = plein.encre, style = MaterialTheme.typography.bodyMedium)
        }
        Column(Modifier.clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)).background(MaterialTheme.colorScheme.surface)) {
            reste.demandees.forEachIndexed { rang, ligne ->
                if (rang > 0) HorizontalDivider()
                val pourquoi = ligne.raison(saisie.maintenant, saisie.fuseauDuTelephone).mots(ligne, saisie)
                LigneARepondre(ligne, reste, pourquoi, Res.string.reste_encore_la, Reponse.EncoreLa, saisie.monStock::repondre)
            }
        }
    }
}

/** Un produit, ce qu'on en sait, et sa réponse à droite. */
@Composable
private fun LigneARepondre(
    ligne: LigneDeStock,
    reste: CeQuIlReste,
    detail: String,
    mot: StringResource,
    encoreLa: Reponse,
    repondre: ((CeQuIlReste) -> CeQuIlReste) -> Unit,
) {
    val dite = reste.reponse(ligne)
    val finie = reste.finit(ligne)
    Column(Modifier.fillMaxWidth().background(if (finie) couleurs.sort.fond else MaterialTheme.colorScheme.surface).padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(min = 50.dp)) {
            Column(Modifier.weight(1f)) {
                Text(ligne.nom.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.SemiBold, textDecoration = if (finie) TextDecoration.LineThrough else null)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (ligne.seCompte) {
                Compteur((dite as? Reponse.IlEnReste)?.nombre, (ligne.reste as Reste.Compte).nombre) { deplus -> repondre { it.compter(ligne, deplus) } }
            } else {
                val signe = if (encoreLa == Reponse.EncoreLa) Dessins.coche else Dessins.entame
                Choix(stringResource(mot), signe, dite == encoreLa, couleurs.la, serre = true) { repondre { it.repondre(ligne, encoreLa) } }
                Choix(stringResource(Res.string.etat_plus_la), Dessins.croix, dite is Reponse.PlusLa, couleurs.plusLa, serre = true) { repondre { it.repondre(ligne, Reponse.PlusLa()) } }
            }
        }
        if (dite is Reponse.PlusLa && ligne.paquets.size > 1) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.reste_combien_de_paquets), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                MoinsEtPlus({ deplus -> repondre { it.compterLesPaquets(ligne, deplus) } }) { Text(stringResource(Res.string.reste_paquets_sur, dite.paquets, ligne.paquets.size), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/** « – reste 4 + » ; sans réponse, ce que dit le stock. */
@Composable
private fun Compteur(dit: Int?, enStock: Int, compter: (Int) -> Unit) {
    val teinte = when (dit) {
        null -> couleurs.pasChoisi
        0 -> couleurs.plusLa
        else -> couleurs.la
    }
    val texte = when (dit) {
        null -> enStock.toString()
        0 -> stringResource(Res.string.stock_plus_la)
        else -> stringResource(Res.string.reste_nombre, dit)
    }
    Box(Modifier.background(teinte.bord, RoundedCornerShape(14.dp)).padding(1.5.dp).background(teinte.fond, RoundedCornerShape(13.dp))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoinsEtPlus(compter, teinte) { Text(texte, color = teinte.encre, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun MoinsEtPlus(compter: (Int) -> Unit, teinte: Teinte? = null, valeur: @Composable () -> Unit) {
    val moins = stringResource(Res.string.fiche_un_de_moins)
    val plus = stringResource(Res.string.fiche_un_de_plus)
    val encre = teinte?.encre ?: MaterialTheme.colorScheme.onSurface
    TextButton(onClick = { compter(-1) }, Modifier.size(48.dp).semantics { contentDescription = moins }) { Text(stringResource(Res.string.fiche_moins), color = encre) }
    Box(Modifier.widthIn(min = 64.dp), contentAlignment = Alignment.Center) { valeur() }
    TextButton(onClick = { compter(1) }, Modifier.size(48.dp).semantics { contentDescription = plus }) { Text(stringResource(Res.string.fiche_plus), color = encre) }
}

/** Ce qui sort du stock, nommé avant de valider, et le seul bouton qui écrit. */
@Composable
private fun Valider(reste: CeQuIlReste, valider: () -> Unit) {
    val nombre = reste.reponses.size
    val sortent = reste.sortent
    Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
            val encre = if (sortent.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else couleurs.sort.encre
            if (sortent.isNotEmpty()) Icon(Dessins.croix, contentDescription = null, tint = encre, modifier = Modifier.size(15.dp))
            Text(ceQuiSort(reste), color = encre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Button(onClick = valider, enabled = nombre > 0, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(pluralStringResource(Res.plurals.reste_valider, nombre, nombre), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ceQuiSort(reste: CeQuIlReste): String {
    val sortent = reste.sortent
    if (sortent.isEmpty()) return stringResource(if (reste.reponses.isEmpty()) Res.string.reste_touche else Res.string.reste_rien_ne_sort)
    var noms = ""
    for (ligne in sortent) {
        val partis = (reste.reponse(ligne) as? Reponse.PlusLa)?.paquets
        val nom = if (partis == null || reste.finit(ligne)) ligne.nom else stringResource(Res.string.reste_paquets_partis, ligne.nom, partis, ligne.paquets.size)
        noms = if (noms.isEmpty()) nom else stringResource(Res.string.reste_liste, noms, nom)
    }
    return stringResource(if (sortent.size > 1) Res.string.reste_sortent else Res.string.reste_sort, noms)
}

/** Pourquoi l'app demande ; de quel paquet elle parle, s'il y en a plusieurs. */
@Composable
private fun Raison.mots(ligne: LigneDeStock, saisie: Saisie): String {
    val aujourdhui = saisie.aujourdhui
    val raison = when (this) {
        is Raison.Restait -> stringResource(Res.string.raison_restait, nombre, echeance(date, aujourdhui))
        Raison.AFinirAujourdhui -> stringResource(Res.string.raison_a_finir)
        is Raison.Ouvert -> stringResource(Res.string.raison_ouvert, echeance(date, aujourdhui))
        is Raison.Achete -> stringResource(Res.string.raison_achete, echeance(date, aujourdhui))
    }
    if (ligne.seCompte || ligne.paquets.size == 1) return raison
    val duquel = stringResource(if (ligne.premier.entame) Res.string.raison_paquet_entame else Res.string.raison_premier_a_finir)
    return listOf(duquel, raison).joinDetails()
}
