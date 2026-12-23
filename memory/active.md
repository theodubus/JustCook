<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

L-0009, démarré le 23 décembre : trois spécifications à écrire et faire approuver, sans
attendre la mesure des tickets (D-0056).

- T-0023 : D-0058 est approuvée, sauf la règle des jours, « pas intuitive ». Mettre à sa
  place trois défileurs, jour, mois et année, dans la spécification et la maquette
  (https://claude.ai/artifact/BHkt7dudLaBoxxujDXts9J), les montrer à Théo, puis clore.
- T-0024 : D-0059 tranche l'aliment incertain et le « Sans code-barres ». Le produit
  inconnu, expliqué à Théo, se propose dans la spécification : le nommer une fois, l'app
  retient le code ; sans réseau, il se complète au retour.

## Prochaines étapes

- La spécification de T-0024 et sa demande, puis l'intention de T-0025
  (C-0002@b29dc17d).
- T-0010 : après le 29 décembre, Théo lance l'app d'essai et colle son relevé, dans la
  séance du premier essai (B-0082). L'app se corrige sur `proto/essai-lecture`, jamais
  fusionnée.
- Le premier écran qui ouvre la base (B-0031) l'éprouvera sur un téléphone, et y
  mesurera le temps d'ouverture (ADR-0027).
- B-0017 et B-0074 : Théo envoie tickets et photos, par petits lots s'il
  veut ; les masquer, les annoter, les lui faire relire avant le commit.
- L'environnement « Default » laisse passer dl.google.com et fdc.nal.usda.gov ;
  une session neuve lance `app/preparer-machine.sh` avant son premier push.
