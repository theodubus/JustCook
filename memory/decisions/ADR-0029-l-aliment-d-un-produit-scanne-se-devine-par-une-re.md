<!-- socle: couche=decisions zone=publique -->
# ADR-0029 — L'aliment d'un produit scanné se devine par une règle, en comparant les mots de sa fiche Open Food Facts aux noms du référentiel

> statut : acceptée · date : 2026-12-23 · lu : decisions@e5637073, ADR-0009@747f531e, ADR-0024@b81fad84, ADR-0002@166276b1, F-0016@026c55e0, D-0059@8147e3fb, T-0024@597272d6, B-0088@6d0b8e52

## Contexte

Open Food Facts dit d'un code-barres son nom, sa marque, son contenu et ses
catégories, mais pas lequel de nos 241 aliments il est. Il faut le deviner sans faire
attendre, et montrer trois choix quand l'app hésite (D-0059). La base est sous ODbL :
une base qui en dérive et se publie reste sous cette licence (F-0016), et ADR-0024 l'a
tenue hors du référentiel.

## Décision

- Une règle du domaine, en code pur, compare les mots des catégories et du nom,
  demandés dans la langue de l'app, aux noms et synonymes du référentiel. Elle rend un
  aliment certain, ou trois choix au plus, ou rien.
- Aucune table de correspondance entre leurs catégories et nos aliments : un aliment se
  reconnaît par ses noms, et un synonyme ajouté sert aussi au ticket et à la voix.
- La correction de l'utilisateur prime : elle s'écrit sur le produit, que le prochain
  scan reprend sans rien demander.

## Mesure

Le 23 décembre, un essai jetable en Python, sur les 100 produits les plus scannés que
la base rend pour la France et les 29 du corpus du banc : 72 et 26 certains, dont 3 et
0 faux, jugés à la main ; 16 et 3 fois un choix ; 12 et 0 fois rien. Limite : beaucoup
des 100 sont vendus au Maroc, et le référentiel a été écrit pour couvrir les 29.

## Alternatives écartées

- **Une table de leurs catégories vers nos aliments** : plus sûre là où elle est
  remplie, mais à tenir à la main, et peut-être une base dérivée sous ODbL.
- **L'IA du téléphone** : plusieurs secondes par produit, pour un rapprochement que la
  règle réussit le plus souvent. À reprendre si les choix à toucher gênent à l'usage.
- **Prendre le premier choix sans demander** : une erreur silencieuse, que D-0059 écarte.

## Conséquences

Compléter le référentiel (B-0088) améliore la règle sans y toucher. Un nom trop large y
nuit : « lait » attire le kéfir. Le premier essai refait la mesure sur de vraies courses.
Réversible : la règle se change seule, avec ses cas.
