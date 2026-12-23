<!-- socle: couche=backlog zone=publique -->
# B-0036 — Livrer la vue du stock, la correction et les questions de réconciliation

> statut : ouvert · origine : B-0011 · après : B-0028, B-0027 · lu : backlog@4eb72722, B-0010@3c15cd69, B-0011@1d2f2202, B-0027@fa1f4c2a, B-0028@edf4bfc0, B-0031@9bec4c33

Le stock par emplacement, ce qui presse, ce qui est douteux, et les petites questions.

Le code est livré par L-0012. Reste à compter ses gestes sur un téléphone, au premier essai
(B-0082).

## Satisfait quand

- [x] la spécification de la fonction, sous docs/specs, approuvée par Théo par une demande avant tout code
- [x] toute saisie se corrige ou s'annule, et le stock se recalcule depuis le journal
- [x] une liste par jour, de cinq produits au plus, à l'ouverture de l'app (D-0064@29e13595), jamais par notification (D-0023)
- [ ] le parcours principal a son nombre de gestes mesuré et noté dans sa spécification (règle R1)
- [ ] la CI est verte et la PR relue
