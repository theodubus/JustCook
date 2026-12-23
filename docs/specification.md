# Spécification de JustCook

Ce que l'app fait, pour qui, et à quoi on reconnaît qu'elle le fait. Le
comment est dans l'architecture ; le détail de chaque fonction, dans sa
propre spécification, écrite et approuvée avant son code.

Sources : le [cadrage](../memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md)
et ses [schémas intégrés](../memory/archives/806c4323-Cadrage___Assistant_cuisine_1.contenus-integres.md),
dont la mémoire a tiré les faits F-0001 à F-0019, tous « supposés ».

## But

Rendre la décision du repas du soir quasi instantanée et réduire le
gaspillage, sans que tenir l'inventaire devienne une corvée (F-0001).

## Pour qui

- **L'utilisateur de référence** : une personne qui cuisine surtout seule,
  parfois à deux, avec un téléphone Android.
- **Plus tard, un foyer** : plusieurs membres qui partagent un inventaire.
- **Toute personne** qui installe l'app depuis GitHub, avec ou sans serveur.

## Règles communes

Chaque fonction les respecte ; sa spécification dit comment.

| Règle | Ce qu'elle exige | Faits |
| --- | --- | --- |
| R1 · Gestes comptés | La spécification d'une fonction chiffre les gestes de son parcours principal (un geste : un appui, une photo ou une phrase dite). Toute saisie finit sur un écran de validation en un geste, corrigeable à la voix. | F-0006 |
| R2 · Imprécision permise | Une quantité est précise (250 g) ou un niveau (plein, entamé, presque fini). Chaque lot porte une confiance, et l'app montre son doute (« probablement du beurre »). | F-0006, F-0004 |
| R3 · L'IA propose, l'utilisateur confirme | L'IA perçoit (photo, voix, texte vers données) et crée (recette). Stock, conversions, péremption, score et courses sont des règles écrites en code et testées. | F-0010 |
| R4 · Rien ne sort sans accord | Les données restent sur l'appareil, sans télémétrie. Un service cloud d'IA n'est appelé que si l'utilisateur a mis sa propre clé. | F-0009, F-0013 |
| R5 · Utile sans serveur | Tout ce qui ne demande pas un service externe marche hors ligne et sans serveur. | F-0008 |
| R6 · Français d'abord | Aucun texte en dur ; unités et noms d'aliments localisables. | F-0011 |
| R7 · Android d'abord | Le même code doit pouvoir donner iOS. | F-0012 |

## Les fonctions, phase par phase

Les phases suivent la roadmap du cadrage (F-0019) : sans date, chacune close
par une porte d'usage réel (F-0018). Les régimes et la nutrition restent
hors des phases actives, mais le modèle de données porte dès la phase 0 les
étiquettes de régime et les allergènes (F-0015).

### Phase 0 · Fondations

Aucune fonction visible. Elle livre : les choix techniques tranchés et écrits
(framework mobile, hébergement), le modèle de données, les règles du
domaine avec leurs cas d'essai, le banc d'essai de l'IA, le squelette de
l'app et sa CI. La synchronisation et le langage du serveur se tranchent en
phase 4, avec lui (D-0045), et la licence avant la publication (D-0016).

**Porte 0** : les choix techniques sont tranchés et écrits.

### Phase 1 · Inventaire sans friction

| Fonction | Ce que rend l'app | Acceptée quand |
| --- | --- | --- |
| Code-barres | L'aliment et le conditionnement du produit scanné, depuis Open Food Facts, gardés en cache local | un produit déjà vu entre sans réseau |
| Photo de ticket | Les lignes reconnues, quantités et conditionnements, à valider ; les libellés appris par enseigne | sa justesse est mesurée sur le banc d'essai, par fournisseur d'IA |
| Voix | Un ajout ou une sortie depuis une phrase libre (« j'ai fini le lait », « j'ai jeté la salade ») | la phrase devient un mouvement validé en un geste |
| Dates de péremption | Une DLC estimée par catégorie, corrigée par une photo de la date, raccourcie à l'ouverture ; passée, le produit devient douteux, pas supprimé | chaque lot a une DLC, réelle ou estimée |
| Confiance et réconciliation | Une confiance par lot, qui baisse avec le temps et remonte à chaque confirmation ; au plus cinq questions courtes par jour, sur un seul écran, sur les lots chers, frais ou entamés et peu sûrs | la règle de choix des questions est testée |
| Inventaire initial guidé | Un tour de cuisine : une photo par étagère, puis un complément à la voix | une cuisine standard se saisit en 20 minutes |
| Stock | Le stock par emplacement (frigo, placard, congélateur), avec ce qui presse et ce qui est douteux | tout chiffre s'explique par ses mouvements |
| Correction | Toute saisie se corrige ou s'annule après coup | le stock corrigé se recalcule depuis le journal |
| Raccourcis | Un widget, une tuile de réglages rapides, le partage vers l'app | une saisie vocale part en un geste depuis l'écran d'accueil |

**Porte 1** : l'inventaire est tenu deux semaines, et l'écart est jugé
acceptable (mesure O3).

### Phase 2 · Repas du soir

