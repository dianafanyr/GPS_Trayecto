plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.holamundo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.holamundo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.annotation)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    // Librerías para conectar con la API PHP (Retrofit y Gson)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.6.4")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.3")
    implementation("org.osmdroid:osmdroid-android:6.1.20")

// Librería para el GPS de Google
    implementation("com.google.android.gms:play-services-location:21.3.0")
}