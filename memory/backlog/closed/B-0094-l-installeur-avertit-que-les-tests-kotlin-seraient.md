<!-- socle: couche=backlog zone=publique -->
# B-0094 — L'installeur avertit que les tests Kotlin seraient sautés, alors que la racine de Gradle définit test et testClasses pour tous les modules

> statut : fait · origine : J-2026-12-22-AE · pour : socle · lu : backlog@c56ae06d · ref : ce commit

Un projet Android et multiplateforme garde les commandes JVM de l'adaptateur Kotlin,
`./gradlew -q testClasses` et `./gradlew -q test`, et définit ces deux tâches à la racine de
son build, pour qu'elles couvrent chaque module :

```kotlin
tasks.register("test") {
    dependsOn(":domaine:jvmTest", ":app:testDebugUnitTest")
}
```

Les tests de tous les modules tournent bien. À chaque mise à jour, l'installeur dit pourtant :
« !! kotlin : gradle/libs.versions.toml déclare un module multiplateforme ou Android, que les
commandes JVM de .socle/adapters/kotlin.toml ne servent pas : `./gradlew -q test` ne lance pas
les tests d'un module multiplateforme, sautés sans erreur […] », et demande de changer
l'adaptateur par une demande à l'humain. `modules_hors_jvm`, dans `installer.py`, ne regarde
que les commandes de l'adaptateur et les greffons déclarés, jamais les tâches de la racine.

Attendu : pas d'avertissement quand la racine définit ces tâches, ou un message qui dit que
les définir là suffit, et une façon de le taire.

Ce que ça coûte : à chaque mise à jour, revérifier que l'avertissement est sans objet, avec le
risque de poser à l'humain une demande inutile. Vu à la 0.3.0, à la 0.3.3 et à la 0.5.0.

Vu avec le socle 0.5.0.

## Satisfait quand

- [x] l'humain a envoyé l'issue
