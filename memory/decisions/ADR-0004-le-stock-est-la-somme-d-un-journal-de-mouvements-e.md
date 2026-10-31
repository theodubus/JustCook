<!-- socle: couche=decisions zone=publique -->
# ADR-0004 — Le stock est la somme d'un journal de mouvements en ajout seul, chaque entité identifiée par un UUID

> statut : acceptée · date : 2026-10-31 · lu : decisions@739fb4fc, F-0014@5487e2e7, B-0007@78944df8

## Contexte

Une reconnaissance de ticket se trompe, et doit se corriger sans perdre la
trace ; la consommation des produits récurrents s'apprend de l'historique ;
la spécification exige que tout chiffre du stock s'explique ; et la
synchronisation d'un foyer devra fusionner des saisies faites hors ligne.
Le cadrage tranche pour un journal (F-0014).

## Décision

- Un **mouvement** est immuable : lot, type (ajout, consommation, perte,
  ajustement), quantité, source (ticket, photo, voix, recette, estimation,
  saisie), auteur, horodatage, UUID.
- Une **correction** est un mouvement nouveau, qui annule ou ajuste ; rien
  ne se réécrit.
- Le **stock d'un lot** est une fonction du domaine sur ses mouvements. Une
  vue du stock peut être gardée pour la vitesse, mais se reconstruit
  toujours depuis le journal.
- **Toute entité** porte un UUID et une date de modification. Seul le stock
  passe par un journal ; les autres entités se versionnent par leur date.

## Alternatives écartées

- **Un stock en valeur écrasée** : perd l'explication des chiffres et rend
  la fusion conflictuelle.
- **Un journal pour toutes les entités** : rien ne le demande aujourd'hui
  hors du stock.

## Conséquences

La synchronisation se réduit à l'union de journaux (son prototype : B-0007).
Le journal grossit, sans poids notable à l'échelle d'un foyer. Coûteux à
défaire dès que la phase 1 a des données : d'où l'approbation de Théo.
