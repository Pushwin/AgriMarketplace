plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services") // Firebase plugin
}

android {
    namespace = "com.example.agrimarketplace"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.agrimarketplace"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // Core Android libraries
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.2.1") // RecyclerView

    // Firebase BOM to manage library versions automatically
    implementation(platform("com.google.firebase:firebase-bom:33.6.0"))

    // Firebase dependencies
    implementation("com.google.firebase:firebase-auth:22.1.1") // Authentication
    implementation("com.google.firebase:firebase-firestore:24.8.1") // Firestore
    implementation("com.google.firebase:firebase-analytics") // Analytics (optional)

    // Gson for JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")
    implementation(libs.firebase.messaging)

    // Testing libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.espresso:espresso-core:3.5.1")
}
