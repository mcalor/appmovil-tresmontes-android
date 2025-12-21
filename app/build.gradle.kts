plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // El plugin de Google Services es vital para leer el archivo google-services.json
    id("com.google.gms.google-services")
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
}

android {
    namespace = "cl.inacap.tresmontes"
    compileSdk = 34 // Bajamos a una versión estable (Android 14)

    defaultConfig {
        applicationId = "cl.inacap.tresmontes"
        minSdk = 24
        targetSdk = 34 // Coincide con compileSdk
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true // Necesario para usar binding.tvTitulo en vez de findViewById
    }
}

dependencies {
    // Librerías base de Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // --- BLOQUE FIREBASE (Evaluación 3) ---
    // Usamos el BoM (Bill of Materials) para que gestione las versiones compatibles automáticamente
    implementation(platform("com.google.firebase:firebase-bom:33.6.0"))

    // 1. Firebase Firestore: Para la base de datos de usuarios y entregas
    implementation("com.google.firebase:firebase-firestore")

    // 2. Firebase Auth: Para manejar el inicio de sesión
    implementation("com.google.firebase:firebase-auth")

    // 3. Play Services Auth: NECESARIO para el popup de "Ingresar con Google"
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // --- BLOQUE CORRUTINAS ---
    // Para no congelar la pantalla mientras cargamos datos de internet
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    implementation(libs.play.services.maps)
    // PARA CÁMARA Y CÓDIGOS QR (ZXing)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.4.1")

    // Testing (Lo dejamos igual)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}