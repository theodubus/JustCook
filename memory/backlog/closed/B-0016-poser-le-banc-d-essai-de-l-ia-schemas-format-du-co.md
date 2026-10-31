<!-- socle: couche=backlog zone=publique -->
# B-0016 — Poser le banc d'essai de l'IA : schémas, format du corpus et lanceur

> statut : fait · origine : B-0011 · après : B-0011 · lu : backlog@4eb72722, ADR-0008@c704b862, ADR-0010@b61769b9, B-0011@1d2f2202 · ref : J-2026-10-31-T

Le banc d'ADR-0008, sans son corpus : ce qu'il faut pour noter un fournisseur.

Spécification : docs/specs/banc-d-essai.md ; code : src/banc_ia ; schémas : ia/taches.

## Critères d'acceptation

- les schémas JSON des tâches « ticket » et « photo de produits » sont versionnés
- le format d'annotation du corpus est décrit
- un lanceur Python, testé, note un fournisseur sur un corpus et rend un score par tâche
- la CI vérifie la forme des schémas et du corpus, sans aucune clé (ADR-0010)
