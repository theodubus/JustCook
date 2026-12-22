<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0001, le squelette de l'app : il est fait et clos (B-0021, ADR-0018). Il
reste T-0004, l'adaptateur Kotlin du socle, validé par D-0043.

## Prochaines étapes

- B-0080 fait par Théo, une branche à lui supprime la copie actuelle : la
  fusionner ici, relancer l'installeur avec `app/adaptateur/kotlin.toml`
  (`--adapter python-pytest --adapter <ce fichier>`), retirer ce dossier et
  le plafond en attente de l'activité, clore T-0004, B-0020 et L-0001.
- Question posée à Théo dans la conversation : B-0007, B-0022 et B-0008
  passent-ils en phase 4, avec le serveur non prioritaire (ADR-0019) ?
  Oui : les retirer du jalon JA-0001 et de l'`après` des besoins de la
  phase 1, corriger la porte 0 de docs/specification.md. Non : découper
  B-0022 en tâches.
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- B-0012 : ce qui reste, le grain du contrôle, revient à Théo, qui l'a
  laissé de côté « pour l'instant » (J-2026-11-02-A).
- Une machine neuve se prépare par `app/preparer-machine.sh`.
