<!-- socle: couche=demandes zone=publique -->
# D-0035 — Choisir le framework mobile, Kotlin avec Compose Multiplatform ou Flutter, et le modèle embarqué

> date : 2026-11-08 · origine : B-0005@74e77c68 · lu : ADR-0012@4427fd1a, ADR-0016@cb634f75, ADR-0002@7bcee571, F-0012@6aaf7355, F-0009@1666f279, B-0020@250cdbdb, B-0021@2c1e4853, B-0034@38fb9db7, J-2026-11-08-C@55ee689f, J-2026-11-08-D@75da586f, J-2026-11-08-E@2f1495ff

## Décision demandée

Choisir le framework de l'app, Kotlin avec Compose Multiplatform ou
Flutter, au vu des deux prototypes que tu as fait tourner sur ton Galaxy
A34 5G. Et retenir Gemma 4 E2B comme modèle du téléphone.

## Contexte

Le framework se départage par deux prototypes jetables (ADR-0012). Chacun
lit un code-barres et envoie une photo de ticket au modèle du téléphone,
Gemma 4 E2B, par le moteur LiteRT-LM de Google. Tu les as fait tourner sur
ton A34 ; le S23 refuse les APK.

**Les mesures** (le contenu de ton ticket n'est recopié nulle part) :

| Mesure | Flutter | Kotlin |
| --- | --- | --- |
| Taille de l'app | 54,8 Mo | 42,3 Mo |
| Mémoire au lancement | 182 Mo | 83 Mo |
| Mémoire avec le modèle chargé | 1,8 Go | 1,8 Go |
| Première lecture d'un code-barres | 1,5 s | 1,7 s |
| Chargement du modèle sur le GPU | 4,9 s, déjà chargé une fois | 37 s, premier chargement |
| Lecture du ticket | 94 s | 66 s, sortie plus courte |

**Le modèle ne départage pas.** Les deux apps appellent le même moteur
natif, avec le même modèle : ses temps dépendent de la longueur de la
réponse et du cache, pas du framework. Le premier chargement prépare le
GPU et dure plus longtemps ; les suivants sont rapides.

**Ce qui départage : l'accès au modèle.** Le modèle du téléphone est au
cœur du produit : tickets, photos, voix (F-0009).
- En Kotlin, Google publie et maintient l'interface de LiteRT-LM. Elle
  suit chaque version du moteur et donne toutes ses fonctions, dont une
  sortie forcée au format du schéma.
- En Flutter, il n'existe qu'un paquet écrit par un particulier, sur une
  version d'avril du moteur. Il oubliait le réglage de la vision : une
  photo ne passait pas. Je l'ai corrigé dans le prototype. Choisir
  Flutter, c'est maintenir nous-mêmes ce pont vers le moteur, sur Android
  et plus tard sur iOS.

**Le reste est à égalité** : la caméra et le code-barres marchent aussi
bien dans les deux ; chacun a demandé des ajustements de versions. Les
deux pannes de ton premier essai étaient de mon fait, pas du framework.
Pour iOS (F-0012), les deux partagent l'interface ; dans les deux, le
modèle passera par l'interface Swift de LiteRT-LM, encore en préversion,
et il faudra un Mac pour compiler.

**Le modèle.** Gemma 4 E2B tient sur le A34 : 1,8 Go chargé, 2,2 Go au
plus. E4B, plus fort, demande environ 5 Go au chargement : trop pour un
téléphone de 6 Go. Je propose E2B. La consigne, et le choix de forcer ou
non le format, se régleront sur le banc avec de vrais tickets (B-0034).
Forcer le format le rend toujours valide, mais vide les aliments.

## Éléments cités

- B-0005@74e77c68 — le sujet : décider le framework mobile, par une demande qui porte les mesures des prototypes.
- ADR-0012@4427fd1a — la décision : deux prototypes de trois jours, Flutter et Kotlin avec Compose Multiplatform, puis jetés.
- ADR-0016@cb634f75 — l'IA à trois niveaux : le téléphone d'abord, puis le cloud avec la clé de l'utilisateur.
- ADR-0002@7bcee571 — le domaine en code pur, isolé et testé, quel que soit le framework.
- F-0012@6aaf7355 — la contrainte : Android d'abord, iOS ensuite sans réécriture.
- F-0009@1666f279 — la contrainte : IA locale par défaut.
- B-0020@250cdbdb — la suite : adapter le socle au langage retenu, par une demande, l'adaptateur étant protégé.
- B-0021@2c1e4853 — la suite : poser le squelette de l'app et sa CI.
- B-0034@38fb9db7 — la saisie par photo de ticket, en phase 1, dont la consigne et le modèle se choisissent sur le banc d'essai.
- J-2026-11-08-C@55ee689f — la construction des prototypes, et ce qu'elle a appris (le paquet Flutter corrigé).
- J-2026-11-08-D@75da586f — ton premier essai : les deux pannes et leurs corrections.
- J-2026-11-08-E@2f1495ff — tes mesures sur le A34, en entier.

## Où regarder

- [Le journal de novembre](https://github.com/theodubus/JustCook/blob/14754cf744c928c194ce736c8797570fa5d16609/memory/journal/2026-11.md) :
  les entrées J-2026-11-08-C à E, en fin de fichier. À vérifier : le
  tableau des mesures, et les constats sur le paquet Flutter.
- [ADR-0012](https://github.com/theodubus/JustCook/blob/14754cf744c928c194ce736c8797570fa5d16609/memory/decisions/ADR-0012-le-framework-mobile-se-departage-par-deux-prototyp.md) :
  ce que les prototypes devaient montrer.
- [Le pont Flutter corrigé](https://github.com/theodubus/JustCook/blob/1b4266fa1dda3379b03b118707a2bc96d0e494ac/prototype/flutter/packages/flutter_litert_lm/README.md) :
  ce qu'il a fallu reprendre dans le paquet communautaire.

## Options

- **Kotlin avec Compose Multiplatform, et Gemma 4 E2B** (`valider`)
  - Effort : le plus faible pour le modèle, par l'interface de Google.
  - Risque : faible. Compose Multiplatform change vite : sa dernière
    version exige des outils Android récents. iOS reste à prouver.
  - Réversible tant que l'app n'est pas écrite ; ensuite, changer de
    framework veut dire réécrire l'interface. Le domaine, en code pur
    (ADR-0002), et ses cas en données se garderaient.
- **Flutter, et Gemma 4 E2B** (`flutter`)
  - Effort : maintenir notre pont vers LiteRT-LM, en Kotlin et en Swift,
    à chaque version du moteur.
  - Risque : moyen, sur la fonction centrale de l'app.
  - Avantage : la recommandation du cadrage, et un seul langage, Dart.
  - Réversible dans les mêmes limites que l'option Kotlin.
- **Mesurer encore avant de choisir** (`mesurer`) : une version 3 des deux
  apps, avec le même ticket dans les deux, un second chargement du
  modèle, et la lecture sans contrainte gardée dans l'app Kotlin. Elle te
  demande un nouvel essai. Entièrement réversible : rien n'est décidé.

## Conséquences

- **Si tu valides** :
  - une ADR écrit le choix ;
  - l'architecture remplace Flutter par Kotlin avec Compose
    Multiplatform ;
  - B-0005 se clôt ;
  - B-0020, l'adaptation du socle à Kotlin et Gradle, devient prêt, et
    passe par une demande ;
  - les branches des prototypes peuvent être supprimées, par toi.
- **Avec `flutter`** : de même, avec Flutter et Dart ; le pont corrigé
  devient un paquet du dépôt, testé.
- **Avec `mesurer`** : je fais la version 3, je te l'envoie, puis je
  reviens avec une demande nouvelle.
- **Si tu refuses** : ton texte dit ce que tu veux à la place.
- **Sans réponse** : B-0005 reste ouvert, et la phase 0 avec lui ; rien
  d'autre n'avance sur l'app.

## Recommandation

Kotlin avec Compose Multiplatform. Vérifié : les deux prototypes tiennent
sur le A34, avec la même mémoire pour le modèle ; seul le paquet Flutter a
dû être corrigé pour qu'une photo passe ; l'interface Kotlin de Google en
est à la même version que le moteur (0.19.1). Supposé : qu'elle reste
maintenue à ce rythme, et que la partie iOS de Compose Multiplatform
suffira ; rien ici ne mesure iOS.

## Réponses possibles

- `valider` — Kotlin avec Compose Multiplatform, et Gemma 4 E2B ; une ADR l'écrit, B-0020 devient prêt.
- `flutter` — Flutter, et Gemma 4 E2B ; le pont vers LiteRT-LM devient un paquet du dépôt.
- `mesurer` — une version 3 des prototypes, et un nouvel essai sur le A34, avant de choisir.
- `refuser` — ni l'un ni l'autre : ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
