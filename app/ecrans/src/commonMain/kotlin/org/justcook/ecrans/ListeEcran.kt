package org.justcook.ecrans

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Dimension
import org.justcook.domaine.Emplacement
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.LigneARanger
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.rangement
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.aliment_en_nombre
import org.justcook.ecrans.ressources.annuler
import org.justcook.ecrans.ressources.camera_autoriser
import org.justcook.ecrans.ressources.camera_refusee
import org.justcook.ecrans.ressources.deux_details
import org.justcook.ecrans.ressources.fermer
import org.justcook.ecrans.ressources.fiche_attente_du_reseau
import org.justcook.ecrans.ressources.fiche_autre_aliment
import org.justcook.ecrans.ressources.fiche_changer_aliment
import org.justcook.ecrans.ressources.fiche_contenu
import org.justcook.ecrans.ressources.fiche_contenu_inconnu
import org.justcook.ecrans.ressources.fiche_corriger
import org.justcook.ecrans.ressources.fiche_moins
import org.justcook.ecrans.ressources.fiche_nombre
import org.justcook.ecrans.ressources.fiche_plus
import org.justcook.ecrans.ressources.fiche_quel_aliment
import org.justcook.ecrans.ressources.fiche_recherche
import org.justcook.ecrans.ressources.fiche_retirer
import org.justcook.ecrans.ressources.fiche_revenir_a_l_estimation
import org.justcook.ecrans.ressources.fiche_source
import org.justcook.ecrans.ressources.fiche_source_licence
import org.justcook.ecrans.ressources.fiche_source_page
import org.justcook.ecrans.ressources.fiche_un_de_moins
import org.justcook.ecrans.ressources.fiche_un_de_plus
import org.justcook.ecrans.ressources.liste_ranger
import org.justcook.ecrans.ressources.liste_sans_code_barres
import org.justcook.ecrans.ressources.liste_titre
import org.justcook.ecrans.ressources.liste_vide
import org.justcook.ecrans.ressources.liste_vider
import org.justcook.ecrans.ressources.liste_vider_effet
import org.justcook.ecrans.ressources.liste_vider_question
import org.justcook.ecrans.ressources.recherche_aliment
import org.justcook.ecrans.ressources.unite_g
import org.justcook.ecrans.ressources.unite_ml
import org.justcook.ecrans.ressources.unite_piece
import org.justcook.ecrans.ressources.valider

private val HAUTEUR_DE_LA_CAMERA = 180.dp

@Composable
private fun CameraRefusee(autoriser: () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(Res.string.camera_refusee), textAlign = TextAlign.Center)
        TextButton(onClick = autoriser) { Text(stringResource(Res.string.camera_autoriser)) }
    }
}

