<!-- socle: couche=backlog zone=publique -->
# T-0006 — Le stock d'un lot se calcule depuis son journal et passe ses 35 cas

> statut : fait · origine : J-2026-12-22-R · après : T-0005 · besoin : B-0024 · lu : backlog@8ccc0543 · ref : ce commit

La règle de docs/specs/stock-journal.md, approuvée par D-0029, dans le module
du domaine : ordre et annulations, lot précis, lot en niveau.

## Fait quand

- [x] les 35 cas du stock passent, et ne comptent plus comme « règle pas encore écrite »
- [x] un test réunit deux journaux saisis à part, dans plusieurs ordres, et trouve le même stock
- [x] chaque fichier de la règle est au cliquet de mutation, à son plafond mesuré
