# Motor Qwen con llama.cpp oficial — guía (Sprint 3, cierre)

Miguel eligió el 2026-12-11 la **opción 1**: llama.cpp oficial
(ggml-org/llama.cpp, licencia MIT) integrado por nosotros con JNI
propio, modelo Qwen3-0.6B GGUF oficial Q8_0 (639 MB, Apache-2.0).
Nada de librería comunitaria. Esto cierra el Sprint 3 en código; la
prueba de verdad es en tu PC y tu POCO.

## Cómo entra cada pieza (y por qué fuera de git)

| Pieza | Dónde vive | Cómo llega |
|---|---|---|
| llama.cpp b13209 (fuente, ~209 MB descomprimido) | `app/src/main/cpp/llama.cpp/` | `scripts/descargar-llama-cpp.ps1` lo baja del repo oficial y verifica SHA-256 fijado. Fuera de git. |
| Puente JNI propio | `app/src/main/cpp/llama_jni.cpp` + `CMakeLists.txt` | En git, revisable. Solo el núcleo de llama.cpp, estático en una `.so`. |
| Motor Kotlin | `data/conversacion/MotorQwenLlama.kt` | En git. Carga perezosa, streaming, cancelación, errores en palabras. |
| Qwen3-0.6B-Q8_0.gguf (639 MB) | En el teléfono, carpeta externa de la app `modelos/` | `scripts/descargar-modelos.ps1` lo baja a `modelos-locales/` en tu PC y lo copias al POCO. No va en el APK ni en git. |

Versiones fijadas a propósito: llama.cpp **tag b13209**
(commit `a48159cd9903ccaaa585f393ec086a0a921d89b5`, tarball SHA-256
`d8d0f74cd33a7f45ae6f3af2a8faadedaa9a0b855572d1947680298f9e2115d3`),
NDK **26.1.10909125**, CMake **3.22.1**, solo ABI **arm64-v8a** (el de
tu POCO; el emulador x86_64 queda fuera, decisión anotada para
revisión). Parámetros conservadores: contexto 2048, 4 hilos, CPU sin
GPU, sampler temp 0.7 / top_p 0.8 / top_k 20 (recomendación Qwen3
para `/no_think`), tope 256 tokens por respuesta.

## Paso a paso en tu PC (Windows)

1. **Instala NDK y CMake** (una sola vez): Android Studio →
   Settings → Languages & Frameworks → Android SDK → pestaña
   **SDK Tools** → marca **NDK (Side by side)** y **CMake**, y en
   "Show Package Details" elige exactamente **NDK 26.1.10909125** y
   **CMake 3.22.1**. Apply y espera la descarga.
2. **Baja llama.cpp** (una sola vez, ~40 MB), desde la raíz del
   proyecto en PowerShell:
   `powershell -ExecutionPolicy Bypass -File scripts\descargar-llama-cpp.ps1`
   Debe decir "Hash verificado" y "Listo". Si el hash no coincide,
   el script borra y truena: no compiles, repórtame el mensaje tal cual.
3. **Baja los modelos** como siempre:
   `powershell -ExecutionPolicy Bypass -File scripts\descargar-modelos.ps1`
   (cara+voz, Vosk y Qwen 639 MB, todo con hash).
4. **Compila**: abre el proyecto en Android Studio, espera el Gradle
   sync y corre la app en tu POCO, o desde terminal:
   `.\gradlew.bat assembleDebug` y luego instala el APK.
   El primer build nativo tarda varios minutos (compila llama.cpp
   entero); los siguientes ya no.
