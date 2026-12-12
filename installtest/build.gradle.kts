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
        targetSdk = 33
        versionCode = 1
        versionName = "1.0-install-test"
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
