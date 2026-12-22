<!-- socle: couche=backlog zone=publique -->
# L-0006 — Lot du rejeu : un correctif de n'importe quel module se rejoue en CI

> statut : fait · origine : J-2026-12-22-AB · après : T-0013 · lu : backlog@d33a9f90 · utilisation-début : 43 % @ 2026-12-23T00:40:00Z, 6 % @ 2026-12-27T20:00:00Z · ref : ce commit · utilisation-fin : 71 % @ 2026-12-23T00:40:00Z, 9 % @ 2026-12-27T20:00:00Z

Une tâche seule : la commande qui rejoue un correctif de l'app se change dans
`build.gradle.kts` et dans l'adaptateur Kotlin, un fichier protégé. Le
référentiel (B-0026) fait son propre lot.

## Revues

### Passe 1 — 2026-12-22

Commits : 794b48f..a75c80b
- Bloquant : un contrôle rouge sur le code d'avant (pureté du domaine, migrations) passait pour l'échec attendu du test
- Ouvre : rien