5. **Empaqueta Qwen en el POCO con un comando** (app ya instalada y
   POCO conectado por USB con depuración USB activa):
   `powershell -ExecutionPolicy Bypass -File scripts\empujar-qwen-al-poco.ps1`
   El script verifica el GGUF fijado (lo baja con hash si falta),
   confirma que adb ve el POCO y que la app está instalada, empuja
   el archivo a la carpeta externa de la app y verifica el tamaño
   exacto en el teléfono (639,446,688 bytes). Qwen no va dentro del
   APK: 639 MB no caben en GitHub (límite 100 MB por archivo) ni en
   la descarga base de Play (200 MB); para repartir por Play después
   tocará Play Asset Delivery o descarga dentro de la app.
   Ruta manual de respaldo: copia
   `modelos-locales\Qwen3-0.6B-Q8_0.gguf` a
   `Android\data\com.xalapa.gateboxlauncher\files\modelos\` en el
   almacenamiento interno (se ve conectando el POCO por USB). Si la
   carpeta `modelos` no existe, créala.
6. **Prueba en el POCO**:
   - En el launcher, el estado de modelos debe decir que Qwen está
     listo. Si dice que falta, el archivo no quedó en la ruta o no es
     el fijado (tamaño exacto 639,446,688 bytes).
   - Escribe "Hola, ¿quién eres?" y envía. La primera respuesta tarda
     más (carga el modelo); luego el texto debe nacer poco a poco
     (streaming) y responder en español, breve.
   - Habla con el botón Hablar: Vosk transcribe y Qwen responde.
   - Como invitado pregúntale por tu libro: debe decir que no tiene
     acceso, sin inventar recuerdos. Escribir o hablar **no** te
     vuelve dueño; eso sigue siendo cara+voz.
   - Anota: cuánto tarda la primera respuesta, si el POCO se calienta,
     si la app se cierra sola (memoria) y cualquier mensaje de error
     **tal cual**, con captura si puedes.

## Fallos comunes del primer build nativo

- **Plugin de Android no encontrado** (`com.android.application` was
  not found, buscado solo en Gradle Central Plugin Repository):
  settings.gradle.kts no declara repositorios. El plugin vive en
  Google Maven. Arreglo (ya aplicado en la rama del cableado de
  Numi): pluginManagement y dependencyResolutionManagement con
  google() y mavenCentral() en settings.gradle.kts. Hallazgo del
  primer build en la PC de Miguel (2026-12-12). El repo aún no trae
  gradle wrapper: se compila con el Gradle de Android Studio.

- **"Falta llama.cpp en app/src/main/cpp/llama.cpp"**: no corriste el
  paso 2, o lo corriste en otra copia del proyecto. Corre el script
  desde la raíz de esta copia.
- **"NDK not configured" / "No version of NDK matched"**: falta el
  paso 1 o quedó otra versión. Debe ser exactamente 26.1.10909125;
  revisa en SDK Tools con "Show Package Details".
- **CMake "does not match" o error de versión**: instala CMake
  3.22.1 en SDK Tools; el proyecto lo pide fijado.
- **Gradle sync truena tras agregar el nativo**: File → Invalidate
  Caches / Restart, y vuelve a sincronizar. Si sigue, repórtame el
  error completo tal cual.
- **La app instala pero dice que el motor nativo no cargó**: build
  viejo sin la librería o APK para otro ABI. Desinstala la app del
  POCO, recompila y reinstala.
- **"No pude cargar el modelo Qwen"**: archivo incompleto o de otro
  tamaño, o POCO sin memoria libre. Verifica el tamaño exacto,
  cierra apps pesadas y reintenta; si persiste, copia el archivo de
  nuevo.
- **Respuesta lentísima o POCO caliente**: anótalo con números
  (segundos por respuesta). Se ajusta después midiendo: hilos,
  contexto o cuantizar a Q4_K_M nosotros (opción 3 de la
  investigación) son los tornillos, sin bajar la guardia de identidad.

- **useAndroidX no habilitado** (`checkDebugAarMetadata`: contains
  AndroidX dependencies, but the 'android.useAndroidX' property is
  not enabled): falta gradle.properties en la raíz. Arreglo: crear
  gradle.properties con android.useAndroidX=true. No usar la bandera
  -Pandroid.useAndroidX=true como arreglo permanente: el repo debe
  compilar sin banderas especiales.

- **Target JVM incompatible entre Java y Kotlin**
  (`kaptGenerateStubsDebugKotlin`: 'compileDebugJavaWithJavac' task
  (current target is 1.8) and 'kaptGenerateStubsDebugKotlin' task
  (current target is 17) jvm target compatibility should be set to
  the same Java version): app/build.gradle.kts no fijaba el target;
  javac compilaba a 1.8 y Kotlin/kapt al JDK 17 de la máquina.
  Arreglo (ya aplicado en la rama del cableado de Numi,
  2026-12-13): compileOptions con sourceCompatibility y
  targetCompatibility en VERSION_17 y kotlinOptions con jvmTarget
  en "17", dentro del bloque android. Sin banderas temporales: el
  repo debe compilar tal cual.

- **Compilador de Compose incompatible con Kotlin** (el compilador
  de Compose 1.5.4 exige Kotlin 1.9.20 y el build raíz fijaba
  1.9.10; el compilador se niega a compilar): el compilador de
  Compose va amarrado a una versión exacta de Kotlin según la
  tabla oficial Compose-Kotlin de Android Developers, no a un
  rango. Arreglo (ya aplicado en la rama del cableado de Numi,
  2026-12-13): Kotlin sube a 1.9.20 en el build.gradle.kts raíz,
  par oficial del compilador de Compose 1.5.4, con las librerías
  Compose también en 1.5.4. No usar
  suppressKotlinVersionCompatibilityCheck: solo oculta el chequeo.
  Si subes Kotlin o el compilador de Compose, mueve ambos según la
  tabla oficial.

- **Errores de tipos al compilar el código** (el lanzador de
  permisos declarado con dos tipos y la corrutina del detector de
  rostros sin retorno inferible, con landmarks sin parámetro como
  consecuencia): el código de los sprints se escribió y probó en
  host, pero nunca había compilado contra Android, así que el
  primer build puede ir destapando errores de este tipo conforme
  avanza. Arreglos (ya aplicados en la rama del cableado de Numi,
  2026-12-13): el lanzador de RequestMultiplePermissions lleva un
  solo tipo, el arreglo de permisos (el mapa de resultados llega
  por el callback), y el resultado del detector queda tipado
  explícito como lista de rostros de ML Kit. Si aparece otro error
  de compilación, repórtalo tal cual con archivo y línea: se
  corrige en la rama, sin tocar código de tu lado para que pase.

## Qué NO hace todavía (honesto)

- No recuerda entre turnos ni entre sesiones: cada respuesta parte de
  cero con el doble prompt. La memoria (Maestro) es Sprint 5; como
  invitado ni se pide el contexto, y como dueño hoy va vacío.
- Nada se guarda de la conversación en este sprint.
- Sin el archivo Qwen en el teléfono, responde honesto que el modelo
  no está y no simula inteligencia. Igual si el archivo está dañado.
- La velocidad real en tu POCO y el calor no están medidos: eso solo
  lo dice tu prueba.

## Licencias

llama.cpp MIT (ggml-org y contribuidores), Qwen3 Apache-2.0 con
atribución a Qwen (Alibaba Cloud). Detalle y hashes en
`LICENCIAS-MODELOS.md`; la pantalla de Identidad muestra la
atribución corta.
