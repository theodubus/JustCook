// L'app JustCook (ADR-0017) : ses modules sont sous app/ (ADR-0018).
rootProject.name = "JustCook"

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

include(":app:domaine")
include(":app:stockage")
include(":app:connecteurs")
include(":app:ecrans")
include(":app:android")
