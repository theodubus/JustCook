<!-- socle: couche=backlog zone=publique -->
# B-0028 — Livrer la confiance des lots et le choix des questions du jour

> statut : fait · origine : B-0011 · après : B-0024 · lu : backlog@4eb72722, ADR-0006@ed7a3e75, B-0011@1d2f2202, B-0024@558bcd03 · ref : ce commit

La règle d'ADR-0006 : confiance calculée, au plus deux questions par jour.

Le choix des questions suit D-0023 : avec parcimonie, car chaque question
remonte la confiance mais gêne un peu l'utilisateur. Jamais chaque jour sur
ce qui ne périme pas ; plutôt sur ce qui périme et a pu être fini (« vous
avez fini la salade du début de semaine ? »). Aucune notification : les
questions viennent à l'ouverture de l'app.

## Satisfait quand

- [x] tous les cas de la confiance passent
- [x] le choix des questions du jour est une règle testée
- [x] la CI est verte et la PR relue
