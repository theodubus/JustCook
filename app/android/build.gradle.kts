// L'app Android : l'activité qui affiche les écrans communs, et l'APK.
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedDependencyResult

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "org.justcook.android"
    compileSdk {
        version = release(libs.versions.android.compile.asProvider().get().toInt()) {
            minorApiLevel = libs.versions.android.compile.mineure.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "org.justcook"
        minSdk = libs.versions.android.min.get().toInt()
        targetSdk = libs.versions.android.cible.get().toInt()
        versionCode = 1
        versionName = "0.1"
    }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation(project(":app:ecrans"))
    implementation(project(":app:stockage"))
    implementation(project(":app:connecteurs"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.compose)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.compose.foundation)
    implementation(libs.zxing.cpp)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
}

/** Les familles de bibliothèques qui envoient des mesures d'usage, ou qui en amènent une (ADR-0010, ADR-0033). */
val famillesRefusees = listOf(
    "com.google.android.datatransport",
    "com.google.android.gms",
    "com.google.firebase",
    "com.google.mlkit",
)

abstract class VerifierTelemetrie : DefaultTask() {
    @get:Input
    abstract val modules: SetProperty<String>

    @get:Input
    abstract val refusees: ListProperty<String>

    @get:OutputFile
    abstract val temoin: RegularFileProperty

    @TaskAction
    fun verifier() {
        val trouves = modules.get().filter { module -> refusees.get().any { module.startsWith("$it:") || module.startsWith("$it.") } }
        if (trouves.isNotEmpty()) {
            throw GradleException("L'app n'embarque rien qui envoie des mesures d'usage (ADR-0010) :\n" + trouves.sorted().joinToString("\n"))
        }
        temoin.get().asFile.writeText("${modules.get().size} bibliothèques, aucune refusée\n")
    }
}

val verifierTelemetrie = tasks.register<VerifierTelemetrie>("verifierTelemetrie") {
    group = "verification"
    description = "Échoue si l'APK embarque une bibliothèque qui envoie des mesures d'usage."
    refusees.set(famillesRefusees)
    temoin.set(layout.buildDirectory.file("telemetrie.txt"))
}

androidComponents {
    onVariants { variante ->
        val modulesDeLaVariante = variante.runtimeConfiguration.incoming.resolutionResult.rootComponent.map { racine ->
            generateSequence(setOf(racine)) { vus ->
                vus.plus(vus.flatMap { it.dependencies }.filterIsInstance<ResolvedDependencyResult>().map { it.selected }).takeIf { it.size > vus.size }
            }.last().mapNotNull { (it.id as? ModuleComponentIdentifier)?.let { id -> "${id.group}:${id.module}" } }
        }
        verifierTelemetrie.configure { modules.addAll(modulesDeLaVariante) }
    }
}
