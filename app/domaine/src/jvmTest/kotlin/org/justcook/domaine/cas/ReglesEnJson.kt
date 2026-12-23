package org.justcook.domaine.cas

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.justcook.domaine.Aliment
import org.justcook.domaine.Confiance
import org.justcook.domaine.Conservation
import org.justcook.domaine.Dimension
import org.justcook.domaine.Dlc
import org.justcook.domaine.Emplacement
import org.justcook.domaine.EtatDlc
import org.justcook.domaine.FormeDuLot
import org.justcook.domaine.LigneDeStock
import org.justcook.domaine.Lot
import org.justcook.domaine.LotAVerifier
import org.justcook.domaine.MesuresDeLAliment
import org.justcook.domaine.ModeDuLot
import org.justcook.domaine.Mouvement
import org.justcook.domaine.NatureDlc
import org.justcook.domaine.Niveau
import org.justcook.domaine.Origine
import org.justcook.domaine.Paquet
import org.justcook.domaine.PaquetDemande
import org.justcook.domaine.Peremption
import org.justcook.domaine.ProduitNomme
import org.justcook.domaine.Quantite
import org.justcook.domaine.QuantiteSaisie
import org.justcook.domaine.Reponse
import org.justcook.domaine.Reste
import org.justcook.domaine.Resultat
import org.justcook.domaine.Source
import org.justcook.domaine.UniteDeBase
import org.justcook.domaine.Versions
import org.justcook.domaine.calculerConfiance
import org.justcook.domaine.calculerStock
import org.justcook.domaine.choisirQuestions
import org.justcook.domaine.conservationA
import org.justcook.domaine.convertir
import org.justcook.domaine.deplacer
import org.justcook.domaine.durees
import org.justcook.domaine.emplacementPropose
import org.justcook.domaine.lireContenu
import org.justcook.domaine.lirePortions
import org.justcook.domaine.ordreDesSorties
import org.justcook.domaine.peremption
import org.justcook.domaine.proposer
import org.justcook.domaine.quantiteProposee
import org.justcook.domaine.reponseProbable
import org.justcook.domaine.resteAffiche
import org.justcook.domaine.vueDuStock
import kotlin.time.Instant
import kotlin.uuid.Uuid

// Chaque règle du domaine, vue des cas : son entrée lue du JSON, sa sortie
// rendue en JSON. Un champ inconnu lève une erreur : un cas qu'on ne lit pas
// en entier ne prouverait rien.

internal val conversions: Regle = { entree, _ ->
    entree.champs("quantite", "vers", "aliment", "conditionnement")
    convertir(
        quantite = entree.objet("quantite").quantiteSaisie(),
        vers = uniteDeBase(entree.texte("vers")),
        aliment = entree["aliment"]?.jsonObject?.mesuresDeLAliment() ?: MesuresDeLAliment(),
        conditionnement = entree["conditionnement"]?.jsonObject?.quantitePrecise(),
    ).enSortie { it.enJson() }
}

internal val stockJournal: Regle = { entree, heure ->
    entree.champs("lot", "mouvements")
    calculerStock(
        lot = entree.objet("lot").modeDuLot(),
        journal = entree.getValue("mouvements").jsonArray.map { it.jsonObject.mouvement() }.toSet(),
        heure = heure,
    ).enSortie { JsonObject(mapOf("epuise" to JsonPrimitive(it.epuise), "quantite" to it.quantite.enJson())) }
}

internal val confiance: Regle = { entree, heure ->
    entree.champs("lot", "demi_vie_jours")
    val lot = entree.objet("lot").also { it.champs("confirme_le", "confirme_par") }
    val calculee = calculerConfiance(
        confirmeLe = lot.instant("confirme_le"),
        confirmePar = Source.entries.single { it.cle == lot.texte("confirme_par") },
        demiVieJours = entree.nombre("demi_vie_jours"),
        heure = heure,
    )
    Sortie.Valeur(
        JsonObject(mapOf("confiance" to JsonPrimitive(calculee.valeur), "degre" to JsonPrimitive(calculee.degre.cle))),
    )
}

internal val dlc: Regle = { entree, heure ->
    entree.champs("fuseau", "lot", "conservation")
    val lot = entree.objet("lot").lotDate()
    lot.peremption(
        journal = emptySet(),
        conservation = entree.objet("conservation").alimentConserve().conservationA(lot.emplacement, alimentType = null),
        heure = heure,
        fuseau = TimeZoneContext.System.get(entree.texte("fuseau")),
    ).enSortie {
        JsonObject(
            mapOf(
                "dlc" to JsonPrimitive(it.dlc.date.toString()),
                "nature" to JsonPrimitive(it.dlc.nature.cle),
                "etat" to JsonPrimitive(it.etat.cle),
            ),
        )
    }
}

