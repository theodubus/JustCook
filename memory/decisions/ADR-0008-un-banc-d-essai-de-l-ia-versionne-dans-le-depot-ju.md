<!-- socle: couche=decisions zone=publique -->
# ADR-0008 — Un banc d'essai de l'IA, versionné dans le dépôt, juge chaque fournisseur et chaque changement de prompt

> statut : proposée · date : 2026-10-31 · lu : decisions@bfd27452, F-0010@427f48d2, F-0013@15087d3b, ADR-0010@889a5311

## Contexte

La lecture des tickets en local est un risque fort du cadrage, et un
changement de prompt ou de modèle peut dégrader une tâche sans que personne
ne le voie. Le cadrage prévoit un banc versionné : 30 tickets, 30 photos et
20 requêtes de repas annotés.

## Décision

- Un **corpus annoté** dans le dépôt : pour chaque entrée, la sortie JSON
  attendue. Tickets et photos en phase 0, requêtes de repas en phase 2.
- Un **lanceur en Python**, couvert par l'adaptateur actuel, rejoue le
  corpus contre un fournisseur et rend un score par tâche et par
  fournisseur.
- En CI, à chaque changement de schéma, de prompt ou de corpus : la forme
  du corpus et des schémas. Les passages qui demandent un modèle ou une clé
  se lancent à la main ou sur une machine de Théo ; aucune clé en CI
  (ADR-0010). Le niveau du téléphone se mesure dans l'app, sur le téléphone
  de référence, et son résultat s'ajoute au banc.
- Les photos sont des données personnelles : Théo choisit ce qui entre dans
  le dépôt, numéros de carte de fidélité masqués (F-0013).

## Alternatives écartées

- **Des essais à la main** : aucune comparaison dans le temps.

## Conséquences

Chaque choix de fournisseur ou de prompt s'appuie sur une mesure. Le corpus
demande à Théo des photos et un peu d'annotation. Réversible.
