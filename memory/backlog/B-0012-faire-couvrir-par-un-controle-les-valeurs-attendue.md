<!-- socle: couche=backlog zone=publique -->
# B-0012 — Faire couvrir par un contrôle les valeurs attendues des cas d'essai en données

> statut : ouvert · origine : D-0005@8aa37097 · après : B-0014 · lu : backlog@db6b9328, ADR-0003@08664c8d, B-0014@eaa46cc8

ADR-0003 écrit les cas d'essai du domaine en fichiers JSON, rejoués par
chaque implémentation. Le contrôle du socle qui protège les valeurs
attendues (`tests.attendus`) ne regarde que les fonctions de test : changer
la sortie attendue d'un cas JSON ne demande aujourd'hui aucune validation,
alors que la politique (point 2) l'exige. Limite signalée dans D-0005, que
Théo a validée ; sujet ouvert comme promis.

## Critères d'acceptation

- Changer ou supprimer la sortie attendue d'un cas en données fait échouer
  la CI, sauf si une demande validée nomme le cas, ou si Théo a changé la
  spécification qui le porte.
- Ajouter un cas reste libre.
- Le mécanisme est écrit : un réglage du projet, ou un changement du socle
  proposé à son dépôt ; s'il touche un garde-fou ou un fichier protégé, il
  passe par une demande.
