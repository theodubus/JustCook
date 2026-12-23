<!-- socle: couche=backlog zone=publique -->
# L-0010 — Lot de l'écran de validation : la règle, la liste, l'écriture, l'écran

> statut : fait · origine : D-0058@847bc58a · après : T-0026, T-0027, T-0028, T-0029 · lu : backlog@a0b38237 · utilisation-début : 96 % @ 2026-12-23T12:40:00Z, 94 % @ 2026-12-28T02:00:00Z · ref : ce commit · utilisation-fin : 45 % @ 2026-12-23T17:00:00Z, 6 % @ 2026-12-28T02:00:00Z

Le code de l'écran de validation (B-0031), dont la spécification est approuvée, pendant
que la vue du stock attend Théo (D-0063). Quatre tâches qui se suivent, du domaine à
l'écran, une par commit.

## Revues

### Passe 1 — 2026-12-23

Commits : 9dd4003..4b652c8
- Bloquant : une ligne rangée changeait l'emplacement proposé des suivantes
- Bloquant : une date tournée se perdait si l'on rangeait avant l'arrêt du défileur
- Bloquant : un second défileur faisait avancer deux fois le premier
- Bloquant : le délai d'« Annuler » repartait à zéro à chaque retour à l'accueil
- Ouvre : rien
