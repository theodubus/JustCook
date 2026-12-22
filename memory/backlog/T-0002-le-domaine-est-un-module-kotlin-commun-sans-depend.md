<!-- socle: couche=backlog zone=publique -->
# T-0002 — Le domaine est un module Kotlin commun, sans dépendance vers Android ni Compose, et la CI le vérifie

> statut : ouvert · origine : J-2026-12-22-M · après : T-0001 · besoin : B-0021 · lu : backlog@2ad474d9

Le module du domaine, en Kotlin commun, que l'app appelle et qui ne connaît ni
l'interface, ni le stockage, ni le réseau, ni l'IA (ADR-0002).

## Fait quand

- [ ] le module se compile et se teste seul, sans Android ni Compose
- [ ] un contrôle, qui tourne en CI, échoue si une dépendance interdite y entre
