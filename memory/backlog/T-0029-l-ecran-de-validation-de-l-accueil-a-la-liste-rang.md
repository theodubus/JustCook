<!-- socle: couche=backlog zone=publique -->
# T-0029 — L'écran de validation, de l'accueil à la liste rangée : fiche, défileurs de la date, recherche d'un aliment

> statut : ouvert · origine : D-0058@847bc58a · besoin : B-0031 · après : T-0028 · lu : backlog@a0b38237

L'écran en Compose, dans `app/ecrans`, et l'app qui ouvre sa base, dans `app/android`. En
attendant la caméra (B-0032), « Sans code-barres » remplit la liste par la recherche
d'un aliment, comme le prévoit docs/specs/code-barres.md, règles 16 et 17.

## Fait quand

- [ ] un test parcourt l'écran : chercher un aliment, corriger, ranger, annuler
- [ ] toute correction se fait sans glisser le doigt, et chaque commande a un nom pour le lecteur d'écran
- [ ] aucun texte n'est écrit hors du catalogue
- [ ] l'app affiche combien de temps a pris l'ouverture de la base, pour le premier essai (ADR-0027)
- [ ] l'APK se construit
