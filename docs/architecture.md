# Architecture de JustCook

Comment l'app tient la [spécification](specification.md), approuvée par
D-0002 : ses briques, son modèle de données, ses deux parcours principaux,
et les choix qui restent ouverts. Chaque choix fait a sa décision (ADR),
sous memory/decisions ; chaque choix ouvert a son sujet au backlog, et se
tranche par une demande.

Point de départ : le
[schéma cible du cadrage](../memory/archives/806c4323-Cadrage___Assistant_cuisine_1.contenus-integres.md#architecture-cible--téléphone-serveur-optionnel-services-externes).
Il nomme Flutter, SQLite et FastAPI : ce sont des recommandations. L'app
s'écrit finalement en Kotlin avec Compose Multiplatform
([ADR-0017](../memory/decisions/ADR-0017-l-app-s-ecrit-en-kotlin-avec-compose-multiplatform.md)),
et garde ses données dans SQLite
([ADR-0023](../memory/decisions/ADR-0023-le-stockage-local-est-une-base-sqlite-ecrite-par-s.md)) ;
FastAPI reste à décider.

## Vue d'ensemble

L'app fonctionne seule sur le téléphone ; le serveur, optionnel, ajoute le
partage en foyer, les sauvegardes et l'interface web. L'IA tourne sur le
téléphone, sinon chez un fournisseur cloud avec la clé de l'utilisateur ;
plus tard, et sans priorité, sur un serveur auto-hébergé, chez soi ou sur
un VPS ([ADR-0016](../memory/decisions/ADR-0016-l-ia-passe-par-une-couche-fournisseur-a-trois-nive.md)).

```mermaid
flowchart TB
    subgraph tel["Téléphone · Android d'abord, iOS ensuite"]
        app["Application : écrans, parcours, validation en un geste"]
        dom["Domaine : code pur et testé"]
        sto[("Stockage local : journal de mouvements et entités")]
        ia["Fournisseur d'IA : niveau embarqué"]
        con["Connecteurs"]
        app --> dom
        app --> sto
        app --> ia
        app --> con
    end
    subgraph srv["Serveur auto-hébergé, optionnel"]
        api["API, synchronisation, sauvegardes chiffrées"]
        web["Interface web : semaine, recettes"]
        ias["IA auto-hébergée, plus tard"]
        cos["Connecteurs : Bring!, import de recettes"]
    end
    subgraph ext["Services externes"]
        off["Open Food Facts"]
        byok["Fournisseur cloud, clé de l'utilisateur"]
        tiers["Bring! et sites de recettes"]
    end
    sto <-->|"synchronisation du journal, foyer"| api
    ia -.->|"si l'appareil ne suffit pas et qu'une clé est mise"| byok
    ia -.->|"plus tard, si l'utilisateur la désigne"| ias
    con -->|"sans serveur"| off
    con -->|"sans serveur"| tiers
    cos --> tiers
```

Le domaine ne dépend de rien : l'application lui passe des valeurs et
l'heure, et range ses résultats. Sans serveur, les connecteurs du téléphone
parlent directement aux services externes.

## Les briques

| Brique | Rôle | Décisions |
| --- | --- | --- |
| Application | Écrans et parcours, en Kotlin avec Compose Multiplatform ; toute saisie finit sur l'écran de validation ; textes par catalogue | [ADR-0011](../memory/decisions/ADR-0011-aucun-texte-en-dur-interface-unites-et-noms-d-alim.md), [ADR-0036](../memory/decisions/ADR-0036-dans-les-ecrans-toute-chaine-est-tenue-pour-un-tex.md), [ADR-0017](../memory/decisions/ADR-0017-l-app-s-ecrit-en-kotlin-avec-compose-multiplatform.md) |
| Domaine | Stock depuis le journal, conversions, péremption, confiance, score des recettes, plan et courses ; l'heure en paramètre ; un module Kotlin commun, sans dépendance vers Android | [ADR-0002](../memory/decisions/ADR-0002-le-domaine-metier-est-du-code-pur-isole-et-teste-a.md), [ADR-0003](../memory/decisions/ADR-0003-les-cas-d-essai-du-domaine-s-ecrivent-en-donnees-h.md) |
| Stockage local | Une base SQLite : le journal en ajout seul, que la base elle-même refuse de réécrire, les autres entités datées, tout identifié par UUID | [ADR-0004](../memory/decisions/ADR-0004-le-stock-est-la-somme-d-un-journal-de-mouvements-e.md), [ADR-0023](../memory/decisions/ADR-0023-le-stockage-local-est-une-base-sqlite-ecrite-par-s.md) |
| Fournisseur d'IA | Une interface par tâche, un schéma JSON par sortie, trois niveaux interchangeables (le téléphone, puis le cloud avec la clé de l'utilisateur, plus tard un serveur auto-hébergé), les correspondances apprises d'abord ; sur le téléphone, Gemma 4 E2B par LiteRT-LM | [ADR-0016](../memory/decisions/ADR-0016-l-ia-passe-par-une-couche-fournisseur-a-trois-nive.md), [ADR-0017](../memory/decisions/ADR-0017-l-app-s-ecrit-en-kotlin-avec-compose-multiplatform.md) |
| Connecteurs | Open Food Facts, Bring!, recettes en ligne, fournisseur cloud : chacun optionnel, l'app continue sans | [ADR-0009](../memory/decisions/ADR-0009-les-services-externes-sont-des-connecteurs-optionn.md) |
| Coffre et réglages | Les clés dans le coffre de la plateforme, la liste des services sortants | [ADR-0010](../memory/decisions/ADR-0010-les-donnees-restent-sur-l-appareil-aucune-telemetr.md) |
| Serveur optionnel | En phase 4 : synchronisation et foyer, sauvegardes, interface web, connecteurs ; plus tard, l'IA auto-hébergée | [ADR-0019](../memory/decisions/ADR-0019-l-app-vit-seule-sur-le-telephone-un-serveur-auto-h.md), B-0007, B-0008, B-0070 |
| Banc d'essai | Le corpus annoté et son lanceur Python, hors de l'app | [ADR-0008](../memory/decisions/ADR-0008-un-banc-d-essai-de-l-ia-versionne-dans-le-depot-ju.md) |

