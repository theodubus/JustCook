# Spécification : le banc d'essai de l'IA

Le banc rejoue un corpus annoté contre un fournisseur d'IA et rend un score
par tâche. Il sert à choisir un modèle ou un prompt sur une mesure, et à
voir qu'un changement dégrade une tâche
([ADR-0008](../../memory/decisions/ADR-0008-un-banc-d-essai-de-l-ia-versionne-dans-le-depot-ju.md)).
La façon de noter est fixée par
[ADR-0014](../../memory/decisions/ADR-0014-le-banc-note-chaque-sortie-par-le-f1-de-ses-elemen.md) ;
le code est sous `src/banc_ia`.

## Les tâches et leurs schémas

Une tâche d'IA a un schéma JSON qui fixe sa sortie
([ADR-0016](../../memory/decisions/ADR-0016-l-ia-passe-par-une-couche-fournisseur-a-trois-nive.md)).
Les schémas vivent sous ia/taches, un fichier `<tâche>.schema.json` par
tâche. Leur version est dans leur `$id`, comme `urn:justcook:tache:ticket:1`.

| Tâche | Schéma | Ce qu'elle rend |
| --- | --- | --- |
| `ticket` | [ticket.schema.json](../../ia/taches/ticket.schema.json) | l'enseigne, la date, et une ligne par aliment : libellé imprimé, aliment, nombre, conditionnement |
| `photo-produits` | [photo-produits.schema.json](../../ia/taches/photo-produits.schema.json) | un produit par article distinct : aliment, marque, nombre, conditionnement, niveau |

Dans les deux schémas :
- **L'aliment** est un nom en français, au singulier, sans marque. Il vaut
  `null` si l'IA ne reconnaît pas l'article ; l'app le rapproche ensuite
  du référentiel par ses noms et ses synonymes.
- **Le conditionnement** est donné tel qu'imprimé, en `g`, `kg`, `ml`,
  `cl`, `l` ou `piece`. La conversion en unités de base est une règle du
  code.

Ces schémas sont une version 1, pour le banc de la phase 0. La
spécification de chaque saisie (B-0034 pour le ticket) pourra les faire
évoluer, en changeant leur version.

**Le sous-ensemble de JSON Schema.** Les seuls mots admis sont :
- `type` (avec ses sept types), `enum`, `anyOf` ;
- `properties`, `required`, `additionalProperties` (booléen) ;
- `items`, `minItems`, `maxItems` ;
- `minLength`, `maxLength`, `pattern` ;
- `minimum`, `maximum`, `exclusiveMinimum` ;
- `$ref` vers `#/$defs/<nom>`, avec `$defs` à la racine ;
- et les annotations `$schema`, `$id`, `title`, `description`.

Un autre mot fait refuser le schéma : rien n'est ignoré en silence.

## Le corpus annoté

Sous banc/corpus, un dossier par tâche. Chaque entrée y est une photo,
`<id>.jpg` (ou `.jpeg`, `.png`, `.webp`), et son annotation `<id>.json`.
L'identifiant est une clé (`0001`, `ticket-lidl-1`). Un README.md peut
s'ajouter à la racine du corpus ; tout autre fichier est un défaut.

| Champ | Type | Rôle |
| --- | --- | --- |
| `format` | entier, `1` | la version de ce format |
| `tache` | clé | la tâche, celle du dossier |
| `entree` | texte | le nom de la photo : `<id>` et une extension admise ; elle existe à côté |
| `attendu` | objet | la sortie juste, qui suit le schéma de la tâche |
| `note` ? | texte | ce qu'un annotateur doit savoir de l'entrée |

Le JSON est strict : une clé en double, `NaN` ou `Infinity` le rendent
invalide. Une photo sans annotation est un défaut. Les photos sont des
données personnelles : seul Théo choisit ce qui entre au corpus, carte de
fidélité et adresse masquées (B-0017).

Un exemple d'annotation, celle d'une entrée `0001` de la tâche `ticket` :

