plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.swapstudio.installtest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.swapstudio.installtest"
        minSdk = 23
        targetSdk = 28
        versionCode = 2
        versionName = "1.1-compat-test"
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
}
