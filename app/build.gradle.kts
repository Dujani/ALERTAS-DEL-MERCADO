plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.dujani.fenxi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dujani.fenxi"
        minSdk = 29
        targetSdk = 36
        versionCode = 114
        versionName = "1.1.97-fase112"
    }

    buildTypes {
        release {
            // Protección: ofuscación R8 en release.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile(
                "proguard-android-optimize.txt"),
                "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions {
        jvmTarget = "21"
    }
    buildFeatures {
        compose = true
    }
    lint {
        abortOnError = true
        checkReleaseBuilds = false
    }
    packaging {
        // Fase 19: ML Kit trae nativos de 4 ABI; la app es ARM64
        // (RedMagic) + x86_64 solo para el emulador CI.
        jniLibs {
            useLegacyPackaging = true
            excludes += listOf(
                "lib/armeabi-v7a/**", "lib/x86/**"
            )
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Fase 99: runtime Java de TVM/MLC compilado en fase 97.
    implementation(files("libs/tvm4j_core.jar"))
    implementation(platform("androidx.compose:compose-bom:2025.12.01"))
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // FCM preparado (fase 7): BoM oficial verificado 2026-12-17.
    // Fase 51: google-services.json del proyecto Alertas de
    // mercado (cryptoalertai-a2c3e) integrado; token FCM real.
    implementation(platform("com.google.firebase:firebase-bom:34.11.0"))
    implementation("com.google.firebase:firebase-messaging")
    // Motores visuales compatibles (fase 17): Haze cristal/blur y
    // SceneView+Filament 3D PBR, Apache-2.0, compileSdk 36/Kotlin 2.2.
    implementation("dev.chrisbanes.haze:haze:1.7.0")
    implementation("io.github.sceneview:sceneview:4.18.0")
    // Fase 19: traducción automática en el dispositivo (gratuita,
    // modelos ML Kit descargados una vez; sin enviar titulares a
    // ningún servidor de traducción). Versiones verificadas en el
    // Maven de Google el 2026-12-18: translate 17.0.3 (última) y
    // language-id 17.0.6 (última).
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("com.google.mlkit:language-id:17.0.6")
    // Fase 82: motores locales reales dentro de la APK (nativas
    // ARM64 + x86_64 emulador; armeabi/x86 excluidos arriba).
    // Versiones verificadas en Maven Central el 2026-12-21:
    // ONNX Runtime oficial Microsoft, ExecuTorch oficial PyTorch
    // y llama.cpp via llamacpp-kotlin (MIT).
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")
    implementation("org.pytorch:executorch-android:1.5.1")
    implementation("io.github.ljcamargo:llamacpp-kotlin:0.5.3")
    implementation("com.google.zxing:core:3.5.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
