<!-- socle: couche=decisions zone=publique -->
# ADR-0033 — Les codes-barres se lisent par zxing-cpp sur les images de CameraX, et la construction refuse toute bibliothèque qui envoie des mesures d'usage

> statut : acceptée · date : 2026-12-23 · lu : decisions@8e417a38, ADR-0009@747f531e, ADR-0010@7dba7a42, ADR-0017@a80e67cf, ADR-0018@3f131915, ADR-0032@138dbab2, J-2026-12-23-K@ad879b20, D-0060@1e272ed2, B-0082@ad3c7f39

## Contexte

La lecture se fait sur l'appareil, sans mesure d'usage (ADR-0010, D-0060). Deux
bibliothèques lisent ces codes : ML Kit, de Google, et zxing-cpp, libre, sous Apache 2.0.
Leurs fichiers publiés, lus le 23 décembre, les départagent :

- **ML Kit** (`barcode-scanning` 17.3.0) amène `transport-backend-cct`, la bibliothèque
  par laquelle les outils de Google envoient leurs mesures.
- **zxing-cpp** (`io.github.zxing-cpp:android` 3.2.2) ne dépend que de CameraX et de la
  bibliothèque de Kotlin. Son code natif n'appelle aucune fonction du réseau.

## Décision

- **zxing-cpp 3.2.2**, sur les images de **CameraX 1.7.0**. L'app lit EAN-13, EAN-8 et
  UPC-A, dans tous les sens : sans cette option, un code tourné d'un quart de tour ne se
  lit pas, vérifié avec le même lecteur sous Python.
- **UPC-E ne se lit pas** : ce code court, des petits emballages américains, a huit
  chiffres comme un EAN-8, et se contrôle autrement.
- **La caméra est dans `app/android`** : les écrans la reçoivent comme une fonction, et
  les essais en donnent une fausse. Une app iOS fournira la sienne.
- **L'app demande la permission une fois par lancement.** Refusée, l'écran garde « Sans
  code-barres » et propose les réglages d'Android.
- **La construction échoue** si l'APK embarque ML Kit, Firebase, les services Google Play
  ou leur transport de mesures : la tâche `verifierTelemetrie`, que lance `./gradlew test`.
  Essayée en ajoutant ML Kit, elle refuse et nomme ses douze bibliothèques.

## Modèle de menace

La garde vise l'oubli : une bibliothèque commode qui en amène une autre, sans que la
revue la voie. Elle arrête ces quatre familles, où qu'elles soient parmi les dépendances.
Elle laisse passer une autre famille, une bibliothèque renommée ou un fichier ajouté à la
main : la relecture en juge, comme le dit ADR-0010.

## Alternatives écartées

- **ML Kit** : contraire à ADR-0010.
- **ZXing en Java**, le projet dont zxing-cpp est la suite en C++ : il éviterait le code
  natif. Non essayé ; à reprendre si ce code pose problème sur un téléphone.
- **Un module à part pour la caméra** : un seul fichier, propre à Android.

## Conséquences

- L'APK porte un code natif par type de processeur, deux mégaoctets pour les quatre.
- L'image elle-même ne s'essaie que sur un téléphone : la vitesse et la distance de
  lecture se jugeront au premier essai (B-0082).
- Réversible : un seul fichier connaît ces bibliothèques.