internal val questionsDuJour: Regle = { entree, heure ->
    entree.champs("deja_posees_aujourdhui", "lots")
    val questions = choisirQuestions(
        lots = entree.getValue("lots").jsonArray.map { it.jsonObject.lotAVerifier() },
        dejaPoseesAujourdhui = entree.getValue("deja_posees_aujourdhui").jsonPrimitive.int,
        heure = heure,
    )
    Sortie.Valeur(JsonObject(mapOf("questions" to JsonArray(questions.map(::JsonPrimitive)))))
}

internal val ligneProposee: Regle = { entree, _ ->
    entree.champs("aliment", "contenu", "dernier_emplacement")
    val aliment = entree.objet("aliment").alimentARanger()
    val emplacement = aliment.emplacementPropose(
        durees = aliment.durees(alimentType = null),
        derniere = entree["dernier_emplacement"]?.let { emplacement(it.jsonPrimitive.content) },
    )
    val quantite = aliment.quantiteProposee(entree["contenu"]?.jsonObject?.quantitePrecise())
    Sortie.Valeur(JsonObject(mapOf("emplacement" to JsonPrimitive(emplacement.cle), "quantite" to quantite.enJson())))
}

internal val alimentPropose: Regle = { entree, _ ->
    entree.champs("produit", "aliments")
    val cles = entree.getValue("aliments").jsonArray.map { it.jsonObject.texte("cle") }
    val aliments = entree.getValue("aliments").jsonArray.mapIndexed { rang, aliment -> aliment.jsonObject.alimentNomme(rang) }
    val proposes = aliments.proposer(entree.objet("produit").produitNomme(), "fr")
    Sortie.Valeur(
        JsonObject(
            mapOf(
                "certain" to JsonPrimitive(proposes.certain),
                "aliments" to JsonArray(proposes.aliments.map { id -> JsonPrimitive(cles[aliments.indexOfFirst { it.id == id }]) }),
            ),
        ),
    )
}

internal val contenuLu: Regle = { entree, _ ->
    entree.champs("texte", "valeur", "unite")
    val chiffre = if ("valeur" in entree || "unite" in entree) JsonObject(entree - "texte").quantitePrecise() else null
    lireContenu(entree["texte"]?.jsonPrimitive?.content, chiffre).enSortie { it.enJson() }
}

internal val portionsLues: Regle = { entree, _ ->
    entree.champs("texte")
    Sortie.Valeur(JsonObject(mapOf("portions" to JsonPrimitive(lirePortions(entree["texte"]?.jsonPrimitive?.content)))))
}

internal val resteAffiche: Regle = { entree, _ ->
    entree.champs("dimension", "range", "reste", "ouvert", "portions")
    val reste = resteAffiche(
        dimension = Dimension.entries.single { it.cle == entree.texte("dimension") },
        range = entree.objet("range").quantite(),
        reste = entree.objet("reste").quantite(),
        ouvert = entree.getValue("ouvert").jsonPrimitive.boolean,
        portions = entree["portions"]?.jsonPrimitive?.int,
    )
    Sortie.Valeur(
        when (reste) {
            is Reste.Compte -> JsonObject(mapOf("compte" to JsonPrimitive(reste.nombre)))
            is Reste.EnEtat -> JsonObject(mapOf("etat" to JsonPrimitive(reste.etat.cle)))
        },
    )
}

internal val reponseProbable: Regle = { entree, _ ->
    entree.champs("lots")
    val paquets = entree.getValue("lots").jsonArray.map { it.jsonObject }.map {
        it.champs("confiance", "compte")
        PaquetDemande(Confiance(it.nombre("confiance")), it["compte"]?.jsonPrimitive?.int)
    }
    Sortie.Valeur(
        when (val reponse = reponseProbable(paquets)) {
            is Reponse.IlEnReste -> JsonObject(mapOf("reste" to JsonPrimitive(reponse.nombre)))
            Reponse.EncoreLa -> JsonObject(mapOf("reponse" to JsonPrimitive("encore-la")))
            Reponse.PlusLa(1) -> JsonObject(mapOf("reponse" to JsonPrimitive("plus-la")))
            else -> error("réponse sans clé : $reponse")
        },
    )
}

