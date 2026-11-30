import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.desarrollovitairos"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.desarrollovitairos"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "PACIENTES_URL", "\"\"")
        buildConfigField("String", "CITAS_URL", "\"\"")
        buildConfigField("String", "VITAIROS_API_URL", "\"http://127.0.0.1:8080/\"")}

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    // ==========================
    // JETPACK COMPOSE
    // ==========================
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // ==========================
    // ANDROID Y LIFECYCLE
    // ==========================
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // ==========================
    // NAVEGACION
    // ==========================
    implementation(libs.androidx.navigation.compose)

    // ==========================
    // WORKMANAGER
    // ==========================
    implementation("androidx.work:work-runtime-ktx:2.11.0")

    // ==========================
    // RETROFIT
    // ==========================
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // ==========================
    // GSON
    // ==========================
    implementation("com.google.code.gson:gson:2.11.0")

    // ==========================
    // OKHTTP
    // ==========================
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // ==========================
    // PRUEBAS UNITARIAS
    // ==========================
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    // ==========================
    // PRUEBAS ANDROID
    // ==========================
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // ==========================
    // HERRAMIENTAS DEBUG
    // ==========================
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
