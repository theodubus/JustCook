<!-- socle: couche=backlog zone=publique -->
# B-0047 — Livrer le décrément après cuisson

> statut : ouvert · origine : B-0011 · après : B-0041 · lu : backlog@4eb72722, B-0011@1d2f2202, B-0041@864bf009

« J'ai fait cette recette » décrémente ses ingrédients, ajustable.

Théo y tient : après une recette proposée par l'app, elle propose elle-même la mise à
jour du stock (D-0062@09ae0598).

## Satisfait quand

- [ ] la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- [ ] le décrément est un mouvement par ingrédient
- [ ] le parcours principal a son nombre de gestes mesuré et noté dans sa spécification (règle R1)
- [ ] la CI est verte et la PR relue
