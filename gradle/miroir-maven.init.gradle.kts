// Maven Central par le miroir de Google, pour une machine à qui le premier est
// refusé : app/preparer-machine.sh le pose dans ~/.gradle/init.d.
val miroir = "https://maven-central.storage-download.googleapis.com/maven2"
fun RepositoryHandler.versMiroir() {
    withType<MavenArtifactRepository>().configureEach {
        if (url.toString().trimEnd('/') == "https://repo.maven.apache.org/maven2") setUrl(miroir)
    }
}
settingsEvaluated {
    pluginManagement.repositories.versMiroir()
    @Suppress("UnstableApiUsage")
    dependencyResolutionManagement.repositories.versMiroir()
}
allprojects {
    tasks.withType<Test>().configureEach {
        systemProperty("robolectric.dependency.repo.url", miroir)
    }
}
