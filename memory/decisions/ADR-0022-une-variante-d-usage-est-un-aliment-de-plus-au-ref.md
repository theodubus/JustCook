<!-- socle: couche=decisions zone=publique -->
# ADR-0022 — Une variante d'usage est un aliment de plus au référentiel, sans mécanisme dédié

> statut : acceptée · date : 2026-12-22 · lu : decisions@fdf51f29, ADR-0005@b8280831, B-0073@9a28768a, D-0049@bc0f7f2c

## Contexte

Un chocolat à croquer ne se cuisine pas volontiers, et le beurre à tartiner
n'est pas celui des gâteaux (B-0073). Théo veut que l'app distingue ces
variantes elle-même si possible, sinon pouvoir marquer un produit ; mais il
ne voit guère que le chocolat, et doute que cela vaille la peine (D-0049).

## Décision

- Là où l'usage sépare vraiment deux produits, le référentiel a deux
  aliments : « chocolat à cuisiner » et « chocolat à croquer ». L'aliment
  d'un produit scanné, photographié ou lu sur un ticket dit alors sa
  variante, et se corrige comme toute autre lecture.
- Un aliment n'en remplace un autre que si la recette le dit
  (`remplacable_par`) : l'app ne propose donc pas d'elle-même de cuisiner le
  chocolat à croquer.
- Pas de champ « variante », pas de marque « à garder ».

## Alternatives écartées

- **Une marque « à garder pour la dégustation » sur un produit** : un geste
  et un écran de plus, pour un seul exemple connu.
- **Des variantes dans le modèle de données** : un niveau de plus entre
  l'aliment et le produit (ADR-0005), que toutes les règles devraient lire.

## Conséquences

Le modèle de données ne change pas, et le stockage peut s'écrire. Un nouvel
exemple s'ajoute par une ligne du référentiel. Réversible : une marque
s'ajouterait plus tard sans toucher aux données déjà saisies.
