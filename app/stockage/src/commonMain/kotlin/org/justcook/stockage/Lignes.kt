package org.justcook.stockage

import org.justcook.domaine.Aliment
import org.justcook.domaine.Dlc
import org.justcook.domaine.FicheOpenFoodFacts
import org.justcook.domaine.Foyer
import org.justcook.domaine.Lot
import org.justcook.domaine.Membre
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.Mouvement
import org.justcook.domaine.MouvementDuJournal
import org.justcook.domaine.Produit
import org.justcook.domaine.Versions
import kotlin.uuid.Uuid
import org.justcook.stockage.base.Aliment as LigneAliment
import org.justcook.stockage.base.Foyer as LigneFoyer
import org.justcook.stockage.base.Lot as LigneLot
import org.justcook.stockage.base.Membre as LigneMembre
import org.justcook.stockage.base.Mouvement as LigneMouvement
import org.justcook.stockage.base.Produit as LigneProduit

// D'une valeur du domaine à sa ligne dans la base, et retour.

internal fun Aliment.enLigne() = LigneAliment(
    id = id,
    cree_le = versions.creeLe,
    modifie_le = versions.modifieLe,
    supprime_le = versions.supprimeLe,
    cle = cle,
    noms = noms,
    synonymes = synonymes,
    categorie = categorie,
    rayon = rayon,
    dimension = dimension,
    densite_g_par_ml = mesures.densiteGParMl,
    poids_piece_g = mesures.poidsPieceG,
    equivalences = mesures.equivalences,
    conditionnement_type = mesures.conditionnementType,
    conservation = conservation,
    etiquettes_regime = regimes,
    allergenes = allergenes,
    origine = origine,
)

internal fun LigneAliment.enAliment() = Aliment(
    id = id,
    versions = Versions(cree_le, modifie_le, supprime_le),
    cle = cle,
    noms = noms,
    synonymes = synonymes,
    categorie = categorie,
    rayon = rayon,
    dimension = dimension,
    mesures = MesuresDeLAliment(densite_g_par_ml, poids_piece_g, equivalences, conditionnement_type),
    conservation = conservation,
    regimes = etiquettes_regime,
    allergenes = allergenes,
    origine = origine,
)

internal fun Produit.enLigne() = LigneProduit(
    id = id,
    cree_le = versions.creeLe,
    modifie_le = versions.modifieLe,
    supprime_le = versions.supprimeLe,
    aliment_id = alimentId,
    code_barres = codeBarres,
    marque = marque,
    libelle = libelle,
    conditionnement = conditionnement,
    unites_par_paquet = unitesParPaquet?.toLong(),
    off_code = off?.code,
    off_lu_le = off?.luLe,
)

internal fun LigneProduit.enProduit() = Produit(
    id = id,
    versions = Versions(cree_le, modifie_le, supprime_le),
    alimentId = aliment_id,
    codeBarres = code_barres,
    marque = marque,
    libelle = libelle,
    conditionnement = conditionnement,
    unitesParPaquet = unites_par_paquet?.toInt(),
    off = off_code?.let { FicheOpenFoodFacts(it, checkNotNull(off_lu_le)) },
)

internal fun Lot.enLigne() = LigneLot(
    id = id,
    cree_le = versions.creeLe,
    modifie_le = versions.modifieLe,
    supprime_le = versions.supprimeLe,
    aliment_id = alimentId,
    produit_id = produitId,
    emplacement = emplacement,
    mode = forme,
    achete_le = acheteLe,
    dlc = dlc?.date,
    dlc_nature = dlc?.nature,
    ouvert_le = ouvertLe,
    confirme_le = confirmeLe,
    confirme_par = confirmePar,
    garde_depuis = gardeDepuis,
    question_le = questionLe,
)

internal fun LigneLot.enLot() = Lot(
    id = id,
    versions = Versions(cree_le, modifie_le, supprime_le),
    alimentId = aliment_id,
    produitId = produit_id,
    emplacement = emplacement,
    forme = mode,
    acheteLe = achete_le,
    dlc = dlc?.let { Dlc(it, checkNotNull(dlc_nature)) },
    ouvertLe = ouvert_le,
    confirmeLe = confirme_le,
    confirmePar = confirme_par,
    gardeDepuis = garde_depuis,
    questionLe = question_le,
)

internal fun Foyer.enLigne() =
    LigneFoyer(id, versions.creeLe, versions.modifieLe, versions.supprimeLe, nom, couvertsDefaut.toLong())

internal fun LigneFoyer.enFoyer() =
    Foyer(id, Versions(cree_le, modifie_le, supprime_le), nom, couverts_defaut.toInt())

internal fun Membre.enLigne() = LigneMembre(
    id = id,
    cree_le = versions.creeLe,
    modifie_le = versions.modifieLe,
    supprime_le = versions.supprimeLe,
    foyer_id = foyerId,
    nom = nom,
    aversions = aversions,
    regimes = regimes,
    allergies = allergies,
)

internal fun LigneMembre.enMembre() = Membre(
    id = id,
    versions = Versions(cree_le, modifie_le, supprime_le),
    foyerId = foyer_id,
    nom = nom,
    aversions = aversions,
    regimes = regimes,
    allergies = allergies,
)

private const val AJOUT = "ajout"
private const val CONSOMMATION = "consommation"
private const val PERTE = "perte"
private const val AJUSTEMENT = "ajustement"
private const val CONFIRMATION = "confirmation"
private const val ANNULATION = "annulation"

internal fun MouvementDuJournal.enLigne() = LigneMouvement(
    id = Uuid.parse(mouvement.id),
    lot_id = lotId,
    type = when (mouvement) {
        is Mouvement.Ajout -> AJOUT
        is Mouvement.Consommation -> CONSOMMATION
        is Mouvement.Perte -> PERTE
        is Mouvement.Ajustement -> AJUSTEMENT
        is Mouvement.Confirmation -> CONFIRMATION
        is Mouvement.Annulation -> ANNULATION
    },
    quantite = when (val m = mouvement) {
        is Mouvement.Ajout -> m.quantite
        is Mouvement.Sortie -> m.quantite
        is Mouvement.Ajustement -> m.quantite
        is Mouvement.Confirmation, is Mouvement.Annulation -> null
    },
    annule_id = (mouvement as? Mouvement.Annulation)?.let { Uuid.parse(it.annuleId) },
    source = source,
    auteur_id = auteurId,
    appareil_id = appareilId,
    horodatage = mouvement.horodatage,
    enregistre_le = enregistreLe,
    realisation_id = realisationId,
)

internal fun LigneMouvement.enMouvementDuJournal() = MouvementDuJournal(
    lotId = lot_id,
    mouvement = when (type) {
        AJOUT -> Mouvement.Ajout(id.toString(), horodatage, checkNotNull(quantite))
        CONSOMMATION -> Mouvement.Consommation(id.toString(), horodatage, quantite)
        PERTE -> Mouvement.Perte(id.toString(), horodatage, quantite)
        AJUSTEMENT -> Mouvement.Ajustement(id.toString(), horodatage, checkNotNull(quantite))
        CONFIRMATION -> Mouvement.Confirmation(id.toString(), horodatage)
        ANNULATION -> Mouvement.Annulation(id.toString(), horodatage, checkNotNull(annule_id).toString())
        else -> error("type de mouvement inconnu : $type")
    },
    source = source,
    auteurId = auteur_id,
    appareilId = appareil_id,
    enregistreLe = enregistre_le,
    realisationId = realisation_id,
)
