<!-- socle: couche=backlog zone=publique -->
# B-0087 — Livrer la saisie par photo de ses courses étalées, plusieurs produits à la fois

> statut : ouvert · origine : J-2026-12-23-I · après : B-0031, B-0030, B-0074 · lu : backlog@877e048c

Les courses étalées sur une table, une photo, et l'app propose tout ce qu'elle y
reconnaît. Aucun code-barres n'y sert : l'IA reconnaît les produits à leur aspect et à
leur étiquette. Théo tient ce mode pour acquis (J-2026-12-23-G, J-2026-12-23-I) et le
cadrage le prévoit (« une photo du ticket ou des produits »), mais le backlog ne portait
la photo que pour l'inventaire initial (B-0035).

La liste à valider est celle de l'écran de validation (B-0031). Le mode vidéo (B-0086)
viendrait après.

## Satisfait quand

- [ ] la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- [ ] le temps et la justesse sur des photos de plusieurs produits sont mesurés, et publiés dans la spécification
- [ ] une photo de courses étalées devient une liste, validée en un geste
- [ ] le parcours principal a son nombre de gestes mesuré et noté dans sa spécification (règle R1)
- [ ] la CI est verte et la PR relue
