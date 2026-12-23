<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0009, démarré le 23 décembre : trois spécifications à écrire et faire approuver, sans
attendre la mesure des tickets (D-0056).

- T-0023 : close. Trois défileurs changent la date, dans la spécification et la maquette
  (https://claude.ai/artifact/BHkt7dudLaBoxxujDXts9J).
- T-0024 : close, la saisie par code-barres est approuvée (D-0060).
- T-0025 : écrite, avec sa maquette (https://claude.ai/artifact/EtC9MoRMgo2PWFC4Pe1MY2) ;
  elle attend la réponse de Théo à D-0063.

L-0010, le code de l'écran de validation, est clos, sur la pull request 25, que D-0063
retient. Ensuite, L-0011 : la saisie par code-barres, sur la même pull request.

## Prochaines étapes

- D-0063 répondue : clore T-0025, puis L-0009, et découper B-0036.
- T-0010 : après le 29 décembre, Théo lance l'app d'essai et colle son relevé, dans la
  séance du premier essai (B-0082). L'app se corrige sur `proto/essai-lecture`, jamais
  fusionnée.
- Au premier essai : relever le temps d'ouverture que l'accueil affiche (ADR-0027), et
  compter les gestes de l'écran de validation (B-0031).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
