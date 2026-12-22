<!-- socle: couche=backlog zone=publique -->
# B-0001 — Objectif : une proposition de repas pertinente en moins de 30 secondes

> statut : ouvert · origine : J-2026-10-31-B · lu : backlog@e3b0c442 · après : B-0050 · réserve : se juge après un mois d'usage réel, hors des jalons · trié : L-0002

Objectif F-0002, tiré du cadrage (fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes).

Scénario « repas du soir » du cadrage : l'utilisateur dit son envie, son
temps, sa faim et le nombre de personnes ; l'app rend 2 à 3 propositions
faisables avec le stock, en priorité avec les produits qui périment. Trois
sources : favoris, recherche en ligne, recette générée. Le score selon le
stock et la péremption est du code déterministe (F-0010).

Atteint quand un mois d'usage réel le confirme. Mesure approuvée avec la
spécification (O1, D-0002) : médiane ≤ 30 s, chronométrée par l'app de
l'ouverture de la requête au choix d'une proposition.

## Satisfait quand

- [ ] la mesure O1, approuvée dans la spécification (D-0002), est atteinte
