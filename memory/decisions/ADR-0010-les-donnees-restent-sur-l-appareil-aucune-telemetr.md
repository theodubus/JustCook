<!-- socle: couche=decisions zone=publique -->
# ADR-0010 — Les données restent sur l'appareil : aucune télémétrie, et les clés de l'utilisateur chiffrées sur l'appareil

> statut : acceptée · date : 2026-10-31 · lu : decisions@e5094784, F-0013@15087d3b, F-0009@1666f279

## Contexte

Photos du frigo, tickets, habitudes de repas : les données de l'app sont
personnelles. Le cadrage exclut la télémétrie et n'autorise l'envoi vers
le cloud que si l'utilisateur active sa propre clé (F-0013, F-0009).

## Décision

- Aucune bibliothèque d'analyse ni de rapport d'erreur qui envoie des
  données ; les mesures des objectifs se font sur l'appareil.
- Les clés des fournisseurs sont gardées dans le coffre de la plateforme
  (Keystore sous Android, Keychain sous iOS), jamais dans le dépôt, les
  journaux ni les sauvegardes en clair.
- Les réglages listent chaque service sortant et ce qu'il reçoit ; une
  photo ne part vers un fournisseur cloud que pour une tâche où
  l'utilisateur l'a choisi.

## Alternatives écartées

- **Une télémétrie anonyme** pour mesurer l'usage : contraire au cadrage ;
  les mesures locales suffisent à l'usage de Théo.

## Conséquences

Un bug se rapporte à la main, avec un export que l'utilisateur relit. Une
dépendance qui embarque de la télémétrie est refusée à la revue.
