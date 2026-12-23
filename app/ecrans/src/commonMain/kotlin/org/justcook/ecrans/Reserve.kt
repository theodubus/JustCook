package org.justcook.ecrans

import org.justcook.domaine.Aliment
import org.justcook.domaine.AlimentARanger
import org.justcook.domaine.Emplacement
import org.justcook.domaine.ListeARanger
import kotlin.uuid.Uuid

/** Combien de paquets d'un aliment restent à un emplacement. */
data class EnStock(val aliment: Aliment, val emplacement: Emplacement, val paquets: Int)

/** Ce que « Ranger » vient d'écrire. */
interface Rangee {
    /** Le nombre de paquets rangés. */
    val paquets: Int

    /** Défait le rangement, et rend la liste d'avant. */
    fun annuler(): ListeARanger
}

/**
 * Ce que les écrans demandent à l'appareil, sans savoir où c'est gardé. Ces
 * appels bloquent : [Saisie] les fait hors du fil de l'écran, un à la fois.
 */
interface Reserve {
    fun aliments(): List<Aliment>

    /** De quoi proposer la ligne d'un aliment ; rien s'il n'existe plus. */
    fun alimentARanger(id: Uuid): AlimentARanger?

    fun stock(): List<EnStock>

    fun listeEnCours(): ListeARanger

    fun garder(liste: ListeARanger)

    fun ranger(liste: ListeARanger): Rangee
}
