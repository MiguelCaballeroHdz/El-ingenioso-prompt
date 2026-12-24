
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("kotlin-kapt") }
android {
    namespace = "com.xalapa.gateboxlauncher"; compileSdk = 34
    // Sprint 3 cierre: llama.cpp oficial via JNI. NDK y CMake fijados a
    // versiones que AGP 8.2 ya conoce, para que el primer build nativo
    // en la PC de Miguel no obligue a subir herramientas. Instalarlos
    // desde Android Studio (SDK Manager > SDK Tools): NDK 26.1.10909125
    // y CMake 3.22.1. Guia y fallos comunes: MOTOR-LLAMA-CPP.md.
    ndkVersion = "26.1.10909125"
    defaultConfig {
        applicationId = "com.xalapa.gateboxlauncher"; minSdk = 26; targetSdk = 34; versionCode = 1; versionName = "0.2.0-launcher"
        // Solo arm64: es el ABI del POCO y de los modelos ONNX/Vosk que
        // ya van en el APK. El emulador x86_64 queda fuera a proposito
        // (decision para revision: agregarlo duplica el nativo).
        ndk { abiFilters += "arm64-v8a" }
        externalNativeBuild {
            cmake {
                arguments += "-DCMAKE_BUILD_TYPE=Release"
            }
        }
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    buildFeatures { compose = true }; composeOptions { kotlinCompilerExtensionVersion = "1.5.4" }
    // Tercer fallo del primer build (2026-12-13, opencode en la PC de
    // Miguel): sin target fijado, javac compilaba a 1.8 y Kotlin/kapt
    // al JDK 17 de la maquina, y kaptGenerateStubsDebugKotlin tronaba
    // por incompatibilidad de target JVM. Ambos quedan en 17, el JDK
    // que AGP 8.2 ya exige para correr. Arreglo de raiz en el repo,
    // sin banderas especiales.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    // Modelos ONNX sin comprimir: el extractor verifica el tamaño exacto
    // del asset con openFd y ONNX Runtime lee los bytes tal cual.
    androidResources { noCompress += "onnx" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.compose.ui:ui:1.5.4")
    implementation("androidx.compose.material3:material3:1.1.2")
    implementation("androidx.activity:activity-compose:1.8.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.room:room-runtime:2.6.0"); kapt("androidx.room:room-compiler:2.6.0"); implementation("androidx.room:room-ktx:2.6.0")
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation("androidx.work:work-runtime-ktx:2.8.1")
    implementation("com.google.mlkit:face-detection:16.1.5")
    // Ruta A (2026-12-11): un solo motor ONNX para SFace + WeSpeaker.
    // 1.19.2 fijado a propósito: corre los opsets de ambos modelos
    // (11 y 14), minSdk 21 del AAR (el proyecto usa 26), no agrega
    // permiso de internet (versiones nuevas sí) y su librería arm64 es
    // la más ligera de las probadas. Subir de versión exige re-verificar
    // minSdk, permisos y alineación 16 KB antes de publicar.
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.19.2")
    // Sprint 3: voz a texto local en espanol (Vosk, Apache 2.0).
    // 0.3.75 fijado: AAR oficial en Maven Central, minSdk 21, API
    // verificada contra el AAR (Model/Recognizer/SpeechService/
    // StorageService). JNA es su puente nativo y va explicito como en
    // el demo oficial de alphacep. El modelo es-0.42 (39 MB) va fuera
    // de git: scripts/descargar-modelos.* con SHA-256 fijado.
    implementation("com.alphacephei:vosk-android:0.3.75@aar")
    implementation("net.java.dev.jna:jna:5.18.1@aar")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("org.jsoup:jsoup:1.16.2")
    implementation("com.google.accompanist:accompanist-permissions:0.32.0")
    // Sprint 1: tests unitarios de la máquina de gestos (AnimadorAvatarTest).
    testImplementation("junit:junit:4.13.2")
}
