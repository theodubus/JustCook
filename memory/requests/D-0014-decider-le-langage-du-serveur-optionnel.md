<!-- socle: couche=demandes zone=publique -->
# D-0014 — Décider le langage du serveur optionnel

> date : 2026-10-31 · retirée : à la demande de Théo, chaque point se demande au moment où il sert (J-2026-10-31-M@1a8f1082) · origine : B-0008@b52ee97b · lu : D-0013@6366323c, B-0005@3772859c, B-0058@cdf4339e, ADR-0002@7bcee571, ADR-0003@08664c8d, ADR-0012@4427fd1a

## Décision demandée

Choisir le langage du serveur optionnel, ou la règle qui le choisira : un
langage fixé dès maintenant, ou le langage qui suit le framework mobile
retenu.

## Contexte

C'est l'une des cinq décisions du cadrage, coûteuse à défaire. Elle ne
compte que si l'hébergement retient un serveur (D-0013). Le cadrage
recommande Python avec FastAPI, parce que la bibliothèque non officielle de
Bring!, Open Food Facts et Ollama y sont natifs ; le banc d'essai et le
vérificateur des cas d'essai seront déjà en Python.

Un fait nouveau depuis le cadrage : l'un des deux finalistes du framework
mobile est Kotlin avec Compose Multiplatform (ADR-0012). Si Kotlin
l'emporte, un serveur en Kotlin peut reprendre tel quel le module du
domaine de l'app (ADR-0002) : le téléphone et le serveur calculeraient le
stock avec le même code, au lieu de deux implémentations que seuls les cas
en données tiennent d'accord (ADR-0003). Si Flutter l'emporte, ce partage
n'existe pas, et Python garde l'avantage du cadrage.

D'où la recommandation : décider maintenant la règle, et laisser le choix
du framework la conclure.

## Éléments cités

- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert ; d'où le retrait de cette demande.
- B-0008@b52ee97b — le sujet « décider le langage du serveur », que cette demande tranche.
- D-0013@6366323c — la demande sur l'hébergement : sans serveur, cette question tombe.
- B-0005@3772859c — le sujet « décider le framework mobile », dont la règle recommandée dépend.
- B-0058@cdf4339e — le serveur auto-hébergé de la phase 4, écrit dans ce langage.
- ADR-0002@7bcee571 — la décision acceptée d'un domaine en code pur, isolé dans son module.
- ADR-0003@08664c8d — la décision acceptée des cas d'essai en données, rejoués par l'app et le serveur.
- ADR-0012@4427fd1a — la décision acceptée des deux finalistes du framework : Flutter, et Kotlin avec Compose Multiplatform.

## Où regarder

- [L'architecture, ses choix encore ouverts](https://github.com/theodubus/JustCook/blob/a91a2f35cb6f2302c0b61dee80141dcaad294232/docs/architecture.md#les-choix-encore-ouverts) :
  les lignes « Framework mobile » et « Langage du serveur ».

## Options

- **Le langage suit le framework** : Python avec FastAPI si Flutter
  l'emporte, Kotlin si Kotlin l'emporte. Effort nul maintenant. Risque :
  côté Kotlin, se passer de la bibliothèque Python de Bring!. Réversible
  jusqu'à la phase 4.
- **Python avec FastAPI, quoi qu'il arrive** : effort nul ; la
  recommandation du cadrage. Risque : avec Kotlin pour l'app, deux
  implémentations du domaine. Réversible jusqu'à la phase 4.
- **Kotlin, quoi qu'il arrive** : le partage du domaine si Kotlin
  l'emporte ; sinon, aucun avantage. Risque : moins de bibliothèques pour
  les connecteurs. Réversible jusqu'à la phase 4.
- **TypeScript** : une option du cadrage, sans avantage propre ici. Effort
  d'une troisième pile. Risque : rien n'est partagé. Réversible.

## Conséquences

Si tu valides, le langage du serveur se conclut le jour où B-0005 est
tranché, sans nouvelle demande, et B-0008 se clôt alors. Si tu fixes un
langage, B-0008 se clôt dès maintenant avec lui. Si tu refuses, la question
reste ouverte jusqu'à la phase 4. Sans réponse, de même ; rien n'attend
cette décision avant la phase 4, sinon la porte 0.

## Recommandation

Le langage suit le framework. Vérifié : un module Kotlin commun peut servir
à l'app et au serveur, et le cadrage recommandait Python pour ses
bibliothèques. Supposé : que partager le domaine vaut plus que les
bibliothèques Python des connecteurs.

## Réponses possibles

- `valider` — le langage suit le framework : Python avec FastAPI si Flutter, Kotlin si Kotlin.
- `python` — Python avec FastAPI, quel que soit le framework.
- `kotlin` — Kotlin, quel que soit le framework.
- `typescript` — TypeScript, quel que soit le framework.
- `refuser` — la question reste ouverte jusqu'à la phase 4.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
