<!-- socle: couche=demandes zone=publique -->
# D-0017 — Approuver la spécification du modèle de données

> date : 2026-10-31 · origine : B-0013@b8546859 · lu : ADR-0004@88391ca8, ADR-0005@bd329df0, ADR-0006@ed7a3e75, ADR-0011@82753430, F-0015@429b70de, B-0014@eaa46cc8, B-0015@dd4e2827, B-0016@060cfd42, B-0026@8ede1bf3, B-0029@e3616d7e, D-0002@b5d9b895, D-0003@b40f242a

## Décision demandée

Approuver la spécification du modèle de données de JustCook, telle
qu'écrite, ou dire ce qui doit y changer.

## Contexte

B-0013 est la première tâche de la phase 0 : décrire, champ par champ et
avant tout code, les entités que l'architecture nomme. La spécification
applique trois décisions déjà acceptées : le stock est la somme d'un
journal de mouvements immuables, l'aliment canonique est séparé du produit
du commerce, et chaque lot porte une confiance calculée. Elle reprend le
brouillon que la session précédente avait mis de côté et que tu as recollé
tel quel ; ce brouillon est commité à l'identique, puis précisé en deux
commits.

Ce qu'elle fixe :

- **Règles communes** : chaque entité a un UUID (v7 quand l'app le crée,
  v5 tiré de la clé pour le référentiel d'aliments), `cree_le`,
  `modifie_le` et `supprime_le` ; le mouvement, immuable, n'a que son UUID
  et sa date d'écriture. Les instants sont en UTC, les dates de péremption
  sont des dates civiles. Aucun texte affiché n'est stocké en dur.
- **La quantité** : précise en `g`, `ml` ou `piece`, ou un niveau
  (`plein`, `entame`, `presque-fini`), estimé en quantité à 100 %, 50 % et
  15 % du conditionnement.
- **Phase 0** : aliment, produit, lot, mouvement (ajout, consommation,
  perte, ajustement, confirmation, annulation), foyer et membre implicites.
- **Plus tard** : correspondance de ticket et mesure des objectifs
  (phase 1), recette, ingrédient et réalisation (phase 2), plan de repas et
  article de courses (phase 3).

Ce que la relecture a changé dans le brouillon, et pourquoi :

1. Le mouvement garde son UUID, et sa date d'écriture lui tient lieu de
   date de modification : ADR-0004 et le critère de B-0013 l'exigent de
   toute entité.
2. Les entités des phases 2 à 4 ont désormais leurs types, en tables, comme
   le demande le critère de B-0013.
3. Une consommation ou une perte sans quantité veut dire « tout ce qui
   reste » : sinon « j'ai fini le lait » ne s'écrivait pas pour un lot en
   niveau.
4. La conservation d'un aliment devient facultative et vient, à défaut, de
   sa catégorie : le brouillon la mettait à la fois sur l'aliment et sur la
   catégorie.
5. La recette sépare son origine (saisie, import, recherche, générée) de sa
   place dans les favoris : une recette générée et cuisinée doit exister
   sans être un favori.
6. « Cher » : le brouillon le retirait de la règle des questions du jour,
   faute de prix ; cela contredisait la spécification approuvée et
   ADR-0006. La version soumise le lit par la catégorie de l'aliment
   (viandes, poissons, fromages). Le retrait reste une option, plus bas.

Trois écarts avec l'architecture approuvée : le foyer et le membre existent
dès la phase 0 (pour que chaque mouvement ait un auteur), et non en
phase 4 ; deux entités qu'elle ne nomme pas, la réalisation et la mesure.

## Éléments cités

- B-0013@b8546859 — la tâche « spécifier le modèle de données », que cette approbation clôt.
- ADR-0004@88391ca8 — le stock est la somme d'un journal de mouvements en ajout seul, et toute entité porte un UUID et une date de modification.
- ADR-0005@bd329df0 — l'aliment canonique est séparé du produit, et une quantité est précise ou un niveau ; la table d'estimation se fixe dans cette spécification.
- ADR-0006@ed7a3e75 — chaque lot porte une confiance calculée ; les questions du jour visent les lots frais, entamés, chers et peu sûrs.
- ADR-0011@82753430 — aucun texte en dur : noms d'aliments par langue, catégories et rayons par clé.
- F-0015@429b70de — le fait du cadrage : aliment séparé du produit, étiquettes de régime et allergènes prévus dès le départ.
- B-0014@eaa46cc8 — la tâche suivante de la phase 0 : le format des cas d'essai du domaine et son vérificateur.
- B-0015@dd4e2827 — la tâche qui écrira les règles du stock, des conversions, des DLC et de la confiance sur ce modèle.
- B-0016@060cfd42 — l'autre tâche prête de la phase 0 : le banc d'essai de l'IA, ses schémas, son corpus et son lanceur.
- B-0026@8ede1bf3 — la tâche qui constituera le référentiel d'aliments, où vivent les catégories.
- B-0029@e3616d7e — la tâche de la phase 1 qui livrera le stockage local du journal et des entités.
- D-0002@b5d9b895 — ta demande qui a approuvé la spécification du produit.
- D-0003@b40f242a — ta demande sur l'architecture et ses décisions.

## Où regarder

- [docs/specs/modele-de-donnees.md](https://github.com/theodubus/JustCook/blob/4d935a1416fa6c240af0f77f2d97117720d2a26d/docs/specs/modele-de-donnees.md) :
  la spécification soumise. Vérifier les tables des entités de la phase 0,
  la table des niveaux, et les sections « Ce que ce modèle laisse de côté »
  et « Questions tranchées par l'approbation ».
- [Le changement depuis le brouillon](https://github.com/theodubus/JustCook/compare/71c879058b7ba0270ef530b250dd1591acf3bc95...4d935a1416fa6c240af0f77f2d97117720d2a26d) :
  les six changements listés plus haut.
- [docs/architecture.md](https://github.com/theodubus/JustCook/blob/4d935a1416fa6c240af0f77f2d97117720d2a26d/docs/architecture.md),
  section « Le modèle de données » : la table des entités et leur phase,
  que les trois écarts changeraient.
- [docs/specification.md](https://github.com/theodubus/JustCook/blob/4d935a1416fa6c240af0f77f2d97117720d2a26d/docs/specification.md),
  phase 1, ligne « Confiance et réconciliation » : la règle qui vise les
  lots chers.

## Options

- **Approuver telle quelle** (`valider`) : effort nul de ton côté ; risque
  faible, le modèle ne porte encore aucune donnée ; réversible jusqu'au
  stockage local de la phase 1 (B-0029), coûteux ensuite.
- **Approuver sans « cher »** (`sans-cher`) : la catégorie ne porte plus
  de marque « chère », et les questions du jour visent les lots frais ou
  entamés et peu sûrs. Il faut alors une ADR qui remplace ADR-0006 sur ce
  point, et un amendement de la spécification du produit, chacun soumis à
  ton approbation. Réversible.
- **Refuser** (`refuser`) : tu dis ce qui doit changer ; la spécification
  se réécrit et revient par une demande nouvelle.

## Conséquences

- Si tu valides : B-0013 se clôt ; la table des entités de l'architecture
  est mise à jour dans le même travail (foyer et membre dès la phase 0,
  réalisation et mesure ajoutées) ; B-0014, le format des cas d'essai,
  devient la suite.
- Si tu choisis `sans-cher` : de même, plus une ADR et un amendement de la
  spécification soumis par une demande, avant de clore B-0013.
- Si tu refuses : B-0013 reste en cours, et je travaille sur B-0016, le
  banc d'essai, en attendant.
- Sans réponse : B-0013 reste en cours ; B-0016 avance, B-0014 et B-0015
  attendent.

## Recommandation

Valider. Vérifié : la spécification couvre chaque critère de B-0013 (chaque
entité de l'architecture a ses champs, leurs types, son UUID et sa date ;
la table des niveaux est chiffrée ; étiquettes de régime et allergènes
sont dans l'aliment et le membre ; aucun champ ne dépend du framework), et
`socle verify --fast` passe. Supposé : les fractions 100 %, 50 % et 15 %,
et la marque « chère » par catégorie, se jugeront à l'usage (mesure O3).

## Réponses possibles

- `valider` — la spécification est approuvée telle quelle, « cher » lu par la catégorie ; B-0013 se clôt et l'architecture suit.
- `sans-cher` — approuvée, mais « cher » quitte la règle des questions du jour ; une ADR et un amendement de la spécification te sont soumis.
- `refuser` — tu dis ce qui doit changer ; la spécification revient par une demande nouvelle.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
