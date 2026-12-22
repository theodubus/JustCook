<!-- socle: couche=backlog zone=publique -->
# B-0073 — Distinguer les variantes d'un aliment selon leur usage : cuisine ou dégustation, beurre de cuisine ou à tartiner

> statut : fait · origine : J-2026-11-08-A · après : B-0006, B-0020, B-0021 · lu : backlog@c1e437b0, ADR-0005@bd329df0, B-0026@37a5d355, J-2026-11-08-A@a41da789 · ref : D-0049

En relisant le corpus du banc, Théo a demandé si l'app saura distinguer
plusieurs versions d'un même produit : le beurre tendre de la photo sert
sans doute à cuisiner, mais il a plutôt l'air d'un beurre à tartiner ; le
chocolat Lindt est un chocolat de bonne qualité, qu'il serait dommage de
cuisiner, sans rapport avec un chocolat de cuisine bas prix
(J-2026-11-08-A).

Le modèle de données sépare l'aliment canonique (beurre doux, chocolat
noir) du produit, avec sa marque et son libellé (ADR-0005), et l'IA lit la
marque et le libellé. Mais rien ne dit encore :

- qu'un aliment a des variantes d'usage (chocolat pâtissier ou à croquer,
  beurre de cuisine ou tendre), et ce qui remplace quoi dans une recette ;
- qu'un produit ou un lot se garde pour la dégustation, et que les repas
  proposés n'y touchent pas sans le dire.

L'intention n'est pas dans la mémoire : le sujet se cadre d'abord par des
questions ouvertes à Théo, puis change la spécification du modèle de
données, soumise à son approbation. À trancher avant le référentiel
d'aliments (B-0026), dont les clés en dépendent. Les annotations du corpus
du banc (« chocolat noir » pour le Lindt) suivront ce choix.

Théo a répondu le 22 décembre 2026 (D-0049) : que l'app les distingue
elle-même si possible, sinon pouvoir marquer un produit ; mais très peu
d'aliments sont concernés, il ne pense qu'au chocolat, et il doute que cela
vaille la peine. D'où ADR-0022 : deux aliments au référentiel, aucun
mécanisme, aucun changement du modèle de données.

## Satisfait quand

- [x] Théo a répondu aux questions de cadrage
- [x] une décision dit ce que l'app en fait (ADR-0022)
- [x] le référentiel (B-0026) porte ce choix dans ses critères, annotations du corpus comprises