internal val vueDuStock: Regle = { entree, _ ->
    entree.champs("lots")
    val lots = entree.getValue("lots").jsonArray.map { it.jsonObject }
    val ids = lots.map { it.texte("id") }
    val vue = lots.map { it.paquetDeLaVue(ids) }.vueDuStock("fr")
    fun List<LigneDeStock>.enJson() = JsonArray(map { ligne -> JsonArray(ligne.paquets.map { JsonPrimitive(ids[it.lot.id.rang()]) }) })
    Sortie.Valeur(
        JsonObject(
            mapOf("a_finir" to vue.aFinir.enJson()) +
                Emplacement.entries.associate { it.cle to vue.parEmplacement[it].orEmpty().enJson() },
        ),
    )
}

internal val ordreDesSorties: Regle = { entree, _ ->
    entree.champs("lignes")
    val lignes = entree.getValue("lignes").jsonArray.map { it.jsonObject }
    val ids = lignes.map { it.texte("id") }
    val paquets = lignes.map { JsonObject(it - "jours_de_sortie").paquetDeLaVue(ids) }
    val jours = paquets.zip(lignes).associate { (paquet, ligne) -> paquet.aliment.id to ligne.getValue("jours_de_sortie").jsonPrimitive.int }
    val ordre = paquets.vueDuStock("fr").ordreDesSorties(jours)
    Sortie.Valeur(JsonObject(mapOf("ordre" to JsonArray(ordre.map { JsonPrimitive(ids[it.premier.lot.id.rang()]) }))))
}

internal val deplacement: Regle = { entree, heure ->
    entree.champs("fuseau", "lot", "vers")
    val deplace = entree.objet("lot").lotDate()
        .deplacer(emplacement(entree.texte("vers")), heure, TimeZoneContext.System.get(entree.texte("fuseau")))
    val champs = mapOf(
        "emplacement" to deplace.emplacement.cle,
        "achete_le" to deplace.acheteLe?.toString(),
        "garde_depuis" to deplace.gardeDepuis?.toString(),
        "ouvert_le" to deplace.ouvertLe?.toString(),
        "dlc" to deplace.dlc?.date?.toString(),
        "dlc_nature" to deplace.dlc?.nature?.cle,
    )
    Sortie.Valeur(JsonObject(champs.filterValues { it != null }.mapValues { JsonPrimitive(it.value) }))
}

private fun <T> Resultat<T>.enSortie(enJson: (T) -> JsonElement): Sortie = when (this) {
    is Resultat.Valeur -> Sortie.Valeur(enJson(valeur))
    is Resultat.Refuse -> Sortie.Refus(refus.cle)
}

private fun JsonObject.quantiteSaisie(): QuantiteSaisie {
    if ("niveau" in this) return QuantiteSaisie.EnNiveau(niveau())
    champs("valeur", "unite")
    return QuantiteSaisie.Chiffree(nombre("valeur"), texte("unite"))
}

private fun JsonObject.mesuresDeLAliment(): MesuresDeLAliment {
    champs("densite_g_par_ml", "poids_piece_g", "equivalences", "conditionnement_type")
    return MesuresDeLAliment(
        densiteGParMl = this["densite_g_par_ml"]?.jsonPrimitive?.double,
        poidsPieceG = this["poids_piece_g"]?.jsonPrimitive?.double,
        equivalences = this["equivalences"]?.jsonArray.orEmpty().map { it.jsonObject }.associate {
            it.champs("mesure", "quantite")
            it.texte("mesure") to it.objet("quantite").quantitePrecise()
        },
        conditionnementType = this["conditionnement_type"]?.jsonObject?.quantitePrecise(),
    )
}

private fun JsonObject.modeDuLot(): ModeDuLot {
    champs("mode", "unite", "conditionnement")
    val conditionnement = this["conditionnement"]?.jsonObject?.quantitePrecise()
    return when (val mode = texte("mode")) {
        "precis" -> ModeDuLot.Precis(uniteDeBase(texte("unite")), conditionnement)
        "niveau" -> ModeDuLot.EnNiveau(conditionnement).also { check("unite" !in this) { "un lot en niveau n'a pas d'unité" } }
        else -> error("mode inconnu : $mode")
    }
}

