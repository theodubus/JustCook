<!-- socle: couche=backlog zone=publique -->
# T-0034 — Passer la liste du jour de deux à cinq produits, et retirer les cas de la première maquette

> statut : fait · origine : D-0064@29e13595 · besoin : B-0036 · lu : backlog@a0b38237 · ref : ce commit

La règle 5 de docs/specs/confiance.md passe de deux à cinq, et avec elle les sept cas de
docs/specs/questions-du-jour.cas.json et la fonction de test que D-0064 nomme, aux valeurs
qu'elle donne. Le fichier de cas « sortie-proposee » se retire, et son nom de
`RejeuDesCasTest.kt`. Rien d'autre ne change dans une valeur attendue.

## Fait quand

- [x] les cas des questions du jour se rejouent, avec les valeurs de D-0064
- [x] `sortie-proposee` n'est plus ni un fichier ni une règle à écrire
- [x] docs/specs/confiance.md dit cinq, et cite D-0064
