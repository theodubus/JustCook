<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0009, démarré le 23 décembre : trois spécifications à écrire et faire approuver, sans
attendre la mesure des tickets (D-0056).

- T-0023 : la spécification de l'écran de validation attend Théo (D-0058). Validée, dire
  « un mouvement par paquet » dans B-0031, puis clore.
- T-0024 : intention demandée dans la conversation, avec mes propositions. Produit
  inconnu : le nommer une fois, l'app retient le code. Aliment incertain : trois choix
  à toucher. Sans code-barres (vrac) : un bouton qui cherche par nom.

## Prochaines étapes

- Ses réponses au journal, la spécification de T-0024 et sa demande ; puis l'intention
  de T-0025 (C-0002@b29dc17d).
- T-0010 : après le 29 décembre, Théo lance l'app d'essai et colle son relevé, dans la
  séance du premier essai (B-0082). L'app se corrige sur `proto/essai-lecture`, jamais
  fusionnée.
- Le premier écran qui ouvre la base (B-0031) l'éprouvera sur un téléphone, et y
  mesurera le temps d'ouverture (ADR-0027).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
