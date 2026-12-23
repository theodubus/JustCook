<!-- socle: couche=backlog zone=publique -->
# L-0007 — Lot du référentiel : les aliments livrés avec l'app

> statut : en cours · origine : J-2026-12-22-AI · après : T-0014, T-0015, T-0016, T-0017, T-0018 · lu : backlog@2b6b3fb3 · utilisation-début : 29 % @ 2026-12-22T21:40:00Z, 64 % @ 2026-12-28T02:00:00Z

Tout tient dans les mêmes fichiers : les données du référentiel, leur contrôle,
et leur chargement dans app/stockage. T-0014 est faite ; la suite attend le
fichier de T-0015, un geste de Théo.

## Revues

### Passe 1 — 2026-12-22

Commits : 655f904..bf8d0c2
- Bloquant : un emplacement sans durée reprenait celle de l'aliment type de sa catégorie
- Bloquant : halal et casher sur des aliments transformés
- Bloquant : des synonymes d'autres aliments, avec de faux régimes et allergènes
- Bloquant : les conseils de FoodKeeper perdus, qui restreignent des durées
- Bloquant : l'achat type sans source ni mention dans la spécification
- Ouvre : rien

### Passe 2 — 2026-12-23

Commits : 1029ff7..1029ff7 + arbre de travail 951b9fde0c88
