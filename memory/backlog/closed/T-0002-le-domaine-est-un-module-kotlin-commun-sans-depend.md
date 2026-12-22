<!-- socle: couche=backlog zone=publique -->
# T-0002 — Le domaine est un module Kotlin commun, sans dépendance vers Android ni Compose, et la CI le vérifie

> statut : fait · origine : J-2026-12-22-M · après : T-0001 · besoin : B-0021 · lu : backlog@2ad474d9 · ref : J-2026-12-22-N

Le module du domaine, en Kotlin commun, que l'app appelle et qui ne connaît ni
l'interface, ni le stockage, ni le réseau, ni l'IA (ADR-0002).

## Fait quand

- [x] le module se compile et se teste seul, sans Android ni Compose
- [x] un contrôle, qui tourne en CI, échoue si une dépendance interdite y entre

## Modèle de menace

Le contrôle est la tâche `verifierPurete` (ADR-0018), que la commande des
tests lance. Il vise une dérive par mégarde, pas un auteur qui voudrait le
tromper.

- **Il arrête** : une bibliothèque hors de la liste admise, tirée
  directement ou par une autre ; un module du projet, un jar posé à la
  main ; dans les sources, un nom complet de Java, d'Android ou d'AndroidX,
  importé ou écrit sur place, et l'horloge du système.
- **Il laisse passer** : ce que la bibliothèque standard de Kotlin permet
  sans nommer Java (`println`, le hasard) ; une règle qui prendrait l'heure
  ailleurs qu'en paramètre sans nommer l'horloge ; les dépendances des
  tests, libres ; un changement de la liste admise, qui se voit à la revue.
