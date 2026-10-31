<!-- socle: couche=demandes zone=publique -->
# D-0013 — Décider l'hébergement : l'app seule, et un serveur auto-hébergé optionnel

> date : 2026-10-31 · retirée : à la demande de Théo, chaque point se demande au moment où il sert (J-2026-10-31-M@1a8f1082) · origine : B-0006@c84d4673 · lu : F-0008@51bd7ddd, B-0022@e89b09f1, B-0058@cdf4339e, B-0059@eeda3652, B-0060@8366f8d9, B-0061@fb41a6b8, B-0007@b881cf44, B-0008@b52ee97b, ADR-0004@88391ca8

## Décision demandée

Décider où vit JustCook : une app complète sur le téléphone, plus un
serveur auto-hébergé optionnel, livré en phase 4 ; ou l'app seule, sans
serveur du tout.

## Contexte

C'est l'une des cinq décisions du cadrage, coûteuse à défaire, donc à toi.
Le cadrage recommande une app « local-first » complète, plus un serveur
auto-hébergé optionnel : le seul choix qui sert à la fois ton usage
(réactivité, hors ligne, vie privée) et un public GitHub sans serveur. Il
écarte le cloud managé, qui crée un coût et une dépendance contraires à
l'esprit open source (F-0008). Le critère du cadrage : l'app doit rester
utile sans serveur. L'architecture acceptée suit cette recommandation ; la
spécification approuvée en tire la règle R5 et place le serveur en phase 4.

Ce que le serveur apporte : la synchronisation entre plusieurs appareils et
le partage en foyer, des sauvegardes chiffrées, l'IA lourde par Ollama,
l'interface web, et les connecteurs côté serveur. Sans lui, l'app garde
toutes les fonctions des phases 1 à 3, mais un seul appareil.

## Éléments cités

- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert ; d'où le retrait de cette demande.
- B-0006@c84d4673 — le sujet « décider l'hébergement », que cette demande tranche.
- F-0008@51bd7ddd — le fait supposé du cadrage : open source, auto-hébergeable, sans service payant.
- B-0022@e89b09f1 — le prototype de synchronisation à deux appareils, qui attend cette décision.
- B-0058@cdf4339e — le serveur auto-hébergé de la phase 4.
- B-0059@eeda3652 — le foyer à plusieurs membres, qui demande le serveur.
- B-0060@8366f8d9 — l'IA serveur par Ollama, sur le serveur.
- B-0061@fb41a6b8 — l'interface web, sur le serveur.
- B-0007@b881cf44 — le sujet « décider la synchronisation ».
- B-0008@b52ee97b — le sujet « décider le langage du serveur ».
- ADR-0004@88391ca8 — la décision acceptée du stock tiré d'un journal de mouvements, chaque entité identifiée par un UUID.

## Où regarder

- [L'architecture, ses choix encore ouverts](https://github.com/theodubus/JustCook/blob/a91a2f35cb6f2302c0b61dee80141dcaad294232/docs/architecture.md#les-choix-encore-ouverts) :
  la ligne « Hébergement », et la vue d'ensemble au-dessus.
- [Le serveur de la phase 4](../backlog/B-0058-livrer-le-serveur-auto-heberge-synchronisation-et.md) :
  ce qu'il livre, et son critère « l'app sans serveur garde toutes les
  fonctions des phases 1 à 3 ».

## Options

- **L'app seule, plus un serveur optionnel** : effort, le serveur en
  phase 4 et le prototype de synchronisation en phase 0. Risque : deux
  morceaux à maintenir. Réversible tant que la phase 4 n'a pas commencé.
- **L'app seule, sans serveur** : moins d'effort ; ni foyer, ni interface
  web, ni IA serveur, ni synchronisation. Risque : un foyer ne peut pas
  partager son stock. Réversible : un serveur s'ajoute plus tard, grâce au
  journal et aux UUID d'ADR-0004.
- **Un serveur obligatoire, ou un cloud managé** : écarté par le cadrage
  et par la règle R5 de la spécification approuvée.

## Conséquences

Si tu valides, B-0006 est tranché : le prototype de synchronisation et les
sujets du serveur gardent leur place. Si tu choisis l'app seule, le
prototype de synchronisation, la décision de synchronisation, le langage du
serveur et les quatre sujets du serveur sont abandonnés, et l'architecture
change en conséquence. Si tu refuses les deux, ton texte dit ce que tu
veux, et l'architecture est reprise par une demande. Sans réponse, le
prototype de synchronisation attend, et la phase 0 avec lui.

## Recommandation

L'app seule, plus un serveur optionnel. Vérifié : la spécification et
l'architecture approuvées le supposent déjà, et rien des phases 1 à 3 ne
dépend du serveur. Supposé : que le partage en foyer vaut un second morceau
à maintenir.

## Réponses possibles

- `valider` — l'app seule, plus un serveur auto-hébergé optionnel en phase 4.
- `app-seule` — aucun serveur : les sujets du serveur et de la synchronisation sont abandonnés.
- `refuser` — ni l'un ni l'autre ; ton texte dit ce que tu veux, et l'architecture est reprise.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
