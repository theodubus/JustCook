package org.justcook.android

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.justcook.connecteurs.OpenFoodFacts
import org.justcook.connecteurs.Page
import org.justcook.domaine.Categorie
import org.justcook.domaine.Changement
import org.justcook.domaine.Ecriture
import org.justcook.domaine.Emplacement
import org.justcook.domaine.ListeARanger
import org.justcook.domaine.Quantite.Precise
import org.justcook.domaine.Reglages
import org.justcook.domaine.StockDuJour
import org.justcook.ecrans.BaseDeProduits
import org.justcook.ecrans.Rangee
import org.justcook.ecrans.Reserve
import org.justcook.ecrans.Saisie
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

/** Toute une caisse de courses, passée d'un trait devant un faux Open Food Facts. */
class VingtProduitsTest {
    private class Memoire : Reserve {
        var liste = ListeARanger()

        override fun aliments() = emptyList<Nothing>()
        override fun alimentARanger(id: Uuid) = null
        override fun produitParCode(code: String) = null
        override fun categories() = emptyList<Categorie>()
        override fun creerAliment(nom: String, langue: String, categorie: Categorie, contenu: Precise?) = error("rien à créer")
        override fun stock(langue: String) = StockDuJour()
        override fun noter(ecritures: List<Ecriture>) = error("rien à noter")
        override fun annuler(changement: Changement) = error("rien à annuler")
        override fun deplacer(lots: List<Uuid>, vers: Emplacement) = error("rien à déplacer")
        override fun dater(lots: List<Uuid>, date: LocalDate?) = error("rien à dater")
        override fun changerAliment(lots: List<Uuid>, alimentId: Uuid) = error("rien à changer")
        override fun listeEnCours() = liste
        override fun garder(liste: ListeARanger) {
            this.liste = liste
        }

        override fun ranger(liste: ListeARanger): Rangee = error("rien à ranger")
        override fun reglages() = Reglages()
        override fun regler(reglages: Reglages) = Unit
    }

    /** Un code à treize chiffres, son dernier chiffre juste. */
    private fun code(rang: Int): String {
        val debut = "3" + rang.toString().padStart(11, '0')
        val somme = debut.mapIndexed { place, chiffre -> chiffre.digitToInt() * if (place % 2 == 0) 1 else 3 }.sum()
        return debut + (10 - somme % 10) % 10
    }

    @Test
    fun vingt_produits_en_une_minute_donnent_vingt_lignes_sans_depasser_la_limite() {
        runTest {
            val lectures = mutableListOf<Long>()
            val base = OpenFoodFacts(
                version = "0.1",
                telecharger = { adresse, _ ->
                    lectures += currentTime
                    Page(200, """{"status": 1, "product": {"product_name_fr": "Produit ${adresse.substringAfter("product/").take(13)}"}}""")
                },
                temps = testTimeSource,
            )
            val reserve = Memoire()
            val saisie = Saisie({ reserve }, BaseDeProduits(base::chercher), backgroundScope, StandardTestDispatcher(testScheduler), { "fr" })
            saisie.demarrer()
            runCurrent()

            repeat(20) { rang ->
                saisie.lire(code(rang))
                advanceTimeBy(3.seconds)
            }
            assertEquals(20, reserve.liste.lignes.size)
            assertEquals(15, lectures.size)

            advanceTimeBy(1.minutes)
            assertEquals(20, lectures.size)
            for (debut in lectures) assertTrue("$lectures", lectures.count { it in debut..debut + 60_000 } <= 15)
            assertEquals((19 downTo 0).map { "Produit ${code(it)}" }, reserve.liste.lignes.map { it.emballage?.libelle })
        }
    }
}
