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
        versionCode = 3
        versionName = "0.3.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("com.google.mlkit:text-recognition:16.0.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
