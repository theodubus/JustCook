# Spécification : la saisie par code-barres

Passer un produit devant la caméra ajoute sa ligne à
l'[écran de validation](ecran-de-validation.md), avec son aliment et son contenu.
L'app les tire de ce qu'elle a déjà rangé, sinon d'Open Food Facts, une base libre de
produits du commerce, lue sans compte
([ADR-0009](../../memory/decisions/ADR-0009-les-services-externes-sont-des-connecteurs-optionn.md)).
Théo en a donné deux points
([D-0059](../../memory/requests/D-0059-pour-la-lecture-du-code-barres-afficher-trois-choi.md)) :
trois choix à toucher quand l'app hésite sur l'aliment, et un bouton « Sans
code-barres ».

## Le parcours principal, et ses gestes

« Scanner » et « Ranger » encadrent toujours la liste : deux gestes. S'y ajoutent, par
produit :

| Le produit | Gestes de plus |
| --- | --- |
| déjà rangé une fois, même sans réseau | 0 |
| connu d'Open Food Facts, et son aliment est sûr | 0 |
| connu, mais l'app hésite sur l'aliment | 1 : toucher l'un des trois choix |
| inconnu d'Open Food Facts, une seule fois par produit | 2, et quelques lettres : « Quel aliment ? », le choisir |
| sans code-barres | 2, et quelques lettres : « Sans code-barres », choisir l'aliment |

La première fois, Android demande l'accès à la caméra : un geste de plus. Refusé,
l'écran garde « Sans code-barres », et propose de l'autoriser dans les réglages
d'Android. L'accueil a aussi « Ajouter sans code-barres », qui ouvre la recherche.

## Lire un code

1. L'app lit les codes du commerce, à 13 ou 8 chiffres ; un code américain à 12
   chiffres se ramène à 13. Un code dont le dernier chiffre, qui contrôle les autres, est faux ne compte
   pas.
2. Chaque lecture fait vibrer le téléphone et affiche le nom du produit.
3. **Le même code compte de nouveau** une fois sorti de l'image depuis une seconde :
   le tenir devant la caméra n'en ajoute qu'un, passer un second paquet en ajoute un.
4. **Un code propre au magasin**, à 13 chiffres et qui commence par 2 ou 02, comme
   celui d'une viande pesée au rayon, change avec le poids et d'un magasin à l'autre.
   L'app ne le cherche pas et ne le retient pas : elle demande l'aliment.

## Trouver le produit

5. L'appareil d'abord : un produit déjà rangé revient avec l'aliment que
   l'utilisateur lui a donné, sans réseau, et ne se redemande plus.
6. Sinon Open Food Facts, quinze fois par minute au plus : c'est sa limite pour un
   téléphone. Au-delà, les lignes attendent leur tour, et la caméra continue.
7. **Sans réseau**, ou sans réponse en dix secondes, la ligne dit « En attente du
   réseau » et se complète seule à son retour : l'app redemande toutes les trente
   secondes, et dès qu'un autre produit est lu. L'utilisateur peut aussi nommer
   l'aliment sans attendre, et la fiche qui arrive ensuite ne le change pas.
8. **Inconnu**, sans fiche ou avec une fiche vide : la ligne demande « Quel
   aliment ? ». L'app retient la réponse avec le code, et le prochain scan est direct.
   Dans la liste, elle vaut aussitôt pour les autres lignes du même code.
