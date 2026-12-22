<!-- socle: couche=decisions zone=publique -->
# ADR-0024 — Le référentiel d'aliments part de données libres de tout droit : FoodKeeper pour les durées, FoodData Central pour les masses, et le projet écrit le reste

> statut : acceptée · date : 2026-12-22 · lu : decisions@f718427d, ADR-0005@b8280831, ADR-0022@83c162ba, F-0016@026c55e0, B-0026@12c4056e, B-0009@ef9e7aef

## Contexte

Le référentiel livré avec l'app donne à chaque aliment ses durées de
conservation, sa densité ou le poids d'une pièce, et ses allergènes (B-0026).
Le cadrage pensait à Open Food Facts et à « une table de conservation », sans
la nommer. Or la licence du projet n'est pas choisie (B-0009) : une source au
partage obligatoire la choisirait à la place de Théo.

## Décision

| Donnée | Source | Licence, et où elle a été lue le 2026-12-22 |
| --- | --- | --- |
| durées, fermé et ouvert, par emplacement | FoodKeeper, du ministère américain de l'agriculture | CC0, au catalogue officiel data.gov |
| densité, poids d'une pièce, cuillères | FoodData Central, du même ministère, jeu « SR Legacy » d'avril 2018 | domaine public et CC0, sur la page « API Guide » de son site |
| noms, synonymes, catégories, rayons, régimes, allergènes, demi-vies | le projet | celle du projet |

- Chaque chiffre dit sa source. Là où l'usage ou le produit français diffère
  (œufs, lait UHT, fromages au lait cru), le projet écrit sa valeur et sa
  raison.
- Les deux sources sont citées dans l'app et dans le dépôt, ce que
  FoodData Central demande sans l'exiger.

## Alternatives écartées

- **Open Food Facts, et sa liste de catégories** : sous ODbL, une base qui en
  dérive reste sous ODbL (F-0016), et elle ne porte pas de durées. Elle sert
  au scan d'un produit, dans le cache de l'appareil, pas au référentiel.
- **La table Ciqual de l'Anses** : sa licence n'a pas pu être lue à la source,
  et elle décrit la nutrition, dont le référentiel n'a pas besoin.
- **Des durées écrites de mémoire** : invérifiables, sur un sujet de sécurité
  alimentaire.

## Conséquences

CC0 n'impose rien : le projet garde le choix entre MIT, Apache 2.0 et AGPL. Les
durées sont américaines et prudentes ; Théo les voit avant qu'elles entrent
dans l'app, et l'usage dira lesquelles corriger. Réversible : une valeur se change
par une ligne, une source par une autre décision.
