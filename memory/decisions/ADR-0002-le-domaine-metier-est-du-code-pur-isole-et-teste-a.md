<!-- socle: couche=decisions zone=publique -->
# ADR-0002 — Le domaine métier est du code pur, isolé et testé avant toute interface

> statut : acceptée · date : 2026-10-31 · lu : decisions@7b3613b0, F-0010@427f48d2, F-0007@641d7cc0, ADR-0003@9b4e7d0b, B-0005@67399b18

## Contexte

Le cadrage confie au code, et non à l'IA, le calcul du stock, les
conversions d'unités, l'estimation des dates de péremption, le score des
recettes et l'agrégation des courses (F-0010). Il nomme aussi la dette du
code généré par IA comme un risque, avec pour parade des tests sur la
logique métier. Il faut une frontière qui rende ces règles testables seules.

## Décision

Un module « domaine », sans aucune dépendance vers l'interface, le
stockage, le réseau ni l'IA :

- ses entrées et ses sorties sont des valeurs simples (mouvements, lots,
  aliments, recettes) ;
- l'heure lui est passée en paramètre, jamais lue au système : un calcul de
  péremption ou de confiance se rejoue à l'identique ;
- l'IA, le stockage et les connecteurs l'entourent, derrière des interfaces
  qu'il ne connaît pas ;
- chaque règle a ses cas d'essai (ADR-0003) et passe ses tests avant d'être
  branchée à un écran.

## Alternatives écartées

- **La logique dans les écrans** : intestable sans interface, et liée au
  framework.
- **Des calculs confiés au modèle d'IA** : non reproductibles, contraire à
  F-0010.

## Conséquences

Le domaine s'écrit dans le langage de l'app, qui dépend du framework
(B-0005), et se teste en CI sans téléphone. Coûteux à défaire une fois le
code écrit ; la frontière se tient à la revue de chaque PR.
