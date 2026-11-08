<!-- socle: couche=decisions zone=publique -->
# ADR-0017 — L'app s'écrit en Kotlin avec Compose Multiplatform, et le modèle du téléphone est Gemma 4 E2B par LiteRT-LM

> statut : acceptée · date : 2026-11-08 · lu : decisions@41ab09d4, D-0035@57039376, B-0005@fed9a241, ADR-0012@4427fd1a, ADR-0002@7bcee571, ADR-0016@cb634f75, F-0012@6aaf7355, F-0009@1666f279, J-2026-11-08-C@55ee689f, J-2026-11-08-E@2f1495ff, ADR-0008@c704b862, B-0020@250cdbdb, B-0021@2c1e4853

## Contexte

Le framework mobile se départageait par deux prototypes, Flutter et Kotlin
avec Compose Multiplatform (ADR-0012). Théo les a fait tourner sur son
Galaxy A34 5G (J-2026-11-08-E) : caméra, code-barres, photo de ticket
envoyée au modèle du téléphone, Gemma 4 E2B, par LiteRT-LM.

- Le modèle ne départage pas : les deux apps appellent le même moteur
  natif ; même mémoire (1,8 Go chargé), temps liés à la sortie et au cache.
- L'accès au modèle départage. En Kotlin, l'interface de LiteRT-LM est
  celle de Google, à la version du moteur, avec toutes ses fonctions. En
  Flutter, seul existe un paquet communautaire, sur un moteur ancien, qu'il
  a fallu corriger pour qu'une photo passe (J-2026-11-08-C).
- Le reste est proche : Kotlin donne une app plus légère (42 Mo contre 55,
  83 Mo de mémoire au lancement contre 182).

Théo a validé D-0035 : « Ok pour kotlin ».

## Décision

- L'app s'écrit en **Kotlin, avec Compose Multiplatform** pour l'interface.
  Android d'abord ; le code commun (domaine, interface) est écrit pour être
  repris sur iOS (F-0012), sans que la cible iOS soit construite tant
  qu'aucun Mac n'est disponible.
- Le domaine reste du code pur (ADR-0002), dans un module Kotlin commun
  sans dépendance vers Android ni Compose.
- Le modèle du téléphone est **Gemma 4 E2B**, par l'interface Kotlin de
  LiteRT-LM (ADR-0016, niveau 1). E4B demande environ 5 Go au chargement,
  trop pour un téléphone de 6 Go. La consigne, et le choix de forcer ou
  non la sortie au format du schéma, se règlent sur le banc (ADR-0008).

## Alternatives écartées

- **Flutter**, la recommandation du cadrage : il aurait fallu maintenir
  nous-mêmes le pont vers LiteRT-LM, en Kotlin et en Swift, à chaque
  version du moteur, pour la fonction centrale de l'app.
- **React Native**, écarté dès ADR-0012.

## Conséquences

- L'adaptateur du socle passe de python-pytest à Kotlin et Gradle, les
  outils Python du dépôt restant testés (B-0020) ; puis le squelette de
  l'app et sa CI (B-0021).
- Les branches des prototypes, `prototype-flutter` et `prototype-kotlin`,
  peuvent être supprimées par Théo.
- Défaire ce choix une fois l'app écrite demande de réécrire l'interface ;
  le domaine et ses cas en données, eux, se reprennent.
