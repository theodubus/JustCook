<!-- socle: couche=decisions zone=publique -->
# ADR-0026 — Le code de JustCook est sous AGPL v3

> statut : acceptée · date : 2026-12-22 · lu : D-0053@bf9c7ba8, F-0016@026c55e0, ADR-0024@b81fad84, decisions@3b032e69

## Contexte

Le dépôt devient public avant la phase 4, pour que GitHub relance ses contrôles.
Sans licence, personne n'aurait le droit de réutiliser le code. Théo choisit
l'AGPL v3 (D-0053).

## Décision

- Le code et la documentation sont sous licence publique générale GNU Affero,
  version 3, sans « ou ultérieure » : Théo a nommé la version 3.
- Le texte officiel est dans `LICENSE`, à la racine ; le README le dit, avec le
  titulaire des droits.
- Les données d'ailleurs gardent leur licence, que le README nomme : les photos
  d'Open Food Facts du corpus (CC BY-SA 3.0), et les extraits de FoodKeeper et de
  FoodData Central (libres de droits, ADR-0024).

## Alternatives écartées

- **MIT et Apache 2.0** : elles permettent une version fermée et payante.
- **Publier sans licence** : lisible, mais pas open source.

## Conséquences

- Qui modifie JustCook et le propose à d'autres, même par un serveur, publie ses
  modifications. Des bibliothèques sous MIT ou Apache 2.0 y entrent sans
  difficulté ; une bibliothèque incompatible avec l'AGPL ne peut pas y entrer.
- Tant que Théo est seul auteur, il peut changer de licence pour la suite ; une
  contribution reçue demanderait l'accord de son auteur.
