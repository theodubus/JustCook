<!-- socle: couche=backlog zone=publique -->
# T-0016 — Les données de départ du référentiel : aliments, catégories et rayons, contrôlés, qui couvrent les photos du corpus

> statut : fait · origine : J-2026-12-22-AI · après : T-0014, T-0015 · besoin : B-0026 · lu : backlog@2b6b3fb3 · ref : J-2026-12-22-AQ

La spécification d'abord, avec les données qu'elle décrit, puis la demande à
Théo : les durées et les catégories lui sont montrées, pas seulement leur
forme. Environ 150 aliments courants d'une cuisine française ; en ajouter un
est une ligne. Un aliment dont la source américaine ne vaut pas en France (les
œufs, le lait UHT) dit sa propre durée, avec sa raison.

## Fait quand

- [x] docs/specs/referentiel.md dit la forme des données et leurs règles, et Théo l'a approuvée avec les données
- [x] un test refuse un aliment sans nom français, catégorie, rayon, durées, densité ou poids d'une pièce là où ils servent, ou sans la source de ses chiffres
- [x] un test vérifie que chaque aliment des photos du corpus du banc y est, par son nom ou un synonyme
- [x] chaque catégorie a sa demi-vie, sa marque « chère » et sa conservation par défaut