## Le modèle de données

Le stock est la somme d'un journal de mouvements ; l'aliment est séparé du
produit ; chaque lot porte une confiance
([ADR-0004](../memory/decisions/ADR-0004-le-stock-est-la-somme-d-un-journal-de-mouvements-e.md),
[ADR-0005](../memory/decisions/ADR-0005-l-aliment-canonique-est-separe-du-produit-et-une-q.md),
[ADR-0006](../memory/decisions/ADR-0006-chaque-lot-porte-une-confiance-qui-baisse-avec-le.md)).

| Entité | Ce qu'elle relie | Dès la phase |
| --- | --- | --- |
| Aliment | La notion canonique, ses noms par langue, sa conservation, ses conversions, ses étiquettes de régime et allergènes | 0 |
| Produit | Un article du commerce, rattaché à un aliment | 0 |
| Lot | Ce qui est physiquement là : aliment, emplacement, DLC, ouverture, dernière confirmation | 0 |
| Mouvement | Une entrée immuable du journal d'un lot, avec sa source et son auteur | 0 |
| Correspondance | Un libellé de ticket appris, par enseigne, vers un aliment | 1 |
| Mesure | Les mesures des objectifs O1 à O3, gardées sur l'appareil | 1 |
| Recette et ingrédient | Une recette, ses portions et ses étapes ; chaque ingrédient vise un aliment | 2 |
| Réalisation | Une recette cuisinée : l'historique « déjà fait » et l'origine des mouvements de consommation | 2 |
| Plan de repas | Un repas prévu : date, recette, portions, statut | 3 |
| Article de courses | Un besoin d'achat, avec sa raison et son état côté Bring! | 3 |
| Foyer et membre | Implicites dès la première ouverture, pour que chaque mouvement ait un auteur ; le partage, les goûts, le nombre de couverts | 0, partagés en 4 |

Toutes portent un UUID et une date de modification dès leur création, pour
que la synchronisation de la phase 4 n'exige aucune migration de fond. Le
détail des champs est dans la
[spécification du modèle de données](specs/modele-de-donnees.md), approuvée
par D-0017.

## Deux parcours

**Une saisie, par exemple un ticket**

