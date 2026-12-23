<!-- socle: couche=backlog zone=publique -->
# T-0030 — Lire un code-barres et proposer l'aliment et le contenu : les vingt-sept cas passent

> statut : fait · origine : D-0060@1e272ed2 · besoin : B-0032 · lu : backlog@0ca248ba · ref : ce commit

Les règles 1, 4 et 10 à 15 de docs/specs/code-barres.md, en code pur, dans `app/domaine`.
La recherche d'un aliment (`Recherche.kt`) sait déjà ôter les accents.

## Fait quand

- [x] les treize cas de docs/specs/aliment-propose.cas.json et les quatorze de docs/specs/contenu-lu.cas.json se rejouent
- [x] un code à 13, 8 ou 12 chiffres se lit, un chiffre de contrôle faux l'écarte, un code propre au magasin se reconnaît
- [x] la mutation ne laisse aucun survivant sur ces règles