private fun JsonObject.mouvement(): Mouvement {
    champs("id", "type", "quantite", "annule_id", "horodatage")
    val id = texte("id")
    val horodatage = instant("horodatage")
    val quantite = this["quantite"]?.jsonObject?.quantite()
    val type = texte("type")
    check(("annule_id" in this) == (type == "annulation")) { "annule_id ne va qu'avec une annulation" }
    check(quantite == null || type !in setOf("confirmation", "annulation")) { "$type : quantité en trop" }
    return when (type) {
        "ajout" -> Mouvement.Ajout(id, horodatage, checkNotNull(quantite))
        "consommation" -> Mouvement.Consommation(id, horodatage, quantite)
        "perte" -> Mouvement.Perte(id, horodatage, quantite)
        "ajustement" -> Mouvement.Ajustement(id, horodatage, checkNotNull(quantite))
        "confirmation" -> Mouvement.Confirmation(id, horodatage)
        "annulation" -> Mouvement.Annulation(id, horodatage, texte("annule_id"))
        else -> error("type inconnu : $type")
    }
}

private fun JsonObject.lotAVerifier(): LotAVerifier {
    champs("id", "confiance", "demi_vie_jours", "entame", "cher", "etat_dlc", "derniere_question_le")
    return LotAVerifier(
        id = texte("id"),
        confiance = Confiance(nombre("confiance")),
        demiVieJours = nombre("demi_vie_jours"),
        entame = getValue("entame").jsonPrimitive.boolean,
        cher = getValue("cher").jsonPrimitive.boolean,
        etatDlc = EtatDlc.entries.single { it.cle == texte("etat_dlc") },
        derniereQuestionLe = if ("derniere_question_le" in this) instant("derniere_question_le") else null,
    )
}

private val jamais = Versions(Instant.DISTANT_PAST, Instant.DISTANT_PAST)

/** Un lot dont le cas ne dit que les dates ; sa création, si la règle la lisait, fausserait la sortie. */
private fun JsonObject.lotDate(): Lot {
    champs("emplacement", "achete_le", "ouvert_le", "garde_depuis", "dlc", "dlc_nature")
    return Lot(
        id = Uuid.NIL,
        versions = jamais,
        alimentId = Uuid.NIL,
        emplacement = emplacement(texte("emplacement")),
        forme = FormeDuLot.PRECIS,
        acheteLe = date("achete_le"),
        dlc = if ("dlc" in this || "dlc_nature" in this) {
            Dlc(checkNotNull(date("dlc")), NatureDlc.entries.single { it.cle == texte("dlc_nature") })
        } else {
            null
        },
        ouvertLe = date("ouvert_le"),
        gardeDepuis = date("garde_depuis"),
        confirmeLe = jamais.creeLe,
        confirmePar = Source.SAISIE,
    )
}

/** L'identifiant d'un lot est son rang parmi ceux du cas, à l'envers : l'ordre d'arrivée ne range rien par chance. */
private fun Uuid.rang(): Int = toLongs { _, bas -> Int.MAX_VALUE - bas.toInt() }

private fun idDuRang(rang: Int) = Uuid.fromLongs(0, (Int.MAX_VALUE - rang).toLong())

/** Un paquet dont le cas ne dit que ce que la vue en regarde. Son aliment et son produit s'identifient par leur texte. */
private fun JsonObject.paquetDeLaVue(ids: List<String>): Paquet {
    champs("id", "aliment", "nom", "produit", "emplacement", "achete_le", "dlc", "etat_dlc", "entame", "epuise")
    fun id(texte: String) = Uuid.fromLongs(1, texte.hashCode().toLong())
    val plein = Quantite.EnNiveau(Niveau.PLEIN)
    val etat = EtatDlc.entries.single { it.cle == texte("etat_dlc") }
    val date = date("dlc")
    check(date != null || etat == EtatDlc.OK) { "un lot sans date ne presse pas" }
    val lot = JsonObject(filterKeys { it == "achete_le" } + mapOf("emplacement" to (this["emplacement"] ?: JsonPrimitive("placard")))).lotDate()
    val aliment = JsonObject(emptyMap()).alimentConserve().copy(id = id(this["aliment"]?.jsonPrimitive?.content ?: texte("nom")), noms = mapOf("fr" to texte("nom")))
    return Paquet(
        lot = lot.copy(
            id = idDuRang(ids.indexOf(texte("id"))),
            alimentId = aliment.id,
            produitId = this["produit"]?.let { id(it.jsonPrimitive.content) },
            ouvertLe = LocalDate(2026, 12, 1).takeIf { getValue("entame").jsonPrimitive.boolean },
        ),
        aliment = aliment,
        range = plein,
        reste = plein.takeIf { this["epuise"]?.jsonPrimitive?.boolean != true },
        peremption = date?.let { Peremption(Dlc(it, NatureDlc.REELLE), etat) },
        confiance = Confiance(1.0),
        demiVieJours = 7.0,
        cher = false,
    )
}

