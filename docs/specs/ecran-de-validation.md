# Spécification : l'écran de validation

Toute saisie y finit : l'app propose des lignes, l'utilisateur corrige celles qui
sont fausses, et un seul appui range tout. L'écran commence par les produits
scannés, sans attendre la mesure des tickets
([D-0056](../../memory/requests/D-0056-retenir-la-suggestion-1-de-la-revue-de-cap-ne-plus.md)).
Théo en a donné l'intention
([D-0057](../../memory/requests/D-0057-que-veux-tu-voir-et-toucher-apres-un-scan-tout-val.md)) :
valider une fois à la fin, corriger d'un appui le nombre et l'emplacement, corriger
la date sans quitter la fiche, et ne jamais exiger la date. Il a approuvé l'écran, et
voulu trois défileurs pour la date
([D-0058](../../memory/requests/D-0058-approuver-la-specification-de-l-ecran-de-validatio.md)).

## L'écran

La caméra reste ouverte en haut ; les produits lus s'empilent dessous, le dernier
en premier.

```text
┌──────────────────────────────────┐
│             la caméra            │
├──────────────────────────────────┤
│ Beurre doux              Retirer │
│ 250 g · la marque                │
│ Nombre              –    1    +  │
│ [Frigo]  Placard   Congélateur   │
│ vendredi    estimé, dans 30 jours│
│     21      décembre     2026    │
│ ─── 22 ───── janvier ─── 2027 ───│
│     23      février      2028    │
├──────────────────────────────────┤
│ Spaghetti · 500 g · placard   ×2 │
│ Lait demi-écrémé · 1 l · placard │
├──────────────────────────────────┤
│        Ranger 4 produits         │
└──────────────────────────────────┘
```

Le dernier produit lu est ouvert en fiche ; les autres tiennent sur une ligne,
qu'un appui ouvre à son tour. Une lecture faite moins de trois secondes après un
appui sur la fiche ne la referme pas : la ligne nouvelle se place dessous.

## Le parcours principal, et ses gestes

Un geste est un appui, une photo ou une phrase dite (règle R1) ; un glissement du
doigt compte pour un appui.

| Ce qu'on fait | Gestes |
| --- | --- |
| Ranger ses courses sans rien corriger, quel que soit leur nombre | 2 : « Scanner », puis « Ranger » |
| Corriger le nombre ou l'emplacement du dernier produit lu | 1 de plus, chacun |
| Corriger sa date | 1 de plus par défileur tourné : le jour, le mois, l'année |
| Corriger une ligne plus ancienne | 2 de plus : l'ouvrir, corriger |
| Changer l'aliment | 2 de plus, et quelques lettres : toucher son nom, le choisir |
| Annuler après coup | 1 de plus |

Passer chaque produit devant la caméra n'est pas un geste au sens de cette règle ;
c'est pourtant l'effort qui reste, un passage par produit.

## Corriger avant de ranger

- **Le nombre** : « – » et « + ». À un, « – » ne fait rien ; « Retirer » ôte la
  ligne.
- **L'emplacement** : les trois sont affichés, un appui choisit.
- **La date** : les trois défileurs, plus bas.
- **L'aliment** : toucher son nom ouvre la recherche, par nom ou par synonyme.
  L'emplacement, le contenu et la date se proposent de nouveau, sauf ce que
  l'utilisateur a déjà corrigé.
- **Le contenu** : le toucher ouvre le clavier des chiffres.

### La date, par trois défileurs

- Le jour, le mois et l'année défilent chacun à part, du bout du doigt, sans
  entraîner les autres. Le jour et le mois bouclent ; l'année va de cinq ans avant à
  dix ans après celle du jour.
- Le jour de la semaine et les jours qui restent, au-dessus, changent pendant que le
  doigt glisse.
- Toucher la valeur du dessus ou du dessous avance d'un cran, pour qui ne peut pas
  glisser.
- Une exception : un jour que le mois n'a pas se ramène au dernier du mois, quand le
  défileur s'arrête. 31, puis février, donne le 28 ou le 29.
- Un glissement commencé hors des défileurs fait avancer la liste, et ne change
  aucune date.
- Une date changée vaut une date lue sur l'emballage : elle fait foi
  ([règle de la péremption](dlc.md)), ne dit plus « estimé », et ne suit plus
  l'emplacement. « Revenir à l'estimation » la rend à l'app.
- Une date passée est permise : le produit se range, douteux.

## Ce que l'app propose

Les règles 1 et 2 ont leurs cas dans
[ligne-proposee.cas.json](ligne-proposee.cas.json) ; la règle 3 a les siens dans
[dlc.cas.json](dlc.cas.json).

