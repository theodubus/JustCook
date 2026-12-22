<!-- socle: couche=backlog zone=publique -->
# B-0074 — Compléter le corpus par des photos de plusieurs produits à la fois : courses posées, étagère, frigo ouvert

> statut : ouvert · origine : J-2026-11-08-A · après : D-0033 · pour : humain · lu : backlog@c1e437b0, B-0017@0a10ac17, ADR-0008@c704b862, J-2026-11-08-A@a41da789

Le corpus de la tâche « photo de produits » ne compte que des photos de
face, un produit chacune, tirées d'Open Food Facts (D-0032). Or l'app doit
reconnaître plusieurs produits sur une même photo : Théo ne veut pas
photographier ses courses une à une (J-2026-11-08-A), et l'inventaire
initial se fait par une photo par étagère. Le schéma de la tâche rend déjà
une liste de produits ; le banc ne mesure pas encore cette reconnaissance.

Ces photos ne se trouvent pas en ligne : elles viennent de Théo, qui choisit
où elles se gardent (D-0033). L'agent les annote : chaque produit visible,
son nombre, son contenu quand il est lisible, son niveau quand il est
entamé. Théo relit les annotations.

## Satisfait quand

- [ ] une dizaine de photos de plusieurs produits sont annotées : courses posées sur une table, une étagère, le frigo ouvert
- [ ] Théo a relu les annotations
- [ ] le banc les vérifie, là où D-0033 les range
