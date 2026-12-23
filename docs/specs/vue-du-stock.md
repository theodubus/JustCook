# Spécification : la vue du stock, et dire ce qu'on a utilisé

L'accueil de l'app : ce qu'il y a à la maison, ce qui périme bientôt, et de quoi dire en
quelques appuis ce qu'il en reste. Théo en a donné l'intention :

- d'abord ce qui périme bientôt, puis le frigo, le placard et le congélateur ; les
  paquets d'un même produit sur une ligne ; « pas de date » quand rien ne l'estime
  ([D-0061](../../memory/requests/D-0061-pour-la-vue-du-stock-montrer-d-abord-ce-qui-perime.md)) ;
- trois chemins pour dire ce qu'on a utilisé
  ([D-0062](../../memory/requests/D-0062-dire-ce-qu-on-a-utilise-se-pense-de-facon-plus-com.md)) ;
- un seul bouton pour ce qui n'est plus là, mangé ou jeté ; ce que l'app demande, sur un
  seul écran, une réponse par ligne déjà choisie, un seul appui pour tout valider, et
  seulement ce qui presse le plus
  ([D-0063](../../memory/requests/D-0063-approuver-la-specification-de-la-vue-du-stock-et-d.md)) ;
- un code visuel marqué entre « Encore là » et « Plus là », entre ce que l'app propose et
  ce qu'on ajoute, et entre le frigo, le placard et le congélateur
  ([ses retours sur la maquette](../../memory/journal/2026-12-2.md), J-2026-12-23-T) ;
- des questions rares et utiles, à l'ouverture, jamais par notification
  ([D-0023](../../memory/requests/D-0023-choisir-comment-l-app-sollicite-l-utilisateur.md)).

## L'accueil

```text
┌──────────────────────────────────┐
│ Mon stock           Chercher  ⋮  │
│ ┌──────────────────────────────┐ │
│ │ Il en reste ?              › │ │
│ │ Valider les 4 mises à jour…  │ │
│ └──────────────────────────────┘ │
│ ◷ À finir bientôt                │
│ Crème fraîche                    │
│   frigo · probablement entamé ·… │
│ Yaourt nature                 6  │
│   frigo · dans 2 jours           │
│ ▯ Frigo                          │
│ Beurre doux                      │
│   entamé · vers le 14 janvier    │
│ ▥ Placard                        │
│ Lait demi-écrémé              ×3 │
│   un entamé · vers le 20 février │
├──────────────────────────────────┤
│    Scanner         J'ai utilisé  │
└──────────────────────────────────┘
```

En bas, ce qui entre et ce qui sort. Quand des produits scannés attendent encore leur
aliment, une ligne le dit en haut et y ramène ([code-barres](code-barres.md), règle 9).
En phase 2, la demande du soir prendra le haut de l'accueil ; le stock restera dessous.

## Un seul écran pour dire ce qu'il reste

« Il en reste ? » et « J'ai utilisé » ouvrent le même écran : une ligne par produit, sa
réponse à droite, et un appui pour tout valider. Il a deux parties, qui ne se confondent
pas : une carte verte, que l'app a déjà remplie, puis une liste nue, à remplir soi-même.

```text
┌────────────────────────────────────────────┐
│ ‹ Ce qu'il reste                           │
│ ┌────────────────────────────────────────┐ │
│ │ Il en reste ?                          │ │
│ │ L'app a déjà répondu : corrige         │ │
│ │ ce qui est faux.                       │ │
│ ├────────────────────────────────────────┤ │
│ │ Salade verte    ✓ Encore là [✕ Plus là]│ │
│ │   achetée il y a 6 jours               │ │
│ │ Crème fraîche  [✓ Encore là] ✕ Plus là │ │
│ │   ouverte il y a 4 jours               │ │
│ │ Yaourt nature            –  reste 4  + │ │
│ │   6 il y a 4 jours                     │ │
│ └────────────────────────────────────────┘ │
│ J'ai aussi utilisé                         │
│ Rien n'est coché : touche ce qui a servi.  │
│ ( Chercher un produit                    ) │
│ Beurre doux            ◒ Entamé  ✕ Plus là │
│ Œufs                          –   8   +    │
│ …                                          │
├────────────────────────────────────────────┤
│ ✕ Sort du stock : salade verte             │
│         Valider les 3 mises à jour         │
└────────────────────────────────────────────┘
```

