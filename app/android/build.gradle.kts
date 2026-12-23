// L'app Android : l'activité qui affiche les écrans communs, et l'APK.
import com.android.apksig.ApkVerifier
import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.BuiltArtifactsLoader
import java.security.MessageDigest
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
    // Les versions de développement, et elles seules, portent la clé du dépôt :
    // une correction s'installe par-dessus celle d'avant, où qu'elle soit
    // construite. Publique, elle ne signe jamais une version publiée (ADR-0035).
    signingConfigs {
        getByName("debug") {
            storeFile = file("developpement.keystore")
            storePassword = "android"
            keyAlias = "developpement"
            keyPassword = "android"
        }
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

/** L'empreinte SHA-256 du certificat de `developpement.keystore`. La changer oblige à désinstaller l'app, donc à perdre le stock (ADR-0035). */
val empreinteDeDeveloppement = "b357824a49c52f76ab80dd2d9a6cb1fe9ff385e3d9074c3e2f91a8d34a4d18a9"

abstract class VerifierSignature : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val apks: DirectoryProperty

    @get:Internal
    abstract val lecteur: Property<BuiltArtifactsLoader>

    @get:Input
    abstract val empreinte: Property<String>

    @get:OutputFile
    abstract val temoin: RegularFileProperty

    @TaskAction
    fun verifier() {
        val construits = checkNotNull(lecteur.get().load(apks.get())) { "Aucun APK dans ${apks.get()}" }
        val lus = construits.elements.associate { apk ->
            val signature = ApkVerifier.Builder(File(apk.outputFile)).build().verify()
            val certificats = signature.signerCertificates.map { certificat ->
                MessageDigest.getInstance("SHA-256").digest(certificat.encoded).joinToString("") { "%02x".format(it) }
            }
            File(apk.outputFile).name to certificats.takeIf { signature.isVerified }.orEmpty()
        }
        val etrangers = lus.filterValues { it != listOf(empreinte.get()) }
        if (lus.isEmpty() || etrangers.isNotEmpty()) {
            throw GradleException(
                "Un APK de développement porte la clé du dépôt, sinon il ne s'installe pas par-dessus celui d'avant (ADR-0035) :\n" +
                    "attendu ${empreinte.get()}, lu ${etrangers.ifEmpty { "aucun APK" }}",
            )
        }
        temoin.get().asFile.writeText("${lus.keys.joinToString()} : ${empreinte.get()}\n")
    }
}

val verifierSignature = tasks.register<VerifierSignature>("verifierSignature") {
    group = "verification"
    description = "Échoue si l'APK de développement ne porte pas la clé du dépôt."
    empreinte.set(empreinteDeDeveloppement)
    temoin.set(layout.buildDirectory.file("signature.txt"))
}
// Qui construit l'APK, la CI comprise, en vérifie la signature.
tasks.matching { it.name == "assembleDebug" }.configureEach { dependsOn(verifierSignature) }

androidComponents {
    onVariants(selector().withBuildType("debug")) { variante ->
        verifierSignature.configure {
            apks.set(variante.artifacts.get(SingleArtifact.APK))
            lecteur.set(variante.artifacts.getBuiltArtifactsLoader())
        }
    }
    onVariants { variante ->
        val modulesDeLaVariante = variante.runtimeConfiguration.incoming.resolutionResult.rootComponent.map { racine ->
            generateSequence(setOf(racine)) { vus ->
                vus.plus(vus.flatMap { it.dependencies }.filterIsInstance<ResolvedDependencyResult>().map { it.selected }).takeIf { it.size > vus.size }
            }.last().mapNotNull { (it.id as? ModuleComponentIdentifier)?.let { id -> "${id.group}:${id.module}" } }
        }
        verifierTelemetrie.configure { modules.addAll(modulesDeLaVariante) }
    }
}
