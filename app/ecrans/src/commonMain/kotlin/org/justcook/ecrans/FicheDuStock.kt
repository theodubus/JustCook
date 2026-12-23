package org.justcook.ecrans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.Changement
import org.justcook.domaine.Dlc
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDuPaquet
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Paquet
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reste
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.annuler
import org.justcook.ecrans.ressources.changement_annuler
import org.justcook.ecrans.ressources.etat_entame
import org.justcook.ecrans.ressources.etat_pas_entame
import org.justcook.ecrans.ressources.etat_plus_la
import org.justcook.ecrans.ressources.etat_presque_fini
import org.justcook.ecrans.ressources.fiche_revenir_a_l_estimation
import org.justcook.ecrans.ressources.stock_fiche_autre_aliment
import org.justcook.ecrans.ressources.stock_fiche_date
import org.justcook.ecrans.ressources.stock_fiche_emplacement
import org.justcook.ecrans.ressources.stock_fiche_histoire
import org.justcook.ecrans.ressources.stock_fiche_paquet
import org.justcook.ecrans.ressources.stock_fiche_quantite
import org.justcook.ecrans.ressources.stock_fiche_reste

// La fiche d'une ligne du stock, dépliée sur place : tout s'y corrige, et ce qui
// s'est passé s'y lit (docs/specs/vue-du-stock.md, « La fiche, et corriger »).

private val COINS = RoundedCornerShape(12.dp)

/** Un choix : son dessin, son mot, et sa couleur une fois choisi. Le lecteur d'écran dit s'il l'est. */
@Composable
internal fun Choix(mot: String, dessin: ImageVector, choisi: Boolean, teinte: Teinte, serre: Boolean = false, choisir: () -> Unit) {
    OutlinedButton(
        onClick = choisir,
        shape = COINS,
        border = BorderStroke(1.5.dp, if (choisi) teinte.bord else couleurs.pasChoisi.bord),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (choisi) teinte.fond else if (serre) couleurs.pasChoisi.fond else MaterialTheme.colorScheme.surface,
            contentColor = if (choisi) teinte.encre else MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = if (serre) 8.dp else 12.dp),
        modifier = Modifier.heightIn(min = 48.dp).semantics {
            selected = choisi
            role = Role.RadioButton
        },
    ) {
        Icon(dessin, contentDescription = null, Modifier.padding(end = if (serre) 4.dp else 6.dp).size(if (serre) 14.dp else 16.dp))
        Text(mot, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun Partie(titre: String, contenu: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titre, style = MaterialTheme.typography.labelLarge)
        contenu()
    }
}