Les trois chemins y mènent ; seul change ce qui remplit les réponses.

| Le repas | Qui remplit | Quand |
| --- | --- | --- |
| Une recette de l'app | l'app, avec ses ingrédients et leurs quantités | phase 2 (B-0047) |
| Fait sans l'app | l'app demande « Il en reste ? » de ce qui presse, la réponse probable déjà choisie | ici ; en phase 2, elle demandera aussi des nouvelles du repas non saisi (B-0048) |
| Tout le reste | l'utilisateur, d'un appui par produit, les plus probables d'abord | ici ; puis la voix (B-0033) et le widget (B-0037) |

## Le parcours principal, et ses gestes

| Ce qu'on fait | Gestes |
| --- | --- |
| Voir ce qui périme bientôt | 0 |
| Répondre à tout ce que l'app demande, quand elle a deviné juste | 2 : « Il en reste ? », « Valider » |
| Changer une réponse | 1 de plus |
| Dire ce qu'on a utilisé pour un repas | 2, plus 1 par produit : « J'ai utilisé », chaque réponse, « Valider » |
| Dire d'un seul produit, visible à l'écran, qu'il n'est plus là | 2 : sa ligne, « Plus là » |
| Corriger une quantité ou un emplacement | 2 |
| Annuler dans les dix secondes | 1 |
| Annuler plus tard | 3 |

Un repas de trois produits demande cinq gestes. Un produit qui n'est pas à l'écran en
demande un de plus : faire défiler, ou chercher en quelques lettres.

## Les codes visuels

Ce qui se distingue d'un coup d'œil porte toujours le même dessin et la même couleur. La
couleur ne porte jamais seule le sens : un dessin et un mot la doublent, pour qui
distingue mal les couleurs.

| Ce qu'on distingue | Son dessin | Sa couleur |
| --- | --- | --- |
| « Encore là », choisi | une coche | vert pâle, cerné de vert |
| « Plus là », choisi | une croix, le nom barré | rouge plein, la ligne teintée de rouge |
| Un nombre qui reste, ou zéro | « reste 4 », ou « plus là » et le nom barré | les mêmes verts, ou le même rouge |
| Pas entamé, entamé, presque fini | un rond plein, à moitié plein, presque vide | vert pâle une fois choisi |
| Une réponse pas choisie | son dessin | aucune, sur gris clair |
| Ce que l'app a rempli | une carte, comme celle de l'accueil qui y mène | en-tête vert plein |
| Ce qu'on remplit soi-même | une liste, sans carte | aucune |
| À finir bientôt | une horloge | orangé |
| Frigo, placard, congélateur | un frigo, une armoire, un flocon | bleu, jaune, violet |

Sur l'accueil, « À finir bientôt » et chaque emplacement forment un bloc, au bandeau de
sa couleur. Le dessin et la couleur d'un emplacement reviennent partout où il se dit : dans
« À finir bientôt » et dans la fiche.

## Ce que montre la vue

Les règles 1 à 4 ont leurs cas dans [vue-du-stock.cas.json](vue-du-stock.cas.json) ;
la règle 5, dans [reste-affiche.cas.json](reste-affiche.cas.json).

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
     pour une ; une pièce rangée seule, une salade, a un état, sauf à côté de pièces qui
     se comptent : un avocat, puis un filet de trois, font quatre ;
   - sinon un état : pas entamé (`ferme` dans les cas), que son contenu suffit à dire
     (« 500 g ») ; entamé ; presque fini, quand il reste moins d'un tiers (32,5 %) de ce
     qui a été rangé.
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

## « Il en reste ? » : ce que l'app demande

La [règle des questions](confiance.md) choisit déjà les produits : frais, entamés ou
chers, et peu sûrs ; trois jours avant de redemander. Son plafond passe de deux questions
par jour à cinq, puisqu'un seul appui répond à toutes. Au congélateur, un paquet perd sa
confiance à la vitesse des surgelés, quel que soit son aliment : un poulet congelé ne se
demande pas tous les trois jours.

