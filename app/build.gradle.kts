plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)


}
kotlin {
    jvmToolchain(11) // Specify the JDK version you want to use
}

android {
    namespace = "com.fatokifury.focusflow"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.fatokifury.focusflow"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.get()
    }
    packagingOptions { // Often needed for Compose
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

//    composeOptions {
//        kotlinCompilerExtensionVersion = "1.5.13" // match Compose BOM or remove if using BOM
//    }
//
//    kotlinOptions {
//        jvmTarget = "17"
//    }
    }
}

dependencies {
    // Compose platform BOM
    implementation(platform(libs.compose.bom))


    // Core
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.ktx)

    // Compose & UI
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    // Firebase (via BoM)
    implementation(platform(libs.firebase.bom))

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)


    // Retrofit + Serialization
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.compose.ui.test.junit4)
}
