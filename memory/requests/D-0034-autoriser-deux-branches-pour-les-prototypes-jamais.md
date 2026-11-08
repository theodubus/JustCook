<!-- socle: couche=demandes zone=publique -->
# D-0034 — Autoriser deux branches pour les prototypes, jamais fusionnées, et recevoir leurs APK dans la conversation

> date : 2026-11-08 · origine : B-0018@7d4cc3e9 · lu : ADR-0012@4427fd1a, B-0019@7c1b2993, B-0005@3772859c, D-0026@3399cd80

## Décision demandée

M'autoriser à pousser le code des deux prototypes sur deux branches à part,
`prototype-flutter` et `prototype-kotlin`, qui ne seront jamais fusionnées,
et à t'envoyer leurs applications (APK) dans la conversation.

## Contexte

Tu m'as dit d'y aller pour les prototypes. Ils départagent Flutter et
Kotlin avec Compose Multiplatform (ADR-0012). Chacun, sur ton Galaxy A34
5G et ton S23 : la caméra, la lecture d'un code-barres, et une photo de
ticket envoyée au modèle du téléphone, Gemma 4 E2B, qui rend du JSON.
L'app affiche ses mesures (temps de chargement du modèle, temps de
réponse, mémoire, taille), que tu me recopies.

B-0018 veut ce code sur une branche jamais fusionnée : il se jette une fois
le framework choisi (B-0005). Or je ne pousse que sur la branche de la pull
request ouverte, sauf autorisation de ta part. En attendant, le code reste
dans ma machine, qui peut être effacée à la fin de la session.

Pour installer une app, tu télécharges l'APK que je t'envoie dans la
conversation, puis tu autorises son installation depuis cette source sur
ton téléphone. Le modèle (2,5 Go) se télécharge dans l'app, depuis Hugging
Face, au premier lancement.

## Éléments cités

- ADR-0012@4427fd1a — la décision : deux prototypes de trois jours, Flutter et Kotlin avec Compose Multiplatform, mesurés sur téléphone, puis jetés.
- B-0018@7d4cc3e9 — le prototype Flutter, « sur une branche jamais fusionnée ».
- B-0019@7c1b2993 — le prototype Kotlin, mêmes règles.
- B-0005@3772859c — la décision du framework mobile, que les mesures des prototypes trancheront par une demande.
- D-0026@3399cd80 — ta réponse sur les téléphones de mesure, le Galaxy A34 5G et le S23.

## Où regarder

- [ADR-0012](https://github.com/theodubus/JustCook/blob/95bc252fa790ef5ce96cc8566ea5d498ac4be797/memory/decisions/ADR-0012-le-framework-mobile-se-departage-par-deux-prototyp.md) :
  la section « Décision » ; à vérifier : ce que chaque prototype couvre.
- [B-0018](https://github.com/theodubus/JustCook/blob/95bc252fa790ef5ce96cc8566ea5d498ac4be797/memory/backlog/B-0018-prototyper-flutter-pendant-trois-jours.md) :
  les critères d'acceptation, et la branche jamais fusionnée.

## Options

- **Deux branches, les APK dans la conversation** (`valider`)
  - Effort : nul de ton côté, sauf installer les deux apps.
  - Risque : faible. Les branches partent de main et n'y reviennent pas ;
    elles ne passent par aucune pull request.
  - Réversible : tu supprimes les branches quand B-0005 est tranché ; je
    ne supprime rien moi-même.
- **Une seule branche, `prototypes`, pour les deux** (`une-branche`) : même
  chose, dans deux dossiers.
- **Refuser** (`refuser`) : le code reste dans ma machine, sans copie ; s'il
  est perdu, je le réécris.

## Conséquences

- **Si tu valides** : je pousse chaque prototype sur sa branche dès qu'il
  compile, et je t'envoie son APK. Tu l'installes, tu fais les essais, tu
  me recopies l'écran des mesures.
- **Avec `une-branche`** : de même, sur une seule branche.
- **Si tu refuses, ou sans réponse** : je continue sans pousser, et je
  t'envoie les APK quand même.

## Recommandation

Valider. Vérifié : le kit Android, Flutter et le modèle Gemma 4 E2B
s'installent dans ma machine. Supposé : que les deux prototypes tiennent
sur tes téléphones. Ce sont leurs mesures qui le diront.

## Réponses possibles

- `valider` — deux branches, `prototype-flutter` et `prototype-kotlin`, jamais fusionnées ; les APK dans la conversation.
- `une-branche` — une seule branche, `prototypes`, avec les deux.
- `refuser` — rien n'est poussé ; le code reste dans ma machine.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
