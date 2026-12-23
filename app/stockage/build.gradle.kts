// Le stockage : la base SQLite de l'appareil (ADR-0023). Le journal des
// mouvements en ajout seul (ADR-0004), et les entités du domaine.
plugins {
    alias(libs.plugins.kotlin.multiplateforme)
    alias(libs.plugins.kotlin.serialisation)
    alias(libs.plugins.android.bibliotheque.multiplateforme)
    alias(libs.plugins.sqldelight)
}

kotlin {
    jvmToolchain(21)
    android {
        namespace = "org.justcook.stockage"
        compileSdk {
            version = release(libs.versions.android.compile.asProvider().get().toInt()) {
                minorApiLevel = libs.versions.android.compile.mineure.get().toInt()
            }
        }
        minSdk = libs.versions.android.min.get().toInt()
        withHostTest { isIncludeAndroidResources = true }
        // Le référentiel livré avec l'app, sans les extraits de ses sources.
        androidResources {
            enable = true
            ignoreAssetsPatterns += "!<dir>sources"
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":app:domaine"))
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.sqldelight.runtime)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android)
        }
        getByName("androidHostTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.junit4)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
        }
    }
}

sqldelight {
    databases {
        create("Base") {
            packageName = "org.justcook.stockage.base"
            // Chaque version du schéma se fige dans databases/<version>.db ; un
            // schéma changé sans sa migration fait échouer la construction.
            schemaOutputDirectory = file("src/commonMain/sqldelight/databases")
            verifyMigrations = true
        }
    }
}

androidComponents {
    onVariants { it.sources.assets?.addStaticSourceDirectory(rootProject.file("referentiel").path) }
}
