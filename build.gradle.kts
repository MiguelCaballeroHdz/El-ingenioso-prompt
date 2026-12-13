// Cuarto fallo del primer build (2026-12-13, opencode en la PC de
// Miguel): el compilador de Compose 1.5.4 exige Kotlin 1.9.20 segun
// la tabla oficial Compose-Kotlin; con 1.9.10 se negaba a compilar.
// Par alineado: Kotlin 1.9.20 + compilador de Compose 1.5.4
// (app/build.gradle.kts), sin suppressKotlinVersionCompatibilityCheck.
plugins { id("com.android.application") version "8.2.0" apply false; id("org.jetbrains.kotlin.android") version "1.9.20" apply false }