8. La liste se fait une fois par jour, à la première ouverture : cinq produits au plus,
   ceux qui pressent le plus. L'accueil la montre en une carte, qui dit quoi faire,
   « Valider les 4 mises à jour proposées », et ne bloque rien. Sans produit à demander,
   pas de carte.
9. Chaque ligne dit pourquoi l'app demande (« achetée il y a 6 jours », « à finir
   aujourd'hui »), et attend « Encore là » ou « Plus là » ; ce qui se compte attend un
   nombre. Elle parle de toutes les pièces de ce qui se compte, sinon du premier à finir,
   qu'elle nomme quand il y a plusieurs paquets (« le paquet entamé »).
10. **La réponse probable** est déjà choisie ([ses cas](reponse-probable.cas.json)) :
    - un paquet est « encore là » quand sa confiance est d'au moins 0,5, sinon « plus là » ;
    - ce qui se compte propose ce qu'il en reste au stock, multiplié par la confiance,
      paquets ajoutés, puis arrondi à l'unité, la demie au-dessus.
11. Un produit compte comme demandé dès que la carte s'affiche. Sans réponse, la liste
    reste jusqu'au lendemain, même si l'app se rouvre. Un produit qui change autrement en
    sort.

## « J'ai utilisé » : tout le reste

12. **Les autres produits du stock** viennent dessous, sans réponse choisie : ce qui presse
    et ce qui est douteux, dans l'ordre de la vue ; puis les plus utilisés, par le nombre
    de jours où l'aliment est sorti depuis soixante jours ; à égalité, l'entamé, puis
    l'ordre alphabétique. Les cas sont dans
    [ordre-des-sorties.cas.json](ordre-des-sorties.cas.json).
13. **Un appui répond** : « Entamé » ou « Plus là » ; ce qui se compte dit ce qu'il en
    reste, « – » en ôtant un. Toucher de nouveau la réponse choisie l'enlève.
14. Quand la ligne a plusieurs paquets, « Plus là » en ôte un, et montre « – 1 sur 3 + »
    pour en ôter d'autres. Des pièces retirées en plus de celles du premier paquet sortent
    du suivant.

## « Valider »

15. Le bouton compte les réponses, « Valider les 3 mises à jour », et la ligne du dessus
    nomme ce qui sort du stock : une réponse probable fausse se voit avant de valider.
16. Tout s'écrit ensemble, ou rien. Un produit sans réponse ne change pas.
17. Quitter sans valider n'écrit rien, et garde les réponses jusqu'à la fermeture de l'app.

## La fiche, et corriger

Toucher une ligne l'ouvre en fiche, sur place, comme dans
l'[écran de validation](ecran-de-validation.md). Chaque correction s'écrit aussitôt ; des
appuis répétés sur « – » n'en font qu'une.

- **Ce qu'il en reste** : « Pas entamé », « Entamé », « Presque fini » ou « Plus là » ;
  pour ce qui se compte, « – », « + » et « Plus là ». Toucher la quantité, quand elle est
  connue, ouvre le clavier des chiffres, dans son unité.
- **L'emplacement**, et **la date**, par les trois défileurs, avec « Revenir à
  l'estimation ». Avec plusieurs paquets, chacun a sa ligne dans la fiche.
- **Ce n'est pas le bon aliment** : des paquets neufs remplacent ceux de la ligne, dont
  l'ajout s'annule. Ils gardent leur emplacement, leurs dates et ce qu'il en reste,
  converti dans l'unité du nouvel aliment, sinon par leur état. Le produit retient le
  nouvel aliment pour le prochain scan.
- **Ce qui s'est passé** : ses mouvements, du dernier au premier, qui expliquent ce que la
  ligne affiche ; chacun s'annule. Annuler son ajout ôte un paquet rangé par erreur.

L'unité d'un aliment ou d'un produit ne se change nulle part : les paquets déjà rangés ne
se compteraient plus
([ADR-0028](../../memory/decisions/ADR-0028-un-aliment-livre-garde-sur-l-appareil-sa-dimension.md)).
Choisir un autre aliment le permet sans rien bloquer.

