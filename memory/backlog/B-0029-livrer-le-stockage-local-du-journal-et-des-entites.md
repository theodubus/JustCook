<!-- socle: couche=backlog zone=publique -->
# B-0029 — Livrer le stockage local du journal et des entités

> statut : ouvert · origine : B-0011 · après : B-0023 · lu : backlog@4eb72722, ADR-0004@88391ca8, B-0011@1d2f2202, B-0023@be1ed5f5

La base locale du schéma cible : journal en ajout seul, entités datées (ADR-0004).

## Critères d'acceptation

- le stock se reconstruit entièrement depuis le journal enregistré
- une migration de schéma est testée
- la CI est verte et la PR relue
