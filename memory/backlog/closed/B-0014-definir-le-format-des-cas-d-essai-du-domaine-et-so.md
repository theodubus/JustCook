<!-- socle: couche=backlog zone=publique -->
# B-0014 — Définir le format des cas d'essai du domaine et son vérificateur

> statut : fait · origine : B-0011 · après : B-0013 · lu : backlog@4eb72722, ADR-0003@08664c8d, B-0011@1d2f2202, B-0013@26ec6adb · ref : J-2026-10-31-S

Le format JSON des cas d'ADR-0003, et un vérificateur Python que l'adaptateur actuel teste.

Spécification : docs/specs/cas-d-essai.md ; vérificateur : src/cas_essai.

## Critères d'acceptation

- le format est décrit sous docs/specs : la règle en une phrase, l'heure, l'entrée, la sortie attendue
- un script Python vérifie la forme de tous les cas ; ses tests pytest passent
- un cas mal formé fait échouer la CI