**Annuler.** Toute saisie affiche dix secondes « 3 mises à jour notées · Annuler ». Ensuite,
« Derniers changements », dans le menu ⋮, liste les mouvements des trente derniers jours,
ceux des produits finis compris, et chacun s'y annule. Annuler rend le stock, l'ouverture
et la confiance d'avant. Une annulation ne s'annule pas : on note de nouveau. Un
emplacement ou une date se corrige dans la fiche.

## Mettre au congélateur, ou en sortir

Congeler une viande la veille de sa date est le geste qui évite de la jeter. Sa date ne
vaut alors plus rien, et celle estimée depuis l'achat serait fausse.

18. **Entrer au congélateur ou en sortir** fait repartir la durée de ce jour-là, à
    l'emplacement nouveau. La date lue s'efface ; l'ouverture, s'il était entamé, compte
    aussi de ce jour.
19. **Passer du frigo au placard**, ou l'inverse, garde la date lue et le jour d'achat.
20. **Le jour de l'achat**, changer d'emplacement corrige une erreur : rien ne s'efface.

Leurs cas sont dans [deplacement.cas.json](deplacement.cas.json).

## Ce qui s'écrit

| Ce qu'on dit | Ce qui s'écrit, sur le premier à finir |
| --- | --- |
| Entamé, presque fini | un ajustement : le niveau, ou, pour un lot précis, 50 % ou 15 % de ce qui a été rangé ; le jour de l'ouverture, s'il n'était pas entamé |
| L'état qu'il a déjà, « Encore là », le nombre qu'il a déjà | une confirmation |
| Plus là | une consommation de tout ce qui reste |
| Un nombre plus petit | une consommation de la différence ; elle n'ouvre rien |
| Pas entamé | un ajustement à ce qui a été rangé ; l'ouverture s'efface |
| Un nombre plus grand, une quantité tapée | un ajustement ; une quantité tapée sous ce qui a été rangé ouvre le paquet, comme « entamé » |
| Un autre emplacement, une autre date | aucun mouvement : le lot change, et se confirme à cette heure |

- La source est `saisie`, ou `reconciliation` pour ce que l'app a demandé ; le paquet est
  confirmé à cette heure.
- **« Plus là » ne dit pas si le produit a été mangé ou jeté.** Moins jeter reste un
  objectif, que l'app mesure ([O4](../specification.md)) : elle comptera comme jeté ce qui
  sort une fois sa date passée, et ce que la voix dit jeté. C'est une estimation : ce qui
  se jette avant sa date lui échappe, et ce qui se mange après y compte à tort.
- **Le lot gagne deux champs** au [modèle de données](modele-de-donnees.md) :
  `garde_depuis` ?, le jour de la règle 18, qui remplace alors le jour d'achat dans la
  règle de la péremption, et `question_le` ?, le jour de sa dernière question.
- **Les portions** se lisent au début du même texte que le contenu
  ([ses cas](portions-lues.cas.json)), et se gardent dans `unites_par_paquet`, que le
  produit a déjà.

## Critères d'acceptation

- Noter un repas de trois produits prend cinq gestes et moins de dix secondes, et répondre
  à ce que l'app demande, deux gestes quand elle a deviné juste, mesurés sur un téléphone
  et notés ici.
- Les règles qui ont des cas les passent ; les autres ont chacune un test.
- Jamais plus d'une liste par jour, ni de cinq produits, même en rouvrant l'app ; aucune
  notification.
- Tout mouvement s'annule, tout de suite et depuis « Derniers changements », et le stock
  se recalcule depuis le journal ; toute autre saisie se corrige dans la fiche.
- Un produit au congélateur sans durée connue dit « pas de date », et n'alerte jamais.
- Aucune correction ne rend un stock incalculable.
- Tout se fait sans glisser le doigt, et se lit à voix haute par le lecteur d'écran.
- Aucun sens ne tient à la couleur seule, et tout texte contraste avec son fond d'au moins
  4,5 pour 1.
- Au premier essai, la part des réponses probables que Théo corrige est notée ici.

## Ce que cette spécification laisse de côté

- La correction à la voix, que la règle R1 demande, avec la voix (B-0033).
- Dater une sortie d'hier : le rattrapage du repas s'en charge (B-0048).
- Renommer un aliment qu'on a créé, ou en changer la catégorie.
- Le contrôle mensuel de l'inventaire, et le chronomètre des saisies (B-0038).
