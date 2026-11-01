<!-- socle: couche=decisions zone=publique -->
# ADR-0015 — L'IA passe par une couche fournisseur à deux niveaux, le téléphone d'abord, sinon un fournisseur cloud avec la clé de l'utilisateur

> statut : remplacée · remplacée-par : ADR-0016 · date : 2026-11-01 · lu : decisions@a95bfb8c, ADR-0007@e7cb6fe1, D-0019@fbecb0ec, F-0009@1666f279, ADR-0008@c704b862, ADR-0010@b61769b9, B-0060@8366f8d9, B-0006@b9ee089f, ADR-0016@cb634f75

## Contexte

ADR-0007 prévoyait trois niveaux d'IA interchangeables : le téléphone, un
serveur personnel par Ollama, et un fournisseur cloud avec la clé de
l'utilisateur. Théo a tranché le deuxième dans sa réponse à D-0019 : un
NAS ou un mini-PC peut servir, mais pour une charge légère seulement, sans
GPU, et seulement si c'est vraiment nécessaire. L'IA tourne sur le
téléphone quand c'est possible, sinon par API. Faire tourner un modèle de
langage auto-hébergé sur un mini-PC : « la reponse est non on ne fait pas
ça ». Le reste d'ADR-0007 tient.

## Décision

- Une **tâche d'IA** garde son interface, son schéma JSON et son prompt
  versionnés, partagés par l'app et le banc d'essai : commande vocale,
  ticket, photo de produits, import de recette, requête du soir, recette
  générée.
- **Deux niveaux interchangeables** :
  - sur le téléphone, d'abord, quand l'appareil en a les capacités ;
  - sinon chez un fournisseur cloud, avec la clé de l'utilisateur, et
    seulement si une clé est mise (ADR-0010).
  - Le choix se fait par tâche, selon les capacités détectées de l'appareil
    et les réglages.
- **Aucun modèle d'IA auto-hébergé.** Le serveur optionnel, s'il est
  retenu (B-0006), ne porte que des charges légères : synchronisation,
  sauvegardes, interface web.
- Une sortie qui ne respecte pas son schéma est rejetée ; une sortie valide
  mène toujours à un écran de validation.
- Les **correspondances apprises** se résolvent avant tout appel à l'IA.

## Alternatives écartées

- **Un serveur personnel par Ollama** : écarté par Théo (D-0019). Il
  demande un GPU et une machine chargée, que le projet ne suppose pas.
- **Un seul fournisseur** : trop faible sur un téléphone moyen, ou
  contraire à la vie privée.

## Conséquences

Remplace ADR-0007. L'IA serveur de la phase 4 (B-0060) est abandonnée. La
spécification et l'architecture perdent l'« IA lourde » du serveur. Le banc
note les sorties du téléphone et celles d'un fournisseur cloud. Une tâche
trop lourde pour un téléphone passe par l'API, si l'utilisateur a mis une
clé ; sinon, la saisie manuelle reste possible. Réversible : un niveau se
rajoute derrière la même interface.
