<!-- socle: couche=demandes zone=publique -->
# D-0058 — Approuver la spécification de l'écran de validation

> date : 2026-12-23 · origine : T-0023@f1ae5d7a · lu : B-0031@af714e21, D-0057@a067431e

## Décision demandée

Approuver l'écran où tu ranges tes produits après les avoir scannés, avant que je
l'écrive dans l'app, ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Ton premier essai de l'app, à ton retour : scanner un produit, voir
ton stock, le corriger. Les règles de calcul et la base de l'app sont faites. Il
reste trois écrans, chacun décrit et approuvé avant son code. Voici le premier ;
suivront la lecture du code-barres, puis la vue du stock.

**La question.** Le 23 décembre, tu as choisi de valider une seule fois, à la fin ; de
corriger d'un appui le nombre, l'emplacement et la date ; et de changer la date en
faisant glisser les jours. J'en ai tiré l'écran complet et une maquette à essayer.

**Le parcours.** Deux appuis pour des courses entières : « Scanner », puis
« Ranger ». Entre les deux, tu passes les produits devant la caméra.

**Ce que j'ai choisi, et que tu n'avais pas dit :**

1. **La règle des jours** avance d'un jour par cran ; à plus de trois mois, d'un mois
   par cran, car un paquet de pâtes n'indique souvent que le mois.
2. **Une date que tu changes fait foi**, comme si tu l'avais lue sur l'emballage :
   l'app doutera du produit dès le lendemain.
3. **Où ranger** : là où tu as mis cet aliment la dernière fois. La première fois, le
   placard s'il s'y garde, sinon le frigo ; un fruit ou un légume frais va au frigo
   s'il s'y garde mieux. Les œufs et le lait longue conservation iront donc d'abord au
   placard, jusqu'à ta première correction.
4. **Le même produit scanné deux fois** compte pour deux.
5. **Chaque paquet est suivi à part** : tu ouvres et finis tes trois bouteilles
   d'huile une à une. Le stock les affichera ensemble.
6. **Quitter sans ranger ne perd rien**, et « Annuler » reste dix secondes après avoir
   rangé.

## Éléments cités

- T-0023@f1ae5d7a — la tâche qui écrit cette spécification, et que ta réponse clôt.
- B-0031@af714e21 — le besoin : livrer cet écran ; il parlait d'une écriture par ligne, ce serait une par paquet.
- D-0057@a067431e — tes trois réponses du 23 décembre sur ce que tu veux voir et toucher.

## Où regarder

- [La maquette](https://claude.ai/artifact/BHkt7dudLaBoxxujDXts9J), sur ton téléphone :
  fais glisser les jours, change d'emplacement, range, annule. La recherche d'aliment,
  le clavier du contenu et le calendrier n'y sont pas.
- [La spécification](../../docs/specs/ecran-de-validation.md), qui fait foi : à
  vérifier, « Ce que l'app propose » et « Ce que « Ranger » écrit ».

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus pour toi. Risque : un
  détail gêne à l'usage ; ton essai le dira. Réversible, sauf le suivi par paquet,
  plus coûteux à changer une fois ton stock saisi.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu dis quoi, je corrige la
  spécification. Même risque, même réversibilité.
- **Refuser** (`refuser`) : l'écran se redessine, et ton premier essai recule.

## Conséquences

- **Si tu valides** : la spécification est close, et le code de l'écran la suivra.
- **Avec `ajuster`** : de même, une fois tes changements écrits.
- **Si tu refuses** : rien ne se code ; ton texte dit ce qui ne va pas.
- **Sans réponse** : rien ne se code non plus. Les deux autres
  spécifications avancent, avec tes réponses.

## Recommandation

Valider, après deux minutes sur la maquette. Vérifié : la règle « où ranger », essayée
sur les 241 aliments de l'app, met les viandes, les fromages et les yaourts au
frigo, les surgelés au congélateur, et l'épicerie au placard, sauf les anchois et le
pesto ; le glissement marche dans un navigateur de la taille de ton téléphone. Supposé : que glisser reste facile d'une
main, un produit dans l'autre ; seul ton essai le dira.

## Réponses possibles

- `valider` — l'écran se code tel que décrit.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — l'écran ne se code pas ; ton texte dit pourquoi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
