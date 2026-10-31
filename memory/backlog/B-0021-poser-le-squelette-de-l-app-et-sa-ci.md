<!-- socle: couche=backlog zone=publique -->
# B-0021 — Poser le squelette de l'app et sa CI

> statut : ouvert · origine : B-0011 · après : B-0020 · lu : backlog@4eb72722, ADR-0002@7bcee571, ADR-0011@82753430, B-0011@1d2f2202, B-0020@250cdbdb

L'app vide mais en place, avec les règles d'architecture vérifiées dès le premier commit.

## Critères d'acceptation

- l'app démarre sur Android ; ses textes passent par un catalogue français (ADR-0011)
- le paquet du domaine n'a aucune dépendance vers le framework, et la CI le vérifie (ADR-0002)
- un test de l'app rejoue tous les cas en données
- la section « À compléter » d'AGENTS.md donne la structure du dépôt et ses commandes
- la CI est verte et la PR relue
