<!-- socle: couche=demandes zone=publique -->
# D-0002 — Approuver la spécification courte de JustCook

> date : 2026-10-31 · origine : B-0011@fd92fa2f · lu : F-0001@27f71906, F-0019@e7b5f36d

## Décision demandée

Approuver la spécification courte de JustCook, telle qu'elle est au commit
49fcd57, seuils proposés compris, ou dire ce qui doit y changer.

## Contexte

Tu as demandé une planification à la main depuis le cadrage : d'abord une
spécification courte, puis une architecture courte, puis l'ordre des
jalons, chacun soumis à ton approbation. Voici la spécification, premier des
trois. Elle tient en une page et se lit en cinq minutes. Elle dit ce que
l'app fait, pas comment : l'architecture viendra ensuite, dans une autre
demande, une fois celle-ci tranchée.

Ce qu'elle contient :

- **Le but**, celui du cadrage, que tu as gardé en répondant aux questions
  de départ : rendre la décision du soir quasi instantanée et réduire le
  gaspillage, sans que l'inventaire devienne une corvée.
- **Sept règles communes**, que chaque fonction respecte : les gestes sont
  comptés et toute saisie finit sur une validation en un geste ;
  l'imprécision est permise (quantité précise ou niveau, confiance par
  lot) ; l'IA propose et l'utilisateur confirme, les calculs sont du code
  testé ; rien ne sort de l'appareil sans clé de l'utilisateur ; l'app est
  utile sans serveur ; français d'abord ; Android d'abord, iOS ensuite.
- **Les fonctions, phase par phase**, en suivant la roadmap retrouvée dans
  l'original du cadrage, chacune avec un critère d'acceptation, et la porte
  d'usage réel qui clôt chaque phase : 0 fondations, 1 inventaire sans
  friction, 2 repas du soir, 3 semaine et courses, 4 partage et
  publication, puis « plus tard » les régimes et la nutrition.
- **Les mesures des quatre objectifs** : l'app les chronomètre et les compte
  elle-même, sur l'appareil.
- **Le hors périmètre**, et **les six questions ouvertes** du cadrage, qui
  seront posées chacune en demande avec la planification.

Ce qui n'est pas dans le cadrage, et que tu approuves avec la spécification :

| Objectif | Seuil proposé |
| --- | --- |
| O1 · proposition en moins de 30 s | médiane ≤ 30 s, de l'ouverture de la requête au choix, sur les deux semaines de la porte 2 |
| O2 · mise à jour en moins de 10 s | médiane ≤ 10 s pour chaque canal (code-barres, voix, ticket), reconnaissance comprise ; un ticket entier compte pour une mise à jour |
| O3 · écart tolérable | au contrôle mensuel, 20 lots tirés au hasard : au moins 16 justes (présents, et quantité ou niveau au plus un cran à côté) |
| O4 · moins de produits jetés | au mois qui suit la porte 2, au moins un quart de mouvements « perte » en moins que le premier mois de la phase 1 |

Deux placements sont aussi de moi, la roadmap ne les situant pas : les
raccourcis d'accès (widget, tuile, partage vers l'app) en phase 1, parce
qu'ils servent l'objectif des dix secondes ; l'import depuis Grocy, Mealie
ou Tandoor en phase 4, avec la publication.

## Éléments cités

- B-0011@fd92fa2f — le sujet du backlog « écrire les spécifications de la phase 0 », que cette spécification commence.
- F-0001@27f71906 — le fait supposé qui donne le but du projet, celui du cadrage.
- F-0019@e7b5f36d — le fait supposé qui décrit la roadmap retrouvée : cinq phases, un « plus tard » et cinq portes.
- 49fcd57 — le commit qui porte la version de la spécification soumise ici.

## Où regarder

- La spécification : [docs/specification.md au commit 49fcd57](https://github.com/theodubus/JustCook/blob/49fcd57664ab8bedf5dfae590afd31b358dfdb9e/docs/specification.md).
  À vérifier : les sept règles communes ; que chaque fonction est dans la
  bonne phase et que son critère d'acceptation te suffit ; les quatre seuils
  de la section « Mesures des objectifs ».
- La roadmap et le schéma d'architecture retrouvés dans l'original :
  [les contenus intégrés du cadrage](https://github.com/theodubus/JustCook/blob/49fcd57664ab8bedf5dfae590afd31b358dfdb9e/memory/archives/806c4323-Cadrage___Assistant_cuisine_1.contenus-integres.md).
  À vérifier : que les phases de la spécification suivent celles du dessin.
- Le cadrage lui-même, si un doute porte sur une fonction :
  [le cadrage archivé](https://github.com/theodubus/JustCook/blob/49fcd57664ab8bedf5dfae590afd31b358dfdb9e/memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md).

## Options

- **Approuver telle quelle** : effort nul ; l'architecture part de cette
  version. Risque faible : un seuil se révise après un mois d'usage réel.
  Réversible : la spécification se change par une nouvelle demande.
- **Approuver avec des changements** : quelques minutes pour les écrire ;
  je les applique, puis l'architecture part de la version changée.
  Réversible.
- **Refuser** : la spécification est réécrite et te revient avant toute
  architecture ; la planification attend d'autant.

## Conséquences

Si tu valides la spécification (`approuver`), je consigne ta réponse mot
pour mot, la note au journal et passe à l'architecture, soumise de même par
une demande. Si tu la valides avec des changements, je les applique d'abord,
et la version approuvée est celle qui les porte. Si tu refuses, je réécris
la spécification et je te la soumets par une nouvelle demande. Sans réponse,
rien n'avance : ni l'architecture ni le backlog ne partent d'une
spécification non approuvée.

## Recommandation

Approuver, avec les changements qui te viennent à la lecture des seuils.
Vérifié : la spécification suit le cadrage et ses schémas retrouvés, et
chaque règle cite le fait d'où elle vient. Supposé : les quatre seuils et
les deux placements, que rien dans le cadrage ne fixe.

## Réponses possibles

- `approuver` — la spécification est approuvée telle qu'au commit 49fcd57, seuils compris ; l'architecture suit.
- `approuver-avec-changements` — ton texte dit les changements ; je les applique, et la spécification changée est la version approuvée.
- `refuser` — ton texte dit ce qui ne va pas ; je réécris la spécification et je te la soumets à nouveau.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
