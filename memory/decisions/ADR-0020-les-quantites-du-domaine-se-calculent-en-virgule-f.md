<!-- socle: couche=decisions zone=publique -->
# ADR-0020 — Les quantités du domaine se calculent en virgule flottante ; un reste sous un millionième d'unité vaut zéro

> statut : acceptée · date : 2026-12-22 · lu : decisions@4ce2e535, ADR-0002@166276b1, ADR-0018@3f131915

## Contexte

Le domaine ne voit que la bibliothèque standard de Kotlin commun
(ADR-0018), qui n'a pas de nombre décimal exact. Or 2,007 kg convertis en
virgule flottante donnent 2007,0000000000002 g : une fois 2007 g sortis du
lot, il resterait un dix-millième de milliardième de gramme, et le lot ne
serait pas épuisé. De même, un reste pile sur le seuil d'un niveau peut
tomber juste en dessous. La spécification des conversions admet la virgule
flottante, à 0,001 près ; celle du stock n'en dit rien.

## Décision

- Une quantité est un `Double`, dans son unité de base, sans arrondi :
  l'affichage arrondit.
- Dans le calcul du stock, moins d'un millionième d'unité (un microgramme,
  un nanolitre) est l'arrondi du calcul : un lot dont il reste moins est
  épuisé, et un reste à moins que cela sous un seuil de niveau l'atteint.

## Alternatives écartées

- **Une bibliothèque de décimaux** : une dépendance de plus dans le domaine,
  et l'exactitude s'arrête à la première division par une densité.
- **Des entiers, en milligrammes par exemple** : un arrondi à chaque
  conversion, là où la spécification demande la pleine précision.

## Conséquences

Les cas d'essai passent sans tolérance de plus. Une autre implémentation,
celle du serveur en phase 4, reprend le même seuil. Réversible : le type et
le seuil sont chacun à un seul endroit.
