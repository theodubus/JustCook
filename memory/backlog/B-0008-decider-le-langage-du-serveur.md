<!-- socle: couche=backlog zone=publique -->
# B-0008 — Décider le langage du serveur

> statut : ouvert · origine : J-2026-10-31-B · lu : backlog@156089a4 · après : B-0005, B-0006

Une des cinq décisions qui conditionnent la phase 0
(fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#décisions-à-prendre).

- Options : Python, TypeScript, Kotlin.
- Recommandation du cadrage : Python (FastAPI), où bring-api, Open Food
  Facts et Ollama sont natifs.

Ne se pose que si l'hébergement retient un serveur (B-0006). Décision
coûteuse à défaire : elle se conclut par une demande à l'humain.

Posée à Théo le 2026-10-31 (D-0014), puis retirée à sa demande : elle se
repose une fois B-0005 tranché, puisque sa recommandation lie le langage
du serveur au framework retenu (J-2026-10-31-M).