| Entrée | Rôle |
| --- | --- |
| `aliment` | sa `categorie`, sa `dimension`, sa `conservation`, et de quoi convertir : `densite_g_par_ml` ?, `poids_piece_g` ?, `conditionnement_type` ? |
| `contenu` ? | le conditionnement du produit, une quantité précise |
| `dernier_emplacement` ? | où l'utilisateur a rangé cet aliment la dernière fois |

Elle rend `emplacement` et `quantite`, une quantité précise ou un niveau.

1. **L'emplacement** est celui où l'utilisateur a rangé cet aliment la dernière
   fois. La première fois :
   - le placard, si l'aliment s'y garde fermé ; mais le frigo pour un fruit, un
     légume ou une herbe, frais, qui s'y garde plus longtemps (durée minimale) ;
   - sinon le frigo, sinon le congélateur ;
   - le placard, si aucune durée n'est connue.
2. **Le contenu** est celui du produit, dans l'unité de l'aliment, par la
   [règle des conversions](conversions.md). S'il manque ou ne se convertit pas, le
   paquet entre « plein » : le conditionnement habituel de l'aliment n'est qu'un
   ordre de grandeur, et ne passe pas pour un contenu lu.
3. **La date** est l'estimation de la règle de la péremption, pour un achat du jour
   à cet emplacement. Elle suit l'emplacement tant qu'on ne l'a pas changée. Là où
   l'aliment n'a pas de durée, la fiche dit « pas d'estimation », et les défileurs,
   grisés, partent d'aujourd'hui ; sans y toucher, le produit se range sans date.
4. **Le nombre** est un.

## La liste

5. Un produit lu de nouveau ajoute un au nombre de sa ligne. Si la date de cette
   ligne a été changée, il ouvre une ligne neuve : deux paquets n'ont pas toujours
   la même date.
6. Une ligne dont l'aliment n'est pas connu ne se range pas : elle reste dans la
   liste, et le bouton ne compte que les autres.
7. Quitter sans ranger ne perd rien : la liste se garde sur l'appareil, même si
   Android ferme l'app, et revient à l'ouverture suivante. « Vider » l'efface.

## Ce que « Ranger » écrit

Tout s'écrit ensemble, ou rien.

| Pour chaque ligne | Ce qui s'écrit |
| --- | --- |
| le produit | l'aliment choisi, s'il a été corrigé : le prochain scan le proposera |
| **un lot par paquet** | l'aliment, le produit, l'emplacement, le jour comme date d'achat ; la date de péremption, réelle, seulement si elle a été changée : une estimation se recalcule, elle ne se stocke pas |
| **un mouvement « ajout » par lot** | le contenu, la source `code-barres`, l'auteur, l'appareil et l'heure |

Un lot par paquet, et non un par ligne : trois bouteilles d'huile s'ouvrent et se
finissent une à une. Réunies en un lot, dire « entamé » de la première effacerait
les deux autres ([règle 11 du stock](stock-journal.md)). La vue du stock les
regroupera à l'affichage (T-0025).

L'app revient à l'accueil et dit dix secondes « 4 produits rangés · Annuler ».
Annuler écrit une annulation par ajout, supprime ces lots, et rend la liste telle
qu'elle était. Ensuite, une erreur se corrige dans la vue du stock.

## Critères d'acceptation

- Le parcours principal prend deux gestes, mesurés sur un téléphone et notés ici.
- Les règles 1 et 2 passent leurs cas ; les autres ont chacune un test.
- Trois paquets d'une ligne donnent trois lots et trois ajouts, et le stock affiché
  suit.
- Annuler rend le stock d'avant, et la liste.
- L'app tuée par Android au milieu d'une liste la retrouve entière.
- Toute correction se fait aussi sans glisser le doigt, et se lit à voix haute par
  le lecteur d'écran.
- Au premier essai, faire avancer la liste ne change aucune date par mégarde.

## Ce qui se reprendra après la mesure des tickets

La liste à plusieurs lignes est déjà là. Resteront, avec le ticket (B-0034) et la
voix (B-0033) :

- l'attente d'une lecture longue ;
- les lignes que l'IA écarte, comme le savon, et celles dont elle doute ;
- la correction à la voix, que la règle R1 demande à tout écran de validation.

## Ce que cette spécification laisse de côté

- La lecture du code-barres, le produit inconnu, et comment la caméra sait qu'un
  produit est lu de nouveau : [la saisie par code-barres](code-barres.md).
- Un produit déjà à la maison : l'app le croit acheté le jour du scan, et son
  estimation vient trop tard. La date se corrige ; l'inventaire initial dira mieux
  (B-0035).
- Le chronomètre de l'objectif O2, qui devra dire comment compter une liste de
  produits scannés (B-0038).
