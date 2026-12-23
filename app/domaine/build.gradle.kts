// Le domaine : les règles de l'app, en code pur (ADR-0002). Il ne connaît ni
// l'interface, ni le stockage, ni le réseau, ni l'IA ; `verifierPurete`
// échoue si une dépendance ou un appel interdit y entre.
import org.gradle.api.artifacts.component.ModuleComponentIdentifier

plugins {
    alias(libs.plugins.kotlin.multiplateforme)
}

kotlin {
    jvmToolchain(21)
    jvm()
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmTest.dependencies {
            implementation(project.dependencies.platform(libs.junit.bom))
            implementation(libs.junit.jupiter.api)
            implementation(libs.kotlinx.serialization.json)
            runtimeOnly(libs.junit.lanceur)
        }
    }
}

/** Les cas d'essai en données (ADR-0003), rejoués par RejeuDesCasTest. */
val cas = rootProject.layout.projectDirectory.dir("docs/specs")

tasks.named<Test>("jvmTest") {
    useJUnitPlatform()
    inputs.files(fileTree(cas) { include("*.cas.json") }).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("justcook.cas", cas.asFile.path)
}

/** Ce que le domaine a le droit de voir : la bibliothèque standard de Kotlin, et les dates civiles (ADR-0023). */
val modulesAdmis = setOf(
    "org.jetbrains.kotlin:kotlin-stdlib",
    "org.jetbrains:annotations", // les annotations de la bibliothèque standard
    "org.jetbrains.kotlinx:kotlinx-datetime",
    "org.jetbrains.kotlinx:kotlinx-datetime-jvm",
)

abstract class VerifierPurete : DefaultTask() {
    @get:Input
    abstract val modules: SetProperty<String>

    @get:Input
    abstract val admis: SetProperty<String>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:OutputFile
    abstract val temoin: RegularFileProperty

    @TaskAction
    fun verifier() {
        val defauts = (modules.get() - admis.get()).sorted().map { "dépendance interdite : $it" } +
            sources.files.sorted().flatMap { fichier ->
                fichier.readLines().withIndex()
                    .filter { (_, ligne) -> INTERDIT.containsMatchIn(ligne) }
                    .map { (rang, ligne) -> "${fichier.name}:${rang + 1} : appel interdit : ${ligne.trim()}" }
            }
        if (defauts.isNotEmpty()) {
            throw GradleException("Le domaine doit rester du code pur (ADR-0002) :\n" + defauts.joinToString("\n"))
        }
        temoin.get().asFile.writeText("pur\n")
    }

    companion object {
        // La plateforme (fichiers, réseau, horloge de Java, Android), et ce
        // qui se lit du système sans elle : l'horloge, le fuseau, un
        // identifiant tiré. L'heure, le fuseau et l'identifiant se reçoivent
        // en paramètre.
        private val INTERDIT = Regex(
            """\b(?:java|javax|jdk|sun|android|androidx)\.\w|\bClock\.System\b""" +
                """|\bcurrentSystemDefault\b|\bgenerateV\d|\bUuid\.random\b""",
        )
    }
}

val verifierPurete = tasks.register<VerifierPurete>("verifierPurete") {
    group = "verification"
    description = "Échoue si le domaine dépend d'autre chose que de la bibliothèque standard de Kotlin et des dates civiles."
    // Par les artefacts, pour voir aussi un jar ajouté à la main.
    for (classpath in listOf("jvmCompileClasspath", "jvmRuntimeClasspath")) {
        modules.addAll(
            configurations.named(classpath).flatMap { it.incoming.artifacts.resolvedArtifacts }.map { artefacts ->
                artefacts.map { artefact ->
                    val id = artefact.id.componentIdentifier
                    if (id is ModuleComponentIdentifier) "${id.group}:${id.module}" else id.displayName
                }
            },
        )
    }
    admis.set(modulesAdmis)
    sources.from(kotlin.sourceSets.matching { it.name.endsWith("Main") }.map { it.kotlin })
    temoin.set(layout.buildDirectory.file("purete.txt"))
}

// La mutation du domaine, par PIT : son greffon Gradle ne connaît pas les
// modules multiplateformes, on le lance donc en ligne de commande.
val pit = configurations.create("pit")

dependencies {
    pit(libs.pit.commande)
    pit(libs.pit.junit5)
}

tasks.register<JavaExec>("pitest") {
    group = "verification"
    description = "Mesure ce que les tests du domaine vérifient vraiment (build/reports/pitest)."
    val principal = kotlin.jvm().compilations.getByName("main").output.classesDirs
    val tests = kotlin.jvm().compilations.getByName("test")
    val rapports = layout.buildDirectory.dir("reports/pitest").get().asFile.path
    dependsOn("jvmTestClasses")
    mainClass = "org.pitest.mutationtest.commandline.MutationCoverageReport"
    classpath(pit, tests.output.allOutputs, principal, tests.runtimeDependencyFiles)
    args(
        "--reportDir", rapports,
        "--targetClasses", "org.justcook.domaine.*",
        "--targetTests", "org.justcook.domaine.*",
        "--sourceDirs", file("src/commonMain/kotlin").path,
        "--mutableCodePaths", principal.joinToString(","),
        "--jvmArgs", "-Djustcook.cas=${cas.asFile.path}",
        "--outputFormats", "XML,HTML",
        "--timestampedReports", "false",
        "--threads", Runtime.getRuntime().availableProcessors().toString(),
        "--failWhenNoMutations", "false", // une règle au moins, à partir de la phase 1
    )
}

tasks.named("check") { dependsOn(verifierPurete) }
