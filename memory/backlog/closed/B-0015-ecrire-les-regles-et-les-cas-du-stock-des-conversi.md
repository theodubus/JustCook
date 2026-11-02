<!-- socle: couche=backlog zone=publique -->
# B-0015 — Écrire les règles et les cas du stock, des conversions, des DLC et de la confiance

> statut : fait · origine : B-0011 · après : B-0014 · lu : backlog@4eb72722, ADR-0003@08664c8d, ADR-0006@ed7a3e75, B-0011@1d2f2202, B-0014@eaa46cc8 · ref : D-0029

Quatre règles du domaine, spécifiées avec leurs exemples avant leur code (ADR-0003, ADR-0006).

Spécifications : docs/specs/stock-journal.md, conversions.md, dlc.md,
confiance.md, avec leurs 111 cas ; approuvées par Théo par D-0029.

La règle de la confiance porte aussi le choix des questions du jour, tel
que Théo l'a voulu dans D-0023 : avec parcimonie, selon ce qui périme et a
pu être fini, jamais chaque jour sur ce qui ne périme pas.

## Critères d'acceptation

- une spécification par règle, approuvée par Théo par une demande
- les cas couvrent chaque phrase de chaque règle, cas limites compris : correction, unité incompatible, produit ouvert, péremption passée
- tous les cas passent le vérificateur
