<!-- socle: couche=backlog zone=publique -->
# T-0011 — Le journal et les entités de la phase 0 s'enregistrent, et le stock s'en reconstruit

> statut : ouvert · origine : J-2026-12-22-W · besoin : B-0029 · lu : backlog@e0550b87

Les entités marquées « phase 0 » dans docs/specs/modele-de-donnees.md, et le
journal en ajout seul (ADR-0004). Le choix de la base s'écrit en décision
avant le code. À relire : un mouvement reçu deux fois se reconnaît
aujourd'hui à tous ses champs, pas à son identifiant (J-2026-12-22-T).

## Fait quand

- [ ] un test enregistre un journal, rouvre la base et retrouve le même stock, calculé par le domaine
- [ ] un test refuse de modifier ou de supprimer un mouvement enregistré
- [ ] un test refuse deux mouvements de même identifiant
- [ ] le domaine ne dépend pas du stockage (ADR-0002) : `verifierPurete` passe
