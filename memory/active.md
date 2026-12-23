<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

- L-0011, la saisie par code-barres : codée, pas relue. Ses quatre commits sont en
  correctifs dans `passation/` (J-2026-12-23-O). Les appliquer, faire relire, corriger,
  pousser sur la pull request 25, puis clore le lot.
- L-0009 : T-0025 attend la réponse de Théo à D-0063, avec sa maquette
  (https://claude.ai/artifact/EtC9MoRMgo2PWFC4Pe1MY2). D-0063 retient la fusion de la
  pull request 25.

## Prochaines étapes

- D-0063 répondue : clore T-0025, puis L-0009, et découper B-0036.
- T-0010 : après le 29 décembre, Théo lance l'app d'essai (`proto/essai-lecture`, jamais
  fusionnée) et colle son relevé, dans la séance du premier essai (B-0082).
- Au premier essai : le temps d'ouverture (ADR-0027), les gestes (B-0031, B-0032), la
  lecture des codes, et les vraies réponses d'Open Food Facts.
- B-0017 et B-0074 : Théo envoie tickets et photos ; les masquer, les annoter, les lui
  faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