1. L'utilisateur photographie le ticket.
2. Les libellés déjà appris pour cette enseigne se résolvent sans IA.
3. Le reste part à la tâche « ticket », au niveau d'IA choisi pour elle.
4. La sortie est rejetée si elle ne respecte pas son schéma JSON.
5. L'écran de validation montre les lignes ; un geste les confirme, la voix
   les corrige.
6. Chaque ligne devient un mouvement « ajout » ; le domaine recalcule le
   stock, la DLC estimée et la confiance ; la correction apprise est gardée.

**Le repas du soir**

1. L'utilisateur dit son envie, son temps, sa faim, le nombre de couverts.
2. La tâche « requête du soir » en tire des critères, affichés et
   modifiables.
3. Le domaine classe les recettes des trois sources selon le stock, sa
   confiance et la péremption ; une recette générée passe d'abord les règles
   de sécurité alimentaire.
4. L'app rend deux ou trois propositions.
5. « J'ai fait cette recette » écrit un mouvement « consommation » par
   ingrédient, que l'utilisateur ajuste.

## Le dépôt

Aujourd'hui : docs (spécification, architecture, spécifications par
fonction et cas d'essai du domaine), memory (la mémoire du socle et ses
décisions), .socle (le socle), et les outils Python du dépôt sous src, avec
leurs tests sous tests : le vérificateur des cas et le banc d'essai
([ADR-0013](../memory/decisions/ADR-0013-les-outils-python-du-depot-vivent-sous-src-leurs-t.md)).
Les schémas des tâches d'IA sont sous ia/taches, le corpus du banc sous
banc/corpus
([ADR-0014](../memory/decisions/ADR-0014-le-banc-note-chaque-sortie-par-le-f1-de-ses-elemen.md)).
Les aliments livrés avec l'app et leurs sources sont sous referentiel, leur
contrôle sous src/referentiel ([sa spécification](specs/referentiel.md)).
L'app est sous app, un projet Gradle dont la commande est à la racine
([ADR-0018](../memory/decisions/ADR-0018-l-app-tient-dans-trois-modules-gradle-sous-app-dom.md),
[ADR-0023](../memory/decisions/ADR-0023-le-stockage-local-est-une-base-sqlite-ecrite-par-s.md),
[ADR-0032](../memory/decisions/ADR-0032-open-food-facts-se-lit-par-un-module-a-part-app-co.md)) :

| Module | Ce qu'il porte | Ce qu'il voit |
| --- | --- | --- |
| `app/domaine` | les règles et les entités, en code pur ; ses tests rejouent les cas de docs/specs | la bibliothèque standard de Kotlin et ses dates civiles, rien d'autre : la CI le vérifie |
| `app/stockage` | la base de l'appareil : le journal, les entités, les migrations, les aliments livrés avec l'app | le domaine, SQLDelight |
| `app/connecteurs` | les services hors de l'appareil, chacun optionnel ; aujourd'hui, Open Food Facts | le domaine |
| `app/ecrans` | l'interface, commune à toutes les plateformes, et le catalogue des textes ; elle demande ses données par deux interfaces, `Reserve` et `BaseDeProduits` ; un texte écrit ailleurs qu'au catalogue fait échouer la CI | le domaine, Compose |
| `app/android` | l'activité, l'APK, la caméra, et ce qui remplit ces deux interfaces : la base de l'appareil et Open Food Facts | les écrans, le stockage, les connecteurs, Android |

Le serveur optionnel viendra en phase 4 (ADR-0019).

La qualité tient à quatre gardes : les cas d'essai du domaine, rejoués par
chaque implémentation ; le banc d'essai de l'IA ; une CI verte exigée avant
toute fusion ; la revue de chaque PR.

## Les choix encore ouverts

Coûteux à défaire, ils reviennent à Théo, chacun par une demande.

| Choix | Recommandation du cadrage | Comment il se tranche | Sujet |
| --- | --- | --- | --- |
| Synchronisation | maison, par union des journaux | en phase 4 : un prototype à deux appareils, puis une demande | B-0007 |
| Langage du serveur | Python, avec FastAPI | en phase 4, par une demande | B-0008 |

## Les décisions

