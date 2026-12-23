<!-- socle: couche=decisions zone=publique -->
# ADR-0034 — L'ouverture et la confiance d'un lot se relisent de son journal, à chaque mouvement écrit ou annulé

> statut : acceptée · date : 2026-12-23 · lu : decisions@85fabaac, ADR-0004@314ec5d3, ADR-0006@8a6f5c77, ADR-0030@a905a105, D-0064@29e13595

## Contexte

La vue du stock promet qu'annuler rend « le stock, l'ouverture et la confiance d'avant »,
dix secondes ou trente jours après (D-0064). Le stock se calcule déjà depuis le journal
(ADR-0004). Le jour de l'ouverture et la dernière confirmation, eux, sont des champs du
lot : une fois réécrits, la valeur d'avant est perdue.

## Décision

- Après chaque mouvement écrit ou annulé, le lot reprend du journal ces trois champs :
  - `confirme_le` et `confirme_par` : le dernier mouvement qui compte, et sa source ;
  - `ouvert_le` : le premier ajustement qui l'a laissé entamé depuis qu'il a été dit « pas
    entamé », ou le jour où il est entré au congélateur, ou en est sorti, s'il vient après
    (ADR-0030). Un paquet qui se compte ne s'ouvre pas.
- Une quantité tapée sous ce qui a été rangé ouvre donc aussi le paquet : rien ne la
  distingue d'un « entamé », et il l'est.
- L'emplacement et la date n'ont pas de mouvement. Les corriger confirme le lot, et se
  défait en rendant le lot d'avant, tant que son message est à l'écran.
- Changer d'aliment écrit des paquets neufs dont le journal reprend aux dates de l'ancien :
  l'ajout au jour de l'achat, l'ouverture au sien.

## Alternatives écartées

- **Garder l'état d'avant dans chaque mouvement** : une seconde vérité, qui se contredirait
  dès qu'une annulation en vise un plus ancien.
- **Ne plus stocker ces champs** : tout calculer à la lecture serait plus pur, mais demande
  le journal entier pour chaque règle qui ne lit qu'un lot.

## Conséquences

- Annuler un mouvement ancien se fait dans n'importe quel ordre, sans rien garder de plus.
- La confirmation d'un paquet déplacé se perd si l'on annule ensuite un mouvement : il se
  redemande plus tôt, sans autre effet.
- Réversible : seule l'écriture du lot en dépend, et le journal garde tout.
