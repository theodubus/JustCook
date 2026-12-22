<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0001, le squelette de l'app : T-0001 à T-0003 sont faites, l'app se
construit et se teste sans téléphone (ADR-0018). T-0004 attend D-0043,
l'adaptateur Kotlin du socle.

## Prochaines étapes

- D-0043 validée, et la copie actuelle supprimée par Théo sur une branche à
  lui : la fusionner ici, relancer l'installeur avec le fichier proposé
  (`app/adaptateur/kotlin.toml`), retirer ce dossier et le plafond en attente
  de l'activité, clore T-0004, B-0020, B-0021 et L-0001.
- D-0044, l'hébergement : elle débloque B-0022, B-0007 et B-0008, le reste de
  la phase 0. Avec `valider`, découper B-0022 en tâches.
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- B-0012 : presque fait ; ce qui reste, le grain du contrôle, revient à
  Théo, qui l'a laissé de côté « pour l'instant » (J-2026-11-02-A).
- Une machine neuve se prépare par `app/preparer-machine.sh`.
