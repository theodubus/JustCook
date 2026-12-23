# Spécification : la date de péremption d'un lot, et ce qui presse

Chaque lot a une DLC : réelle si elle a été lue sur l'emballage, sinon
estimée par la conservation de son aliment
([modèle de données](modele-de-donnees.md)). Un lot périmé devient
douteux ; il n'est jamais supprimé. Les cas sont dans
[dlc.cas.json](dlc.cas.json).

## Ce que fait la règle

| Entrée | Rôle |
| --- | --- |
| `fuseau` | le fuseau de l'utilisateur (`Europe/Paris`) |
| `lot` | `emplacement`, `achete_le`, `ouvert_le` ?, `dlc` ?, `dlc_nature` ? |
| `conservation` | par emplacement : `ferme_jours_min`, `ferme_jours_max`, `ouvert_jours` ? |

Elle rend :
- `dlc` : la date ;
- `nature` : `reelle` ou `estimee` ;
- `etat` : `ok`, `presse` ou `douteux`.

Le refus : `conservation-inconnue`. À défaut d'achat connu, la date du
premier ajout qui compte tient lieu de `achete_le` ; sans ajout, celle où le lot
a été créé.

## Les règles

1. Le jour se lit dans le fuseau de l'utilisateur : 23 h 30 UTC est déjà
   le lendemain à Paris.
2. Une DLC lue sur l'emballage fait foi tant que le lot est fermé ; le lot
   devient douteux le lendemain.
3. Sans DLC réelle :
   - la DLC estimée est la date d'achat plus la durée minimale de
     conservation fermé, à l'emplacement du lot ;
   - le doute vient après la date d'achat plus la durée maximale ;
   - sans durée connue pour cet emplacement, l'estimation est refusée.
4. Un lot presse dès deux jours avant sa DLC, et jusqu'au seuil du doute.
5. Ouvert, le lot se garde au plus sa durée de conservation ouvert, à
   compter de l'ouverture :
   - si cette date vient avant la DLC, elle la remplace, estimée, et le
     doute vient le lendemain ;
   - si elle vient seulement avant le seuil du doute, elle le remplace.
6. L'ouverture ne rallonge jamais la DLC. Sans durée de conservation
   ouvert, elle ne change rien.

Ces règles appliquent le cadrage : une DLC estimée par catégorie, corrigée
par une photo de la date, raccourcie à l'ouverture.

## Critères d'acceptation

- Chaque règle a au moins un cas, cas limites compris : péremption passée,
  produit ouvert, jour même, seuil du doute, fuseau.
- Tous les cas passent le vérificateur de forme, puis l'implémentation du
  domaine (B-0027).

## Ce que la règle laisse de côté

- Le passage d'un emplacement à l'autre (mettre la viande au congélateur) : c'est la
  [vue du stock](vue-du-stock.md), règles 18 à 20, qui le règle. Congelé ou décongelé,
  un lot se garde à compter de ce jour, `garde_depuis`, qui remplace `achete_le` ici.
- Les durées de conservation elles-mêmes, qui viennent du référentiel
  d'aliments (B-0026).