9. Une ligne sans aliment ne se range pas (règle 6 de l'écran). Elle garde le jour de
   sa lecture comme date d'achat, même rangée plus tard, et l'accueil dit combien
   attendent.

## L'aliment proposé

La règle compare des mots, sans IA
([ADR-0029](../../memory/decisions/ADR-0029-l-aliment-d-un-produit-scanne-se-devine-par-une-re.md)).
Ses cas sont dans [aliment-propose.cas.json](aliment-propose.cas.json).

| Entrée | Rôle |
| --- | --- |
| `produit` | son `nom`, son `nom_generique` et ses `categories`, de la plus large à la plus précise, dans la langue de l'app ; ce qui n'y est pas traduit s'ignore |
| `aliments` | ceux du référentiel et de l'utilisateur, chacun sa `cle` et ses `noms`, synonymes compris |

Elle rend `aliments`, trois au plus, et `certain`.

10. Deux textes se comparent par leurs mots : sans accent, sans chiffre, sans article
    ni préposition, sans la marque du pluriel. « Sans » compte, lui : il dit le
    contraire.
11. Un aliment **convient** si l'un de ses noms a exactement les mots d'une catégorie
    ou du nom du produit, ou si un nom d'au moins deux mots ouvre celui du produit.
12. Un nom contenu dans un autre qui convient s'efface : « riz basmati » l'emporte sur
    « riz ».
13. S'il reste un seul aliment, il est certain : la ligne le porte. S'il en reste
    plusieurs, l'app les montre, le nom le plus long d'abord ; à égalité, celui du
    texte le plus précis, le nom du produit passant pour plus précis que ses
    catégories.
14. Si aucun ne convient, l'app montre ceux dont le nom ouvre une catégorie ou le nom
    du produit : « pesto » pour « pestos au basilic ». Sinon, elle demande « Quel
    aliment ? ».

La fiche montre sous l'aliment le nom, la marque et le contenu lus : une erreur de
l'app se voit d'un coup d'œil, et se corrige en touchant l'aliment.

**Mesuré le 23 décembre 2026**, sur de vraies fiches :

| Produits | Certain | dont faux | Choix à toucher | Rien |
| --- | --- | --- | --- | --- |
| les 100 les plus scannés que la base rend pour la France, dont beaucoup vendus au Maroc | 72 | 3 | 16 | 12 |
| les 29 du corpus du banc, que le référentiel couvre tous | 26 | 0 | 3 | 0 |

Les trois erreurs : deux kéfirs pris pour du lait et du yaourt, un café soluble pris
pour du café moulu. Le plus souvent, quand l'app ne trouve rien, l'aliment manque au
référentiel (cheddar, gaspacho), que B-0088 complète avant la publication.

## Le contenu

15. Il se lit au début du texte de la fiche, en unités de base : « 4 x 125 g » vaut
    500 g, « 6 œufs » vaut six pièces. Ce texte passe avant le chiffre calculé par
    Open Food Facts, qui rend 25 g pour « 8 × 25 g ». À défaut, ce chiffre ; sinon le
    paquet entre « plein ». Les cas sont dans [contenu-lu.cas.json](contenu-lu.cas.json).

## Sans code-barres, et l'aliment absent

16. « Sans code-barres », sous la caméra, ouvre la recherche par nom ou synonyme ;
    l'aliment choisi rejoint la même liste.
17. Pour un aliment compté en pièces, « – » et « + » y changent les pièces : trois
    poireaux font un seul lot de trois. Un autre entre « plein » ; toucher son contenu
    donne un poids.
18. **Si aucun aliment ne va**, la recherche propose « Créer « cheddar » », puis la
    catégorie : deux gestes de plus, une seule fois. L'aliment créé se conserve comme
    ceux de sa catégorie ([référentiel](referentiel.md)), et se compte dans l'unité du
    contenu lu, sinon dans celle de l'aliment type de sa catégorie.

## Ce que « Ranger » ajoute

En plus des lots et des mouvements que dit l'écran de validation, le produit s'écrit :
son code, son aliment, sa marque, son nom, son contenu, et le jour où sa fiche a été
lue, s'il y en a une. Un ajout « Sans code-barres » porte la source `saisie`.

## Ce qui sort du téléphone

- Seul le code-barres part, vers Open Food Facts, avec le nom de l'app, sa version et
  l'adresse de son dépôt, que la base demande. Ni compte, ni identifiant.
- Les réglages le disent, et permettent de le couper
  ([ADR-0010](../../memory/decisions/ADR-0010-les-donnees-restent-sur-l-appareil-aucune-telemetr.md)) :
  l'app demande alors l'aliment de chaque produit nouveau.
- La fiche d'un produit venu d'Open Food Facts le cite, avec un lien vers sa page et la
  licence de la base (ODbL).
- La lecture de l'image se fait sur l'appareil, par zxing-cpp, une bibliothèque libre
  qui n'envoie aucune mesure d'usage
  ([ADR-0033](../../memory/decisions/ADR-0033-les-codes-barres-se-lisent-par-zxing-cpp-sur-les-i.md)).

## Critères d'acceptation

- Le parcours principal prend deux gestes, mesurés sur un téléphone et notés ici.
- Un produit déjà rangé entre sans réseau ; un produit neuf lu sans réseau se complète
  au retour, et garde son jour de lecture.
- Les règles de l'aliment et du contenu passent leurs cas ; les autres ont chacune un
  test, contre un faux Open Food Facts.
- Vingt produits passés en une minute donnent vingt lignes, sans dépasser la limite.
- Sur les produits du premier essai, la part des aliments certains et celle des faux
  sont notées ici.

## Ce que cette spécification laisse de côté

- La photo des produits, et leurs ingrédients, allergènes et valeurs nutritives.
- Ajouter à Open Food Facts un produit qu'il ne connaît pas.
- La photo de la date sur l'emballage, et celle des courses étalées (B-0087).
