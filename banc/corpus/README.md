# Le corpus du banc d'essai de l'IA

Un dossier par tâche (`ticket`, `photo-produits`). Chaque entrée y est une
photo, `<id>.jpg` (ou `.jpeg`, `.png`, `.webp`), et son annotation,
`<id>.json`. Le format, la façon de noter et les commandes sont décrits
dans la [spécification du banc](../../docs/specs/banc-d-essai.md).

Les photos sont des données personnelles : seul Théo choisit ce qui entre
ici, carte de fidélité et adresse masquées (ADR-0008). Le corpus de départ,
30 tickets et 30 photos de produits, est le sujet B-0017.

## Crédits et licences

Les photos de la tâche `photo-produits` viennent d'Open Food Facts, sous
licence Creative Commons Attribution, partage dans les mêmes conditions 3.0
(CC BY-SA 3.0) : elles sont l'œuvre de ses contributeurs, et chacune garde
le lien de sa fiche produit. Leur annotation dit ce qu'on lit sur la photo,
et non ce que dit la fiche : un poids absent de la face reste `null`.

| Entrée | Aliment | Fiche Open Food Facts |
| --- | --- | --- |
| `beurre-doux` | beurre doux | [3451790988677](https://world.openfoodfacts.org/product/3451790988677) |
| `biscotte` | biscotte | [3256220280051](https://world.openfoodfacts.org/product/3256220280051) |
| `cafe-moulu` | café moulu | [3187570015447](https://world.openfoodfacts.org/product/3187570015447) |
| `camembert` | camembert | [3228021170039](https://world.openfoodfacts.org/product/3228021170039) |
| `chocolat-noir` | chocolat à croquer | [3046920010047](https://world.openfoodfacts.org/product/3046920010047) |
| `compote-de-pomme` | compote de pomme | [3021769505602](https://world.openfoodfacts.org/product/3021769505602) |
| `corn-flakes` | corn flakes | [3159470000120](https://world.openfoodfacts.org/product/3159470000120) |
| `creme-fraiche-epaisse` | crème fraîche épaisse | [3155250001554](https://world.openfoodfacts.org/product/3155250001554) |
| `emmental-rape` | emmental râpé | [3228021170046](https://world.openfoodfacts.org/product/3228021170046) |
| `farine-de-ble` | farine de blé | [3450970120302](https://world.openfoodfacts.org/product/3450970120302) |
| `huile-d-olive` | huile d'olive | [6111099000254](https://world.openfoodfacts.org/product/6111099000254) |
| `jambon-blanc` | jambon blanc | [3154230809869](https://world.openfoodfacts.org/product/3154230809869) |
| `jus-d-orange` | jus d'orange | [3123349011227](https://world.openfoodfacts.org/product/3123349011227) |
| `lait-demi-ecreme` | lait demi-écrémé | [3248340054063](https://world.openfoodfacts.org/product/3248340054063) |
| `lardons-fumes` | lardons fumés | [3154230802280](https://world.openfoodfacts.org/product/3154230802280) |
| `lentilles-vertes` | lentilles vertes | [4056489032090](https://world.openfoodfacts.org/product/4056489032090) |
| `levure-chimique` | levure chimique | [8712100724572](https://world.openfoodfacts.org/product/8712100724572) |
| `moutarde-de-dijon` | moutarde de Dijon | [8720182556738](https://world.openfoodfacts.org/product/8720182556738) |
| `mozzarella` | mozzarella | [8000430138719](https://world.openfoodfacts.org/product/8000430138719) |
| `oeufs` | œuf | [3270190021179](https://world.openfoodfacts.org/product/3270190021179) |
| `pois-chiches` | pois chiches | [3083681085860](https://world.openfoodfacts.org/product/3083681085860) |
| `riz-basmati` | riz basmati | [3487400006721](https://world.openfoodfacts.org/product/3487400006721) |
| `sauce-tomate` | sauce tomate | [3478820023641](https://world.openfoodfacts.org/product/3478820023641) |
| `spaghetti` | spaghetti | [8076800195057](https://world.openfoodfacts.org/product/8076800195057) |
| `sucre-en-poudre` | sucre en poudre | [3165433714010](https://world.openfoodfacts.org/product/3165433714010) |
| `the-glace` | thé glacé | [3124480195326](https://world.openfoodfacts.org/product/3124480195326) |
| `thon-au-naturel` | thon au naturel | [3019081239626](https://world.openfoodfacts.org/product/3019081239626) |
| `tomates-pelees` | tomates pelées | [40879321](https://world.openfoodfacts.org/product/40879321) |
| `yaourt-a-la-grecque` | yaourt à la grecque | [3023291122005](https://world.openfoodfacts.org/product/3023291122005) |
