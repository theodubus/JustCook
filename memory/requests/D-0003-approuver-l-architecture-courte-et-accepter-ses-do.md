<!-- socle: couche=demandes zone=publique -->
# D-0003 — Approuver l'architecture courte et accepter ses douze ADR

> date : 2026-10-31 · origine : B-0011@fd92fa2f · lu : D-0002@b5d9b895, decisions@b8ceeadc

## Décision demandée

Approuver l'architecture courte de JustCook, telle qu'au commit 927edc7, et
faire passer ses douze décisions (ADR-0001 à ADR-0012) de « proposée » à
« acceptée », ou dire ce qui doit y changer.

## Contexte

Deuxième des trois approbations que tu as demandées : la spécification est
approuvée (D-0002), voici l'architecture qui la tient ; l'ordre des jalons
viendra ensuite. L'architecture se lit en cinq minutes, chaque ADR en une.

**L'architecture** part du schéma cible du cadrage, retrouvé dans
l'original. Sur le téléphone : l'application (écrans, validation en un
geste), le domaine (code pur), le stockage local (le journal), le
fournisseur d'IA et les connecteurs. Un serveur auto-hébergé, optionnel,
ajoute la synchronisation en foyer, l'IA lourde et l'interface web. Elle
décrit aussi le modèle de données (neuf entités, chacune avec sa phase),
deux parcours (une saisie de ticket, le repas du soir), et les choix encore
ouverts.

**Les douze ADR**, ce que tu acceptes :

| ADR | Décision | À défaire |
| --- | --- | --- |
| 0001 | Spécification, architecture et spécifications par fonction sous docs/ ; décisions sous memory/decisions, pas de docs/adr | facile |
| 0002 | Le domaine est du code pur, sans IA, interface ni stockage ; l'heure lui est passée ; testé avant tout écran | coûteux après le code |
| 0003 | Les cas d'essai du domaine s'écrivent en JSON, hors langage, rejoués par l'app et par le serveur ; cela permet d'avancer avant le choix du framework | facile |
| 0004 | Le stock est la somme d'un journal de mouvements immuables ; une correction est un mouvement ; tout a un UUID | coûteux après la phase 1 |
| 0005 | L'aliment est séparé du produit ; une quantité est précise (g, ml, pièce) ou un niveau (plein, entamé, presque fini) | coûteux après la phase 1 |
| 0006 | La confiance d'un lot se calcule depuis sa dernière confirmation ; elle choisit les deux questions du jour | facile |
| 0007 | L'IA passe par une interface par tâche, un schéma JSON strict, trois niveaux (téléphone, serveur, clé cloud) ; local d'abord | moyen |
| 0008 | Un banc d'essai versionné, avec un lanceur Python ; aucune clé en CI ; tu choisis quelles photos entrent dans le dépôt | facile |
| 0009 | Chaque service externe est un connecteur optionnel ; l'app continue sans | moyen |
| 0010 | Aucune télémétrie ; les clés dans le coffre de la plateforme ; les services sortants listés dans les réglages | moyen |
| 0011 | Aucun texte en dur ; unités de base dans le domaine, affichage localisé ; noms d'aliments par langue | coûteux si omis au début |
| 0012 | Les deux finalistes du prototype de trois jours : Flutter, et Kotlin avec Compose Multiplatform ; React Native n'est pas prototypé | facile avant les prototypes |

Trois choix sont de moi, le cadrage ne les faisant pas : les cas d'essai en
données (0003), la confiance calculée plutôt que stockée (0006), et le
second finaliste (0012), retenu pour son accès direct à l'IA embarquée sous
Android.

**Ce que cette approbation ne tranche pas** : le framework, l'hébergement,
la synchronisation, le langage du serveur et la licence. Ils restent ouverts
(B-0005 à B-0009), et chacun te sera posé par une demande, avec la
planification ou après ses prototypes.

## Éléments cités

