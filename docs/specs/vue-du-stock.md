# Spécification : la vue du stock, et dire ce qu'on a utilisé

L'accueil de l'app : ce qu'il y a à la maison, ce qui périme bientôt, et de quoi dire en
quelques appuis ce qu'on a mangé ou jeté. Théo en a donné l'intention :

- d'abord ce qui périme bientôt, puis le frigo, le placard et le congélateur ; les
  paquets d'un même produit sur une ligne ; « pas de date » quand rien ne l'estime
  ([D-0061](../../memory/requests/D-0061-pour-la-vue-du-stock-montrer-d-abord-ce-qui-perime.md)) ;
- trois chemins pour dire ce qu'on a utilisé
  ([D-0062](../../memory/requests/D-0062-dire-ce-qu-on-a-utilise-se-pense-de-facon-plus-com.md)) ;
- des questions rares et utiles, à l'ouverture, jamais par notification
  ([D-0023](../../memory/requests/D-0023-choisir-comment-l-app-sollicite-l-utilisateur.md)).

## L'écran

```text
┌──────────────────────────────────┐
│ Mon stock           Chercher  ⋮  │
│ ┌──────────────────────────────┐ │
│ │ Salade verte : il en reste ? │ │
│ │ [Encore là]  [Fini]  [Jeté]  │ │
│ └──────────────────────────────┘ │
│ À finir bientôt                  │
│ Crème fraîche                    │
│   frigo · entamé · demain        │
│ Yaourt nature                 6  │
│   frigo · environ 2 jours        │
│ Frigo                            │
│ Beurre doux                      │
│   probablement entamé · vers le… │
│ Placard                          │
│ Lait demi-écrémé              ×3 │
│   un entamé · vers le 20 février │
├──────────────────────────────────┤
│    Scanner         J'ai utilisé  │
└──────────────────────────────────┘
```

En bas, ce qui entre et ce qui sort. Quand des produits scannés attendent encore leur
aliment, une ligne le dit en haut et y ramène ([code-barres](code-barres.md), règle 9).
En phase 2, la demande du soir prendra le haut de l'accueil ; le stock restera dessous.

## Les trois chemins

Une seule liste, « J'ai utilisé », reçoit toute sortie : quelques produits, chacun avec
ce qu'il en reste, et un appui pour tout noter. Seul change ce qui la remplit.

| Le repas | Qui remplit la liste | Quand |
| --- | --- | --- |
| Une recette de l'app | l'app, avec ses ingrédients et leurs quantités | phase 2 (B-0047) |
| Fait sans l'app | l'app demande si ce qui périme est encore là ; un seul appui répond, sans passer par la liste | ici ; en phase 2, elle demandera aussi des nouvelles du repas non saisi (B-0048) |
| Tout le reste | l'utilisateur, en touchant des noms, les plus probables d'abord | ici ; puis la voix (B-0033) et le widget (B-0037) |

## Le parcours principal, et ses gestes

| Ce qu'on fait | Gestes |
| --- | --- |
| Voir ce qui périme bientôt | 0 |
| Répondre à une question | 1 |
| Dire ce qu'on a utilisé pour un repas | 2, plus 1 par produit : « J'ai utilisé », chaque nom, « Noter » |
| Changer ce que l'app propose pour l'un d'eux | 1 de plus |
| Dire d'un seul produit, visible à l'écran, qu'il est fini, entamé ou jeté | 2 : sa ligne, sa réponse |
| Corriger une quantité ou un emplacement | 2 |
| Annuler dans les dix secondes | 1 |
| Annuler plus tard | 3 |

Trois produits demandent cinq gestes. « Chercher » ajoute un geste et quelques lettres,
quand le nom n'est pas à l'écran.

## Ce que montre la vue

Les règles 1 à 4 ont leurs cas dans [vue-du-stock.cas.json](vue-du-stock.cas.json) ;
la règle 5, dans [sortie-proposee.cas.json](sortie-proposee.cas.json).

1. **Une ligne** réunit les paquets d'un même aliment, du même produit, au même
   emplacement. Un paquet épuisé disparaît, et la ligne avec le dernier.
2. **Le premier à finir** d'une ligne est l'entamé, sinon celui dont la date vient le
   plus tôt, sinon le plus ancien. C'est de lui que parlent les gestes. La ligne, elle,
   montre la date la plus proche de ses paquets.
3. **« À finir bientôt »** prend toute ligne dont cette date presse, puis celles dont elle
   est passée ([règle de la péremption](dlc.md)), chacune par date. La ligne y dit son
   emplacement, et ne se répète pas dessous.
4. **Le frigo, le placard, le congélateur**, ensuite, par ordre alphabétique ; à nom égal,
   la date la plus proche d'abord, et la marque se montre. Un titre se touche pour
   replier sa partie ; une partie vide ne se montre pas.
