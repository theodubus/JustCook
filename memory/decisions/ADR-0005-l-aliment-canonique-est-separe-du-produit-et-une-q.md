<!-- socle: couche=decisions zone=publique -->
# ADR-0005 — L'aliment canonique est séparé du produit, et une quantité est précise ou un niveau

> statut : acceptée · date : 2026-10-31 · lu : decisions@ffd4fd75, F-0015@429b70de, F-0006@101ed347

## Contexte

Une recette demande « crème fraîche » ; le stock contient un produit de
marque en 20 cl. Comparer les deux demande une notion commune et des unités
comparables (F-0015). Mais exiger une quantité exacte pour chaque produit
de base est la corvée que le projet veut éviter (F-0006).

## Décision

- L'**aliment** est la notion canonique : nom localisé, catégorie, rayon,
  durées de conservation fermé et ouvert, densité, poids moyen d'une pièce,
  étiquettes de régime et allergènes (prêts dès la phase 0, appliqués plus
  tard).
- Le **produit** est l'article du commerce rattaché à un aliment :
  code-barres, marque, conditionnement, lien Open Food Facts.
- Une recette et une liste de courses ne parlent que d'aliments.
- Une **quantité** est soit précise, dans une unité de base par dimension
  (gramme, millilitre, pièce), soit un **niveau** (plein, entamé, presque
  fini). Le domaine convertit entre unités par aliment (densité, poids
  d'une pièce, cuillère) et estime un niveau en quantité à partir du
  conditionnement ; la table d'estimation se fixe dans la spécification du
  modèle de données.

## Alternatives écartées

- **Le produit seul** : une recette ne se comparerait qu'à une marque.
- **Des unités libres** : aucune comparaison possible.

## Conséquences

Un référentiel d'aliments est nécessaire dès la phase 1. Coûteux à défaire
une fois des données saisies.
