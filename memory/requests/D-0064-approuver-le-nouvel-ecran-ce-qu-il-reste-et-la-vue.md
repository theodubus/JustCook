<!-- socle: couche=demandes zone=publique -->
# D-0064 — Approuver le nouvel écran « Ce qu'il reste » et la vue du stock

> date : 2026-12-23 · origine : T-0025@bf410da3 · lu : B-0036@f62d84c6, D-0023@265a9250, D-0061@e40b8724, D-0062@09ae0598, D-0063@976a2f19

## Décision demandée

Approuver l'écran où tu vois ton stock et dis ce qu'il en reste, corrigé d'après tes cinq
retours, avant que je l'écrive dans l'app ; ou dire ce qui change.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Ton premier essai de l'app : scanner un produit, voir ton stock, le
corriger. La liste où tu ranges tes produits et la lecture du code-barres sont approuvées
et codées. Il reste cet écran à décrire, puis à coder.

**La question.** Le 23 décembre, tu as refusé la première maquette, pas assez intuitive. Tu
voulais un seul bouton au lieu de « fini » et « jeté », et un seul écran : une réponse par
ligne déjà choisie, un seul appui pour valider, et seulement ce qu'il presse de savoir. Tu
as essayé la deuxième, et fait cinq retours, sans dire si tu l'approuvais. La voici
corrigée.

**Tes cinq retours, et ce qui a changé :**

1. **Sous « Il en reste ? »**, la carte en haut du stock dit « Valider les 4 mises à jour
   proposées », au lieu de nommer les produits.
2. **« Encore là » ou « Plus là »** : une coche sur vert pâle, ou une croix sur rouge
   plein, la ligne teintée de rouge et le nom barré.
3. **Les deux parties de l'écran** : « Il en reste ? » est une carte verte, que l'app a
   déjà remplie ; « J'ai aussi utilisé », une liste sans carte, où rien n'est coché.
4. **« Fermé »** voulait bien dire neuf. Il devient « Pas entamé », dans la fiche qu'ouvre
   un produit.
5. **Frigo, placard, congélateur** : un bloc chacun, avec son dessin et sa couleur (bleu,
   jaune, violet).

**Ce que tu verras.**

1. En haut du stock, l'écran d'accueil, une carte « Il en reste ? », une fois par jour, pour
   cinq produits au plus. L'app y met ceux dont elle n'est plus sûre, s'ils périment vite,
   sont entamés ou coûtent cher ; ceux dont la date presse passent d'abord. Si tu l'ignores,
   rien ne change dans ton stock.
2. Elle ouvre un écran avec une ligne par produit : « Encore là » ou « Plus là ». La
   réponse probable est déjà choisie ; tu changes les fausses, puis « Valider ». Si l'app a
   deviné juste, deux appuis suffisent.
3. Dessous, sur le même écran, le reste du stock, sans réponse choisie : un appui sur
   « Entamé » ou « Plus là » pour ce que tu as utilisé. Le bouton « J'ai utilisé », en bas du
   stock, y mène aussi. Un repas de trois produits prend cinq appuis.

**Ce que j'ai choisi, et que tu n'avais pas dit :**

1. **Œufs, yaourts, oignons** ont un nombre au lieu des deux boutons : « reste 4 », déjà
   proposé lui aussi, que « – » et « + » corrigent.
2. **La réponse probable** vient du doute de l'app, qui grandit avec les jours : quand
   elle croit moins d'une fois sur deux que le produit est là, elle propose « Plus là ».
3. **Cinq produits par jour** au lieu des deux questions prévues le 1er novembre, puisqu'un
   seul appui répond à toutes. Toujours aucune notification.
4. **Les produits jetés s'estiment.** Pour ton stock, mangé ou jeté revient au même ; mais
   un but du projet est de voir baisser ce qui se jette. L'app comptera donc comme jeté ce
   qui sort après sa date, lue ou estimée, sans rien te demander. Ce sera approximatif.

Le reste ne change pas : ce qui périme bientôt vient avant le frigo, le placard et le
congélateur ; tout s'annule, d'un appui pendant dix secondes, puis pendant trente jours dans
une liste des derniers changements ; et la durée d'un produit repart du jour où tu le
congèles.

## Éléments cités

