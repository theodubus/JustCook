<!-- socle: couche=backlog zone=publique -->
# B-0031 — Livrer l'écran de validation en un geste

> statut : ouvert · origine : B-0011 · après : B-0029, B-0024 · lu : D-0056@d6605231, backlog@4eb72722, B-0011@1d2f2202, B-0024@558bcd03, B-0029@e3616d7e

L'écran commun à toutes les saisies, corrigeable à la voix (règle R1). Il commence par
un produit scanné, sans attendre la mesure des tickets (D-0056).

Le code est livré par L-0010. Reste à compter ses gestes sur un téléphone, avec la
caméra, au premier essai (B-0082) : B-0032 et B-0036 ne l'attendent pas.

## Satisfait quand

- [x] la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- [x] valider écrit un mouvement par paquet (D-0058), et le stock affiché suit
- [ ] le parcours principal a son nombre de gestes mesuré et noté dans sa spécification (règle R1)
- [ ] la CI est verte et la PR relue
