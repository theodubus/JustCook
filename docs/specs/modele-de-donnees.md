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
  l'app sont des UUID v5, tirés de leur clé (`beurre-doux`) : le même
  aliment a le même identifiant sur tous les appareils.
- **Dates.** Un instant est en UTC, au format ISO 8601 (`cree_le`,
  `modifie_le`, `horodatage`). Une date de péremption ou d'achat est une
  date civile, sans heure.
- **Versions.** Toute entité, sauf le mouvement, porte `cree_le`,
  `modifie_le` et `supprime_le` (vide tant qu'elle existe) : une
  suppression laisse une trace, pour que la synchronisation la propage. La
  règle de fusion se décide avec la synchronisation (B-0007).
- **Le mouvement est immuable** : ni `modifie_le`, ni suppression ; une
  erreur se corrige par un mouvement nouveau.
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
`modifie_le` et `supprime_le` s'y ajoutent, sauf pour le mouvement. Un champ
marqué « ? » est facultatif.

### Aliment (phase 0)

La notion canonique, indépendante de la marque.

| Champ | Type | Rôle |
| --- | --- | --- |
| `cle` | texte | identifiant lisible du référentiel (`beurre-doux`) ; vide pour un aliment créé par l'utilisateur |
| `noms` | nom par langue | le nom affiché ; le français est exigé |
| `synonymes` | listes de textes par langue | ce que la voix ou un ticket peut dire pour lui |
| `categorie` | clé | la catégorie qui fixe la conservation et la vitesse de perte de confiance (`viande-hachee`) |
| `rayon` | clé | le regroupement de la liste de courses |
| `dimension` | Dimension | l'unité de base de son stock |
| `densite_g_par_ml` ? | décimal | conversion entre masse et volume |
| `poids_piece_g` ? | décimal | conversion entre pièce et masse (un œuf ≈ 60 g) |
| `equivalences` ? | liste de {`mesure`, Quantité} | les mesures de cuisine (une cuillère à soupe de farine ≈ 10 g) |
| `conditionnement_type` ? | Quantité précise | l'achat le plus courant, pour estimer un niveau |
| `conservation` | par Emplacement : {`ferme_jours_min`, `ferme_jours_max`, `ouvert_jours` ?} | la DLC estimée |
| `etiquettes_regime` | liste d'Étiquettes de régime | prêtes dès la phase 0, appliquées plus tard |
| `allergenes` | liste d'Allergènes | idem |
| `origine` | `referentiel` ou `utilisateur` | |

### Produit (phase 0)

Un article du commerce, rattaché à un aliment.

| Champ | Type | Rôle |
| --- | --- | --- |
| `aliment_id` | UUID | l'aliment qu'il est |
| `code_barres` ? | texte | EAN-13 ou EAN-8 |
| `marque` ? | texte | |
| `libelle` ? | texte | le nom sur l'emballage |
| `conditionnement` ? | Quantité précise | 250 g, 20 cl convertis en 200 ml |
| `unites_par_paquet` ? | entier | un pack de six œufs |
| `off` ? | {`code`, `lu_le`} | le lien vers Open Food Facts, pour l'attribution |

### Lot (phase 0)

Ce qui est physiquement là. Sa quantité ne s'y stocke pas : elle se calcule
depuis ses mouvements.

| Champ | Type | Rôle |
| --- | --- | --- |
| `aliment_id` | UUID | |
| `produit_id` ? | UUID | quand le produit est connu |
| `emplacement` | Emplacement | |
| `mode` | `precis` ou `niveau` | la forme de ses quantités |
| `achete_le` ? | date | |
| `dlc` ? | date | |
| `dlc_nature` ? | `reelle` ou `estimee` | une photo de la date la rend réelle |
| `ouvert_le` ? | date | raccourcit la DLC estimée |
| `confirme_le` | instant | la dernière confirmation, d'où la confiance se calcule |
| `confirme_par` | Source | la source de cette confirmation |

« Douteux », « presse » et la confiance ne sont pas des champs : le domaine
les calcule, à l'heure qu'on lui donne.

### Mouvement (phase 0)

Une entrée immuable du journal d'un lot.

| Champ | Type | Rôle |
| --- | --- | --- |
| `lot_id` | UUID | |
| `type` | voir plus bas | |
| `quantite` ? | Quantité | absente pour une confirmation ou une annulation |
| `annule_id` ? | UUID | le mouvement qu'une annulation défait |
| `source` | Source | |
| `auteur_id` | UUID | le membre qui l'a fait |
| `appareil_id` | UUID | l'appareil où il a été saisi |
| `horodatage` | instant | quand la chose a eu lieu (« hier soir ») |
| `enregistre_le` | instant | quand il a été écrit |
| `realisation_id` ? | UUID | la recette cuisinée qui l'a produit |

| Type | Sens de `quantite` |
| --- | --- |
| `ajout` | ce qui entre |
| `consommation` | ce qui sort, mangé |
| `perte` | ce qui sort, jeté (compté par la mesure O4) |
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

| Entité | Champs |
| --- | --- |
| Recette | `titre`, `langue`, `source` (`favori`, `import`, `generee`), `url` ?, `portions`, `temps_actif_min` ?, `temps_total_min` ?, `etapes` (liste de textes), `etiquettes`, `note` ? |
| Ingrédient de recette | `recette_id`, `aliment_id`, `quantite` ? (absente pour « selon le goût »), `optionnel`, `remplacable_par` (liste d'aliments), `ordre` |
| Réalisation | `recette_id`, `horodatage`, `portions`, `note` ? : l'historique « déjà fait », et la source des mouvements de consommation |

### Plan de repas et article de courses (phase 3)

| Entité | Champs |
| --- | --- |
| Plan de repas | `date`, `recette_id`, `portions`, `statut` (`prevu`, `fait`, `saute`) |
| Article de courses | `aliment_id`, `quantite` ?, `raison` (`plan`, `recurrence`, `manuel`), `etat` (`a-acheter`, `achete`, `retire`), `bring` ? : {`id_externe`, `synchronise_le`} |

### Foyer et membre (dès la phase 0, partagés en phase 4)

Un foyer et un membre existent dès la première ouverture, implicites, pour
que chaque mouvement ait un auteur ; le partage de la phase 4 n'ajoute que
d'autres membres.

| Entité | Champs |
| --- | --- |
| Foyer | `nom` ?, `couverts_defaut` |
| Membre | `foyer_id`, `nom` ?, `aversions` (liste d'aliments), `regimes` (liste d'Étiquettes de régime), `allergies` (liste d'Allergènes) |

### Mesure (phase 1)

Les mesures des objectifs, gardées sur l'appareil.

| Champ | Type | Rôle |
| --- | --- | --- |
| `objectif` | `o1`, `o2` ou `o3` | |
| `canal` ? | Source | pour O2 |
| `debut`, `fin` | instants | pour O1 et O2 |
| `lots_tires` ? | liste de {`lot_id`, `juste`} | pour le contrôle O3 |

La mesure O4 n'a pas d'entité : elle compte les mouvements `perte`.

## Ce que ce modèle laisse de côté

- Le prix, hors périmètre : un lot « cher » ne se connaît pas ; les
  questions du jour retiennent les lots frais ou entamés et peu sûrs.
- La règle de fusion de la synchronisation (B-0007).
- Les valeurs nutritionnelles, plus tard.

## Questions tranchées par l'approbation

Les fractions des niveaux (100 %, 50 %, 15 %), les UUID v7 et v5, les
listes d'emplacements, de sources et d'étiquettes, le foyer et le membre
implicites dès la phase 0, et les deux instants du mouvement (quand la
chose a eu lieu, quand elle a été écrite).
