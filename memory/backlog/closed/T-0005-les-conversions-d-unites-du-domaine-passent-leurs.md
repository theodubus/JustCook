<!-- socle: couche=backlog zone=publique -->
# T-0005 — Les conversions d'unités du domaine passent leurs 25 cas

> statut : fait · origine : J-2026-12-22-R · besoin : B-0025 · lu : backlog@8ccc0543 · ref : ce commit

La règle de docs/specs/conversions.md, approuvée par D-0029, dans le module
du domaine : facteurs fixes, densité, poids d'une pièce, mesures de cuisine,
niveaux. Avec elle, les types de valeur qu'elle partage avec le stock
(quantité, unité, niveau, refus).

Où regarder : `RejeuDesCasTest` liste les règles à écrire ; la règle écrite
passe de `reglesAEcrire` à `reglesEcrites`, avec le lecteur de son entrée
JSON, dans les tests.

## Fait quand

- [x] les 25 cas des conversions passent, et ne comptent plus comme « règle pas encore écrite »
- [x] une conversion impossible rend son refus nommé, jamais une valeur devinée
- [x] chaque fichier de la règle est au cliquet de mutation, à son plafond mesuré
