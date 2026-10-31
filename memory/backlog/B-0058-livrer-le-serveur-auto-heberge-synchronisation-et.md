<!-- socle: couche=backlog zone=publique -->
# B-0058 — Livrer le serveur auto-hébergé : synchronisation et sauvegardes

> statut : ouvert · origine : B-0011 · après : B-0057, B-0006, B-0007, B-0008 · lu : backlog@4eb72722, B-0006@c84d4673, B-0007@b881cf44, B-0008@b52ee97b, B-0011@1d2f2202, B-0057@0a12388f

Le serveur optionnel de l'architecture, s'il est retenu (B-0006).

## Critères d'acceptation

- la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- il s'installe par Docker
- les sauvegardes sont chiffrées
- l'app sans serveur garde toutes les fonctions des phases 1 à 3
- la CI est verte et la PR relue
