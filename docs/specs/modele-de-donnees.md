# Spécification : le modèle de données

Les entités de l'[architecture](../architecture.md), champ par champ, avant
tout code. Elles appliquent trois décisions acceptées : le stock tiré d'un
journal de mouvements
([ADR-0004](../../memory/decisions/ADR-0004-le-stock-est-la-somme-d-un-journal-de-mouvements-e.md)),
l'aliment séparé du produit et la quantité précise ou en niveau
([ADR-0005](../../memory/decisions/ADR-0005-l-aliment-canonique-est-separe-du-produit-et-une-q.md)),
la confiance calculée
([ADR-0006](../../memory/decisions/ADR-0006-chaque-lot-porte-une-confiance-qui-baisse-avec-le.md)).
Rien ici ne dépend du framework mobile : ce sont des types, pas des classes.
Les règles qui calculent sur ces données (stock, conversions, DLC,
confiance) ont chacune leur spécification, en B-0015.

## Règles communes

- **Identité.** Toute entité a un `id` UUID. Ceux que l'app crée sont des
  UUID v7, ordonnés dans le temps. Ceux du référentiel d'aliments livré avec
  l'app sont des UUID v5, tirés de leur clé (`beurre-doux`) dans un espace
  de noms propre à JustCook, fixé une fois pour toutes
  (`43bb75c2-5eb1-4bf1-a325-8bcd07a11268`) : le même aliment a le même
  identifiant sur tous les appareils.
- **Dates.** Un instant est en UTC, au format ISO 8601 (`cree_le`,
  `modifie_le`, `horodatage`). Une date de péremption ou d'achat est une
  date civile, sans heure.
