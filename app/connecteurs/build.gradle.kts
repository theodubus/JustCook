// Les connecteurs : les services hors de l'appareil, chacun optionnel
// (ADR-0009). L'app marche sans eux.
plugins {
    alias(libs.plugins.kotlin.multiplateforme)
    alias(libs.plugins.android.bibliotheque.multiplateforme)
}

kotlin {
    jvmToolchain(21)
    android {
        namespace = "org.justcook.connecteurs"
        compileSdk {
            version = release(libs.versions.android.compile.asProvider().get().toInt()) {
                minorApiLevel = libs.versions.android.compile.mineure.get().toInt()
            }
        }
        minSdk = libs.versions.android.min.get().toInt()
        withHostTest {}
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":app:domaine"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit4)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
