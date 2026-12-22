<!-- socle: couche=backlog zone=publique -->
# T-0019 — Poser la version approuvée de l'adaptateur Kotlin, une fois l'ancienne supprimée par Théo

> statut : ouvert · origine : J-2026-12-22-AI · après : D-0052 · besoin : B-0083 · lu : backlog@2b6b3fb3

L'installeur du socle pose app/adaptateur/kotlin.toml à la place de la copie
que Théo supprime sur GitHub, comme en T-0004.

## Fait quand

- [ ] la version posée est celle que D-0052 approuve, à ses deux empreintes, et la CI est verte
- [ ] un test cassé exprès dans le stockage fait échouer le rejeu lancé par la commande posée
- [ ] app/adaptateur est retiré
