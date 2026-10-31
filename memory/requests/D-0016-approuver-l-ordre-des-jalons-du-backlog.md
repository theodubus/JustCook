<!-- socle: couche=demandes zone=publique -->
# D-0016 — Approuver l'ordre des jalons du backlog

> date : 2026-10-31 · origine : B-0011@1d2f2202 · lu : backlog@4eb72722, B-0023@be1ed5f5, B-0040@cda00bfe, B-0051@4684db3c, B-0057@0a12388f, B-0067@1292f4b8, B-0068@f2cef8f1, B-0009@65e82769, B-0010@3c15cd69, B-0012@7795e3a3, F-0019@e7b5f36d, D-0002@b5d9b895, B-0039@9f3ea1d0, B-0050@76c187f2, B-0056@c6ff256d, B-0066@eb1edea6

## Décision demandée

Approuver l'ordre des cinq jalons du backlog, et l'ordre des tâches dans
chacun, ou dire ce qui doit changer.

## Contexte

Troisième et dernière approbation de la planification : après la
spécification et l'architecture, voici le backlog. Il part des onze sujets
de l'initialisation, complétés et ordonnés sans doublon, et en ajoute 56.
Chaque tâche a ses critères d'acceptation et dit ce qu'elle attend
(`après`) ; les tâches se groupent en cinq jalons, ceux de la roadmap du
cadrage, chacun clos par sa porte d'usage réel. L'état du projet calcule de
lui-même ce qui est prêt.

| Jalon | Tâches | Porte (à toi) |
| --- | --- | --- |
| B-0023 · Phase 0, fondations | modèle de données, format et vérificateur des cas, quatre premières règles avec leurs cas, banc d'essai et son corpus, deux prototypes de framework, adaptateur du socle, squelette de l'app, prototype de synchronisation ; les décisions framework, hébergement, synchronisation, langage du serveur, et les six questions ouvertes | les choix techniques tranchés et écrits |
| B-0040 · Phase 1, inventaire sans friction | 15 tâches : le domaine d'abord (stock, unités, aliments, DLC, confiance), le stockage et la couche d'IA, puis l'écran de validation, les saisies (code-barres, voix, ticket), l'inventaire guidé, la vue du stock, les raccourcis, les mesures ; et B-0012, le contrôle des cas | B-0039 : l'inventaire tenu deux semaines |
| B-0051 · Phase 2, repas du soir | bibliothèque, import, recherche en ligne, score, requête du soir, recette générée, décrément après cuisson, rattrapage, 20 requêtes au banc | B-0050 : trois soirs par semaine, deux semaines |
| B-0057 · Phase 3, semaine et courses | plan de la semaine, liste de courses, produits récurrents, connecteur Bring! | B-0056 : une semaine planifiée et achetée |
| B-0067 · Phase 4, partage et publication | serveur, foyer, IA serveur, interface web, iOS, import d'outils existants, documentation, publication, et la licence | B-0066 : une autre personne installe l'app |

Puis B-0068, « plus tard » : régimes, nutrition, cuisine guidée, profils.

**Ce qui démarre en premier**, une fois cet ordre approuvé : la
spécification du modèle de données et le banc d'essai, côté agent ; tes
réponses aux neuf demandes posées aujourd'hui, côté toi. Les deux
prototypes attendent tes six réponses aux questions du cadrage (B-0010), le
téléphone de référence surtout.

**Les choix d'ordre qui sont de moi** :

1. Chaque phase ne commence qu'une fois le jalon d'avant clos, porte
   comprise : aucun chevauchement, pour que l'usage réel juge chaque phase.
2. La licence est au jalon de la phase 4, comme dans la roadmap, et non en
   phase 0 comme dans la liste des décisions du cadrage ; sa demande est
   pourtant posée dès aujourd'hui.
3. Les quatre objectifs du cadrage sont hors des jalons : ils se jugent
   après un mois d'usage, une fois la porte 1 franchie pour l'inventaire,
   la porte 2 pour les repas et le gaspillage.
