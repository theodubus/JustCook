<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0009, démarré le 23 décembre : trois spécifications à écrire et faire approuver, sans
attendre la mesure des tickets (D-0056). T-0023 attend l'intention de Théo, demandée
dans la conversation ; chaque point porte ma proposition :

1. des courses entières : les produits scannés s'empilent en une liste, validée une
   fois à la fin (proposé), ou une fiche à valider par produit ;
2. ce qu'un appui corrige sur la fiche : nombre, emplacement, date (proposé) ;
3. la date : estimée d'office et dite telle, jamais exigée (proposé).

## Prochaines étapes

- Sa réponse au journal, la spécification, sa demande ; puis l'intention de T-0024, et
  celle de T-0025, chacune à son tour (C-0002@b29dc17d).
- T-0010 : après le 29 décembre, Théo lance l'app d'essai et colle son relevé, dans la
  séance du premier essai (B-0082). L'app se corrige sur `proto/essai-lecture`, jamais
  fusionnée.
- Le premier écran qui ouvre la base (B-0031) l'éprouvera sur un téléphone, et y
  mesurera le temps d'ouverture (ADR-0027).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
