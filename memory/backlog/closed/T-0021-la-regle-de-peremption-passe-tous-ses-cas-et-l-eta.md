<!-- socle: couche=backlog zone=publique -->
# T-0021 — La règle de péremption passe tous ses cas, et l'état d'un lot en sort

> statut : fait · origine : J-2026-12-23-A · besoin : B-0027 · lu : backlog@fdd719bc · ref : ce commit

La spécification et ses cas sont approuvés (docs/specs/dlc.md, D-0029). L'état d'un
lot (`EtatDlc`) existe déjà, dans les questions du jour, et le refus
`conservation-inconnue` aussi. Une date de nature « estimée » gardée par un lot ne
compte pas comme lue : elle se recalcule.

## Fait quand

- [x] les 19 cas de docs/specs/dlc.cas.json passent, et plus aucune règle n'est « à écrire » dans RejeuDesCasTest
- [x] la mutation du module neuf n'a aucun survivant
