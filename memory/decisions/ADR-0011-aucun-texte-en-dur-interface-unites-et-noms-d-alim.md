<!-- socle: couche=decisions zone=publique -->
# ADR-0011 — Aucun texte en dur : interface, unités et noms d'aliments passent par des catalogues localisés

> statut : acceptée · date : 2026-10-31 · lu : decisions@bf9c699b, F-0011@dfe90356

## Contexte

Le français vient d'abord, mais l'app doit pouvoir servir d'autres langues
sans réécriture (F-0011). Les unités et les noms d'aliments sont aussi
affaire de langue : « c. à soupe », « pièce », « crème fraîche ».

## Décision

- Les textes de l'interface passent par le catalogue de traduction du
  framework retenu ; le français est la langue de référence.
- Le domaine ne manipule que des unités de base et des identifiants
  d'aliments ; le format d'affichage des quantités est localisé.
- Un aliment porte ses noms par langue ; la reconnaissance (voix, ticket)
  cherche dans la langue de l'utilisateur.
- La CI refuse un texte d'interface en dur dès que le framework permet de
  le détecter.

## Conséquences

Un peu plus de cérémonie à chaque écran, en échange d'une traduction sans
réécriture. Réversible, mais coûteux à rattraper si on l'omet au début.
