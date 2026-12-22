// L'app d'essai de T-0009 : jetable, jamais fusionnée. Elle mesure, sur le
// téléphone de Théo, la lecture d'un ticket et d'une phrase dite.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvmToolchain(21)
}

android {
    namespace = "org.justcook.essai"
    compileSdk {
        version = release(libs.versions.android.compile.asProvider().get().toInt()) {
            minorApiLevel = libs.versions.android.compile.mineure.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "org.justcook.essai"
        minSdk = 33 // la reconnaissance vocale de l'appareil dit ses langues depuis Android 13
        targetSdk = libs.versions.android.cible.get().toInt()
        versionCode = 1
        versionName = "essai 1"
        // L'émulateur de la machine de l'agent est en x86_64 : -Pemulateur.
        ndk { abiFilters += if (providers.gradleProperty("emulateur").isPresent) "x86_64" else "arm64-v8a" }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Une clé d'essai fixe, sans valeur : une version corrigée s'installe
    // par-dessus la précédente, sans retélécharger les 2,5 Go du modèle.
    signingConfigs {
        getByName("debug") {
            storeFile = file("essai.keystore")
            storePassword = "android"
            keyAlias = "essai"
            keyPassword = "android"
        }
    }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation("androidx.camera:camera-camera2:1.7.0")
    implementation("androidx.camera:camera-lifecycle:1.7.0")
    implementation("androidx.camera:camera-view:1.7.0")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.ai.edge.litertlm:litertlm-android:0.21.0")

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.compose.ui.test.junit4)

    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}

// Android garde en statique l'application du premier test : une JVM par classe.
tasks.withType<Test>().configureEach { forkEvery = 1 }