- **Versions.** Toute entité, sauf le mouvement, porte `cree_le`,
  `modifie_le` et `supprime_le` (vide tant qu'elle existe) : une
  suppression laisse une trace, pour que la synchronisation la propage. La
  règle de fusion se décide avec la synchronisation (B-0007).
- **Le mouvement est immuable** : il a son `id`, et sa date
  `enregistre_le` lui tient lieu de création et de modification, puisqu'il
  ne change jamais ; ni `modifie_le`, ni suppression : une erreur se corrige
  par un mouvement nouveau.
- **Textes.** Aucun texte affiché n'est stocké en dur : un nom d'aliment
  est un dictionnaire par langue (`{"fr": "beurre doux"}`), une catégorie
  ou un rayon est une clé que le catalogue traduit
  ([ADR-0011](../../memory/decisions/ADR-0011-aucun-texte-en-dur-interface-unites-et-noms-d-alim.md)).

## Les types de valeur

**Quantité** : soit précise, soit un niveau, jamais les deux.

| Forme | Champs | Exemple |
| --- | --- | --- |
| précise | `valeur` (décimal ≥ 0), `unite` (`g`, `ml` ou `piece`) | `{"valeur": 250, "unite": "g"}` |
| niveau | `niveau` (`plein`, `entame`, `presque-fini`) | `{"niveau": "entame"}` |

Les seules unités stockées sont les trois unités de base. Une cuillère, une
tasse ou un litre se convertissent à la saisie, par les règles de
conversion ; l'affichage choisit l'unité lisible.

**Estimer un niveau en quantité** (proposé) : la fraction s'applique au
conditionnement du lot, ou, à défaut, au conditionnement type de l'aliment.

| Niveau | Fraction estimée |
| --- | --- |
| `plein` | 100 % |
| `entame` | 50 % |
| `presque-fini` | 15 % |

**Énumérations.**

| Nom | Valeurs |
| --- | --- |
| Emplacement | `frigo`, `placard`, `congelateur` |
| Dimension | `masse`, `volume`, `piece` |
| Source | `ticket`, `photo`, `code-barres`, `voix`, `recette`, `estimation`, `reconciliation`, `saisie` |
| Allergène | les 14 de la réglementation européenne : `gluten`, `crustaces`, `oeufs`, `poissons`, `arachides`, `soja`, `lait`, `fruits-a-coque`, `celeri`, `moutarde`, `sesame`, `sulfites`, `lupin`, `mollusques` |
| Étiquette de régime | `vegetarien`, `vegan`, `sans-gluten`, `sans-lactose`, `halal`, `casher` ; la liste s'étend |

## Les entités

Chaque table liste les champs propres à l'entité ; `id`, `cree_le`,
`modifie_le` et `supprime_le` s'y ajoutent, sauf pour le mouvement, qui
n'ajoute que son `id`. Un champ marqué « ? » est facultatif ; « clé » est un
identifiant lisible que le catalogue traduit.

### Aliment (phase 0)

La notion canonique, indépendante de la marque.

| Champ | Type | Rôle |
| --- | --- | --- |
| `cle` | texte | identifiant lisible du référentiel (`beurre-doux`) ; vide pour un aliment créé par l'utilisateur |
| `noms` | nom par langue | le nom affiché ; le français est exigé |
| `synonymes` | listes de textes par langue | ce que la voix ou un ticket peut dire pour lui |
| `categorie` | clé | la catégorie (`viande-hachee`), qui fixe la vitesse de perte de confiance, la conservation par défaut, et si l'aliment est cher |
| `rayon` | clé | le regroupement de la liste de courses |
| `dimension` | Dimension | l'unité de base de son stock |
| `densite_g_par_ml` ? | décimal | conversion entre masse et volume |
| `poids_piece_g` ? | décimal | conversion entre pièce et masse (un œuf ≈ 60 g) |
| `equivalences` ? | liste de {`mesure`, Quantité} | les mesures de cuisine (une cuillère à soupe de farine ≈ 10 g) |
| `conditionnement_type` ? | Quantité précise | l'achat le plus courant, pour estimer un niveau |
| `conservation` ? | par Emplacement : {`ferme_jours_min`, `ferme_jours_max`, `ouvert_jours` ?}, en entiers | la DLC estimée ; à défaut, celle de sa catégorie |
| `etiquettes_regime` | liste d'Étiquettes de régime | prêtes dès la phase 0, appliquées plus tard |
| `allergenes` | liste d'Allergènes | idem |
| `origine` | `referentiel` ou `utilisateur` | |

Une catégorie n'est pas une entité : c'est une clé du référentiel livré
avec l'app (B-0026), qui lui donne sa conservation par défaut, sa vitesse
de perte de confiance, et une marque « chère » (viandes, poissons,
fromages) pour la règle des questions du jour. Un aliment du référentiel a
sa propre conservation ; un aliment créé par l'utilisateur prend celle de
sa catégorie.

### Produit (phase 0)

Un article du commerce, rattaché à un aliment.

| Champ | Type | Rôle |
| --- | --- | --- |
| `aliment_id` | UUID | l'aliment qu'il est |
| `code_barres` ? | texte | EAN-13 ou EAN-8 |
| `marque` ? | texte | |
| `libelle` ? | texte | le nom sur l'emballage |
| `conditionnement` ? | Quantité précise | 250 g, 20 cl convertis en 200 ml |
| `unites_par_paquet` ? | entier | les portions du paquet : quatre pour « 4 x 125 g » ([vue du stock](vue-du-stock.md)) |
| `off` ? | {`code`, `lu_le`} | le lien vers Open Food Facts, pour l'attribution |

### Lot (phase 0)

Ce qui est physiquement là. Sa quantité ne s'y stocke pas : elle se calcule
depuis ses mouvements.

| Champ | Type | Rôle |
| --- | --- | --- |
| `aliment_id` | UUID | |
| `produit_id` ? | UUID | quand le produit est connu |
| `emplacement` | Emplacement | |
| `mode` | `precis` ou `niveau` | la forme dans laquelle son stock se compte et s'affiche |
| `achete_le` ? | date | |
| `dlc` ? | date | |
| `dlc_nature` ? | `reelle` ou `estimee` | une photo de la date la rend réelle |
| `ouvert_le` ? | date | raccourcit la DLC estimée |
| `garde_depuis` ? | date | le jour où il est entré au congélateur, ou en est sorti : sa durée en repart ([ADR-0030](../../memory/decisions/ADR-0030-l-age-d-un-lot-repart-du-jour-ou-il-entre-au-conge.md)) |
| `question_le` ? | date | le jour où l'app a demandé, pour la dernière fois, ce qu'il en reste |
| `confirme_le` | instant | la dernière confirmation, d'où la confiance se calcule |
| `confirme_par` | Source | la source de cette confirmation |

`ouvert_le`, `confirme_le` et `confirme_par` se relisent du journal à chaque mouvement
écrit ou annulé
([ADR-0034](../../memory/decisions/ADR-0034-l-ouverture-et-la-confiance-d-un-lot-se-relisent-d.md)).

« Douteux », « presse » et la confiance ne sont pas des champs : le domaine
les calcule, à l'heure qu'on lui donne. Un mouvement d'une autre forme que
le lot (100 g pris dans une crème « entamée ») se convertit par la table
des niveaux ; la règle exacte est celle du stock (B-0015).

### Mouvement (phase 0)

Une entrée immuable du journal d'un lot.

| Champ | Type | Rôle |
| --- | --- | --- |
| `lot_id` | UUID | |
| `type` | voir plus bas | |
| `quantite` ? | Quantité | absente pour une confirmation ou une annulation ; pour une consommation ou une perte, absente veut dire tout ce qui reste |
| `annule_id` ? | UUID | le mouvement qu'une annulation défait |
| `source` | Source | |
| `auteur_id` | UUID | le membre qui l'a fait |
| `appareil_id` | UUID | l'appareil où il a été saisi, tiré au premier lancement de l'app sur cet appareil |
| `horodatage` | instant | quand la chose a eu lieu (« hier soir ») |
| `enregistre_le` | instant | quand il a été écrit |
| `realisation_id` ? | UUID | la recette cuisinée qui l'a produit |

| Type | Sens de `quantite` |
| --- | --- |
| `ajout` | ce qui entre |
| `consommation` | ce qui sort, mangé ; absente, le lot est fini (« j'ai fini le lait ») |
| `perte` | ce qui sort, jeté (compté par la mesure O4) ; absente, tout le lot est jeté (« j'ai jeté la salade ») |
| `ajustement` | la quantité ou le niveau constaté, qui remplace le calcul |
| `confirmation` | aucune : le stock calculé est confirmé tel quel |
| `annulation` | aucune : le mouvement `annule_id` ne compte plus |

### Correspondance (phase 1)

Un libellé de ticket appris, par enseigne.

| Champ | Type | Rôle |
| --- | --- | --- |
| `enseigne` | clé | |
| `libelle` | texte | le libellé normalisé (« CR FR EP 30% 20CL ») |
| `aliment_id` | UUID | |
| `produit_id` ? | UUID | |
| `confirmations` | entier | combien de fois l'utilisateur l'a validée |

### Recette, ingrédient et réalisation (phase 2)

**Recette**

| Champ | Type | Rôle |
| --- | --- | --- |
| `titre` | texte | dans la langue de la recette |
| `langue` | code de langue (`fr`) | |
| `origine` | `saisie`, `import`, `recherche` ou `generee` | d'où elle vient ; une recette générée est marquée comme telle |
| `favori` | booléen | dans la bibliothèque |
| `url` ? | texte | la page d'un import ou d'une recherche |
| `portions` | entier | les portions de la recette telle qu'écrite |
| `temps_actif_min` ? | entier | |
| `temps_total_min` ? | entier | |
| `etapes` | liste de textes | |
| `etiquettes` | liste de clés | ce qui la décrit pour la requête du soir (`plat-chaud`) |
| `note` ? | texte | ce que l'utilisateur en dit |

**Ingrédient de recette**

| Champ | Type | Rôle |
| --- | --- | --- |
| `recette_id` | UUID | |
| `aliment_id` | UUID | une recette ne parle que d'aliments |
| `quantite` ? | Quantité précise | absente pour « selon le goût » |
| `optionnel` | booléen | |
| `remplacable_par` | liste d'UUID d'aliments | |
| `ordre` | entier | |

**Réalisation** : l'historique « déjà fait », et l'origine des mouvements de
consommation.

| Champ | Type | Rôle |
| --- | --- | --- |
| `recette_id` | UUID | |
| `horodatage` | instant | quand elle a été cuisinée |
| `portions` | entier | |
| `note` ? | texte | |

### Plan de repas et article de courses (phase 3)

**Plan de repas**

| Champ | Type | Rôle |
| --- | --- | --- |
| `date` | date | le jour du repas |
| `recette_id` | UUID | |
| `portions` | entier | |
| `statut` | `prevu`, `fait` ou `saute` | |

**Article de courses**

| Champ | Type | Rôle |
| --- | --- | --- |
| `aliment_id` | UUID | une liste de courses ne parle que d'aliments |
| `quantite` ? | Quantité précise | |
| `raison` | `plan`, `recurrence` ou `manuel` | ce que l'article dit de lui |
| `etat` | `a-acheter`, `achete` ou `retire` | |
| `bring` ? | {`id_externe` texte, `synchronise_le` instant} | son double dans Bring! |

### Foyer et membre (dès la phase 0, partagés en phase 4)

Un foyer et un membre existent dès la première ouverture, implicites, pour
que chaque mouvement ait un auteur ; le partage de la phase 4 n'ajoute que
d'autres membres.

**Foyer**

| Champ | Type | Rôle |
| --- | --- | --- |
| `nom` ? | texte | |
| `couverts_defaut` | entier | le nombre de couverts d'une requête du soir |

**Membre**

| Champ | Type | Rôle |
| --- | --- | --- |
| `foyer_id` | UUID | |
| `nom` ? | texte | |
| `aversions` | liste d'UUID d'aliments | |
| `regimes` | liste d'Étiquettes de régime | |
| `allergies` | liste d'Allergènes | |

### Mesure (phase 1)

Les mesures des objectifs, gardées sur l'appareil.

| Champ | Type | Rôle |
| --- | --- | --- |
| `objectif` | `o1`, `o2` ou `o3` | |
| `canal` ? | Source | pour O2 |
| `debut` ?, `fin` ? | instants | pour O1 et O2 |
| `lots_tires` ? | liste de {`lot_id` UUID, `juste` booléen} | pour le contrôle O3 |

La mesure O4 n'a pas d'entité : elle compte les mouvements `perte`.

## Ce que ce modèle laisse de côté

- Le prix, que la spécification met hors périmètre. La règle des
  questions du jour (spécification, phase 1, et ADR-0006) vise pourtant les
  lots « chers » : « cher » se lit donc par la catégorie de l'aliment, pas
  par un prix.
- La règle de fusion de la synchronisation (B-0007).
- Les valeurs nutritionnelles, plus tard.

## Questions tranchées par l'approbation

- Les fractions des niveaux (100 %, 50 %, 15 %).
- Les UUID v7 et v5.
- Les listes d'emplacements, de sources et d'étiquettes de régime.
- Les deux instants du mouvement : quand la chose a eu lieu, quand elle a
  été écrite.
- Une consommation ou une perte sans quantité : tout ce qui reste du lot.
- Trois écarts avec l'architecture, qui changera avec l'approbation : le
  foyer et le membre implicites dès la phase 0, et non en phase 4 ; deux
  entités qu'elle ne nomme pas, la réalisation et la mesure.
- « Cher » lu par la catégorie, faute de prix.
