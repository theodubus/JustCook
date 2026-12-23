<!-- socle: couche=backlog zone=publique -->
# B-0079 — Refuser en CI un texte d'interface écrit hors du catalogue

> statut : fait · origine : J-2026-12-22-N · lu : backlog@3f6b31f0 · ref : J-2026-12-23-AJ

ADR-0011 veut que la CI refuse un texte d'interface en dur dès que le
framework permet de le détecter. Android n'a cette règle que pour ses
fichiers XML, pas pour Compose. Un contrôle des sources du module `ecrans`,
comme celui de la pureté du domaine (ADR-0018), suffirait : une chaîne
affichée vient du catalogue. À faire avant que les écrans se multiplient.

## Satisfait quand

- [x] un texte affiché, écrit en dur dans un écran, fait échouer la CI
- [x] les écrans existants passent le contrôle
