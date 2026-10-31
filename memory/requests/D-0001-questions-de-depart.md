<!-- socle: couche=demandes zone=publique -->
# D-0001 — Les questions de départ du projet

> date : 2026-10-31 · origine : `socle init`

## Décision demandée

Répondre aux 7 questions de départ ci-dessous, ou accepter tous leurs
défauts d'un mot.

## Contexte

Le socle vient d'être posé sur ce projet, et son initialisation part de
un document de cadrage. L'agent n'invente rien : il ne demande pas ce qu'il peut lire dans
le dépôt (le langage, les outils de test), seulement ce qu'il ne peut pas
deviner, comme le but du projet, la confidentialité ou le niveau
d'autonomie. Les questions sont groupées ici, au début, et plafonnées à
7 ; les moins urgentes vont au backlog. Chacune a un défaut, et dit
ce que ce défaut change.

À la relecture du cadrage, l'agent a ajouté les questions 6 et 7 : un trou
du document archivé, et une contradiction entre le document et
l'installation. Les objectifs, contraintes et décisions que le cadrage
énonce sont déjà dans la mémoire, marqués « supposés » : la question 5 porte
sur ce qu'il ne dit pas.

## Questions

1. **Quel est le but du projet, en une phrase ?** Défaut : celui du document de cadrage, tel qu'il est écrit. Ce que ça change : le but alimente le backlog ; en défaut, il est noté « supposé ».
2. **Dans quel langage, avec quels outils de test ?** Défaut : celui de l'adaptateur posé à l'installation. Ce que ça change : l'adaptateur décide comment le socle lance les tests ; le changer demande ton accord.
3. **Une partie de la mémoire doit-elle rester privée ?** Défaut : non : toute la mémoire est publique. Ce que ça change : une mémoire privée se pose par l'installeur, en dépôt privé à côté ou chiffrée.
4. **La politique d'autonomie par défaut (les huit points du cadrage) te convient-elle ?** Défaut : oui, telle quelle. Ce que ça change : la politique dit ce que l'agent décide seul et ce qu'il te demande ; toi seul la modifies.
5. **Des contraintes à respecter (licence, dépendances, plateformes, délais) ?** Défaut : aucune connue. Ce que ça change : une contrainte devient un fait « supposé » jusqu'à ce que tu la valides.
6. **Le document archivé a perdu deux contenus intégrés à l'export : le schéma de l'architecture cible et la roadmap (« 6 phases, 5 portes d'usage réel »). Peux-tu les fournir ?** Défaut : non ; l'agent ne retient que ce que le texte dit (l'inventaire en premier, deux semaines d'usage réel à chaque fin de phase) et ne découpe pas les phases lui-même. Ce que ça change : sans la roadmap, le backlog n'a pas de jalons, et le contenu de la phase 0 reste à définir avec toi lors de ses spécifications.
7. **L'adaptateur posé est python-pytest, alors que le cadrage recommande Flutter (Dart) pour l'app et Python (FastAPI) seulement pour le serveur optionnel, deux choix encore ouverts. L'adaptateur reste-t-il python-pytest d'ici là ?** Défaut : oui, jusqu'à la décision du framework mobile ; en changer passera alors par une demande. Ce que ça change : tant que le dépôt n'a aucun fichier source, le socle ne lance pas de tests ; une logique métier écrite en Dart ne serait pas couverte par cet adaptateur.

## Éléments cités

- Le document de cadrage, archivé tel quel sous `memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md` : ce que le projet veut, d'où l'agent tire les faits « supposés » et le backlog de départ.

## Où regarder

- Le document de cadrage : [806c4323-Cadrage___Assistant_cuisine_1.md](../archives/806c4323-Cadrage___Assistant_cuisine_1.md).

Ce qu'il faut vérifier : que chaque défaut te convient, ou la réponse à
mettre à sa place.

## Options

- **Accepter tous les défauts** : effort nul ; risque faible, chaque défaut
  reste « supposé » et se corrige plus tard ; réversible.
- **Répondre question par question** : quelques minutes ; le départ suit ce
  que tu veux ; réversible.

## Conséquences

Si tu valides les défauts, l'agent les applique, marqués « supposés ». Si tu
réponds autrement, l'agent consigne ton texte exact et l'applique. Si tu
refuses les questions telles qu'elles sont (`contexte-insuffisant`),
l'agent les réécrit. Sans réponse, les défauts s'appliquent, marqués
« supposés », et la demande reste en file pour que tu y reviennes.

## Recommandation

Lire les défauts et ne répondre qu'à ce qui ne te convient pas. Vérifié : ce
que l'audit du dépôt a lu, s'il y en avait un. Supposé : tout le reste.

## Réponses possibles

- `defauts` — tous les défauts s'appliquent, marqués « supposés ».
- `reponses` — le texte de ta réponse donne les réponses, question par question ; l'agent le consigne tel quel.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
