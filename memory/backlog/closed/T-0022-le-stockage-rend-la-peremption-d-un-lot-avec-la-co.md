<!-- socle: couche=backlog zone=publique -->
# T-0022 — Le stockage rend la péremption d'un lot, avec la conservation de son aliment

> statut : fait · origine : J-2026-12-23-A · après : T-0021 · besoin : B-0027 · lu : backlog@fdd719bc · ref : ce commit

Ce que les écrans liront : la date d'un lot, sa nature et son état, à une heure et
dans un fuseau donnés.

## Fait quand

- [x] un test demande la péremption d'un lot sans date d'achat : celle de son premier ajout la remplace
- [x] un test passe la date d'un lot : il est douteux, et reste dans la liste des lots
- [x] un test demande celle d'un lot sans date lue, là où son aliment n'a pas de durée : la réponse est un refus
