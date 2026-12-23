// L'app Android : l'activité qui affiche les écrans communs, et l'APK.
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

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
}
