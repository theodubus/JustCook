<!-- socle: couche=backlog zone=publique -->
# T-0013 — Une commande de rejeu qui couvre tous les modules de l'app, sans les nommer, et la demande qui la pose dans l'adaptateur

> statut : fait · origine : J-2026-12-22-AB · besoin : B-0083 · lu : backlog@ae849a21 · ref : ce commit

La tâche `test` de la racine couvre déjà chaque module, mais n'accepte pas
`--tests`. Un filtre passé en propriété de Gradle, lu par le bloc commun de
`build.gradle.kts`, ferait de `./gradlew -q test` la seule commande.

## Fait quand

- [x] la commande proposée rejoue une classe de test de chacun des modules, et elle seule
- [x] la demande est posée à Théo, avec le fichier à son empreinte neuve
