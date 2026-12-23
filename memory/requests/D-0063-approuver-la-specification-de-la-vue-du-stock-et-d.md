<!-- socle: couche=demandes zone=publique -->
# D-0063 — Approuver la spécification de la vue du stock et de « J'ai utilisé »

> date : 2026-12-23 · origine : T-0025@bf410da3 · lu : B-0036@f62d84c6, D-0061@e40b8724, D-0062@09ae0598, D-0023@265a9250

## Décision demandée

Approuver l'écran où tu vois ton stock et dis ce que tu as mangé ou jeté, avant que je
l'écrive dans l'app, ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Ton premier essai de l'app, à ton retour : scanner un produit, voir
ton stock, le corriger. Trois écrans se décrivent avant leur code. La liste où tu ranges
tes produits et la lecture du code-barres sont approuvées depuis le 23 décembre. Voici
le dernier.

**La question.** Le 23 décembre, tu as choisi de voir d'abord ce qui périme, puis le
frigo, le placard et le congélateur. Pour dire ce qu'on a utilisé, tu voulais plus
complet que toucher un produit puis « Fini » : j'ai donc imaginé tes trois chemins.

**Tes trois chemins, une seule liste : « J'ai utilisé ».**

1. **Une recette de l'app** la remplira toute seule, avec ses quantités. C'est pour la
   phase 2, quand l'app proposera des repas.
2. **Un repas fait sans l'app** : en haut du stock, une question sur ce qui a pu être
   fini, « Salade verte : il en reste ? ». Un appui répond : « Encore là », « Fini » ou
   « Jeté ». Deux par jour au plus, une à la fois.
3. **Tout le reste** : tu ouvres « J'ai utilisé », tu touches les noms, tu notes. Ce qui
   périme et ce que tu utilises le plus passent devant. Trois produits, cinq appuis.

**Ce que j'ai choisi, et que tu n'avais pas dit :**

1. **L'app propose la réponse** de chaque produit : une viande, un poisson ou une
   conserve est « fini », le reste « entamé ». Un appui corrige, et elle retient ce que
   tu as fait pour la fois suivante.
2. **Œufs, oignons, yaourts en pots** se comptent : un de moins par défaut. Le reste se
   dit « entamé » ou « presque fini », jamais en grammes, sauf si tu les tapes.
3. **Congeler fait repartir la durée** du jour où tu congèles, et efface la date lue sur
   l'emballage. En sortir aussi : une viande décongelée se garde un ou deux jours.
4. **Tout s'annule** : dix secondes sur place, puis trente jours dans « Derniers
   changements ».
5. **Le stock est l'accueil de l'app**, jusqu'à ce que la phase 2 y ajoute les repas.

## Éléments cités

- T-0025@bf410da3 — la tâche qui écrit cette spécification, et que ta réponse clôt.
- B-0036@f62d84c6 — le besoin : livrer la vue du stock, la correction et les questions.
- D-0061@e40b8724 — ta réponse du 23 décembre sur ce qu'on voit d'abord, et « pas de date ».
- D-0062@09ae0598 — ta réponse du 23 décembre sur les trois chemins.
- D-0023@265a9250 — ta réponse du 1er novembre : des questions rares, sans notification.

## Où regarder

- [La maquette](https://claude.ai/artifact/EtC9MoRMgo2PWFC4Pe1MY2), sur ton téléphone :
  « Quoi essayer », en haut, donne cinq gestes à faire. Le stock y est inventé.
- [La spécification](../../docs/specs/vue-du-stock.md), qui fait foi : à vérifier, « Les
  trois chemins » et « J'ai utilisé ».

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus pour toi. Risque : noter reste
  une corvée à l'usage ; ton essai le dira. Réversible : l'écran se change sans toucher à
  ton stock.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu dis quoi, je corrige la
  spécification. Même risque, même réversibilité.
- **Refuser** (`refuser`) : l'écran se redessine, et ton premier essai recule.

## Conséquences

- **Si tu valides** : les trois écrans sont décrits, et leur code commence, la liste des
  produits à ranger d'abord.
- **Avec `ajuster`** : de même, une fois tes changements écrits.
- **Si tu refuses** : cet écran ne se code pas ; ton texte dit ce qui ne va pas.
- **Sans réponse** : le code des deux premiers écrans avance quand même.

## Recommandation

Valider, après deux minutes sur la maquette. Vérifié : dans la maquette, un repas de trois
produits prend cinq appuis. Supposé : que tu y penseras après un repas, et que les
réponses proposées tombent juste ; ton essai mesurera combien tu en corriges.

## Réponses possibles

- `valider` — la vue du stock se code telle que décrite.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — elle ne se code pas ; ton texte dit pourquoi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
