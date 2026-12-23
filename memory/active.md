<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

Aucun lot en cours. L-0007 et L-0008 sont sur la pull request 23, que l'agent
fusionne à CI verte (D-0055 répondue). Le dépôt est public.

## Prochaines étapes

- L-0009 : les spécifications de l'écran de validation, du code-barres et de la vue du
  stock, sans attendre la mesure des tickets (D-0056). Commencer par T-0023 : demander
  à Théo l'intention, dans la conversation, puis écrire et faire approuver.
- T-0010 : à son retour, après le 29 décembre, Théo lance l'app d'essai et colle
  son relevé, dans la même séance que le premier essai (B-0082). Une correction
  de l'app se fait sur `proto/essai-lecture`, qui ne se fusionne pas.
- Le premier écran qui ouvre la base (B-0031) l'éprouvera sur un téléphone, et y
  mesurera le temps d'ouverture (ADR-0027).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
