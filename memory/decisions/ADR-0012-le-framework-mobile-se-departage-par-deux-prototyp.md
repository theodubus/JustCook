<!-- socle: couche=decisions zone=publique -->
# ADR-0012 — Le framework mobile se départage par deux prototypes de trois jours, Flutter et Kotlin avec Compose Multiplatform

> statut : proposée · date : 2026-10-31 · lu : decisions@e9fb83a0, B-0005@67399b18, F-0012@6aaf7355, F-0009@1666f279, ADR-0002@d29ac694

## Contexte

Le cadrage recommande Flutter, mais veut un prototype de trois jours « dans
les deux frameworks finalistes », sans nommer le second ; la roadmap ne cite
que Flutter. Le framework conditionne le langage du domaine (ADR-0002), la
réutilisation pour iOS (F-0012) et l'accès à l'IA embarquée (F-0009), que
le schéma cible fait passer par LiteRT-LM.

## Décision

Les deux finalistes sont :

- **Flutter**, la recommandation du cadrage : un seul code pour Android, iOS
  et le web, des plugins caméra et code-barres répandus ;
- **Kotlin avec Compose Multiplatform** : un accès direct aux bibliothèques
  Android de l'IA embarquée, et le partage du code avec iOS.

React Native n'est pas prototypé : comme Flutter, il atteint l'IA embarquée
par une passerelle, sans l'avantage d'un seul moteur de rendu (supposé).

Chaque prototype, sur le téléphone de référence, couvre : la caméra, la
lecture d'un code-barres, une photo de ticket envoyée au modèle embarqué
avec une sortie JSON. Il mesure la latence, la mémoire, la taille de l'app
et l'effort ; les mesures vont dans une demande qui tranche B-0005.

## Conséquences

Six jours d'essai avant tout code de l'app. Réversible tant que les
prototypes n'ont pas commencé ; ils se jettent ensuite.