| Fonction | Ce que rend l'app | Acceptée quand |
| --- | --- | --- |
| Bibliothèque | Les recettes favorites, avec notes, historique « déjà fait » et mise à l'échelle des portions | une recette se met à l'échelle sans erreur d'unité |
| Import de recette | Une recette structurée depuis un lien ou une photo, ajoutée aux favoris | une recette en données structurées s'importe sans IA |
| Requête du soir | Deux ou trois propositions faisables avec le stock, depuis une phrase (« un truc chaud, 15 min, pas très faim ») | la phrase devient des critères affichés et modifiables |
| Score | Le classement des recettes selon le stock, sa confiance et la péremption | le score est une règle testée, sans IA |
| Trois sources | Favoris, recherche en ligne, recette générée | chaque proposition dit sa source |
| Recette générée | Une recette inventée sous contraintes de stock, marquée « recette générée », vérifiée par des règles de sécurité alimentaire (cuisson de la volaille, allergènes) | une recette qui viole une règle n'est jamais proposée |
| Après cuisson | « J'ai fait cette recette » décrémente ses ingrédients, ajustable (« j'ai mis tout le beurre ») | le décrément est un mouvement par ingrédient |
| Rattrapage | Le lendemain, une question sur le repas non saisi ; une réponse vocale suffit | au plus une question par repas manqué |

**Porte 2** : l'app est utilisée au moins trois soirs par semaine pendant
deux semaines.

### Phase 3 · Semaine et courses

| Fonction | Ce que rend l'app | Acceptée quand |
| --- | --- | --- |
| Plan de la semaine | Trois à cinq repas qui partagent les produits frais, les frais en début de semaine, et qui finissent les restes de conditionnement (60 g utilisés sur 300 g achetés) | le reste prévu de chaque conditionnement est affiché |
| Liste de courses | Le plan moins le stock, plus les produits récurrents et les ajouts manuels, groupée par rayon | chaque article dit sa raison |
| Consommation estimée | La baisse attendue des produits récurrents (lait, café), tirée de l'historique d'achat | l'estimation baisse la confiance, jamais le stock confirmé |
| Bring! | La liste envoyée vers Bring!, et les articles cochés lus comme achats probables à confirmer ; en secours, un export texte et le partage Android | l'app reste entière si Bring! ne répond plus (F-0017) |
| Achat imprévu | Un produit acheté hors liste est proposé dans les menus suivants | il remonte dans le score tant qu'il n'est pas utilisé |

**Porte 3** : une semaine est planifiée et achetée de bout en bout.

### Phase 4 · Partage et publication

| Fonction | Ce que rend l'app | Acceptée quand |
| --- | --- | --- |
| Serveur optionnel | Synchronisation entre appareils, sauvegardes chiffrées, interface web ; l'IA auto-hébergée, chez soi ou sur un VPS, vient après les phases actives (D-0028) | l'app sans serveur garde toutes les fonctions des phases 1 à 3 |
| Foyer | Un inventaire partagé entre membres, chaque mouvement signé de son auteur | deux téléphones convergent après une coupure réseau |
| iOS | L'app sur iPhone, depuis le même code | les tests du domaine passent sur les deux plateformes |
| Import d'outils existants | Le stock depuis Grocy, les recettes depuis Mealie ou Tandoor | un export de chacun s'importe sans perte d'aliment |
| Publication | Le dépôt public, sa licence, sa documentation d'installation | les attributions exigées, dont celle d'Open Food Facts (F-0016), sont en place |

**Porte 4** : une autre personne installe l'app sans aide.

### Plus tard

Régimes et allergènes appliqués aux propositions, valeurs nutritionnelles,
cuisine guidée pas à pas avec minuteurs, profils par membre du foyer.

## Mesures des objectifs

Les objectifs du cadrage se jugent après un mois d'usage réel. L'app les
mesure elle-même, sur l'appareil, sans rien envoyer (R4). Les seuils
marqués « proposé » ne figurent pas dans le cadrage : ils sont à approuver.

| Objectif | Mesure | Atteint quand | Faits |
| --- | --- | --- | --- |
| O1 · Proposition en moins de 30 s | Chronomètre de l'ouverture de la requête du soir au choix d'une proposition | médiane ≤ 30 s sur les deux semaines de la porte 2 (proposé) | F-0002 |
| O2 · Mise à jour en moins de 10 s | Chronomètre de l'ouverture d'une saisie à sa validation, reconnaissance comprise ; un ticket entier compte pour une mise à jour | médiane ≤ 10 s pour chaque canal, sur les deux semaines de la porte 1 (proposé) | F-0003 |
| O3 · Écart tolérable | Contrôle mensuel : l'app tire 20 lots au hasard ; pour chacun, l'utilisateur dit s'il est juste (présent, quantité ou niveau au plus un cran à côté) | au moins 16 lots justes sur 20 (proposé) | F-0004 |
| O4 · Moins de produits jetés | Les mouvements « perte », comptés par mois ; la référence est le premier mois de la phase 1 | au mois qui suit la porte 2, au moins un quart de pertes en moins (proposé) | F-0005 |

## Hors périmètre

Suivi des prix et comparaison, commande en drive, stockage hors du
domicile, réseau social et partage public de recettes, balance connectée et
capteurs, planification au mois et batch cooking avancé, calcul
nutritionnel détaillé et objectifs caloriques.

## Questions ouvertes

Elles reviennent à Théo ; chacune sera posée en demande, citée par le sujet
du backlog qu'elle conditionne.

1. Quel téléphone Android sert de référence pour l'IA embarquée ?
2. Un serveur domestique et un GPU sont-ils disponibles ?
3. Quelles enseignes le banc d'essai de tickets doit-il couvrir ?
4. Bring! est-il partagé avec d'autres personnes, et reste-t-il la liste de
   référence ?
5. Quelles sources de recettes en ligne privilégier ?
6. Les questions de réconciliation viennent-elles par notification, ou
   seulement à l'ouverture de l'app ?
