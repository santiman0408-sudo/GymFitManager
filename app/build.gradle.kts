plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.gymfitmanager.app"

    compileSdk = 35

    defaultConfig {
        applicationId = "com.gymfitmanager.app"

        minSdk = 24
        targetSdk = 35

        versionCode = 1
        versionName = "1.0"
    }

    // ViewBinding
    buildFeatures {
        viewBinding = true
    }

    // Compatibilidad Java 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Compatibilidad Kotlin 17
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {

    // ==========================================
    // 1. ANDROIDX Y MATERIAL DESIGN
    // ==========================================

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")

    // Activities y Fragments
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.fragment:fragment-ktx:1.8.6")

    // Navigation Drawer
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    // ==========================================
    // 2. NAVEGACIÓN
    // ==========================================

    implementation("androidx.navigation:navigation-fragment-ktx:2.8.8")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.8")

    // ==========================================
    // 3. ARQUITECTURA MVVM
    // ==========================================

    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    // ==========================================
    // 4. BASE DE DATOS ROOM - SQLITE
    // ==========================================

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // Procesador Room mediante KSP
    ksp("androidx.room:room-compiler:2.6.1")

    // ==========================================
    // 5. FIREBASE - PLAN SPARK
    // ==========================================

    // Firebase Bill of Materials
    implementation(platform("com.google.firebase:firebase-bom:33.9.0"))

    // Autenticación
    implementation("com.google.firebase:firebase-auth")

    // Base de datos en la nube
    implementation("com.google.firebase:firebase-firestore")

    // IMPORTANTE:
    // No agregar firebase-storage.
    // Las fotografías se guardarán localmente.

    // ==========================================
    // 6. CONSUMO DE SERVICIOS REST
    // ==========================================

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // ==========================================
    // 7. SINCRONIZACIÓN EN SEGUNDO PLANO
    // ==========================================

    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // ==========================================
    // 8. GOOGLE MAPS
    // ==========================================

    implementation("com.google.android.gms:play-services-maps:19.0.0")

    // ==========================================
    // 9. COROUTINES
    // ==========================================

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.1")

    // Integración de Firebase con Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.1")

    // ==========================================
    // 10. IMÁGENES LOCALES
    // ==========================================

    implementation("io.coil-kt:coil:2.7.0")
}
