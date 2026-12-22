<!-- socle: couche=backlog zone=publique -->
# B-0083 — Un correctif du stockage se rejoue en CI : la commande de l'adaptateur nomme un à un les modules de test, sans app/stockage

> statut : ouvert · origine : J-2026-12-22-AB · lu : backlog@ae849a21

La CI rejoue le test d'un correctif sur le commit d'avant, où il doit
échouer. Sa commande, dans `.socle/adapters/kotlin.toml`, nomme chaque module de
test ; `app/stockage`, neuf (ADR-0023), n'y est pas. Le test d'un correctif du
stockage n'y tournerait donc pas, et la CI le croirait passé : elle refuserait
le correctif. Rien n'est bloqué tant qu'aucun correctif du stockage n'existe.
Seul Théo approuve un changement de ce fichier, comme pour D-0043.

## Satisfait quand

- [ ] le test d'un correctif de n'importe quel module de l'app se rejoue sur le commit d'avant
- [ ] un module de plus ne demande pas de changer l'adaptateur
