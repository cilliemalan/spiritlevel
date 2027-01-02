plugins {
    // AGP 9 compiles Kotlin itself; no separate Kotlin plugin is needed.
    id("com.android.application")
}

android {
    namespace = "com.cilliemalan.spiritlevel"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.cilliemalan.spiritlevel"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
