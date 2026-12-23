# Spécification : le référentiel d'aliments

Les aliments que l'app connaît dès l'installation, avec leurs noms, leur
conservation et ce qui convertit leurs quantités. Ils remplissent l'entité
Aliment du [modèle de données](modele-de-donnees.md), à partir de deux
sources libres de droits
([ADR-0024](../../memory/decisions/ADR-0024-le-referentiel-d-aliments-part-de-donnees-libres-d.md)).
L'utilisateur ne fait aucun geste : le référentiel sert les règles de la
[péremption](dlc.md), des [conversions](conversions.md) et de la
[confiance](confiance.md), et la reconnaissance d'un nom dit ou lu.

## Les fichiers

Sous `referentiel/`, un élément par ligne :

| Fichier | Ce qu'il porte |
| --- | --- |
| `aliments.json` | les aliments |
| `categories.json` | les catégories : nom, demi-vie de la confiance, marque « chère », aliment type |
| `rayons.json` | les rayons de la liste de courses |
| `sources/foodkeeper.csv` | les durées de FoodKeeper et leurs conseils, version 128 de septembre 2018, recopiés sans changement |
| `sources/fooddata.csv` | les portions de FoodData Central utilisées, jeu « SR Legacy » d'avril 2018 |

Un aliment porte les champs du modèle de données, sauf son identifiant, tiré de
sa clé, ses dates et son origine. Chaque chiffre y dit d'où il vient :

| Champ | Forme |
| --- | --- |
| `conservation` | par emplacement : `ferme_jours_min`, `ferme_jours_max`, `ouvert_jours` ?, et sa `source` |
| `mesures` | `densite_g_par_ml` ?, `poids_piece_g` ? : une `valeur` et sa `source` |

Le `conditionnement_type`, l'achat le plus courant en France, fait exception :
c'est un ordre de grandeur que le projet écrit, sans source, et qui ne sert qu'à
estimer un niveau (« entamé »).

Une `source` est `foodkeeper:<ligne>`, `fooddata:<portion>` ou `projet`. Deux
lignes de FoodKeeper se joignent par un `+` : la seconde complète ce que la
première ne dit pas. Un chiffre tiré d'une ligne voisine (les oignons, pour
l'échalote) le dit dans sa `raison`.

## Les règles des durées

1. Une semaine vaut 7 jours, un mois 30, un an 365. « Indéfiniment » vaut
   dix ans.
2. Quand FoodKeeper donne deux durées, celle qui part de l'achat passe avant
   celle qui part de la fabrication.
3. Ouvert, l'aliment prend la plus courte des durées données.
4. Un aliment du placard dont la source ne chiffre l'ouverture qu'au frigo y va
   une fois ouvert : les deux emplacements portent cette durée ouverte, et le
   frigo garde l'aliment fermé aussi longtemps que le placard.
5. Un fruit qui « se garde jusqu'à maturité » n'a pas de chiffre au placard, et
   la source compte ensuite depuis la maturité. Le projet écrit alors une durée
   depuis l'achat, deux ou trois jours pour mûrir compris ; acheté mûr, le fruit
   se garde moins.
6. Un emplacement que la source déconseille ou ne chiffre pas n'a pas de
   durée, et rien ne la remplace : la règle de la péremption y refuse
   d'estimer. Des anchois au placard ne prennent pas les cinq ans d'une
   conserve. L'aliment type d'une catégorie ne sert qu'aux aliments que
   l'utilisateur crée.
7. Le projet n'écrit une durée que là où la source renvoie à l'emballage, ou
   vise un autre produit que le français. Il dit alors sa raison, et la
   `borne` : la ligne la plus proche de FoodKeeper, qu'il ne dépasse jamais.
   Sans ligne proche, la raison suffit.
8. FoodKeeper joint parfois un conseil à une durée (« après cuisson »,
   « congélation déconseillée »). Un chiffre tiré d'une telle ligne dit dans sa
   `raison` ce qui s'applique, et l'emplacement disparaît si le conseil
   contredit la durée : ni pizza surgelée au frigo, ni jambon au congélateur.

