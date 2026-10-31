<!-- socle: couche=backlog zone=publique -->
# B-0013 — Spécifier le modèle de données

> statut : fait · origine : B-0011 · après : B-0011 · lu : backlog@4eb72722, ADR-0004@88391ca8, ADR-0005@bd329df0, ADR-0006@ed7a3e75, B-0011@1d2f2202, F-0015@429b70de · ref : D-0017

Les entités de l'architecture, champ par champ, avant tout code (ADR-0004, ADR-0005, ADR-0006).

Spécification : docs/specs/modele-de-donnees.md, approuvée par Théo par D-0017.

## Critères d'acceptation

- docs/specs/modele-de-donnees.md est écrite et approuvée par Théo par une demande
- chaque entité de l'architecture y a ses champs et leurs types, son UUID et sa date de modification
- la table qui estime un niveau (plein, entamé, presque fini) en quantité est chiffrée
- les étiquettes de régime et les allergènes sont dans le modèle (F-0015)
- aucun champ ne dépend du framework mobile