| ADR | Décision |
| --- | --- |
| [ADR-0001](../memory/decisions/ADR-0001-ou-vit-la-documentation-du-projet.md) | Où vit la documentation du projet |
| [ADR-0002](../memory/decisions/ADR-0002-le-domaine-metier-est-du-code-pur-isole-et-teste-a.md) | Le domaine métier est du code pur, isolé et testé avant toute interface |
| [ADR-0003](../memory/decisions/ADR-0003-les-cas-d-essai-du-domaine-s-ecrivent-en-donnees-h.md) | Les cas d'essai du domaine s'écrivent en données, hors de tout langage |
| [ADR-0004](../memory/decisions/ADR-0004-le-stock-est-la-somme-d-un-journal-de-mouvements-e.md) | Le stock est la somme d'un journal de mouvements en ajout seul, chaque entité identifiée par un UUID |
| [ADR-0005](../memory/decisions/ADR-0005-l-aliment-canonique-est-separe-du-produit-et-une-q.md) | L'aliment canonique est séparé du produit, et une quantité est précise ou un niveau |
| [ADR-0006](../memory/decisions/ADR-0006-chaque-lot-porte-une-confiance-qui-baisse-avec-le.md) | Chaque lot porte une confiance, qui baisse avec le temps et remonte à chaque confirmation |
| [ADR-0007](../memory/decisions/ADR-0007-l-ia-passe-par-une-couche-fournisseur-a-trois-nive.md) | L'IA passe par une couche fournisseur à trois niveaux, et chaque sortie est un JSON strict validé par l'utilisateur ; remplacée par ADR-0015, puis ADR-0016 |
| [ADR-0008](../memory/decisions/ADR-0008-un-banc-d-essai-de-l-ia-versionne-dans-le-depot-ju.md) | Un banc d'essai de l'IA, versionné dans le dépôt, juge chaque fournisseur et chaque changement de prompt |
| [ADR-0009](../memory/decisions/ADR-0009-les-services-externes-sont-des-connecteurs-optionn.md) | Les services externes sont des connecteurs optionnels, et l'app reste entière sans eux |
| [ADR-0010](../memory/decisions/ADR-0010-les-donnees-restent-sur-l-appareil-aucune-telemetr.md) | Les données restent sur l'appareil : aucune télémétrie, et les clés de l'utilisateur chiffrées sur l'appareil |
| [ADR-0011](../memory/decisions/ADR-0011-aucun-texte-en-dur-interface-unites-et-noms-d-alim.md) | Aucun texte en dur : interface, unités et noms d'aliments passent par des catalogues localisés |
| [ADR-0012](../memory/decisions/ADR-0012-le-framework-mobile-se-departage-par-deux-prototyp.md) | Le framework mobile se départage par deux prototypes de trois jours, Flutter et Kotlin avec Compose Multiplatform |
| [ADR-0013](../memory/decisions/ADR-0013-les-outils-python-du-depot-vivent-sous-src-leurs-t.md) | Les outils Python du dépôt vivent sous src, leurs tests sous tests, sans dépendance hors de pytest |
| [ADR-0014](../memory/decisions/ADR-0014-le-banc-note-chaque-sortie-par-le-f1-de-ses-elemen.md) | Le banc note chaque sortie par le F1 de ses éléments justes en tous leurs champs, et une sortie hors schéma vaut zéro |
| [ADR-0015](../memory/decisions/ADR-0015-l-ia-passe-par-une-couche-fournisseur-a-deux-nivea.md) | L'IA passe par une couche fournisseur à deux niveaux, le téléphone d'abord, sinon un fournisseur cloud avec la clé de l'utilisateur ; remplacée par ADR-0016 |
| [ADR-0016](../memory/decisions/ADR-0016-l-ia-passe-par-une-couche-fournisseur-a-trois-nive.md) | L'IA passe par une couche fournisseur à trois niveaux : le téléphone, puis le cloud avec la clé de l'utilisateur, et plus tard un serveur auto-hébergé |
| [ADR-0017](../memory/decisions/ADR-0017-l-app-s-ecrit-en-kotlin-avec-compose-multiplatform.md) | L'app s'écrit en Kotlin avec Compose Multiplatform, et le modèle du téléphone est Gemma 4 E2B par LiteRT-LM |
| [ADR-0018](../memory/decisions/ADR-0018-l-app-tient-dans-trois-modules-gradle-sous-app-dom.md) | L'app tient dans trois modules Gradle sous app/ : domaine, ecrans et android |
| [ADR-0019](../memory/decisions/ADR-0019-l-app-vit-seule-sur-le-telephone-un-serveur-auto-h.md) | L'app vit seule sur le téléphone ; un serveur auto-hébergé optionnel viendra en phase 4, sans priorité |
| [ADR-0020](../memory/decisions/ADR-0020-les-quantites-du-domaine-se-calculent-en-virgule-f.md) | Les quantités du domaine se calculent en virgule flottante ; un reste sous un millionième d'unité vaut zéro |
| [ADR-0021](../memory/decisions/ADR-0021-deux-annulations-du-meme-mouvement-comptent-pour-u.md) | Deux annulations du même mouvement comptent pour une |
| [ADR-0022](../memory/decisions/ADR-0022-une-variante-d-usage-est-un-aliment-de-plus-au-ref.md) | Une variante d'usage est un aliment de plus au référentiel, sans mécanisme dédié |
| [ADR-0023](../memory/decisions/ADR-0023-le-stockage-local-est-une-base-sqlite-ecrite-par-s.md) | Le stockage local est une base SQLite écrite par SQLDelight, dans un module à part, qui refuse elle-même de changer un mouvement |
| [ADR-0024](../memory/decisions/ADR-0024-le-referentiel-d-aliments-part-de-donnees-libres-d.md) | Le référentiel d'aliments part de données libres de tout droit : FoodKeeper pour les durées, FoodData Central pour les masses, et le projet écrit le reste |
| [ADR-0025](../memory/decisions/ADR-0025-le-referentiel-d-aliments-est-un-fichier-d-une-lig.md) | Le référentiel d'aliments est un fichier d'une ligne par aliment, dont chaque chiffre se recalcule depuis un extrait de sa source gardé au dépôt |
| [ADR-0026](../memory/decisions/ADR-0026-le-code-de-justcook-est-sous-agpl-v3.md) | Le code de JustCook est sous AGPL v3 |
| [ADR-0027](../memory/decisions/ADR-0027-la-base-suit-le-referentiel-a-chaque-ouverture-de.md) | La base suit le référentiel à chaque ouverture de l'app, par comparaison, et un aliment retiré garde sa ligne |
| [ADR-0028](../memory/decisions/ADR-0028-un-aliment-livre-garde-sur-l-appareil-sa-dimension.md) | Un aliment livré garde sur l'appareil sa dimension et son conditionnement type ; en changer la dimension demande une autre clé |
| [ADR-0029](../memory/decisions/ADR-0029-l-aliment-d-un-produit-scanne-se-devine-par-une-re.md) | L'aliment d'un produit scanné se devine par une règle, en comparant les mots de sa fiche Open Food Facts aux noms du référentiel |
| [ADR-0030](../memory/decisions/ADR-0030-l-age-d-un-lot-repart-du-jour-ou-il-entre-au-conge.md) | L'âge d'un lot repart du jour où il entre au congélateur ou en sort |
| [ADR-0031](../memory/decisions/ADR-0031-un-produit-compte-dans-une-autre-unite-devient-un.md) | Un produit compté dans une autre unité devient un autre produit, et l'ancien reste à ses lots |
| [ADR-0032](../memory/decisions/ADR-0032-open-food-facts-se-lit-par-un-module-a-part-app-co.md) | Open Food Facts se lit par un module à part, app/connecteurs, avec le client HTTP d'Android et un quota tenu dans l'app |
| [ADR-0033](../memory/decisions/ADR-0033-les-codes-barres-se-lisent-par-zxing-cpp-sur-les-i.md) | Les codes-barres se lisent par zxing-cpp sur les images de CameraX, et la construction refuse toute bibliothèque qui envoie des mesures d'usage |
| [ADR-0034](../memory/decisions/ADR-0034-l-ouverture-et-la-confiance-d-un-lot-se-relisent-d.md) | L'ouverture et la confiance d'un lot se relisent de son journal, à chaque mouvement écrit ou annulé |
| [ADR-0035](../memory/decisions/ADR-0035-les-versions-de-developpement-portent-une-cle-du-d.md) | Les versions de développement portent une clé du dépôt, publique, qui ne signe jamais une version publiée |
| [ADR-0036](../memory/decisions/ADR-0036-dans-les-ecrans-toute-chaine-est-tenue-pour-un-tex.md) | Dans les écrans, toute chaîne est tenue pour un texte affiché, et refusée, sauf celles qu'une liste nomme |
