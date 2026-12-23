<!-- socle: couche=backlog zone=publique -->
# T-0031 — Trouver le produit : l'appareil d'abord, puis Open Food Facts, sans dépasser sa limite et sans réseau

> statut : fait · origine : D-0060@1e272ed2 · besoin : B-0032 · après : T-0030 · lu : backlog@0ca248ba · ref : ce commit

Les règles 5 à 9 : l'appareil d'abord (`produitParCode`), puis Open Food Facts, un
connecteur optionnel (ADR-0009@747f531e). Seul le code-barres sort du téléphone.

## Fait quand

- [x] un produit déjà rangé entre sans réseau, avec l'aliment que l'utilisateur lui a donné
- [x] vingt produits en une minute donnent vingt lignes sans dépasser quinze lectures, contre un faux serveur
- [x] sans réseau, ou sans réponse en dix secondes, la ligne attend, se complète seule, et garde son jour de lecture
- [x] un réglage coupe Open Food Facts, et dit ce qui sort du téléphone
- [x] la fiche d'un produit venu de la base la cite, avec son lien et sa licence