```json
{
  "format": 1,
  "tache": "ticket",
  "entree": "0001.jpg",
  "attendu": {
    "enseigne": "Lidl",
    "date": "2026-11-02",
    "lignes": [
      {"libelle": "CR FR EP 30% 20CL", "aliment": "crème fraîche épaisse", "nombre": 1, "conditionnement": {"valeur": 20, "unite": "cl"}},
      {"libelle": "BANANES", "aliment": "banane", "nombre": 1, "conditionnement": {"valeur": 0.832, "unite": "kg"}}
    ]
  }
}
```

## La note

Une sortie se lit en JSON strict, puis se valide par le schéma de sa
tâche. Une sortie qui échoue, qui n'est pas du JSON ou qui sort du schéma
**vaut 0**, et compte comme un rejet.

Sinon, son score est le **F1** entre les éléments attendus et les éléments
rendus, comptés en multiensemble. Les éléments sont les lignes du ticket,
ou les produits de la photo. Un élément est juste s'il l'est en tous ses
champs notés :

| Tâche | Champs notés | Non notés |
| --- | --- | --- |
| `ticket` | aliment, nombre, conditionnement | libellé imprimé |
| `photo-produits` | aliment, nombre, conditionnement, niveau | marque |

Avant de comparer :
- un nom d'aliment perd ses accents, sa casse et ses espaces en trop ;
- un conditionnement se ramène en g, ml ou pièce (20 cl comme 200 ml).

Deux listes vides donnent 1.

Le score d'une tâche est la moyenne de ses entrées. Deux mesures d'appoint
s'y ajoutent, qui ne décident rien :
- `aliments` : le F1 des seuls aliments ;
- `en-tete` : pour le ticket, la part juste de l'enseigne et de la date.

## Les fournisseurs

Un fournisseur est un objet qui a une méthode `executer(tache, photo)`, et
qui rend le texte de la sortie. Le banc en connaît deux sortes :

- `rejeu` relit des sorties déjà produites ailleurs : sur le téléphone de
  référence, ou sur une machine qui a le modèle ou la clé. Il les lit dans
  `<dossier>/<tâche>/<id>.json`, sans réseau ni clé
  ([ADR-0010](../../memory/decisions/ADR-0010-les-donnees-restent-sur-l-appareil-aucune-telemetr.md)).
- `module:fabrique` désigne une fabrique Python, appelée sans argument,
  qui rend un fournisseur. Les fournisseurs réels viendront avec la couche
  fournisseur et les prompts des tâches.

## Les commandes

```sh
PYTHONPATH=src python3 -m banc_ia verifier
PYTHONPATH=src python3 -m banc_ia noter --fournisseur rejeu --sorties sorties/
```

- **`verifier`** contrôle la forme des schémas et du corpus. Elle rend 1
  s'il y a un défaut, 0 sinon.
- **`noter`** ne note qu'un corpus sans défaut. Elle imprime une ligne par
  tâche, puis chaque rejet avec son motif :

  ```text
  ticket : score 0.873 sur 30 entrée(s), 2 rejet(s) ; aliments 0.912, en-tete 0.950
  ```

  Elle prend aussi :
  - `--tache` pour se limiter à une tâche ;
  - `--rapport <fichier>` pour écrire le détail en JSON ;
  - `--corpus` et `--schemas` pour changer de dossiers.

  Elle rend 2 si le fournisseur ne se charge pas.

En CI, les tests pytest vérifient la forme des schémas et du corpus du
dépôt, sans fournisseur, sans réseau et sans clé : un schéma ou une
annotation mal formés font échouer la CI.

## Ce que le banc laisse de côté

- Le corpus lui-même : 30 tickets et 30 photos annotés, que Théo choisit
  (B-0017).
- Les fournisseurs réels (le téléphone, le cloud, plus tard l'auto-hébergé) et les prompts des
  tâches.
- Les tâches des phases suivantes : commande vocale, import de recette,
  requête du soir, recette générée.
- La justesse du libellé imprimé, qui se mesurera avec les correspondances
  apprises.
