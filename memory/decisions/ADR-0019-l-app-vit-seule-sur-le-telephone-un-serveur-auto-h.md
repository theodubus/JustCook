<!-- socle: couche=decisions zone=publique -->
# ADR-0019 — L'app vit seule sur le téléphone ; un serveur auto-hébergé optionnel viendra en phase 4, sans priorité

> statut : acceptée · date : 2026-12-22 · lu : decisions@794a165f, D-0044@a64458e5, B-0006@2da6a211, F-0008@f0c1a325, ADR-0004@314ec5d3, ADR-0010@7dba7a42, ADR-0016@52446b8c

## Contexte

Le cadrage recommandait une app complète sur le téléphone, avec un serveur
auto-hébergé optionnel (F-0008). Théo l'a validé par D-0044, et y ajoute :
« l'ajout du serveur en option est clairement non prioritaire, on se garde
juste en tête qu'on le fera mais c'est pas ce qui est urgent ».

## Décision

- L'app est complète sans serveur : toutes les fonctions des phases 1 à 3
  marchent hors ligne, sans compte.
- Un serveur optionnel, léger et sans carte graphique, viendra en phase 4 :
  un stock partagé entre téléphones, une sauvegarde chiffrée, une page web.
- Rien de ce qui prépare le serveur ne passe avant une fonction de l'app.
- Aucun service en ligne tenu pour tous.

## Alternatives écartées

- **L'app sans serveur du tout** : ni foyer partagé ni page web ; Théo veut
  garder le serveur en tête.
- **Un serveur obligatoire, ou un service en ligne** : écartés par le
  cadrage, et contraires à F-0008.

## Conséquences

- Le journal de mouvements et les UUID (ADR-0004) restent la façon de
  préparer la synchronisation : ils se tiennent dès la phase 1, sans
  serveur.
- Réversible sans perte tant que la phase 4 n'a pas commencé.
