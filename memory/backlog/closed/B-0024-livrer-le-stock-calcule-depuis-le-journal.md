<!-- socle: couche=backlog zone=publique -->
# B-0024 — Livrer le stock calculé depuis le journal

> statut : fait · origine : B-0011 · après : B-0006, B-0020, B-0021 · lu : backlog@4eb72722, ADR-0004@88391ca8, B-0011@1d2f2202, JA-0001 · ref : ce commit

La règle spécifiée en phase 0, dans le paquet du domaine (ADR-0004).

## Satisfait quand

- [x] tous les cas du stock passent
- [x] une correction est un mouvement nouveau, jamais une réécriture
- [x] deux journaux saisis à part, réunis dans un ordre quelconque, donnent le même stock : c'est ce que la synchronisation, en phase 4, supposera (D-0045)
- [x] la CI est verte et la PR relue
