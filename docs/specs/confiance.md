# Spécification : la confiance d'un lot, et les questions du jour

Chaque lot porte une confiance, entre 0 et 1, qui baisse avec le temps et
remonte à chaque confirmation
([ADR-0006](../../memory/decisions/ADR-0006-chaque-lot-porte-une-confiance-qui-baisse-avec-le.md)).
Elle dit le doute de l'app (« probablement du beurre ») et choisit les
petites questions qui tiennent l'inventaire à jour. Théo les veut rares et
utiles (D-0023) : aucune notification, les questions à l'ouverture de
l'app, sur ce qui périme et a pu être fini, jamais chaque jour sur ce qui
se garde. Les cas sont dans [confiance.cas.json](confiance.cas.json) et
[questions-du-jour.cas.json](questions-du-jour.cas.json).

## La confiance d'un lot

| Entrée | Rôle |
| --- | --- |
| `lot.confirme_le` | l'instant de la dernière confirmation, explicite ou par un mouvement |
| `lot.confirme_par` | sa source |
| `demi_vie_jours` | la demi-vie de la catégorie de l'aliment, tirée du référentiel |

Elle rend :
- `confiance`, entre 0 et 1 ;
- `degre` : `sur`, `probable` ou `incertain`.

1. La confiance au moment d'une confirmation dépend de sa source :

   | Source | Confiance |
   | --- | --- |
   | code-barres, réconciliation | 1 |
   | ticket, saisie | 0,95 |
   | photo, voix | 0,9 |
   | recette cuisinée | 0,85 |
   | estimation | 0,6 |

2. La confiance baisse de moitié à chaque demi-vie de la catégorie de
   l'aliment, comptée en jours, fractions comprises ; au congélateur, c'est
   celle des surgelés, quel que soit l'aliment ([vue du stock](vue-du-stock.md)).
3. Une confirmation datée après l'heure donnée compte comme faite à cette
   heure.
4. Le degré est sûr à partir de 0,8, probable à partir de 0,5, incertain en
   dessous. L'app dit « probablement » d'un lot probable.

Les demi-vies proposées pour le référentiel :

| Catégorie | Demi-vie |
| --- | --- |
| frais : viande, poisson, salade | 3 jours |
| laitages, fruits et légumes | 7 jours |
| épicerie entamée | 30 jours |
| épicerie, conserves, surgelés | 60 à 180 jours |

## Les questions du jour

| Entrée | Rôle |
| --- | --- |
| `deja_posees_aujourdhui` | le nombre de questions déjà posées ce jour-là |
| `lots` | pour chacun : `id`, `confiance`, `demi_vie_jours`, `entame`, `cher` (marque de sa catégorie), `etat_dlc`, `derniere_question_le` ? |

Elle rend `questions` : les lots à demander, dans l'ordre.

5. Au plus cinq questions par jour, puisqu'un seul appui répond à toutes
   ([D-0064](../../memory/requests/D-0064-approuver-le-nouvel-ecran-ce-qu-il-reste-et-la-vue.md)) :
   la règle rend cinq moins celles déjà posées aujourd'hui, jamais moins de zéro.
6. Un lot dont le degré est sûr, confiance d'au moins 0,8, n'est pas
   demandé.
7. Un lot n'est demandé que s'il périme vite (demi-vie de 7 jours au plus),
   s'il est entamé ou s'il est cher. Ce qui se garde, fermé et bon marché,
   n'est jamais demandé.
8. Un lot demandé il y a moins de trois jours n'est pas redemandé.
9. Les lots douteux passent d'abord, puis ceux qui pressent, puis les
   autres. À égalité, la confiance la plus basse passe d'abord, puis
   l'identifiant.

Ainsi « vous avez fini la salade du début de semaine ? » passe, et le
paquet de pâtes jamais.

## Critères d'acceptation

- Chaque règle a au moins un cas : chaque source, une et deux demi-vies,
  les trois degrés, la limite de 0,5, le budget du jour, les trois
  conditions d'utilité, le délai de trois jours, l'ordre.
- Tous les cas passent le vérificateur de forme, puis l'implémentation du
  domaine (B-0028).
- Le contrôle mensuel (mesure O3) dira si les seuils suffisent.

## Ce que la règle laisse de côté

- Le moment de la question dans l'app (B-0036) et sa formulation, qui
  passe par les catalogues localisés.
- Les valeurs du référentiel (demi-vies, marque « chère »), fixées avec
  lui (B-0026).
