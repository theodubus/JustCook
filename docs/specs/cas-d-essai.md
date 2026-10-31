# Spécification : le format des cas d'essai du domaine

Les cas d'essai des règles du domaine (stock, conversions, dates de
péremption, confiance ; plus tard score et courses) s'écrivent en données,
hors de tout langage
([ADR-0003](../../memory/decisions/ADR-0003-les-cas-d-essai-du-domaine-s-ecrivent-en-donnees-h.md)).
Toute implémentation, celle de l'app comme celle du serveur, les rejoue
tous dans ses propres tests. Cette page fixe leur format ; le vérificateur
de `src/cas_essai` en contrôle la forme, et la CI échoue sur un cas mal
formé.

## Où ils vivent

Un fichier par règle, `<nom>.cas.json`, sous docs/specs, à côté de la
spécification qui énonce la règle. Le fichier est en UTF-8 et en JSON
strict : une clé en double, `NaN` ou `Infinity` le rendent invalide.

## Le fichier

| Champ | Type | Rôle |
| --- | --- | --- |
| `format` | entier, `1` | la version de ce format |
| `nom` | clé | le nom de la règle ; c'est aussi le nom du fichier, sans `.cas.json` |
| `specification` | chemin relatif | la spécification qui énonce la règle, un fichier `.md` qui existe, à côté du fichier de cas |
| `cas` | liste non vide de cas | |

Une clé est en minuscules ASCII, des mots séparés par des tirets
(`stock-journal`, `unite-incompatible`). Aucun autre champ n'est admis.

## Un cas

| Champ | Type | Rôle |
| --- | --- | --- |
| `id` | clé | unique dans le fichier, et stable : un cas ne se renomme pas |
| `regle` | texte | la règle éprouvée, en une phrase : sur une ligne, terminée par un point |
| `heure` | instant | l'heure que l'on donne au domaine, en UTC : `2026-11-02T18:00:00Z` |
| `entree` | objet | ce que la règle reçoit, avec les champs et les types du [modèle de données](modele-de-donnees.md) |
| `attendu` | toute valeur JSON | ce que la règle doit rendre |
| `erreur` | clé | le refus attendu, à la place d'`attendu` (`unite-incompatible`) |
| `tolerance` ? | nombre ≥ 0 | l'écart absolu admis sur chaque nombre d'`attendu` ; 0 par défaut |
| `note` ? | texte | ce qu'un lecteur doit savoir du cas, s'il y a lieu |

Un cas a soit `attendu`, soit `erreur`, jamais les deux. `tolerance` ne va
qu'avec `attendu`. Aucun autre champ n'est admis.

## Rejouer un cas

Une implémentation appelle la règle avec `entree`, en lui donnant `heure`
comme heure courante. Elle compare ensuite sa sortie à `attendu` :

- un objet a les mêmes clés, et chacune la même valeur ;
- une liste a les mêmes éléments, dans le même ordre ;
- un nombre est égal à la tolérance près ;
- un texte, un booléen ou `null` est identique.

Un cas qui porte `erreur` passe si la règle refuse l'entrée, avec ce refus
précis ; chaque langage traduit la clé en son type d'erreur.

## Un exemple

Il montre la forme seulement : les règles réelles et leurs cas viennent
avec leurs spécifications (B-0015).

```json
{
  "format": 1,
  "nom": "stock-journal",
  "specification": "stock-journal.md",
  "cas": [
    {
      "id": "ajout-puis-consommation",
      "regle": "Le stock d'un lot précis est la somme de ses ajouts, moins ses consommations et ses pertes.",
      "heure": "2026-11-02T18:00:00Z",
      "entree": {
        "lot": {"mode": "precis"},
        "mouvements": [
          {"type": "ajout", "quantite": {"valeur": 250, "unite": "g"}, "horodatage": "2026-11-01T10:00:00Z"},
          {"type": "consommation", "quantite": {"valeur": 100, "unite": "g"}, "horodatage": "2026-11-02T12:00:00Z"}
        ]
      },
      "attendu": {"valeur": 150, "unite": "g"}
    },
    {
      "id": "sortie-d-une-autre-dimension",
      "regle": "Une sortie dans une unité d'une autre dimension que celle du lot est refusée.",
      "heure": "2026-11-02T18:00:00Z",
      "entree": {
        "lot": {"mode": "precis"},
        "mouvements": [
          {"type": "ajout", "quantite": {"valeur": 250, "unite": "g"}, "horodatage": "2026-11-01T10:00:00Z"},
          {"type": "consommation", "quantite": {"valeur": 1, "unite": "piece"}, "horodatage": "2026-11-02T12:00:00Z"}
        ]
      },
      "erreur": "unite-incompatible"
    }
  ]
}
```

## Vérifier

```sh
PYTHONPATH=src python3 -m cas_essai docs/specs
```

La commande liste chaque défaut avec son fichier et son endroit
(`cas[1].heure`), puis rend 1 s'il y en a, 0 sinon. Les tests pytest
appliquent la même vérification à tout docs/specs : un cas mal formé fait
échouer la CI.

## Changer un cas

Ajouter un cas est libre. Changer ou retirer la sortie attendue d'un cas
(`attendu`, `erreur` ou `tolerance`) suit la règle des tests (politique,
point 2) : il faut une demande validée qui nomme le cas, ou une
spécification changée par Théo. Le contrôle qui l'impose est B-0012.

## Ce que ce format laisse de côté

- Le contenu d'`entree` et d'`attendu`, propre à chaque règle : sa
  spécification le décrit, et ses cas le montrent.
- Le lanceur qui rejoue les cas dans chaque langage : il vient avec chaque
  implémentation du domaine.
