<!-- socle: couche=backlog zone=publique -->
# B-0034 — Livrer la saisie par photo de ticket et les correspondances apprises

> statut : ouvert · origine : B-0011 · après : B-0031, B-0030, B-0017, B-0081 · lu : D-0056@d6605231, backlog@4eb72722, B-0011@1d2f2202, B-0030@618ed4ac, B-0031@9bec4c33

Le canal le plus rentable du cadrage, mesuré sur le banc d'essai.

Sur des tickets fictifs, une réponse courte, et mieux encore le texte de la
photo lu d'abord, rendent bien moins de jetons que le JSON ; le modèle ne
reçoit que 280 jetons par image (J-2026-12-22-Z).

## Satisfait quand

- [ ] la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- [ ] le score de chaque fournisseur sur le corpus est publié dans la spécification
- [ ] un deuxième ticket de la même enseigne résout sans IA les libellés déjà appris
- [ ] les lignes qui ne sont pas des aliments (hygiène, entretien) sont écartées, avec une mesure sur le banc ; une ligne écartée à tort se rattrape à l'écran de validation (J-2026-11-08-H)
- [ ] le parcours principal a son nombre de gestes mesuré et noté dans sa spécification (règle R1)
- [ ] la CI est verte et la PR relue