4. Les six questions ouvertes restent un seul sujet, B-0010 : les
   prototypes attendent qu'elles aient toutes leur réponse.
5. Les portes sont des sujets « pour l'humain » : toi seul les franchis.

## Éléments cités

- B-0011@1d2f2202 — le sujet en cours, « écrire les spécifications de la phase 0 », que cette approbation clôt.
- B-0023@be1ed5f5 — le jalon de la phase 0, fondations.
- B-0040@cda00bfe — le jalon de la phase 1, inventaire sans friction.
- B-0051@4684db3c — le jalon de la phase 2, repas du soir.
- B-0057@0a12388f — le jalon de la phase 3, semaine et courses.
- B-0067@1292f4b8 — le jalon de la phase 4, partage et publication.
- B-0068@f2cef8f1 — le sujet « plus tard » : régimes, nutrition, cuisine guidée, profils.
- B-0039@9f3ea1d0 — la porte 1, l'inventaire tenu deux semaines.
- B-0050@76c187f2 — la porte 2, l'app utilisée trois soirs par semaine pendant deux semaines.
- B-0056@c6ff256d — la porte 3, une semaine planifiée et achetée de bout en bout.
- B-0066@eb1edea6 — la porte 4, une autre personne qui installe l'app sans aide.
- B-0009@65e82769 — le choix de la licence, placé au jalon de la phase 4.
- B-0010@3c15cd69 — les six questions ouvertes du cadrage, que les prototypes attendent.
- B-0012@7795e3a3 — le contrôle des valeurs attendues des cas en données, en phase 1.
- F-0019@e7b5f36d — le fait supposé de la roadmap : cinq phases, un « plus tard », cinq portes.
- D-0002@b5d9b895 — la spécification approuvée, dont les phases et les portes sont celles-ci.

## Où regarder

- Les cinq jalons, chacun avec ses critères et la liste de ce qu'il attend :
  [phase 0](../backlog/B-0023-phase-0-fondations-les-choix-techniques-tranches-e.md),
  [phase 1](../backlog/B-0040-phase-1-inventaire-sans-friction.md),
  [phase 2](../backlog/B-0051-phase-2-repas-du-soir.md),
  [phase 3](../backlog/B-0057-phase-3-semaine-et-courses.md),
  [phase 4](../backlog/B-0067-phase-4-partage-et-publication.md).
  À vérifier : que chaque tâche est dans la bonne phase.
- [Le backlog entier](../backlog/) : une tâche par fichier, ses critères
  d'acceptation sous son titre.

## Options

- **Approuver l'ordre tel quel** : effort nul ; le travail démarre sur le
  modèle de données et le banc. Risque faible : l'ordre se change à tout
  moment, sujet par sujet. Réversible.
- **Changer l'ordre** : ton texte dit quoi déplacer (une tâche, une phase,
  la licence) ; je l'applique, puis le travail démarre. Réversible.
- **Refuser** : le backlog est repris et te revient ; rien ne démarre d'ici
  là.

## Conséquences

Si tu valides, je consigne ta réponse mot pour mot, B-0011 se clôt, et le
premier jalon commence : spécification du modèle de données et banc
d'essai. Si tu demandes des changements, je les applique d'abord, puis B-0011
se clôt de même. Si tu refuses, je reprends le backlog et te le soumets à
nouveau. Sans réponse, B-0011 reste en cours, et aucune tâche ne démarre.

## Recommandation

Approuver tel quel. Vérifié : les phases et les portes sont celles de la
roadmap et de la spécification approuvée, et le contrôle de l'ordre du socle
passe sur tout le backlog. Supposé : que les prototypes valent d'attendre
les six réponses, et qu'aucun chevauchement de phases ne manquera.

## Réponses possibles

- `valider` — l'ordre est approuvé tel quel ; B-0011 se clôt et la phase 0 commence.
- `changer` — ton texte dit les changements d'ordre ; je les applique, puis B-0011 se clôt.
- `refuser` — le backlog est repris et te revient.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
