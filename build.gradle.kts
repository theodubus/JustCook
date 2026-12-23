import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

// Les greffons se déclarent ici, à une seule version chacun, et s'appliquent
// dans les modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.bibliotheque.multiplateforme) apply false
    alias(libs.plugins.kotlin.multiplateforme) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialisation) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.sqldelight) apply false
}

/**
 * Les classes de test nommées par `-Prejeu.<Classe>`, une propriété chacune ; aucune : toutes les classes tournent.
 * Seule la ligne de commande compte : écrite dans un fichier, la propriété couperait en silence les autres tests.
 */
val classesRejouees = providers.gradlePropertiesPrefixedBy("rejeu.").get().keys.map { propriete ->
    require(propriete in gradle.startParameter.projectProperties) {
        "$propriete : une classe se rejoue par -P$propriete, jamais par gradle.properties ni par l'environnement"
    }
    propriete.removePrefix("rejeu.")
}

subprojects {
    tasks.withType<Test>().configureEach {
        // Même sous `-q`, un échec nomme son test et dit pourquoi.
        testLogging.quiet {
            events(TestLogEvent.FAILED)
            exceptionFormat = TestExceptionFormat.FULL
        }
        // Une classe de test se rejoue seule, dans tous les modules à la fois :
        // `./gradlew test -Prejeu.StockageTest`. La tâche `test` de la racine
        // n'accepte pas `--tests`. Un module qui n'a pas la classe n'échoue pas.
        filter.isFailOnNoMatchingTests = false
        for (classe in classesRejouees) filter.includeTestsMatching("*.$classe")
    }
}

// Un module multiplateforme n'a ni `testClasses` ni `test` : ces deux noms
// d'usage, que lancent `socle verify` et la CI, couvrent ici tous les modules.
tasks.register("testClasses") {
    group = "verification"
    description = "Compile tout le code de l'app et ses tests."
    dependsOn(
        ":app:domaine:jvmTestClasses",
        ":app:stockage:compileAndroidHostTest",
        ":app:connecteurs:compileAndroidHostTest",
        ":app:ecrans:compileAndroidHostTest",
        ":app:android:assembleDebugUnitTest",
    )
}
tasks.register("test") {
    group = "verification"
    description = "Lance les tests de tous les modules, et les contrôles du domaine (pureté) et du stockage (migrations)."
    dependsOn(
        ":app:domaine:jvmTest",
        ":app:stockage:testAndroidHostTest",
        ":app:connecteurs:testAndroidHostTest",
        ":app:ecrans:testAndroidHostTest",
        ":app:android:testDebugUnitTest",
    )
    // Un rejeu ne juge que la classe demandée : un contrôle rouge sur le code
    // d'avant y passerait pour l'échec attendu du test, et prouverait à tort.
    if (classesRejouees.isEmpty()) {
        dependsOn(":app:domaine:check", ":app:stockage:verifySqlDelightMigration", ":app:android:verifierTelemetrie")
    }
}