5. **Ce qu'il en reste** :
   - un nombre, pour ce qui se compte : un aliment en pièces, ou un paquet de portions
     (« 4 x 125 g », quatre yaourts), jusqu'à douze par paquet ; une pièce entamée compte
     pour une ;
   - sinon un état : fermé, que son contenu suffit à dire (« 500 g ») ; entamé ; presque
     fini, quand il reste moins d'un tiers (32,5 %) de ce qui a été rangé.
6. **Le doute** se dit devant ce qu'il en reste : « probablement entamé » quand le lot est
   probable, « peut-être 3 » quand il est incertain
   ([règle de la confiance](confiance.md)).
7. **La date** se dit en jours jusqu'à une semaine, puis par le jour, et une estimation à
   plus de trois mois, par le mois :

   | La date | Ce que dit la ligne |
   | --- | --- |
   | lue | « demain », « dans 5 jours », « 20 janvier » |
   | estimée | « environ 5 jours », « vers le 20 janvier », « vers mars 2027 » |
   | estimée, atteinte sans être douteuse | « à finir » |
   | douteuse | « date passée » |
   | inconnue, comme pour 129 aliments sur 241 au congélateur | « pas de date » : le produit n'alerte jamais, et la fiche permet d'en mettre une |

## Les questions du jour

La [règle des questions](confiance.md) choisit déjà les produits : frais, entamés ou
chers, et peu sûrs ; deux par jour au plus, et trois jours avant de redemander. Au
congélateur, un paquet perd sa confiance à la vitesse des surgelés, quel que soit son
aliment : un poulet congelé ne se demande pas tous les trois jours.

8. Elles se posent une à la fois, en haut de la vue, sans rien bloquer. La question porte
   sur le premier à finir d'une ligne, et la remplace : elle ne se répète pas dessous.
9. « Encore là » confirme les paquets de la ligne. « Fini » et « Jeté » sortent toutes les
   pièces de ce qui se compte, sinon le premier à finir, que la question nomme quand il y
   en a plusieurs (« Lait, le paquet entamé : il en reste ? »). Toucher le nom ouvre la
   fiche, pour en dire plus.
10. La seconde ne vient qu'après la réponse à la première. Une question compte dès qu'elle
    s'affiche ; sans réponse, elle reste jusqu'au lendemain, même si l'app se rouvre. Si
    son produit change autrement, elle s'efface.

## « J'ai utilisé »

```text
┌──────────────────────────────────┐
│ J'ai utilisé            Chercher │
│ Beurre doux                      │
│ [Entamé] Presque fini Fini  Jeté │
│ Œufs           –  2  +     Jeté  │
├──────────────────────────────────┤
│ (Crème fraîche) (Yaourt nature)  │
│ (Lait) (Oignon) (Pâtes) (Riz)    │
│ (Emmental) (Tomates pelées) …    │
├──────────────────────────────────┤
│        Noter 2 produits          │
└──────────────────────────────────┘
```

Toucher un nom le fait monter dans la liste, avec la réponse la plus probable, qu'un
appui corrige. Le toucher dans la liste l'en retire.

11. **L'ordre des noms** : ce qui presse et ce qui est douteux, dans l'ordre de la vue ;
    puis les plus utilisés, par le nombre de jours où l'aliment est sorti depuis soixante
    jours ; à égalité, l'entamé, puis l'ordre alphabétique. Les cas sont dans
    [ordre-des-sorties.cas.json](ordre-des-sorties.cas.json).
12. **La réponse proposée** ([ses cas](sortie-proposee.cas.json)) :
    - pour ce qui se compte, un de moins ;
    - pour un paquet entamé, « presque fini » ; presque fini, « fini » ;
    - pour un paquet fermé, ce que l'utilisateur en a fait la dernière fois. La première
      fois, « fini » pour une viande, une volaille, un poisson, un plat frais ou une
      conserve, qui se mangent en une fois, et « entamé » pour le reste.
13. Quand la ligne a plusieurs paquets, « Fini » et « Jeté » montrent « – 1 paquet + ».
    Des pièces retirées en plus de celles du premier paquet sortent du suivant.
14. Quitter sans noter garde la liste jusqu'à la fermeture de l'app.

## La fiche, et corriger

Toucher une ligne l'ouvre en fiche, sur place, comme dans
l'[écran de validation](ecran-de-validation.md). Chaque correction s'écrit aussitôt ; des
appuis répétés sur « – » n'en font qu'une.

- **Ce qu'il en reste** : les mêmes réponses que dans la liste, plus « Fermé », ou, pour ce
  qui se compte, « – », et « Fini » et « Jeté » pour tout. Toucher la quantité, quand elle
  est connue, ouvre le clavier des chiffres, dans son unité.
