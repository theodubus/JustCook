<!-- socle: couche=decisions zone=publique -->
# ADR-0006 — Chaque lot porte une confiance, qui baisse avec le temps et remonte à chaque confirmation

> statut : acceptée · date : 2026-10-31 · lu : decisions@11c3633d, F-0004@fb675890, F-0006@101ed347, ADR-0003@9b4e7d0b

## Contexte

Le risque principal du projet est un inventaire qui dérive jusqu'à ce que
l'utilisateur n'y croie plus (F-0004). Le cadrage parie sur un inventaire
« assez juste », qui avoue son doute et pose de petites questions au bon
moment, plutôt que sur une saisie exhaustive.

## Décision

- Un lot garde la date et la source de sa dernière confirmation ; sa
  **confiance**, entre 0 et 1, est calculée par le domaine à partir de
  l'heure, de cette source (un scan vaut mieux qu'une estimation) et de la
  catégorie de l'aliment (le frais perd sa confiance plus vite).
- Toute confirmation, explicite ou par un mouvement, la remonte.
- Les **questions de réconciliation** se choisissent par une règle du
  domaine : lots à forte valeur (frais, entamés, chers) et à faible
  confiance, au plus deux par jour.
- Les fonctions exactes se fixent dans leur spécification, avec leurs cas
  d'essai (ADR-0003).

## Alternatives écartées

- **Une confiance stockée et mise à jour à heure fixe** : dépend d'une
  tâche de fond, et ne se rejoue pas.
- **Pas de confiance** : rien pour dire le doute ni choisir les questions.

## Conséquences

Les suggestions peuvent dire « probablement » ; le contrôle mensuel (mesure
O3 de la spécification) dira si la règle suffit. Réversible : la fonction se
règle sans toucher aux données.
