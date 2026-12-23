package org.justcook.android

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.justcook.domaine.Categorie
import org.justcook.domaine.Changement
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Lot
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.ecrans.Defaire
import org.justcook.ecrans.Rangee
import org.justcook.ecrans.Reserve
import org.justcook.stockage.MouvementNote
import org.justcook.stockage.Stockage
import org.justcook.stockage.alimentARanger
import org.justcook.stockage.annuler
import org.justcook.stockage.changerAliment
import org.justcook.stockage.dater
import org.justcook.stockage.deplacer
import org.justcook.stockage.garder
import org.justcook.stockage.listeEnCours
import org.justcook.stockage.noter
import org.justcook.stockage.produitParCode
import org.justcook.stockage.ranger
import org.justcook.stockage.remettre
import org.justcook.stockage.stockDuJour
import kotlin.time.Clock
import kotlin.uuid.Uuid

/** Ce que les écrans demandent, pris dans la base de l'appareil. */
class ReserveDeLAppareil(
    private val stockage: Stockage,
    private val horloge: Clock,
    private val fuseau: () -> TimeZone = TimeZone::currentSystemDefault,
) : Reserve {
    override fun aliments() = stockage.aliments()

    override fun alimentARanger(id: Uuid) = stockage.alimentARanger(id)

    override fun produitParCode(code: String) = stockage.produitParCode(code)

    override fun categories() = stockage.categories()

    override fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?) =
        stockage.creerAliment(nom, langue, categorie, contenu, horloge.now())

    override fun stock(langue: String) = stockage.stockDuJour(langue, horloge.now(), fuseau())

    override fun noter(ecritures: List<Ecriture>): Defaire {
        val notes = stockage.noter(ecritures, horloge.now(), fuseau())
        return Defaire { stockage.annuler(notes, horloge.now(), fuseau()) }
    }

    override fun annuler(changement: Changement) =
        stockage.annuler(listOf(MouvementNote(changement.lotId, changement.mouvementId)), horloge.now(), fuseau())

    override fun deplacer(lots: List<Uuid>, vers: Emplacement) = remettre(stockage.deplacer(lots, vers, horloge.now(), fuseau()))

    override fun dater(lots: List<Uuid>, date: LocalDate?) = remettre(stockage.dater(lots, date, horloge.now()))

    private fun remettre(lots: List<Lot>) = Defaire { stockage.remettre(lots, horloge.now()) }

    override fun changerAliment(lots: List<Uuid>, alimentId: Uuid): Defaire {
        val remplaces = stockage.changerAliment(lots, alimentId, horloge.now(), fuseau())
        return Defaire { stockage.annuler(remplaces, horloge.now(), fuseau()) }
    }

    override fun listeEnCours() = stockage.listeEnCours()

    override fun garder(liste: ListeARanger) = stockage.garder(liste)

    override fun reglages() = stockage.reglages()

    override fun regler(reglages: Reglages) = stockage.regler(reglages)

    override fun ranger(liste: ListeARanger): Rangee {
        val fait = stockage.ranger(liste, horloge.now())
        return object : Rangee {
            override val paquets = fait.lots.size

            override fun annuler() = stockage.annuler(fait, horloge.now())
        }
    }
}
