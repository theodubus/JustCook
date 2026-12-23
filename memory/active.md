<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0009, démarré le 23 décembre : trois spécifications à écrire et faire approuver, sans
attendre la mesure des tickets (D-0056).

- T-0023 : close. Trois défileurs changent la date, dans la spécification et la maquette
  (https://claude.ai/artifact/BHkt7dudLaBoxxujDXts9J).
- T-0024 : la spécification est écrite et attend Théo (D-0060). `valider` ou `ajuster` :
  consigner, corriger, puis clore.
- T-0025 : son intention est demandée à Théo, dans la conversation ; écrire ensuite la
  spécification et sa demande.

## Prochaines étapes

- Les trois spécifications approuvées : clore L-0009, ouvrir sa pull request, puis former
  le lot du code, B-0031 d'abord.
- T-0010 : après le 29 décembre, Théo lance l'app d'essai et colle son relevé, dans la
  séance du premier essai (B-0082). L'app se corrige sur `proto/essai-lecture`, jamais
  fusionnée.
- Le premier écran qui ouvre la base (B-0031) l'éprouvera sur un téléphone, et y
  mesurera le temps d'ouverture (ADR-0027).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
