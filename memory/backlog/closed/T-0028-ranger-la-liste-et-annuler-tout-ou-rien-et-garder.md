<!-- socle: couche=backlog zone=publique -->
# T-0028 — Ranger la liste et annuler, tout ou rien, et garder une liste en cours sur l'appareil

> statut : fait · origine : D-0058@847bc58a · besoin : B-0031 · après : T-0027 · lu : backlog@a0b38237 · ref : ce commit

Ce que « Ranger » écrit, dans `app/stockage` : un lot et un ajout par paquet, ensemble ou
pas du tout ; l'annulation ; et la liste en cours, gardée sur l'appareil par une version
de plus du schéma, avec sa migration.

## Fait quand

- [x] trois paquets d'une ligne donnent trois lots et trois ajouts, et le stock suit
- [x] un refus au milieu n'écrit rien
- [x] annuler écrit une annulation par ajout, supprime les lots, et rend la liste
- [x] une liste en cours survit à la fermeture de l'app
- [x] une base de la version 1 s'ouvre avec la version 2, sans rien perdre