/** Un aliment dont le cas ne dit que la conservation. */
private fun JsonObject.alimentConserve() = Aliment(
    id = Uuid.NIL,
    versions = jamais,
    cle = null,
    noms = mapOf("fr" to ""),
    categorie = "",
    rayon = "",
    dimension = Dimension.MASSE,
    conservation = entries.associate { (ou, duree) -> emplacement(ou) to duree.jsonObject.conservation() },
    origine = Origine.REFERENTIEL,
)

/** Un aliment dont le cas dit ce que l'écran de validation en regarde. */
private fun JsonObject.alimentARanger(): Aliment {
    champs("categorie", "dimension", "conservation", "densite_g_par_ml", "poids_piece_g", "conditionnement_type")
    return objet("conservation").alimentConserve().copy(
        categorie = texte("categorie"),
        dimension = Dimension.entries.single { it.cle == texte("dimension") },
        mesures = JsonObject(this - setOf("categorie", "dimension", "conservation")).mesuresDeLAliment(),
    )
}

/** Un aliment dont le cas ne dit que les noms, le premier affiché, les autres synonymes. */
private fun JsonObject.alimentNomme(rang: Int): Aliment {
    champs("cle", "noms")
    val noms = getValue("noms").jsonArray.map { it.jsonPrimitive.content }
    return JsonObject(emptyMap()).alimentConserve().copy(
        id = Uuid.fromLongs(0, rang.toLong()),
        noms = mapOf("fr" to noms.first()),
        synonymes = mapOf("fr" to noms.drop(1)),
    )
}

private fun JsonObject.produitNomme(): ProduitNomme {
    champs("nom", "nom_generique", "categories")
    return ProduitNomme(
        nom = this["nom"]?.jsonPrimitive?.content,
        nomGenerique = this["nom_generique"]?.jsonPrimitive?.content,
        categories = getValue("categories").jsonArray.map { it.jsonPrimitive.content },
    )
}

private fun JsonObject.conservation(): Conservation {
    champs("ferme_jours_min", "ferme_jours_max", "ouvert_jours")
    fun jours(nom: String) = this[nom]?.jsonPrimitive?.int
    return Conservation(checkNotNull(jours("ferme_jours_min")), checkNotNull(jours("ferme_jours_max")), jours("ouvert_jours"))
}

private fun emplacement(cle: String): Emplacement = Emplacement.entries.single { it.cle == cle }

private fun JsonObject.date(nom: String): LocalDate? = this[nom]?.let { LocalDate.parse(it.jsonPrimitive.content) }

private fun JsonObject.quantite(): Quantite =
    if ("niveau" in this) Quantite.EnNiveau(niveau()) else quantitePrecise()

private fun JsonObject.quantitePrecise(): Quantite.Precise {
    champs("valeur", "unite")
    return Quantite.Precise(nombre("valeur"), uniteDeBase(texte("unite")))
}

private fun JsonObject.niveau(): Niveau {
    champs("niveau")
    return Niveau.entries.single { it.cle == texte("niveau") }
}

private fun uniteDeBase(cle: String): UniteDeBase = UniteDeBase.entries.single { it.cle == cle }

private fun Quantite?.enJson(): JsonElement = when (this) {
    null -> JsonNull
    is Quantite.Precise -> JsonObject(mapOf("valeur" to JsonPrimitive(valeur), "unite" to JsonPrimitive(unite.cle)))
    is Quantite.EnNiveau -> JsonObject(mapOf("niveau" to JsonPrimitive(niveau.cle)))
}

private fun JsonObject.champs(vararg connus: String) =
    check(connus.toSet().containsAll(keys)) { "champs inconnus : ${keys - connus.toSet()}" }

private fun JsonObject.objet(nom: String): JsonObject = getValue(nom).jsonObject

private fun JsonObject.nombre(nom: String): Double = getValue(nom).jsonPrimitive.double

private fun JsonObject.texte(nom: String): String = getValue(nom).jsonPrimitive.content

private fun JsonObject.instant(nom: String): Instant = Instant.parse(texte(nom))
