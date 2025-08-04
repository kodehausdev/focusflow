
// build.gradle.kts (Project: FocusFlow - ROOT LEVEL)
plugins {
    // Declare plugins here with 'apply false' so modules can apply them
    alias(libs.plugins.android.application) apply false // Or libs.plugins.androidApplication
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.kotlinKsp) apply false // Use the alias for KSP
    alias(libs.plugins.googleServices) apply false // Add this line
}