// L'interface de l'app, dans le code commun : écrans et catalogue de textes.
// Seule la cible Android est déclarée ; celle d'iOS s'ajoutera quand un Mac
// pourra la construire (ADR-0017).
plugins {
    alias(libs.plugins.kotlin.multiplateforme)
    alias(libs.plugins.android.bibliotheque.multiplateforme)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

kotlin {
    jvmToolchain(21)
    android {
        namespace = "org.justcook.ecrans"
        compileSdk {
            version = release(libs.versions.android.compile.asProvider().get().toInt()) {
                minorApiLevel = libs.versions.android.compile.mineure.get().toInt()
            }
        }
        minSdk = libs.versions.android.min.get().toInt()
        androidResources { enable = true }
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":app:domaine"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.ressources)
        }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit4)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// TextesEnDurTest relit les sources des deux modules qui affichent (ADR-0036).
tasks.withType<Test>().configureEach {
    inputs.files(fileTree("src"), fileTree("../android/src/main")).withPathSensitivity(PathSensitivity.RELATIVE)
}

compose.resources {
    packageOfResClass = "org.justcook.ecrans.ressources"
}
