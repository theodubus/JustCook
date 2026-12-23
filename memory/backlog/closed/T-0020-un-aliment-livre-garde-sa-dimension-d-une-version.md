<!-- socle: couche=backlog zone=publique -->
# T-0020 — Un aliment livré garde sa dimension d'une version à l'autre, ou change de clé

> statut : fait · origine : J-2026-12-23-A · besoin : B-0085 · lu : backlog@fdd719bc · ref : ce commit

Une clé dit un aliment et l'unité où il se compte : en changer la dimension, c'est
en faire un autre aliment. Reste à choisir où le refus se place : au chargement,
ou dans le contrôle du dépôt.

## Fait quand

- [x] un test charge une version qui change la dimension d'un aliment cité par un lot : le stock de ce lot se calcule encore
- [x] un test ajoute, à un lot dont le journal ne se calcule plus, un mouvement : il est refusé, et rien ne s'écrit
- [x] docs/specs/referentiel.md dit la règle
