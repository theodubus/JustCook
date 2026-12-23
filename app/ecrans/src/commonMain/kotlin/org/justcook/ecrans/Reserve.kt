package org.justcook.ecrans

import kotlinx.datetime.LocalDate
import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Categorie
import org.justcook.domaine.Changement
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Produit
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.ReponseSurUnProduit
import org.justcook.domaine.StockDuJour
import kotlin.uuid.Uuid

/** Ce que « Ranger » vient d'écrire. */
interface Rangee {
    /** Le nombre de paquets rangés. */
    val paquets: Int

    /** Défait le rangement, et rend la liste d'avant. */
    fun annuler(): ListeARanger
}

/** De quoi défaire ce qui vient de s'écrire. */
fun interface Defaire {
    fun defaire()
}

/**
 * Ce que les écrans demandent à l'appareil, sans savoir où c'est gardé. Ces
 * appels bloquent : [Saisie] les fait hors du fil de l'écran, un à la fois.
 */
interface Reserve {
    fun aliments(): List<Aliment>

    /** De quoi proposer la ligne d'un aliment ; rien s'il n'existe plus. */
    fun alimentARanger(id: Uuid): AlimentARanger?

    /** Le produit déjà rangé sous ce code-barres, avec l'aliment que l'utilisateur lui a donné. */
    fun produitParCode(code: String): Produit?

    fun categories(): List<Categorie>

    /** Crée un aliment que l'app n'avait pas ; [contenu] est celui du paquet qui l'a fait créer. */
    fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?): Aliment

    /** Le stock du moment, nommé dans [langue], et ce que l'app demande aujourd'hui. */
    fun stock(langue: String): StockDuJour

    /** Écrit ce qui vient d'être dit du stock, d'un seul tenant. */
    fun noter(ecritures: List<Ecriture>): Defaire

    /** Annule un mouvement passé. */
    fun annuler(changement: Changement)

    fun deplacer(lots: List<Uuid>, vers: Emplacement): Defaire

    /** Donne à des paquets la date de leur emballage ; sans date, l'estimation. */
    fun dater(lots: List<Uuid>, date: LocalDate?): Defaire

    /** Remplace des paquets par les mêmes, d'un autre aliment. */
    fun changerAliment(lots: List<Uuid>, alimentId: Uuid): Defaire

    fun listeEnCours(): ListeARanger

    fun garder(liste: ListeARanger)

    fun ranger(liste: ListeARanger): Rangee

    fun reglages(): Reglages

    fun regler(reglages: Reglages)
}

/** Une base de produits du commerce, hors de l'appareil. L'app marche sans elle (ADR-0009). */
fun interface BaseDeProduits {
    /** Attend son tour, si la base limite ses lectures ; ne lève jamais, faute de réseau. */
    suspend fun chercher(code: String, langue: String): ReponseSurUnProduit
}
