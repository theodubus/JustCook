<!-- socle: couche=backlog zone=publique -->
# T-0034 — Passer la liste du jour de deux à cinq produits, et retirer les cas de la première maquette

> statut : ouvert · origine : D-0064@29e13595 · besoin : B-0036 · lu : backlog@a0b38237

La règle 5 de docs/specs/confiance.md passe de deux à cinq, et avec elle les sept cas de
docs/specs/questions-du-jour.cas.json et la fonction de test que D-0064 nomme, aux valeurs
qu'elle donne. `docs/specs/sortie-proposee.cas.json` se retire, et son nom de
`RejeuDesCasTest.kt`. Rien d'autre ne change dans une valeur attendue.

## Fait quand

- [ ] les cas des questions du jour se rejouent, avec les valeurs de D-0064
- [ ] `sortie-proposee` n'est plus ni un fichier ni une règle à écrire
- [ ] docs/specs/confiance.md dit cinq, et cite D-0064
