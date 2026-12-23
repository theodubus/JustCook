<!-- socle: couche=decisions zone=publique -->
# ADR-0030 — L'âge d'un lot repart du jour où il entre au congélateur ou en sort

> statut : acceptée · date : 2026-12-23 · lu : decisions@d23c697d, D-0029@2bedd549, ADR-0004@314ec5d3, ADR-0023@545b1ea2, ADR-0028@506317ce, B-0036@f62d84c6, T-0025@bf410da3, D-0061@e40b8724

## Contexte

La règle de la péremption compte depuis l'achat, à l'emplacement du lot, et une date lue
fait foi tant qu'il est fermé (D-0029). Elle laissait de côté le passage d'un
emplacement à l'autre, « quand la saisie le permettra ». La vue du stock le permet : une
viande congelée la veille de sa date deviendrait douteuse deux jours plus tard, et une
viande achetée il y a deux mois le serait dès sa sortie du congélateur.

## Décision

- Le lot gagne un champ facultatif, `garde_depuis` : le jour de sa dernière entrée au
  congélateur, ou de sa dernière sortie. La règle de la péremption compte alors depuis ce
  jour, et non depuis l'achat.
- Ce jour-là, la date lue s'efface, et l'ouverture d'un lot entamé compte de ce jour.
- Du frigo au placard, rien ne repart. Le jour de l'achat, changer d'emplacement n'est
  qu'une correction.

## Alternatives écartées

- **Réécrire la date d'achat** : un champ de moins, mais une donnée fausse, que la
  consommation estimée de la phase 3 lira.
- **Garder l'histoire des emplacements** : elle dirait qu'une viande décongelée ne se
  recongèle pas, mais aucune règle ne le demande encore.
- **Ajouter des jours à la date lue** : personne ne sait combien le froid en ajoute.

## Conséquences

- Une viande décongelée se garde comme au jour de son achat, un ou deux jours : une
  approximation prudente, tant qu'aucune source n'en donne la durée.
- Les 129 aliments sans durée au congélateur n'y ont plus de date, et n'alertent pas.
- Une migration de la base ajoute le champ, avec le code de B-0036. Réversible : le champ
  vide, la règle d'avant s'applique.
