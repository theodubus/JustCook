<!-- socle: couche=decisions zone=publique -->
# ADR-0009 — Les services externes sont des connecteurs optionnels, et l'app reste entière sans eux

> statut : proposée · date : 2026-10-31 · lu : decisions@39dc4d1d, F-0016@6aeb2246, F-0017@286c3ade, F-0008@51bd7ddd

## Contexte

L'app s'appuie sur Open Food Facts, sur Bring!, sur des sites de recettes
et sur un fournisseur d'IA choisi par l'utilisateur. Bring! n'a pas d'API
publique et sa bibliothèque peut casser (F-0017) ; Open Food Facts impose
l'attribution et l'ODbL (F-0016) ; l'app doit rester utilisable sans
service payant ni serveur (F-0008).

## Décision

- Chaque service est un **connecteur** derrière une interface ; le domaine
  ne le connaît pas.
- Un connecteur qui échoue (réseau, délai, format changé) n'arrête rien :
  l'app continue avec ce qu'elle a, et le dit.
- **Open Food Facts** : lecture anonyme, cache local des produits scannés,
  attribution affichée ; aucune base dérivée publiée hors ODbL.
- **Bring!** : envoi de la liste et lecture des articles cochés, avec en
  secours un export texte et le partage Android.
- **Recettes en ligne** : les données structurées de la page d'abord, l'IA
  seulement en secours.

## Alternatives écartées

- **Bring! comme liste de référence** obligatoire : l'app dépendrait d'une
  bibliothèque non officielle.

## Conséquences

Chaque connecteur se teste avec un faux service. Réversible.
