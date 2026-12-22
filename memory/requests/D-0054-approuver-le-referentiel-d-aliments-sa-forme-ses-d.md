<!-- socle: couche=demandes zone=publique -->
# D-0054 — Approuver le référentiel d'aliments : sa forme, ses durées et ses catégories

> date : 2026-12-22 · origine : T-0016@20865390 · lu : B-0026@12c4056e, T-0018@6a173091, ADR-0022@83c162ba, ADR-0024@b81fad84, ADR-0025@5375849b

## Décision demandée

Approuver les 241 aliments que l'app connaîtra dès l'installation, avec leurs
durées de conservation et leurs catégories, ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Avant ton premier essai de l'app, il lui faut la liste des
aliments courants : leur nom, combien de temps ils se gardent, combien pèse une
pièce. Le 22 décembre, le projet a choisi deux sources américaines libres de
droits, et tu as envoyé le fichier de la première, FoodKeeper. Les données sont
écrites et contrôlées ; reste à les charger dans l'app.

**La question.** Ces durées décideront de ce que l'app dit « à manger vite » ou
« douteux ». C'est un sujet de sécurité alimentaire, et les sources sont
américaines : je ne les mets pas dans l'app sans que tu les aies vues.

**D'où viennent les chiffres.** Presque toutes les durées sont celles de
FoodKeeper, recalculées par un programme et non recopiées. Pour 28 aliments, la
source renvoie à l'emballage, ne chiffre pas, ou vise un autre produit que le
nôtre (œufs, lait UHT, baguette, fruits à mûrir) : j'ai écrit une durée, avec sa
raison. Quand une ligne proche existe dans la source, je ne la dépasse pas, sauf
pour les fruits à mûrir : j'y ajoute deux ou trois jours, le temps de mûrir.

**Ce que tu verras de prudent.** L'app dit qu'un aliment presse deux jours avant
sa plus courte durée : un yaourt dès le cinquième jour, une viande hachée dès
l'achat. La date photographiée sur l'emballage passera toujours avant ces
estimations.

**Les catégories.** Elles règlent les petites questions de l'app (« il reste de
la salade ? »). J'ajoute deux cas à la règle que tu as approuvée : la
charcuterie, dont l'app doute après 7 jours, et les légumes de garde (pommes de
terre, oignons), après 30, pour ne pas t'en parler chaque semaine.

**Un test remplacé.** La règle des fruits à mûrir a changé pendant la relecture :
au placard, le programme leur donnait la durée du frigo, ce que la source ne dit
pas. Le test de l'ancienne règle, écrit le même jour,
`test_durees_un_fruit_a_murir_prend_au_placard_sa_duree_du_frigo`, est remplacé
par un test de la nouvelle. Supprimer un test demande ton accord.

**Le chocolat.** Tu voulais séparer celui qu'on cuisine de celui qu'on croque :
ce sont deux aliments. La photo de la tablette Lindt, annotée « chocolat noir »
dans les photos de test, deviendrait « chocolat à croquer ».

## Éléments cités

- T-0016@20865390 — la tâche qui écrit ces données, et que cette demande clôt.
- B-0026@12c4056e — le besoin : un référentiel d'aliments de départ, dont la source est ouverte.
- T-0018@6a173091 — la tâche qui corrige l'annotation du chocolat.
- ADR-0022@83c162ba — la décision qui fait du chocolat deux aliments.
- ADR-0024@b81fad84 — la décision qui choisit FoodKeeper pour les durées et FoodData Central pour les poids.
- ADR-0025@5375849b — la décision qui range un aliment par ligne et recalcule chaque chiffre.

## Où regarder

- [La page de relecture](https://claude.ai/artifact/AM8RWWsUrE163fe441kTce) :
  lisible sur téléphone. À vérifier : les durées écrites par le projet, tout en
  haut, puis les aliments que tu achètes, par la recherche.
- [La spécification](../../docs/specs/referentiel.md) :
  la forme des données et ses quatorze règles. À vérifier : les règles 11 à 14,
  sur les allergènes, les régimes, le doute et ce qui est cher.

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus. Risque : une durée
  trop prudente agace. Réversible : une durée se change en une ligne.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu nommes les
  aliments ou les durées à revoir. Même risque, même réversibilité.
- **Refuser** (`refuser`) : les données ne vont pas dans l'app ; ton texte dit
  pourquoi.

## Conséquences

- **Si tu valides** : je charge les aliments dans l'app et je corrige
  l'annotation du chocolat.
- **Avec `ajuster`** : de même, une fois tes changements faits.
- **Si tu refuses** : l'app reste sans aliments, et ton premier essai attend.
- **Sans réponse** : de même. Le chargement s'écrit après ton accord.

## Recommandation

Valider, après avoir lu les durées du projet. Vérifié : chaque autre chiffre se
recalcule depuis sa source, et tous les aliments des photos de test y sont ; un
relecteur indépendant a trouvé cinq défauts, corrigés. Supposé : que ces durées
américaines conviennent à une cuisine française ; ton usage le dira.

## Réponses possibles

- `valider` — les données entrent dans l'app telles quelles, la photo du Lindt devient « chocolat à croquer », et le test de l'ancienne règle des fruits disparaît.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — les données n'entrent pas dans l'app.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
