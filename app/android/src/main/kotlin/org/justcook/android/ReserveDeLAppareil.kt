package org.justcook.android

import org.justcook.domaine.Categorie
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.Resultat
import org.justcook.ecrans.EnStock
import org.justcook.ecrans.Rangee
import org.justcook.ecrans.Reserve
import org.justcook.stockage.Stockage
import org.justcook.stockage.alimentARanger
import org.justcook.stockage.annuler
import org.justcook.stockage.garder
import org.justcook.stockage.listeEnCours
import org.justcook.stockage.produitParCode
import org.justcook.stockage.ranger
import kotlin.time.Clock
import kotlin.uuid.Uuid

/** Ce que les écrans demandent, pris dans la base de l'appareil. */
class ReserveDeLAppareil(private val stockage: Stockage, private val horloge: Clock) : Reserve {
    override fun aliments() = stockage.aliments()

    override fun alimentARanger(id: Uuid) = stockage.alimentARanger(id)

    override fun produitParCode(code: String) = stockage.produitParCode(code)

    override fun categories() = stockage.categories()

    override fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?) =
        stockage.creerAliment(nom, langue, categorie, contenu, horloge.now())

    override fun stock(): List<EnStock> {
        val heure = horloge.now()
        return stockage.lots()
            .filter { lot -> (stockage.stock(lot.id, heure) as? Resultat.Valeur)?.valeur?.epuise == false }
            .groupingBy { it.alimentId to it.emplacement }.eachCount()
            .mapNotNull { (cle, paquets) -> stockage.aliment(cle.first)?.let { EnStock(it, cle.second, paquets) } }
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
