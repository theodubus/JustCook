<!-- socle: couche=demandes zone=publique -->
# D-0026 — Choisir sur quels téléphones les prototypes mesurent l'IA embarquée

> date : 2026-11-01 · origine : D-0018@639ebc26 · lu : B-0010@af9fbc5f, ADR-0012@4427fd1a, ADR-0015@7afb5667, B-0018@04d6e4f6, B-0019@97aa3518, D-0019@fbecb0ec, J-2026-11-01-C@9942b57e

## Décision demandée

Dire sur quels téléphones Android réels les deux prototypes mesurent
l'IA embarquée. Ces téléphones ne sont pas une cible : l'app tourne sur
tous les téléphones.

## Contexte

Elle remplace D-0018. Tu y as répondu : « pourquoi adapter a un seul
téléphone ?? Le code est censé marcher sur tous les téléphones ». C'est
juste, et rien n'est adapté à un téléphone : le code est le même partout.

Ce qui varie d'un téléphone à l'autre, c'est ce que le modèle d'IA
embarqué peut y faire. Il demande de la mémoire vive et une puce assez
rapide. Tu l'as tranché dans D-0019 : l'IA tourne sur le téléphone quand
c'est possible, sinon par API (ADR-0015). L'app détecte donc les capacités
de chaque appareil, et choisit le niveau tâche par tâche.

Pour fixer ce seuil, et pour choisir le framework, les deux prototypes de
trois jours (Flutter, puis Kotlin avec Compose Multiplatform) mesurent le
modèle sur un vrai téléphone : latence, mémoire, taille de l'app. Un
émulateur ne reproduit ni la mémoire ni la puce. Ces mesures doivent donc
se faire sur des téléphones physiques, et je n'en ai aucun : il faut ceux
que tu peux brancher.

Idéalement, il y en a deux : un récent, et un plus modeste, pour voir où
passe le seuil. Un seul suffit pour comparer les deux frameworks entre
eux. Ce qu'il me faut : les modèles des téléphones Android que tu as sous
la main, et leur mémoire vive si tu la connais.

## Éléments cités

- D-0018@639ebc26 — la demande que celle-ci remplace, à laquelle tu as répondu par une question.
- B-0010@af9fbc5f — le sujet qui tient les questions ouvertes du cadrage ; celle-ci en est la première, reformulée.
- ADR-0012@4427fd1a — la décision : le framework se départage par deux prototypes de trois jours, qui mesurent l'IA embarquée.
- ADR-0015@7afb5667 — la décision tirée de ta réponse à D-0019 : l'IA sur le téléphone quand c'est possible, sinon par API.
- B-0018@04d6e4f6 — le prototype Flutter, qui attend cette réponse.
- B-0019@97aa3518 — le prototype Kotlin avec Compose Multiplatform, qui l'attend aussi.
- D-0019@fbecb0ec — ta réponse sur le serveur : pas de modèle auto-hébergé, le téléphone d'abord, sinon l'API.
- J-2026-11-01-C@9942b57e — ta consigne : l'outil doit convenir à tout le monde, pas à tes habitudes.

## Où regarder

- [Le prototype Flutter](https://github.com/theodubus/JustCook/blob/832c66a655cc08bbd528c005943613c2705f469d/memory/backlog/B-0018-prototyper-flutter-pendant-trois-jours.md)
  et [le prototype Kotlin](https://github.com/theodubus/JustCook/blob/832c66a655cc08bbd528c005943613c2705f469d/memory/backlog/B-0019-prototyper-kotlin-avec-compose-multiplatform-penda.md) :
  leurs critères disent ce qui se mesure. Leur mention « le téléphone de
  référence » deviendra « les téléphones de mesure ».
- [ADR-0015](https://github.com/theodubus/JustCook/blob/832c66a655cc08bbd528c005943613c2705f469d/memory/decisions/ADR-0015-l-ia-passe-par-une-couche-fournisseur-a-deux-nivea.md) :
  comment l'app choisit entre le téléphone et l'API.

## Options

- **Les téléphones que tu as sous la main** (`valider`)
  - Effort : brancher un ou deux téléphones pendant les prototypes.
  - Risque : faible ; avec un seul téléphone récent, le seuil bas reste à
    mesurer plus tard.
  - Réversible : d'autres téléphones s'ajoutent aux mesures quand tu veux.
- **L'émulateur seul** (`emulateur`)
  - Effort : nul.
  - Risque : le choix du framework se fait sans mesure réelle de l'IA
    embarquée. Le seuil s'appuie sur les besoins publiés du modèle, à
    vérifier plus tard.
  - Réversible.
- **Pas de mesure de l'IA aux prototypes** (`refuser`) : les prototypes ne
  jugent que l'interface, la caméra et le code-barres. L'IA embarquée se
  mesure à part, plus tard.

## Conséquences

- Si tu valides : les prototypes mesurent sur les téléphones que ton texte
  nomme. Leurs critères disent « les téléphones de mesure », et le seuil
  téléphone ou API part de ces mesures.
- Avec `emulateur` ou `refuser` : les prototypes démarrent sans téléphone
  réel, et le choix du framework se fait sans cette mesure.
- Sans réponse : les deux prototypes attendent.

## Recommandation

Les téléphones que tu as sous la main. Vérifié : les prototypes exigent un
vrai téléphone pour mesurer l'IA embarquée, et l'app choisit son niveau
selon l'appareil (ADR-0015). Supposé : qu'un ou deux téléphones suffisent à
départager les frameworks ; le seuil se précisera avec d'autres appareils.

## Réponses possibles

- `valider` — les prototypes mesurent sur les téléphones que ton texte nomme.
- `emulateur` — les prototypes mesurent sur l'émulateur seul ; la mesure réelle viendra plus tard.
- `refuser` — pas de mesure de l'IA embarquée aux prototypes.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
