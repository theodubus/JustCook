<!-- socle: couche=demandes zone=publique -->
# D-0064 — Approuver le nouvel écran « Ce qu'il reste » et la vue du stock

> date : 2026-12-23 · origine : T-0025@bf410da3 · lu : B-0036@f62d84c6, D-0023@265a9250, D-0061@e40b8724, D-0062@09ae0598, D-0063@976a2f19

## Décision demandée

Approuver l'écran où tu vois ton stock et dis ce qu'il en reste, redessiné d'après tes
remarques, avant que je l'écrive dans l'app ; ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Ton premier essai de l'app : scanner un produit, voir ton stock, le
corriger. La liste où tu ranges tes produits et la lecture du code-barres sont approuvées
et codées. Il reste cet écran à décrire, puis à coder.

**La question.** Le 23 décembre, tu as refusé la première maquette, pas assez intuitive :
un seul bouton au lieu de « fini » et « jeté » ; un seul écran, une réponse par ligne déjà
choisie, un seul appui pour valider, et seulement ce qui presse. Voici la nouvelle.

**Ce que tu verras.**

1. En haut du stock, une carte « Il en reste ? » nomme cinq produits au plus, une fois par
   jour : ceux qui pressent et dont l'app doute.
2. Elle ouvre un écran avec une ligne par produit : « Encore là » ou « Plus là ». La
   réponse probable est déjà choisie ; tu changes les fausses, puis « Valider ». Si l'app a
   deviné juste, deux appuis suffisent.
3. Dessous, sur le même écran, le reste du stock, sans réponse choisie : un appui sur
   « Entamé » ou « Plus là » pour ce que tu as utilisé. Le bouton « J'ai utilisé » y mène
   aussi. Un repas de trois produits prend cinq appuis.

**Ce que j'ai choisi, et que tu n'avais pas dit :**

1. **Œufs, yaourts, oignons** attendent un nombre, « reste 4 », au lieu des deux boutons.
2. **La réponse probable** vient du doute de l'app, qui grandit avec les jours : quand
   elle croit moins d'une fois sur deux que le produit est là, elle propose « Plus là ».
3. **Cinq produits par jour** au lieu des deux questions prévues le 1er novembre, puisqu'un
   seul appui répond à toutes. Toujours aucune notification.
4. **Les produits jetés s'estiment.** Pour ton stock, mangé ou jeté revient au même ; mais
   un but du projet est de voir baisser ce qui se jette. L'app comptera donc comme jeté ce
   qui sort après sa date, sans rien te demander. Ce sera approximatif.

Le reste ne change pas : ce qui périme en haut, tout s'annule, et la durée d'un produit
repart du jour où tu le congèles.

## Éléments cités

- T-0025@bf410da3 — la tâche qui écrit cette spécification, et que ta réponse clôt.
- B-0036@f62d84c6 — le besoin : livrer la vue du stock, la correction et les questions.
- D-0023@265a9250 — ta réponse du 1er novembre : des questions rares, sans notification.
- D-0061@e40b8724 — ta réponse du 23 décembre sur ce qu'on voit d'abord, et « pas de date ».
- D-0062@09ae0598 — ta réponse du 23 décembre sur les trois façons de dire ce qu'on a utilisé.
- D-0063@976a2f19 — la première version, que tu as refusée, et que cette demande remplace.

## Où regarder

- [La maquette](https://claude.ai/artifact/6eBs3WHH6ZGtNxvbp6nGc7), sur ton téléphone. À
  essayer : la carte « Il en reste ? », changer une réponse, « Valider », « Annuler » ; puis
  « J'ai utilisé ». Le stock y est inventé ; le scan, la date et le menu n'y sont pas.
- [La spécification](../../docs/specs/vue-du-stock.md), qui fait foi : à vérifier, « Un seul
  écran pour dire ce qu'il reste ».

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus pour toi. Risque : une réponse
  probable fausse, validée sans la lire, retire un produit encore là ; son nom est barré et
  répété au-dessus de « Valider », et tout s'annule. Réversible : l'écran se change sans
  toucher à ton stock.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu dis quoi, je corrige la
  spécification. Même risque, même réversibilité.
- **Refuser** (`refuser`) : l'écran se redessine, et ton premier essai recule.

## Conséquences

- **Si tu valides** : l'écran se code. Le passage de deux à cinq change aussi des tests
  déjà approuvés, qui attendront plus de réponses : dans
  `docs/specs/questions-du-jour.cas.json`, `deux-au-plus` (a, b → a, b, c, d),
  `une-deja-posee` (a → a, b), `deux-deja-posees` et `plus-que-le-budget-deja-pose`
  (rien → a), `douteux-avant-presse` (douteux, presse → douteux, presse, ok),
  `confiance-la-plus-basse-d-abord` (c, b → c, b, a), `a-egalite-l-identifiant`
  (a, b → a, b, c) ; et la fonction de test `l_ordre_d_arrivee_des_lots_ne_compte_pas`
  (a, b → a, b, c). Et `docs/specs/sortie-proposee.cas.json`, écrit pour la première
  version, se retire : quatorze de ses vingt cas restent dans `reste-affiche.cas.json`, et
  les six autres disaient une réponse proposée qui n'existe plus.
- **Avec `ajuster`** : de même, une fois tes changements écrits.
- **Si tu refuses** : cet écran ne se code pas ; ton texte dit ce qui ne va pas.
- **Sans réponse** : la lecture du code-barres se finit quand même, puis j'attends.

## Recommandation

Valider, après deux minutes sur la maquette. Vérifié : dans la maquette, répondre à quatre
produits prend deux appuis, et noter trois produits, cinq. Supposé : que les réponses
probables tombent souvent juste ; ton essai comptera celles que tu corriges.

## Réponses possibles

- `valider` — l'écran se code tel que décrit, et les tests nommés changent.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — il ne se code pas ; ton texte dit pourquoi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
