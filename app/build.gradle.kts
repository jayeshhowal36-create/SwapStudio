plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.swapstudio.app"
    compileSdk = 35

    defaultConfig {
        // Diagnostic package ID: installs alongside the original app if the
        // original package/signature is the source of the install conflict.
        applicationId = "com.swapstudio.diagnostic"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.1-diagnostic"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("com.google.mlkit:face-detection:16.1.7")
}