- D-0002@b5d9b895 — ta demande d'approbation de la spécification, approuvée : l'architecture en part.
- B-0011@fd92fa2f — le sujet du backlog « écrire les spécifications de la phase 0 », que cette architecture poursuit.
- ADR-0001@ab5ad79b — la décision proposée sur l'emplacement de la documentation.
- ADR-0002@d29ac694 — la décision proposée d'un domaine métier en code pur, isolé et testé.
- ADR-0003@9b4e7d0b — la décision proposée d'écrire les cas d'essai du domaine en données JSON.
- ADR-0004@19b198d2 — la décision proposée d'un stock calculé depuis un journal de mouvements.
- ADR-0005@7d271448 — la décision proposée de séparer l'aliment du produit, avec quantités précises ou niveaux.
- ADR-0006@3c623d90 — la décision proposée d'une confiance par lot, calculée depuis sa dernière confirmation.
- ADR-0007@f8590340 — la décision proposée d'une couche fournisseur d'IA à trois niveaux et sorties JSON strictes.
- ADR-0008@029ffa9c — la décision proposée d'un banc d'essai de l'IA versionné dans le dépôt.
- ADR-0009@98ae8e64 — la décision proposée de services externes en connecteurs optionnels.
- ADR-0010@889a5311 — la décision proposée de données locales, sans télémétrie, clés dans le coffre.
- ADR-0011@aca8eb38 — la décision proposée d'aucun texte en dur, avec catalogues localisés.
- ADR-0012@efaed242 — la décision proposée des deux finalistes du prototype de framework.
- B-0005@67399b18 — le sujet ouvert « décider le framework mobile ».
- B-0006@5f93f97f — le sujet ouvert « décider l'hébergement ».
- B-0007@78944df8 — le sujet ouvert « décider la synchronisation ».
- B-0008@df5e9840 — le sujet ouvert « décider le langage du serveur ».
- B-0009@6bae387d — le sujet ouvert « choisir la licence avant le premier commit public ».
- 927edc7 — le commit qui porte la version de l'architecture et des ADR soumise ici.

## Où regarder

- L'architecture : [docs/architecture.md au commit 927edc7](https://github.com/theodubus/JustCook/blob/927edc7ee2a30d5fb28d70f8cb5aee6236066cf4/docs/architecture.md).
  À vérifier : le schéma de la vue d'ensemble, le tableau du modèle de
  données (chaque entité dans la bonne phase), et le tableau des choix
  encore ouverts. Elle se termine par la liste des douze ADR, chacune avec
  son lien.
- Les ADR : [memory/decisions au commit 927edc7](https://github.com/theodubus/JustCook/tree/927edc7ee2a30d5fb28d70f8cb5aee6236066cf4/memory/decisions).
  À lire en priorité : ADR-0003, ADR-0006 et ADR-0012, les trois choix qui
  ne viennent pas du cadrage ; puis ADR-0004, ADR-0005 et ADR-0011, les plus
  coûteux à défaire.
- La convention des spécifications par fonction :
  [docs/specs/README.md](https://github.com/theodubus/JustCook/blob/927edc7ee2a30d5fb28d70f8cb5aee6236066cf4/docs/specs/README.md).

## Options

- **Approuver telle quelle** : effort nul ; les douze ADR passent à
  « acceptée ». Risque : faible pour les choix faciles à défaire ; pour
  ADR-0002, ADR-0004, ADR-0005 et ADR-0011, revenir en arrière après la
  phase 1 coûterait une migration. Réversible : une ADR acceptée se
  remplace par une nouvelle.
- **Approuver avec des changements** : tu nommes les ADR à reprendre ou à
  rejeter ; je les change d'abord, les autres passent à « acceptée ».
  Réversible.
- **Refuser** : l'architecture est réécrite et te revient ; la
  planification attend d'autant.

## Conséquences

Si tu valides (`approuver`), je consigne ta réponse mot pour mot, passe les
douze ADR à « acceptée », le note au journal, puis j'écris les demandes des
questions ouvertes et le backlog en jalons, et je te soumets l'ordre des
jalons par une demande. Si tu valides avec des changements, je les applique
d'abord ; une ADR que tu rejettes passe à « rejetée » et l'architecture
change en conséquence. Si tu refuses, je réécris l'architecture et je te la
soumets à nouveau. Sans réponse, les ADR restent « proposées » et le backlog
ne s'ordonne pas.

## Recommandation

Approuver. Vérifié : chaque ADR cite le fait du cadrage qu'elle suit, et
l'architecture reprend les briques du schéma cible. Supposé : que les cas
d'essai en données valent leur coût, que la confiance calculée suffise, et
que Kotlin avec Compose Multiplatform soit le meilleur second finaliste ;
rien de cela n'est encore mesuré.

## Réponses possibles

- `approuver` — l'architecture du commit 927edc7 est approuvée, et les douze ADR passent à « acceptée ».
- `approuver-avec-changements` — ton texte nomme les changements ou les ADR à rejeter ; je les applique, les autres ADR passent à « acceptée ».
- `refuser` — ton texte dit ce qui ne va pas ; je réécris l'architecture et je te la soumets à nouveau.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
