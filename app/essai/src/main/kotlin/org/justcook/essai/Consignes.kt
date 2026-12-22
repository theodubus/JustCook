package org.justcook.essai

/** Ce que l'app lit d'un ticket : un aliment par ligne. */
data class Ligne(val aliment: String, val detail: String = "")

/** Les trois façons de lire un ticket que l'essai compare. */
enum class Consigne(val titre: String, val code: String) {
    TEXTE("Texte lu d'abord, puis le modèle", "texte"),
    PHOTO("Photo entière, réponse courte", "photo"),
    JSON("Photo entière, réponse JSON complète", "json"),
    ;

    /** Les lignes d'une réponse, même coupée avant sa fin. */
    fun lire(reponse: String, texte: List<String> = emptyList()): List<Ligne> = when (this) {
        TEXTE -> champs(reponse).mapNotNull { (numero, aliment) ->
            val rang = numero.toIntOrNull() ?: return@mapNotNull null
            if (aliment.isEmpty()) null else Ligne(aliment, texte.getOrElse(rang - 1) { "" })
        }
        PHOTO -> champs(reponse).mapNotNull { morceaux ->
            val detail = morceaux.drop(1).filter { it.isNotEmpty() && it != "?" }.joinToString(" × ")
            if (morceaux[0].isEmpty()) null else Ligne(morceaux[0], detail)
        }
        JSON -> ALIMENT.findAll(reponse).map { Ligne(it.groupValues[1].ifEmpty { "(non reconnu)" }) }.toList()
    }

    private fun champs(reponse: String): List<List<String>> =
        reponse.lines().map { ligne -> ligne.split(";").map { it.trim() } }.filter { it.size >= 2 }

    private companion object {
        val ALIMENT = Regex(""""aliment"\s*:\s*(?:"([^"]*)"|null)""")
    }
}

/** Les mots envoyés au modèle, réglés sur des tickets et des phrases fictifs. */
object Textes {
    const val TICKET_REGLE = """Voici les lignes numérotées d'un ticket de caisse français, lues par une machine qui a pu se tromper de lettres.
Pour chaque aliment acheté, écris le numéro de sa ligne et le nom de l'aliment en toutes lettres : déplie les abréviations, enlève la marque, le poids et le nombre, mets au singulier.
Saute les lignes qui ne se mangent pas (hygiène, entretien, sacs), l'adresse, les prix et le total. N'écris rien d'autre."""

    const val TICKET_EXEMPLE = """1 AUCHAN
2 LT RIBOT 1L AUCHAN 1,94
3 BRE 1/2 SEL 250G 2,75
4 FROM RAPE GRUYERE 150G 1,99
5 SHAMP DOP 400ML 2,35
6 HARIC VERTS EF 440G 1,10
7 CUIS PLT FERM X4 6,20
8 PDRE CACAO VAN HOUTEN 3,15
9 EPONGE X3 1,20
10 JB CRU FUM 6TR 3,49
11 PECHE JAUNE 1,80
12 TOTAL 28,42"""

    const val TICKET_EXEMPLE_REPONSE = """2;lait ribot
3;beurre demi-sel
4;gruyère râpé
6;haricot vert
7;cuisse de poulet
8;cacao en poudre
10;jambon cru
11;pêche"""

    const val TICKET_PHOTO = """Voici la photo d'un ticket de caisse français. Écris une ligne par aliment acheté, dans l'ordre du ticket :
aliment;nombre;contenu
L'aliment est écrit en toutes lettres : déplie les abréviations, enlève la marque et le poids, mets au singulier. Ainsi BRE 1/2 SEL devient beurre demi-sel, CUIS PLT FERM devient cuisse de poulet, FROM RAPE GRUYERE devient gruyère râpé.
Le contenu est celui d'un article, comme 500g ou 1l, ou ? s'il n'est pas imprimé.
Saute les lignes qui ne se mangent pas (hygiène, entretien, sacs), les prix et le total. N'écris rien d'autre."""

    const val TICKET_JSON = """Voici la photo d'un ticket de caisse français. Rends uniquement un objet JSON, sans commentaire :
{"enseigne": texte ou null, "date": "AAAA-MM-JJ" ou null, "lignes": [{"libelle": texte imprimé, "aliment": nom français au singulier, sans marque, ou null, "nombre": entier, "conditionnement": {"valeur": nombre, "unite": "g", "kg", "ml", "cl", "l" ou "piece"} ou null}]}
Une entrée par ligne d'aliment, dans l'ordre du ticket. Ignore ce qui ne se mange pas (hygiène, entretien, sacs), les prix et le total."""

    const val TRANSCRIRE = "Transcris mot à mot cette phrase dite en français. N'écris que la transcription."

    const val MOUVEMENTS = """Tu tiens le stock d'une cuisine. Transforme la phrase en mouvements, un par ligne, sous la forme :
action;aliment;quantité
L'action est acheté, mangé, fini ou jeté. La quantité est celle qui est dite, comme 2, 1 kg ou la moitié, sinon ?. N'écris rien d'autre.
Exemple, pour « j'ai pris trois citrons et j'ai fini la moutarde » :
acheté;citron;3
fini;moutarde;?

Phrase : """
}
