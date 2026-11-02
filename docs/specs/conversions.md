# Spécification : les conversions d'unités par aliment

Une recette demande « 3 cuillères à soupe de farine », le stock compte des
grammes. Les conversions sont des règles du code, jamais de l'IA
([ADR-0005](../../memory/decisions/ADR-0005-l-aliment-canonique-est-separe-du-produit-et-une-q.md)) ;
elles se font à la saisie, et seules les unités de base se stockent
([modèle de données](modele-de-donnees.md)). Les cas sont dans
[conversions.cas.json](conversions.cas.json).

## Ce que fait la règle

Elle convertit une quantité vers une unité de base, avec ce que l'aliment
sait de lui-même.

| Entrée | Rôle |
| --- | --- |
| `quantite` | une quantité, en unité courante ou en mesure de cuisine, ou un niveau |
| `vers` | l'unité de base visée : `g`, `ml` ou `piece` |
| `aliment` | `densite_g_par_ml` ?, `poids_piece_g` ?, `equivalences` ?, `conditionnement_type` ? |
| `conditionnement` ? | le conditionnement du lot, pour estimer un niveau |

Elle rend `{"valeur", "unite"}`, à pleine précision : l'affichage arrondit.
Les refus : `conversion-impossible`, `unite-inconnue`,
`conditionnement-inconnu`, `quantite-invalide`.

## Les règles

1. Dans une même dimension, les facteurs sont fixes : 1 kg vaut 1000 g,
   1 mg vaut 0,001 g, 1 l vaut 1000 ml, 1 dl vaut 100 ml, 1 cl vaut 10 ml.
2. Entre volume et masse, la densité de l'aliment convertit : les grammes
   valent les millilitres fois la densité. Sans densité, la conversion est
   refusée, jamais devinée.
3. Entre pièce et masse, le poids d'une pièce convertit. Entre pièce et
   volume, le poids d'une pièce puis la densité convertissent. Sans poids
   d'une pièce, la conversion est refusée.
4. Une mesure de cuisine se lit d'abord dans les équivalences de
   l'aliment. Sans équivalence, la cuillère à soupe vaut 15 ml et la
   cuillère à café 5 ml. Une mesure ni standard ni connue de l'aliment est
   refusée.
5. Un niveau vaut sa fraction (100 % plein, 50 % entamé, 15 % presque fini)
   du conditionnement du lot, à défaut du conditionnement type de
   l'aliment. Il se convertit ensuite comme une quantité. Sans
   conditionnement, il ne s'estime pas.
6. Une quantité négative est refusée ; zéro se convertit en zéro.

## Critères d'acceptation

- Chaque règle a au moins un cas, et chaque refus le sien : densité
  absente, poids absent, mesure inconnue, conditionnement absent.
- Les cas qui calculent portent une tolérance de 0,001 : une
  implémentation en virgule flottante y trouve la même valeur.
- Tous les cas passent le vérificateur de forme, puis l'implémentation du
  domaine (B-0025).

## Ce que la règle laisse de côté

- L'affichage d'une quantité lisible (1,5 l plutôt que 1500 ml), qui
  relève des catalogues localisés
  ([ADR-0011](../../memory/decisions/ADR-0011-aucun-texte-en-dur-interface-unites-et-noms-d-alim.md)).
- Les mesures propres à un pays (tasse, once), qui viendront avec leurs
  langues : chacune s'ajoute à la table des mesures standard.
