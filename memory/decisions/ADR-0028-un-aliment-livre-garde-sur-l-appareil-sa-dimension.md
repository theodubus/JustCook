<!-- socle: couche=decisions zone=publique -->
# ADR-0028 — Un aliment livré garde sur l'appareil sa dimension et son conditionnement type ; en changer la dimension demande une autre clé

> statut : acceptée · date : 2026-12-23 · lu : decisions@25011d6b, ADR-0023@545b1ea2, ADR-0025@5375849b, ADR-0027@03c21961, B-0085@7ecb41fd, T-0020@436dca83, B-0031@46c99b72, B-0036@f62d84c6

## Contexte

L'app met sa base au référentiel à chaque ouverture (ADR-0027). Le stock d'un lot
se calcule avec deux champs de son aliment : la dimension, qui fixe l'unité de son
journal, et le conditionnement type, qui convertit un lot « entamé ». Une version
qui change l'une ou retire l'autre rend incalculable le stock des lots déjà saisis.
Pire, un mouvement dans la nouvelle unité s'écrivait quand même, et le journal, qui
ne se réécrit pas, restait mêlé pour toujours (B-0085).

## Décision

- **Au chargement**, un aliment que l'appareil connaît garde sa dimension, et le
  conditionnement type va avec elle : celui d'une version comptée dans une autre
  dimension ne s'applique pas, et un conditionnement retiré reste. Ses autres
  champs suivent la version. Dans la même dimension, un conditionnement type
  ajouté ou corrigé suit aussi.
- **Compter autrement un aliment, c'est en livrer un autre**, sous une autre clé :
  l'ancien se retire, et ses lots le gardent (ADR-0027).
- **Un mouvement ne s'écrit que si le journal entier se calcule avec lui**, à son
  heure et à la fin, et plus seulement le mouvement seul. Une annulation ne répare
  donc un journal que si elle suffit seule : là où plusieurs mouvements portent une
  autre unité, chacune est refusée.

## Alternatives écartées

- **Le refuser dans le contrôle du dépôt** : il ne voit qu'une version, et devrait
  lire celles déjà livrées. L'app doit de toute façon tenir devant une base ancienne.
- **Garder toute l'ancienne ligne** : un nom ou une durée corrigés ne suivraient plus.
- **Ne protéger que les aliments cités par un lot** : une requête de plus, pour une
  correction que la clé neuve permet déjà.
- **Convertir le journal** : un mouvement ne se réécrit pas (ADR-0023).

## Conséquences

- Une dimension changée sous la même clé ne prend effet que sur les appareils qui ne
  connaissent pas encore l'aliment, sans que rien ne le signale : la spécification du
  référentiel dit la règle.
- Un aliment ou un produit de l'utilisateur dont l'unité changerait bloquerait encore
  ses lots : l'écran qui les modifiera devra l'empêcher (B-0031, B-0036).
- Réversible tant qu'aucun appareil n'a de lots ; ensuite, seule la garde se retire.