/** L'écran de validation (docs/specs/ecran-de-validation.md) : des lignes à corriger, et un appui qui range tout. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListeEcran(saisie: Saisie, camera: Camera) {
    val liste = saisie.liste
    val defilement = rememberLazyListState()
    val haptique = LocalHapticFeedback.current
    var vider by remember { mutableStateOf(false) }
    // Une ligne neuve s'ouvre en tête : la montrer.
    LaunchedEffect(liste.lignes.firstOrNull()?.id) { defilement.animateScrollToItem(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.liste_titre)) },
                actions = {
                    if (liste.lignes.isNotEmpty()) TextButton(onClick = { vider = true }) { Text(stringResource(Res.string.liste_vider)) }
                    TextButton(onClick = saisie::revenir) { Text(stringResource(Res.string.fermer)) }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = saisie::ranger,
                enabled = liste.pretes.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            ) {
                Text(pluralStringResource(Res.plurals.liste_ranger, saisie.paquetsPrets, saisie.paquetsPrets))
            }
        },
    ) { marges ->
        Column(Modifier.fillMaxSize().padding(marges)) {
            Box(Modifier.fillMaxWidth().height(HAUTEUR_DE_LA_CAMERA).clipToBounds(), contentAlignment = Alignment.Center) {
                camera({ codes -> repeat(saisie.voir(codes)) { haptique.performHapticFeedback(HapticFeedbackType.LongPress) } }) { autoriser ->
                    CameraRefusee(autoriser)
                }
            }
            FilledTonalButton(onClick = { saisie.chercher() }, Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text(stringResource(Res.string.liste_sans_code_barres))
            }
            if (liste.lignes.isEmpty()) Text(stringResource(Res.string.liste_vide), Modifier.padding(16.dp))
            LazyColumn(state = defilement, modifier = Modifier.fillMaxSize()) {
                items(liste.lignes, key = { it.id.toString() }) { ligne ->
                    val connu = saisie.connus[ligne.alimentId]
                    if (ligne.id == liste.ouverte) Fiche(ligne, connu, saisie) else LigneFermee(ligne, connu, saisie)
                }
            }
        }
    }
    if (vider) {
        AlertDialog(
            onDismissRequest = { vider = false },
            title = { Text(stringResource(Res.string.liste_vider_question)) },
            text = { Text(stringResource(Res.string.liste_vider_effet)) },
            confirmButton = { TextButton(onClick = saisie::vider) { Text(stringResource(Res.string.liste_vider)) } },
            dismissButton = { TextButton(onClick = { vider = false }) { Text(stringResource(Res.string.annuler)) } },
        )
    }
}

@Composable
private fun LigneARanger.titre(connu: AlimentARanger?): String =
    connu?.aliment?.titre() ?: emballage?.libelle ?: stringResource(Res.string.fiche_quel_aliment)

/** Un ou deux détails sous un titre ; rien quand ils manquent tous les deux. */
@Composable
private fun Details(premier: String?, second: String?) {
    val texte = if (premier != null && second != null) stringResource(Res.string.deux_details, premier, second) else premier ?: second
    if (texte != null) Text(texte, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun LigneFermee(ligne: LigneARanger, connu: AlimentARanger?, saisie: Saisie) {
    val titre = ligne.titre(connu)
    val attente = ligne.attente(saisie)
    val rangement = connu?.let(ligne::rangement)
    ListItem(
        headlineContent = {
            Text(if (rangement != null && rangement.paquets > 1) stringResource(Res.string.aliment_en_nombre, titre, rangement.paquets) else titre)
        },
        supportingContent = when {
            rangement != null -> ({ Details(rangement.quantite.texte(), stringResource(rangement.emplacement.nom())) })
            attente != null -> ({ Text(attente) })
            ligne.emballage?.libelle != null -> ({ Text(stringResource(Res.string.fiche_quel_aliment)) })
            else -> null
        },
        modifier = Modifier.clickable(onClickLabel = stringResource(Res.string.fiche_corriger)) { saisie.ouvrir(ligne.id) },
    )
}

/** Ce qu'une ligne sans aliment attend ; rien quand c'est l'utilisateur qu'elle attend. */
@Composable
private fun LigneARanger.attente(saisie: Saisie): String? = when (saisie.attente(this).takeIf { alimentId == null }) {
    Attente.REPONSE -> stringResource(Res.string.fiche_recherche)
    Attente.RESEAU -> stringResource(Res.string.fiche_attente_du_reseau)
    null -> null
}

private const val PAGES = "https://world.openfoodfacts.org/product/"
private const val LICENCE = "https://opendatacommons.org/licenses/odbl/1-0/"

/** La base demande d'être citée partout où une de ses fiches se montre, avec sa licence. */
@Composable
private fun Citation(fiche: FicheOpenFoodFacts) {
    val liens = LocalUriHandler.current
    Text(stringResource(Res.string.fiche_source), style = MaterialTheme.typography.bodySmall)
    Row {
        TextButton(onClick = { liens.openUri(PAGES + fiche.code) }) { Text(stringResource(Res.string.fiche_source_page)) }
        TextButton(onClick = { liens.openUri(LICENCE) }) { Text(stringResource(Res.string.fiche_source_licence)) }
    }
}

/** Une ligne dépliée : tout s'y corrige. */
@Composable
private fun Fiche(ligne: LigneARanger, connu: AlimentARanger?, saisie: Saisie) {
    // Le doigt posé sur la fiche la garde ouverte, même s'il ne corrige encore rien.
    val toucher = Modifier.pointerInput(saisie) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial)
                saisie.toucherLaFiche()
            }
        }
    }
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).then(toucher)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ligne.titre(connu),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).clickable(onClickLabel = stringResource(Res.string.fiche_changer_aliment)) {
                        saisie.chercher(ligne.id)
                    }.padding(vertical = 8.dp),
                )
                TextButton(onClick = { saisie.retirer(ligne.id) }) { Text(stringResource(Res.string.fiche_retirer)) }
            }
            ligne.emballage?.let { emballage ->
                // Sans aliment, le libellé sert déjà de titre.
                Details(emballage.libelle.takeIf { connu != null }, emballage.marque)
            }
            if (connu != null) Corrections(ligne, connu, saisie) else ANommer(ligne, saisie)
            ligne.emballage?.off?.let { Citation(it) }
        }
    }
}

