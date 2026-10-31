<!-- socle: couche=decisions zone=publique -->
# ADR-0003 — Les cas d'essai du domaine s'écrivent en données, hors de tout langage

> statut : acceptée · date : 2026-10-31 · lu : decisions@c2e13b9d, F-0012@6aaf7355, F-0014@5487e2e7, B-0005@67399b18, B-0008@df5e9840, D-0001@6ae98e8d

## Contexte

Le framework mobile n'est pas choisi (B-0005), et le serveur optionnel peut
s'écrire dans un autre langage (B-0008). Or l'app et le serveur devront
calculer le même stock depuis le même journal (F-0014), pour qu'un foyer
voie les mêmes chiffres sur deux appareils. L'adaptateur du socle reste
python-pytest jusqu'au choix du framework (D-0001, question 7). On veut
pourtant spécifier et éprouver les règles du domaine dès la phase 0.

## Décision

Chaque règle du domaine (stock depuis le journal, conversions, dates de
péremption estimées, confiance ; plus tard score et courses) reçoit ses cas
d'essai en fichiers JSON : l'entrée, l'heure, la sortie attendue, et une
phrase qui dit la règle éprouvée. Ils vivent à côté de la spécification de
la règle, sous docs/specs/.

- Toute implémentation, celle de l'app comme celle du serveur, les rejoue
  tous dans ses propres tests.
- Un petit lanceur Python, couvert par l'adaptateur actuel, vérifie leur
  forme en CI.
- Changer la valeur attendue d'un cas suit la règle des tests (politique,
  point 2) : une demande validée ou une spécification changée par Théo.

## Alternatives écartées

- **Des tests dans le seul langage de l'app** : à refaire pour le serveur,
  et impossibles avant le choix du framework.

## Conséquences

Le travail sur le domaine commence avant le framework, et deux
implémentations convergent par construction. Coût : un format de cas à
tenir. Réversible : les cas se convertissent en tests natifs.
