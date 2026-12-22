<!-- socle: couche=backlog zone=publique -->
# B-0029 — Livrer le stockage local du journal et des entités

> statut : fait · origine : B-0011 · après : B-0006, B-0020, B-0021 · lu : backlog@4eb72722, ADR-0004@88391ca8, B-0011@1d2f2202, JA-0001 · ref : J-2026-12-22-AC

La base locale du schéma cible : journal en ajout seul, entités datées (ADR-0004).

## Satisfait quand

- [x] le stock se reconstruit entièrement depuis le journal enregistré
- [x] une migration de schéma est testée
- [x] la CI est verte et la PR relue
