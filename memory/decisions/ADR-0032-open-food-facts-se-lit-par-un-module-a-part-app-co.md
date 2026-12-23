<!-- socle: couche=decisions zone=publique -->
# ADR-0032 — Open Food Facts se lit par un module à part, app/connecteurs, avec le client HTTP d'Android et un quota tenu dans l'app

> statut : acceptée · date : 2026-12-23 · lu : decisions@fa2a2807, ADR-0009@747f531e, ADR-0010@7dba7a42, ADR-0018@3f131915, ADR-0023@545b1ea2, T-0031@f3679a90, D-0060@1e272ed2

## Contexte

La saisie par code-barres est la première fonction qui parle à un service hors de
l'appareil. ADR-0009 veut chaque service derrière une interface, que le domaine ignore,
et testé contre un faux ; ADR-0010, que rien d'autre ne sorte que ce que les réglages
disent. Open Food Facts limite un téléphone à quinze lectures par minute.

## Décision

- **Un module `app/connecteurs`**, qui ne voit que le domaine. Il rend des valeurs du
  domaine : trouvé, inconnu, ou sans réponse. Les écrans demandent par une interface,
  `BaseDeProduits`, que `app/android` branche.
- **Le client HTTP d'Android** (`HttpURLConnection`), sans bibliothèque de plus. L'app
  pose elle-même l'en-tête `User-Agent` : celui d'Android donnerait le modèle du
  téléphone. Un test relève tous les en-têtes et les paramètres qui partent.
- **Le quota est dans le connecteur** : quinze lectures sur soixante et une secondes
  glissantes ; au-delà, chacune attend son tour.
- **Une réponse douteuse n'est pas un « inconnu »** : une page qui n'est pas du JSON, une
  erreur du serveur ou un refus se redemandent. Seuls une absence dite par la base (404,
  ou `status` à zéro) et une fiche vide arrêtent la recherche.
- **Les réglages sont une ligne de JSON** dans la base de l'appareil (version 3 du
  schéma) : le suivant n'aura pas besoin de migration.

## Limite

Le réseau de la session de travail refuse Open Food Facts. La forme des réponses vient
de ses bibliothèques officielles, en Python 5.4.1, en JavaScript 2.0.0-alpha.36 et en
Dart 3.32.0, et non d'une réponse reçue par ce code : le premier essai la vérifiera.

## Alternatives écartées

- **Ktor** : le même code servirait sur iOS, mais il ajoute plusieurs bibliothèques pour
  une seule lecture. À reprendre avec iOS, ou avec un connecteur qui écrit.
- **La version 3 de l'interface d'Open Food Facts** : encore en chantier d'après sa
  documentation, et rien de ce qu'elle ajoute ne sert ici.
- **Savoir par Android quand le réseau revient** : une permission de plus, pour gagner au
  mieux trente secondes sur une ligne qui n'attend personne.

## Conséquences

- L'app demande sa première permission, le réseau.
- Le compteur du quota repart à zéro si l'app se ferme : au pire, trente lectures en une
  minute, une fois.
- Réversible : un seul module en dépend.
