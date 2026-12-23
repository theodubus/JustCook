<!-- socle: couche=backlog zone=publique -->
# T-0043 — Publier la copie corrigée de la branche, la fusionner, et laisser Théo fermer la pull request 26

> statut : fait · origine : J-2026-12-23-AG · besoin : B-0036 · lu : D-0066@55444b40, backlog@8c127a76 · ref : J-2026-12-23-AI

Théo a validé D-0066 : pousser le code du premier essai sur la branche neuve
`claude/premier-essai`, ouvrir sa pull request et la fusionner à la place de la 26. La
recette, essayée, est dans J-2026-12-23-AE :

- le correctif add5a25ce5 coupé en deux, à partir de c1f7064cab ;
- puis tous les commits qui le suivent sur `claude/exciting-mccarthy-uu1qsn`, un par
  commande, dans l'ordre : les hooks refusent deux commits dans la même.

Rien ne se pousse sur la branche neuve avant que la copie soit entière et vérifiée.

## Fait quand

- [x] `git diff` entre la copie et `claude/exciting-mccarthy-uu1qsn` est vide
- [x] `python3 .socle/socle ci --base origin/main --no-selftest` passe sur la copie, avant son premier push
- [x] sa pull request est fusionnée, la CI verte, et la CI de main vérifiée ensuite
- [x] Théo a le lien de la 26, à fermer ; la 25 s'est fermée seule, ou il a aussi le sien
