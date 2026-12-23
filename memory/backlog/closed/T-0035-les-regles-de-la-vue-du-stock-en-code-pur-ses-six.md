<!-- socle: couche=backlog zone=publique -->
# T-0035 — Les règles de la vue du stock, en code pur : ses six fichiers de cas se rejouent

> statut : fait · origine : D-0064@29e13595 · après : T-0034 · besoin : B-0036 · lu : backlog@a0b38237 · ref : ce commit

Les règles 1 à 5, 10, 12 et 18 à 20 de docs/specs/vue-du-stock.md, et la lecture des
portions, dans `app/domaine`, sans interface ni base. Les règles 6 et 7, le doute et la date
en mots, rendent une valeur que `Textes.kt` traduit.

## Fait quand

- [x] `vue-du-stock`, `reste-affiche`, `reponse-probable`, `ordre-des-sorties`, `deplacement` et `portions-lues` se rejouent
- [x] les règles 6, 7, 9, 13, 14 et 15 ont chacune un test
- [x] la mutation ne laisse aucun survivant sur ces règles
