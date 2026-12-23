<!-- socle: couche=backlog zone=publique -->
# T-0044 — Faire échouer les tests de l'app sur un texte d'interface écrit hors du catalogue

> statut : fait · origine : J-2026-12-23-AH · besoin : B-0079 · lu : backlog@f8f56ef7 · ref : J-2026-12-23-AJ

ADR-0011 veut que tout texte affiché vienne du catalogue, et rien ne le vérifie. Un contrôle
des sources du module `ecrans`, lancé par `./gradlew test` comme `verifierPurete` l'est pour
le domaine, le ferait.

- À décider, en une ADR : ce qui trahit un texte affiché. Un écran contient aussi des
  chaînes qui n'en sont pas : les noms et les tracés de `Dessins.kt`, les clés des listes
  (« a-finir »), la chaîne vide.
- Les descriptions lues par un lecteur d'écran sont des textes affichés.
- Un texte en dur trouvé au passage part au catalogue.

## Fait quand

- [x] un texte en dur ajouté à un écran, visible ou lu par un lecteur d'écran, fait échouer `./gradlew test`, essai à l'appui
- [x] les écrans existants passent, sans exception qui cache un vrai texte
- [x] ce que le contrôle ne voit pas est écrit dans sa décision