- **L'emplacement**, et **la date**, par les trois défileurs, avec « Revenir à
  l'estimation ». Avec plusieurs paquets, chacun a sa ligne dans la fiche.
- **Ce n'est pas le bon aliment** : des paquets neufs remplacent ceux de la ligne, dont
  l'ajout s'annule. Ils gardent leur emplacement, leurs dates et ce qu'il en reste,
  converti dans l'unité du nouvel aliment, sinon par leur état. Le produit retient le
  nouvel aliment pour le prochain scan.
- **Je ne l'ai pas** : l'ajout s'annule, et le paquet disparaît sans compter ni comme
  mangé, ni comme jeté.
- **Ce qui s'est passé** : ses mouvements, du dernier au premier, qui expliquent ce que la
  ligne affiche ; chacun s'annule.

L'unité d'un aliment ou d'un produit ne se change nulle part : les paquets déjà rangés ne
se compteraient plus
([ADR-0028](../../memory/decisions/ADR-0028-un-aliment-livre-garde-sur-l-appareil-sa-dimension.md)).
Choisir un autre aliment le permet sans rien bloquer.

**Annuler.** Toute saisie affiche dix secondes « 3 produits notés · Annuler ». Ensuite,
« Derniers changements », dans le menu ⋮, liste les mouvements des trente derniers jours,
ceux des produits finis compris, et chacun s'y annule. Annuler rend le stock, l'ouverture
et la confiance d'avant. Une annulation ne s'annule pas : on note de nouveau. Un
emplacement ou une date se corrige dans la fiche.

## Mettre au congélateur, ou en sortir

Congeler une viande la veille de sa date est le geste qui évite de la jeter. Sa date ne
vaut alors plus rien, et celle estimée depuis l'achat serait fausse.

15. **Entrer au congélateur ou en sortir** fait repartir la durée de ce jour-là, à
    l'emplacement nouveau. La date lue s'efface ; l'ouverture, s'il était entamé, compte
    aussi de ce jour.
16. **Passer du frigo au placard**, ou l'inverse, garde la date lue et le jour d'achat.
17. **Le jour de l'achat**, changer d'emplacement corrige une erreur : rien ne s'efface.

Leurs cas sont dans [deplacement.cas.json](deplacement.cas.json).

## Ce qui s'écrit

| Ce qu'on dit | Ce qui s'écrit, sur le premier à finir |
| --- | --- |
| Entamé, presque fini | un ajustement : le niveau, ou, pour un lot précis, 50 % ou 15 % de ce qui a été rangé ; le jour de l'ouverture, s'il était fermé |
| L'état qu'il a déjà, « Encore là » | une confirmation |
| Fini | une consommation de tout ce qui reste |
| Jeté | une perte de tout ce qui reste, ou des pièces dites |
| Des pièces ou des portions | une consommation de cette quantité ; elle n'ouvre rien |
| Fermé | un ajustement à ce qui a été rangé ; l'ouverture s'efface |
| Une quantité tapée | un ajustement |

- La source est `saisie`, ou `reconciliation` pour la réponse à une question ; le paquet
  est confirmé à cette heure. Ce qu'un « Noter » écrit s'écrit ensemble, ou pas du tout.
- **Le lot gagne deux champs** au [modèle de données](modele-de-donnees.md) :
  `garde_depuis` ?, le jour de la règle 15, qui remplace alors le jour d'achat dans la
  règle de la péremption, et `question_le` ?, le jour de sa dernière question.
- **Les portions** se lisent au début du même texte que le contenu
  ([ses cas](portions-lues.cas.json)), et se gardent dans `unites_par_paquet`, que le
  produit a déjà.

## Critères d'acceptation

- Noter un repas de trois produits prend cinq gestes et moins de dix secondes, mesurés
  sur un téléphone et notés ici.
- Les règles qui ont des cas les passent ; les autres ont chacune un test.
- Jamais plus de deux questions par jour, même en rouvrant l'app ; aucune notification.
- Tout mouvement s'annule, tout de suite et depuis « Derniers changements », et le stock
  se recalcule depuis le journal ; toute autre saisie se corrige dans la fiche.
- Un produit au congélateur sans durée connue dit « pas de date », et n'alerte jamais.
- Aucune correction ne rend un stock incalculable.
- Tout se fait sans glisser le doigt, et se lit à voix haute par le lecteur d'écran.
- Au premier essai, la part des réponses proposées que Théo corrige est notée ici.

## Ce que cette spécification laisse de côté

- La correction à la voix, que la règle R1 demande, avec la voix (B-0033).
- Dater une sortie d'hier : le rattrapage du repas s'en charge (B-0048).
- Renommer un aliment qu'on a créé, ou en changer la catégorie.
- Le contrôle mensuel de l'inventaire, et le chronomètre des saisies (B-0038).
