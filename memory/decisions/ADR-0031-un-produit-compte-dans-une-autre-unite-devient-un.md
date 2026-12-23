<!-- socle: couche=decisions zone=publique -->
# ADR-0031 — Un produit compté dans une autre unité devient un autre produit, et l'ancien reste à ses lots

> statut : acceptée · date : 2026-12-23 · lu : decisions@1009c90f, ADR-0028@506317ce, ADR-0023@545b1ea2, B-0031@b11b64fe, T-0028@4bfa5f50

## Contexte

« Ranger » écrit le produit lu, avec l'aliment et le contenu que l'utilisateur a
corrigés, pour que le prochain scan les propose. Un lot « entamé » se calcule avec le
contenu de son produit : si une correction en changeait l'unité, les lots déjà rangés ne
se compteraient plus. ADR-0028 laissait à l'écran de l'empêcher.

## Décision

- Le contenu d'un produit s'écrit dans l'unité de son aliment, converti ; il manque s'il
  ne se convertit pas.
- Dans la même unité, la correction change le produit sur place.
- Dans une autre, elle crée un produit neuf sous le même code-barres. L'ancien se date
  comme supprimé, et ses lots le gardent. Un code n'a donc qu'un produit vivant.

## Alternatives écartées

- **Refuser la correction** : l'app garderait l'aliment faux que l'utilisateur vient de
  corriger.
- **Garder le contenu dans chaque lot** : un champ de plus, pour un cas rare.

## Conséquences

- Corriger une ligne ne bloque aucun lot, sans rien demander à l'utilisateur.
- Un produit supprimé peut encore servir à des lots : une lecture par identifiant le rend,
  une lecture par code non.
- Réversible : seule l'écriture du produit en dépend.