- T-0025@bf410da3 — la tâche qui écrit cette spécification, et que ta réponse clôt.
- B-0036@f62d84c6 — le besoin : livrer la vue du stock, la correction et les questions.
- D-0023@265a9250 — ta réponse du 1er novembre : des questions rares, sans notification.
- D-0061@e40b8724 — ta réponse du 23 décembre sur ce qu'on voit d'abord, et un produit sans date connue.
- D-0062@09ae0598 — ta réponse du 23 décembre sur trois façons de dire ce qu'on a utilisé : une recette
  de l'app, un repas fait sans elle, tout le reste.
- D-0063@976a2f19 — la première version, que tu as refusée, et que cette demande remplace.
- J-2026-12-23-T@1a6b7d65 — tes cinq retours du 23 décembre sur la deuxième, mot pour mot.

## Où regarder

- [La maquette](https://claude.ai/artifact/6eBs3WHH6ZGtNxvbp6nGc7), sur ton téléphone,
  au même lien qu'avant. À essayer : la carte « Il en reste ? », changer une réponse,
  « Valider », « Annuler » ; puis toucher « Beurre doux », pour voir « Pas entamé ». Le stock y est
  inventé ; le scan, la correction d'une date et le menu des derniers changements n'y sont
  pas.
- [La spécification](../../docs/specs/vue-du-stock.md), le texte que le code suivra : à
  vérifier, « Un seul écran pour dire ce qu'il reste », et « Les codes visuels », le tableau
  des dessins et des couleurs.

## Options

- **Approuver tel quel** (`valider`) : aucun effort de plus pour toi. Risque : une réponse
  probable fausse, validée sans la lire, retire un produit encore là ; son nom est barré et
  répété au-dessus de « Valider », et tout s'annule. Réversible : l'écran se change sans
  toucher à ton stock.
- **Approuver sauf ce que ton texte change** (`ajuster`) : tu dis quoi, je corrige la
  spécification et la maquette, puis je code sans attendre un second accord. Même risque,
  même réversibilité.
- **Refuser** (`refuser`) : l'écran se redessine, et ton premier essai recule.

## Conséquences

- **Si tu valides** : l'écran se code. Passer de deux à cinq produits par jour, et rien
  d'autre, change aussi des tests que tu avais approuvés : ils vérifient quels produits l'app
  demande. Entre parenthèses, les produits inventés que chacun attend, avant → après ; les
  noms des tests restent. Dans `docs/specs/questions-du-jour.cas.json` : `deux-au-plus`
  (a, b → a, b, c, d), `une-deja-posee` (a → a, b), `deux-deja-posees` et
  `plus-que-le-budget-deja-pose` (aucun → a), `douteux-avant-presse` (douteux, presse →
  douteux, presse, ok), `confiance-la-plus-basse-d-abord` (c, b → c, b, a),
  `a-egalite-l-identifiant` (a, b → a, b, c) ; et la fonction de test
  `l_ordre_d_arrivee_des_lots_ne_compte_pas` (a, b → a, b, c). Un fichier de vingt exemples,
  `docs/specs/sortie-proposee.cas.json`, se retire : quatorze sont recopiés dans
  `reste-affiche.cas.json`, et les six autres décrivaient la première maquette, où l'app
  proposait « fini » ou « presque fini » selon l'aliment.
- **Avec `ajuster`** : de même, une fois tes changements écrits.
- **Si tu refuses** : cet écran ne se code pas ; ton texte dit ce qui ne va pas.
- **Sans réponse** : rien ne se code de cet écran, et le travail déjà fait (la liste où tu
  ranges, le code-barres) attend avec lui, pas encore fusionné.

## Recommandation

Valider, après deux minutes sur la maquette. Vérifié : dans la maquette, répondre à quatre
produits prend deux appuis, et noter trois produits, cinq ; chaque couleur est doublée d'un
dessin ou d'un mot, et chaque texte se lit bien sur son fond. Supposé : que les réponses
probables tombent souvent juste ; ton essai comptera celles que tu corriges.

## Réponses possibles

- `valider` — l'écran se code tel que décrit, et les tests nommés changent.
- `ajuster` — de même, avec les changements que dit ton texte.
- `refuser` — il ne se code pas ; ton texte dit pourquoi.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