/** Une ligne que personne n'a nommée : un appui sur un choix, ou la recherche. */
@Composable
private fun ANommer(ligne: LigneARanger, saisie: Saisie) {
    ligne.attente(saisie)?.let { Text(it) }
    // Sans libellé, la question sert déjà de titre.
    if (ligne.emballage?.libelle != null) Text(stringResource(Res.string.fiche_quel_aliment), style = MaterialTheme.typography.titleMedium)
    val choix = ligne.choix.mapNotNull { id -> saisie.aliments.firstOrNull { it.id == id } }
    for (aliment in choix) {
        FilledTonalButton(onClick = { saisie.trancher(ligne.id, aliment) }, Modifier.fillMaxWidth()) { Text(aliment.titre()) }
    }
    TextButton(onClick = { saisie.chercher(ligne.id) }) {
        Text(stringResource(if (choix.isEmpty()) Res.string.recherche_aliment else Res.string.fiche_autre_aliment))
    }
}

@Composable
private fun Corrections(ligne: LigneARanger, connu: AlimentARanger, saisie: Saisie) {
    fun corriger(correction: (LigneARanger) -> LigneARanger) = saisie.corriger(ligne.id, correction)

    val rangement = ligne.rangement(connu)
    // Des pièces sans code-barres se comptent par le nombre : elles n'ont pas de contenu à dire.
    if (ligne.emballage != null || connu.aliment.dimension != Dimension.PIECE) {
        Contenu(rangement.quantite as? Precise, connu.aliment.dimension.unite, stringResource(Res.string.fiche_contenu), auMoins = Double.MIN_VALUE) { contenu -> corriger { it.copy(contenuCorrige = contenu) } }
    }
    Nombre(ligne.nombre) { deplus -> corriger { it.compter(deplus) } }
    Emplacements(rangement.emplacement) { choisi -> corriger { it.copy(emplacementCorrige = choisi) } }
    DateParDefileurs(rangement.dlc, ligne.dateCorrigee, saisie.aujourdhui) { date -> corriger { it.copy(dateCorrigee = date) } }
    if (ligne.dateCorrigee != null) {
        TextButton(onClick = { corriger { it.copy(dateCorrigee = null) } }) {
            Text(stringResource(Res.string.fiche_revenir_a_l_estimation))
        }
    }
}

@Composable
internal fun Nombre(nombre: Int, compter: (Int) -> Unit) {
    val moins = stringResource(Res.string.fiche_un_de_moins)
    val plus = stringResource(Res.string.fiche_un_de_plus)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(Res.string.fiche_nombre), Modifier.weight(1f))
        FilledTonalButton(onClick = { compter(-1) }, Modifier.semantics { contentDescription = moins }) { Text(stringResource(Res.string.fiche_moins)) }
        Text(nombre.toString(), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 56.dp))
        FilledTonalButton(onClick = { compter(1) }, Modifier.semantics { contentDescription = plus }) { Text(stringResource(Res.string.fiche_plus)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Emplacements(choisi: Emplacement, choisir: (Emplacement) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        Emplacement.entries.forEachIndexed { rang, emplacement ->
            SegmentedButton(
                selected = emplacement == choisi,
                onClick = { choisir(emplacement) },
                shape = SegmentedButtonDefaults.itemShape(rang, Emplacement.entries.size),
                icon = {},
                label = { Text(stringResource(emplacement.nom()), maxLines = 1) },
            )
        }
    }
}

/**
 * Le contenu d'un paquet, dans l'unité de son aliment ; le toucher ouvre le
 * clavier des chiffres, sur place. Un paquet vide ne se range pas, mais ce qu'il
 * en reste peut être nul ([auMoins]).
 */
@Composable
internal fun Contenu(contenu: Precise?, unite: UniteDeBase, nom: String, auMoins: Double, changer: (Precise) -> Unit) {
    var ouvert by remember { mutableStateOf(false) }
    if (!ouvert) {
        TextButton(onClick = { ouvert = true }) {
            Text(contenu?.texte() ?: stringResource(Res.string.fiche_contenu_inconnu))
        }
        return
    }
    var chiffres by remember { mutableStateOf("") }
    val clavier = remember { FocusRequester() }
    LaunchedEffect(Unit) { clavier.requestFocus() }
    val valeur = chiffres.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= auMoins }
    fun valider() {
        valeur?.let { changer(Precise(it, unite)) }
        ouvert = false
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = chiffres,
            onValueChange = { chiffres = it },
            singleLine = true,
            label = { Text(nom) },
            suffix = { Text(stringResource(unite.nom())) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { valider() }),
            modifier = Modifier.weight(1f).focusRequester(clavier),
        )
        TextButton(onClick = ::valider) { Text(stringResource(if (valeur == null) Res.string.annuler else Res.string.valider)) }
    }
}

private fun UniteDeBase.nom() = when (this) {
    UniteDeBase.GRAMME -> Res.string.unite_g
    UniteDeBase.MILLILITRE -> Res.string.unite_ml
    UniteDeBase.PIECE -> Res.string.unite_piece
}
