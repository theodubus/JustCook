<!-- socle: couche=backlog zone=publique -->
# B-0030 — Livrer la couche fournisseur d'IA et les clés de l'utilisateur

> statut : ouvert · origine : B-0011 · après : B-0023 · lu : backlog@4eb72722, ADR-0007@e7cb6fe1, ADR-0010@b61769b9, B-0011@1d2f2202, B-0023@be1ed5f5

L'interface par tâche d'ADR-0007, le niveau embarqué et le niveau cloud avec la clé de l'utilisateur.

## Critères d'acceptation

- une sortie hors schéma est rejetée
- un fournisseur qui échoue n'arrête rien
- les clés sont dans le coffre de la plateforme et les services sortants listés dans les réglages (ADR-0010)
- la CI est verte et la PR relue