@Composable
internal fun FicheDuStock(ligne: LigneDeStock, saisie: Saisie) {
    val monStock = saisie.monStock
    val paquet = monStock.paquetChoisi(ligne)
    Surface(shape = RoundedCornerShape(14.dp), color = couleurs.pasChoisi.fond, contentColor = couleurs.pasChoisi.encre, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (ligne.paquets.size > 1) Paquets(ligne, paquet, monStock)
            Partie(stringResource(Res.string.stock_fiche_reste)) { CeQuIlEnReste(paquet, monStock) }
            Partie(stringResource(Res.string.stock_fiche_emplacement)) {
                EnLigne {
                    for (lieu in Emplacement.entries) {
                        Choix(stringResource(lieu.nom()), Dessins.de(lieu), lieu == ligne.emplacement, couleurs.de(lieu)) { monStock.deplacer(ligne, paquet, lieu) }
                    }
                }
            }
            Partie(stringResource(Res.string.stock_fiche_date)) { DateDuPaquet(paquet, saisie) }
            TextButton(onClick = { saisie.chercherPour(ligne) }) { Text(stringResource(Res.string.stock_fiche_autre_aliment)) }
            Partie(stringResource(Res.string.stock_fiche_histoire)) {
                val lots = ligne.paquets.map { it.lot.id }.toSet()
                for (changement in saisie.monStock.stock.changements.filter { it.lotId in lots }) LigneDeChangement(changement, saisie, avecLeNom = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnLigne(contenu: @Composable () -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { contenu() }

/** Chaque paquet a sa ligne : la fiche corrige celui qu'on choisit. */
@Composable
private fun Paquets(ligne: LigneDeStock, choisi: Paquet, monStock: MonStock) = EnLigne {
    ligne.paquets.forEachIndexed { rang, paquet ->
        val dessin = when ((paquet.affiche as? Reste.EnEtat)?.etat) {
            EtatDuPaquet.PRESQUE_FINI -> Dessins.presqueFini
            EtatDuPaquet.ENTAME -> Dessins.entame
            EtatDuPaquet.FERME, null -> Dessins.pasEntame
        }
        val nom = listOf(stringResource(Res.string.stock_fiche_paquet, rang + 1), paquet.resteEnMots()).joinDetails()
        Choix(nom, dessin, paquet.lot.id == choisi.lot.id, couleurs.la) { monStock.choisir(paquet) }
    }
}

@Composable
private fun CeQuIlEnReste(paquet: Paquet, monStock: MonStock) {
    when (val reste = paquet.affiche) {
        is Reste.Compte -> {
            val nombre = (monStock.reglage as? Reglage.Compte)?.nombre ?: reste.nombre
            Nombre(nombre) { deplus -> monStock.compter(paquet, deplus) }
        }
        is Reste.EnEtat -> EnLigne {
            for ((etat, mot, dessin) in ETATS) Choix(stringResource(mot), dessin, reste.etat == etat, couleurs.la) { monStock.dire(paquet, etat) }
            PlusLa(paquet, monStock)
        }
    }
    if (paquet.affiche is Reste.Compte) PlusLa(paquet, monStock)
    val quantite = paquet.reste as? Precise
    if (quantite != null && paquet.taille == null) {
        Contenu(quantite, quantite.unite, stringResource(Res.string.stock_fiche_quantite), auMoins = 0.0) { monStock.dire(paquet, it) }
    }
}

@Composable
private fun PlusLa(paquet: Paquet, monStock: MonStock) =
    Choix(stringResource(Res.string.etat_plus_la), Dessins.croix, choisi = false, couleurs.plusLa) { monStock.plusLa(paquet) }

private val ETATS = listOf(
    Triple(EtatDuPaquet.FERME, Res.string.etat_pas_entame, Dessins.pasEntame),
    Triple(EtatDuPaquet.ENTAME, Res.string.etat_entame, Dessins.entame),
    Triple(EtatDuPaquet.PRESQUE_FINI, Res.string.etat_presque_fini, Dessins.presqueFini),
)

@Composable
private fun DateDuPaquet(paquet: Paquet, saisie: Saisie) {
    val reglee = saisie.monStock.reglage as? Reglage.Date
    val lue = if (reglee == null) paquet.lot.dlc?.date else reglee.date
    val dlc = lue?.let { Dlc(it, NatureDlc.REELLE) } ?: paquet.peremption?.dlc
    DateParDefileurs(dlc, lue, saisie.aujourdhui) { date -> saisie.monStock.dater(paquet, date) }
    if (lue != null) {
        TextButton(onClick = { saisie.monStock.dater(paquet, null) }) { Text(stringResource(Res.string.fiche_revenir_a_l_estimation)) }
    }
}

/** Un mouvement passé, et de quoi l'annuler. */
@Composable
internal fun LigneDeChangement(changement: Changement, saisie: Saisie, avecLeNom: Boolean) {
    val dit = changement.dit.mots()
    val quand = changement.quand(saisie.aujourdhui, saisie.fuseauDuTelephone)
    val nom = changement.nom.replaceFirstChar { it.uppercase() }
    val quoi = stringResource(Res.string.changement_annuler, if (avecLeNom) listOf(nom, dit).joinDetails() else dit)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            if (avecLeNom) Text(nom, fontWeight = FontWeight.SemiBold)
            Text(listOf(dit, quand).joinDetails(), style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(onClick = { saisie.monStock.annuler(changement) }, Modifier.semantics { contentDescription = quoi }) {
            Text(stringResource(Res.string.annuler))
        }
    }
}
