<!-- socle: couche=decisions zone=publique -->
# ADR-0025 — Le référentiel d'aliments est un fichier d'une ligne par aliment, dont chaque chiffre se recalcule depuis un extrait de sa source gardé au dépôt

> statut : acceptée · date : 2026-12-22 · lu : decisions@dbb2a1cc, ADR-0011@a5309d35, ADR-0013@13bf3191, ADR-0022@83c162ba, ADR-0024@b81fad84, T-0017@b8dcfcbe

## Contexte

ADR-0024 choisit les sources du référentiel et veut que chaque chiffre dise la
sienne. Recopier à la main plusieurs centaines de durées et de masses, sur un
sujet de sécurité alimentaire, laisserait passer des erreurs que personne ne
verrait. Et ajouter un aliment doit rester facile : une ligne.

## Décision

- Les aliments sont dans `referentiel/aliments.json`, un par ligne, sous les
  noms de champs du modèle de données ; les catégories et les rayons, dans deux
  fichiers à côté.
- Les lignes utiles des deux sources sont gardées au dépôt, sans changement :
  toutes les durées de FoodKeeper, et les seules portions utilisées de FoodData
  Central.
- Un chiffre cite sa ligne. Un contrôle en Python (ADR-0013) le recalcule, et
  refuse tout écart.
- Un chiffre du projet dit sa raison et, quand une ligne de FoodKeeper est
  proche, ne la dépasse jamais : le projet peut être plus prudent que sa source,
  pas moins.
- La conservation par défaut d'une catégorie est celle d'un de ses aliments,
  nommé : aucun chiffre de plus à justifier.

## Alternatives écartées

- **Le fichier Excel d'origine au dépôt** : illisible dans un diff, et le lire
  demande une dépendance de plus.
- **Les seuls chiffres, sans les extraits** : la source ne se vérifierait plus
  que par un site qui refuse les programmes.
- **Une table SQL livrée toute faite** : ni relisible, ni commentable ligne à
  ligne.

## Conséquences

L'app charge ces fichiers dans sa base (T-0017). Une version nouvelle d'une
source se compare à l'ancienne par un diff. Réversible : le format se convertit
par un script, et seuls le contrôle et le chargement le lisent.
