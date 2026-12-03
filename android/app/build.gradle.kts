plugins {
    id("com.android.application")
}

android {
    namespace = "com.long270407.snapanswer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.long270407.snapanswer"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.google.mlkit:text-recognition:16.0.1")
}