## Les règles des autres champs

9. Un nom ou un synonyme ne désigne qu'un aliment. Un synonyme dit la même
   chose ou une variété : le roquefort est un fromage bleu, la sardine n'est
   pas un maquereau. Il garde les allergènes et les régimes de l'aliment : des
   raviolis ne sont pas un synonyme de pâtes fraîches.
10. Un aliment compté en pièces a le poids d'une pièce, sans ce qui se jette (la
   peau de la banane, la coquille de l'œuf), comme la source le donne. Un liquide a sa densité,
   comme une farine, un sucre, une épice, un condiment et une aide à la
   pâtisserie, qu'une recette mesure à la cuillère.
11. Les allergènes sont ceux de la recette usuelle. L'emballage fait foi : l'app
    n'affirme jamais qu'un produit est sans allergène.
12. Une étiquette de régime ne se pose que si elle vaut pour tout produit de cet
    aliment. Végétarien se prend au sens courant, sans chair animale ; la
    présure d'un fromage n'y compte pas. Halal et casher ne se posent que sur un
    œuf, un fruit, un légume ou une herbe, bruts.
13. La demi-vie d'une catégorie suit la table de la confiance. Deux catégories
    s'y ajoutent : la charcuterie, 7 jours, et les légumes de garde, 30 jours,
    pour que l'app ne demande pas chaque semaine s'il reste des oignons.
14. Sont chers les viandes, les volailles, la charcuterie, les poissons et les
    fromages.

## Le contrôle

`PYTHONPATH=src python3 -m referentiel`, que les tests lancent aussi, refuse un chiffre qui ne se
recalcule pas depuis sa source, un chiffre du projet sans raison ou moins
prudent que sa borne, un conseil de la source laissé sans réponse, une étiquette
halal ou casher sur un aliment transformé, un champ absent ou inconnu, un nom partagé, une catégorie
sans demi-vie, sans marque ou sans aliment type. Ajouter un aliment est une
ligne : le contrôle dit ce qui lui manque.

## Le chargement dans l'app

L'app porte `aliments.json` et `categories.json`, pas les extraits des sources.
À chaque ouverture, elle met sa base au référentiel
([ADR-0027](../../memory/decisions/ADR-0027-la-base-suit-le-referentiel-a-chaque-ouverture-de.md)) :

- un aliment neuf ou changé s'écrit, sous l'identifiant tiré de sa clé ; une clé
  ne se renomme donc pas ;
- un aliment retiré n'est plus proposé, et les lots qui le citent gardent son nom ;
- un aliment que l'utilisateur a créé ne bouge pas ;
- un aliment que l'appareil connaît garde sa dimension, et ne perd pas son
  conditionnement type, pour que le stock de ses lots se calcule toujours
  ([ADR-0028](../../memory/decisions/ADR-0028-un-aliment-livre-garde-sur-l-appareil-sa-dimension.md)).
  Compter autrement un aliment, c'est donc en livrer un autre, sous une autre clé.

La durée d'un aliment à un emplacement suit la règle 6, et se refuse
(`conservation-inconnue`) là où rien ne la dit. Un aliment de l'utilisateur prend
toutes les durées de l'aliment type de sa catégorie, ou aucune s'il en a donné une.

## Critères d'acceptation

- Chaque aliment des photos du corpus du banc est au référentiel, par son nom
  ou un synonyme.
- Le contrôle passe, et chaque règle ci-dessus qu'il porte a un test qui la
  casse.
- Théo a vu les durées que le projet écrit lui-même, et les catégories.
- Une base neuve porte chaque aliment ; une version plus récente ne change que
  les siens ; un lot garde le nom d'un aliment retiré, et son stock se calcule
  encore quand une version compte autrement son aliment.

## Ce que cette spécification laisse de côté

- Les aliments des tickets du corpus (B-0078).
- L'emplacement où l'app range d'elle-même un aliment qu'on vient de scanner.
- Le lait cru, les conserves maison et les restes, dont la durée dépend de la
  préparation.
