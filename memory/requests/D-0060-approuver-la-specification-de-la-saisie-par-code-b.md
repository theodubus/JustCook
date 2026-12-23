<!-- socle: couche=demandes zone=publique -->
# D-0060 — Approuver la spécification de la saisie par code-barres

> date : 2026-12-23 · origine : T-0024@597272d6 · lu : B-0032@f92d062b, D-0059@8147e3fb

## Décision demandée

Approuver ce que fait l'app quand tu passes un produit devant la caméra, avant que je
l'écrive, ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Ton premier essai de l'app, à ton retour : scanner un produit, voir
ton stock, le corriger. Trois écrans se décrivent avant leur code. Le premier, la liste
où tu ranges tes produits, est approuvé depuis le 23 décembre. Voici le deuxième, la
lecture du code-barres ; restera la vue du stock.

**La question.** Un code-barres n'est qu'un numéro. L'app demande à Open Food Facts, une
base libre de produits, à quoi il correspond, puis doit deviner lequel de nos 241
aliments c'est. Tu as déjà choisi trois choix à toucher quand elle hésite, et un bouton
« Sans code-barres ». Il restait le produit inconnu, que je t'ai expliqué le même jour.

**Ce que je te propose, et que tu n'avais pas encore tranché :**

1. **Produit inconnu d'Open Food Facts** : tu choisis son aliment une fois, l'app
   retient le code. Les scans suivants sont directs.
2. **Sans réseau** : un produit déjà rangé passe normalement. Un nouveau attend dans la
   liste, et se complète seul au retour du réseau.
3. **Aliment absent de notre liste**, comme le cheddar aujourd'hui : tu le crées, son nom
   puis sa catégorie. Il se conserve comme les autres de sa catégorie.
4. **Viande ou fromage pesés au rayon** : leur code change avec le poids. L'app demande
   l'aliment à chaque fois, sans rien retenir.
5. **Fruits et légumes sans code-barres** : « + » compte les pièces ; trois poireaux font
   un seul lot de trois.
6. **Seul le numéro du code-barres sort du téléphone**, et un réglage peut le couper.

**Ce que ça donne sur de vrais produits.** J'ai essayé la règle sur les 100 produits les
plus scannés que la base rend pour la France :

| Ce que fait l'app | Sur 100 |
| --- | --- |
| elle met le bon aliment seule | 69 |
| elle se trompe sans le savoir (un kéfir pris pour du lait) | 3 |
| elle te montre des choix à toucher | 16 |
| elle ne trouve rien et te demande l'aliment | 12 |

Pour que ces erreurs se voient, chaque fiche montre aussi le nom lu sur le produit.

## Éléments cités

- T-0024@597272d6 — la tâche qui écrit cette spécification, et que ta réponse clôt.
- B-0032@f92d062b — le besoin : livrer la saisie par code-barres dans l'app.
- D-0059@8147e3fb — tes deux réponses du 23 décembre, les trois choix et « Sans code-barres ».

## Où regarder

- [La spécification](../../docs/specs/code-barres.md), qui fait foi : à vérifier, le
  tableau des gestes, « Trouver le produit » et « Sans code-barres, et l'aliment absent ».

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus pour toi. Risque : trop de
  questions ou d'erreurs sur tes vraies courses ; ton essai le mesurera. Réversible : la
  règle se change sans toucher à ton stock.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu dis quoi, je corrige la
  spécification. Même risque, même réversibilité.
- **Refuser** (`refuser`) : la saisie se redessine, et ton premier essai recule.

## Conséquences

- **Si tu valides** : la spécification est close, et le code suivra celui de la liste.
- **Avec `ajuster`** : de même, une fois tes changements écrits.
- **Si tu refuses** : rien ne se code ; ton texte dit ce qui ne va pas.
- **Sans réponse** : rien ne se code non plus. La vue du stock avance, avec tes réponses.

## Recommandation

Valider. Vérifié : les chiffres du tableau, que j'ai jugés à la main, et les 29 produits
de nos photos d'essai, sans aucune erreur, mais notre liste a été écrite pour eux.
Supposé : que tes courses ressemblent à ces 100 produits, dont beaucoup sont vendus au
Maroc ; et que la caméra lit vite un code froissé ou courbe. Seul ton essai le dira.

## Réponses possibles

- `valider` — la saisie par code-barres se code telle que décrite.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — elle ne se code pas ; ton texte dit pourquoi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
