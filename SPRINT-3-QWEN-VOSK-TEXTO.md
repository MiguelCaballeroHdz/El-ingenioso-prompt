# Sprint 3 — Qwen + Vosk + entrada de texto (2026-12-11, segundo agente)

Según el MAPA y la spec V2 §14, el Sprint 3 es: **Qwen 0.6B + Vosk +
entrada de texto siempre disponible**. El resumen previo coincidía; no
hubo corrección de alcance. Sí hubo una corrección de dato importante
(abajo, Qwen Q4 vs Q8 oficial).

## Qué quedó integrado en esta rama

1. **Entrada de texto siempre disponible** en el launcher (V2 §11: en
   ruido la voz falla; el texto nunca falta), con respuesta del
   compañero y estado honesto de los modelos a la vista.
2. **Voz a texto local con Vosk en español**: botón Hablar → escucha
   solo en esa sesión despierta (nada ambiental), parcial en vivo,
   texto final entra a la misma tubería que el texto escrito. El audio
   no se guarda. Sin modelo en la app, lo dice y el texto sigue.
3. **Núcleo de conversación puro y probado** (`domain/conversacion`):
   doble prompt (Maestro inamovible sobre personalidad subordinada,
   formato ChatML de Qwen3 con `/no_think`), saneamiento de tokens de
   control para que la entrada no falsifique turnos del sistema,
   revisor que bloquea fugas del prompt, limpieza de la salida del
   modelo y tubería fail-closed.
4. **Identidad intacta**: escribir o hablar NO concede identidad. Como
   invitado ni siquiera se pide el contexto del Maestro (probado por
   test); como dueño se pediría, pero la memoria real es Sprint 5, así
   que hoy el contexto va vacío y no se inventa. Nada se guarda en
   este sprint.
5. **Modelos fuera de git con hash fijado**, como en el PR #5:
   `scripts/descargar-modelos.ps1/.sh` ahora también bajan Vosk y
   Qwen verificando SHA-256; si no coincide, borran y truenan.
6. **Gestos reales**: ESCUCHANDO al hablar, PENSANDO al enviar,
   CONTESTANDO al responder.

## Actualización 2026-12-11: Miguel eligió la opción 1

Miguel eligió **llama.cpp oficial vía JNI propio** y el motor quedó
integrado en la rama `sprint-3-motor-llama-cpp` (séptima en la fila):
puente JNI con streaming y cancelación, motor Kotlin con carga
perezosa y errores en palabras, fuente de llama.cpp fuera de git con
hash fijado y guía paso a paso en `MOTOR-LLAMA-CPP.md`. Lo de abajo
queda como registro de la decisión; la guía vigente es esa.

## Lo que NO quedó en esta rama: el motor nativo de Qwen (decisión pendiente)

La app **todavía no genera respuestas con Qwen**. El motor está detrás
de la interfaz `MotorLenguaje` y hoy responde honesto: "mi modelo
local todavía no está activo, no te invento una respuesta". No se
simula inteligencia. Falta elegir e integrar el runtime nativo
(llama.cpp), porque la spec/config solo decía "llama.cpp vía JNI -
cactus / LLMFarm" sin decisión cerrada, y meter un runtime a ciegas
sin poder compilarlo aquí (sin SDK/NDK en la VM del segundo agente)
sería entregar humo que truena en la PC de Miguel.

### Corrección de dato: Q4_K_M 484 MB no existe en la fuente oficial

La spec y la config anterior citaban `qwen3-0.6b-q4_k_m.gguf` de
484 MB. Verificado el 2026-12-11: el repo oficial
https://huggingface.co/Qwen/Qwen3-0.6B-GGUF solo publica
**Qwen3-0.6B-Q8_0.gguf, 639,446,688 bytes, Apache-2.0**, SHA-256
`9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031`
(descargado y verificado). Los Q4_K_M que circulan son de terceros
(licencia heredada Apache-2.0, pero cuantización ajena) o habría que
cuantizar nosotros desde el oficial. El script baja el Q8 oficial a
`modelos-locales/` (no va en el APK: +639 MB sería absurdo; se copia
al teléfono) y la app comprueba presencia/tamaño/magia GGUF sin
afirmar que ya corre.

### Opciones numeradas para Miguel / agente principal

1. **Recomendada: llama.cpp oficial vía JNI propio** (ejemplo
   `examples/llama.android` del repo ggml-org/llama.cpp, MIT) como
   módulo nativo con CMake/NDK, modelo Q8 oficial copiado al teléfono.
   Control total, sin dependencia de terceros; costo: hay que compilar
   nativo en la PC (NDK) y el primer build puede dar guerra.
2. **Llamatik** (`com.llamatik:library`, Maven Central, MIT, minSdk 26):
   wrapper Kotlin de llama.cpp sin NDK propio. Riesgo: proyecto de una
   persona, API con cambios rápidos (1.9→1.10→2.0 con renombre a
   `core`) y pide Kotlin 2.2 frente al 1.9.10 del proyecto: puede
   obligar a subir Kotlin/AGP antes de tiempo.
3. **Cuantizar nosotros a Q4_K_M** desde el Q8 oficial (o desde los
   pesos base) con llama-quantize en la PC, fijar hash propio y usar
   la opción 1: modelo de ~484 MB y menos RAM en el POCO, a cambio de
   un paso de cuantización documentado y reproducible.
4. **Esperar**: seguir con texto+Vosk y respuesta honesta hasta
   fusionar/probar la cadena #1–#5 y calibrar identidad; el motor se
   enchufa después sin tocar la tubería.

## Vosk: datos verificados

- Librería `com.alphacephei:vosk-android:0.3.75@aar` + JNA 5.18.1
  (Maven Central, Apache-2.0, minSdk 21). API verificada contra el
  AAR descargado (Model, Recognizer, SpeechService, StorageService,
  RecognitionListener), no de memoria.
- Modelo `vosk-model-small-es-0.42`: zip oficial de
  alphacephei.com, 39,817,833 bytes, SHA-256
  `09b239888f633ef2f0b4e09736e3d9936acfd810bc65d53fad45261762c6511f`
  (descargado y verificado). La página oficial de modelos lo lista
  Apache 2.0, WER 16.02 (Common Voice) / 11.21 (MLS): en español
  mexicano y con ruido de taller será peor; por eso el texto siempre
  está y lo importante se confirma antes de guardar (Sprint 5).
  El modelo grande es-0.42 (1.4 GB, WER 7.50) se descarta por tamaño.
- `StorageService.unpack` exige un archivo `uuid` dentro de la carpeta
  del modelo en assets (verificado en el bytecode del AAR); el script
  lo escribe con el hash del zip.

## Guía breve para Miguel

1. En tu PC, antes de compilar: corre
   `powershell -ExecutionPolicy Bypass -File scripts\descargar-modelos.ps1`
   (baja cara+voz, Vosk y Qwen, todo con hash; Qwen son 639 MB).
2. Compila e instala como siempre. En el launcher ya verás la caja de
   texto, el botón Hablar y el estado de los modelos.
3. Prueba: escribe algo (debe responder honesto que el modelo aún no
   está activo, y si eres invitado, que no ve tu libro). Toca Hablar y
   di una frase: debe aparecer el texto parcial y luego la respuesta
   honesta. Sin el modelo Vosk bajado, debe decir que falta y el texto
   debe seguir funcionando.
4. Qwen al teléfono (para cuando exista motor): copia
   `modelos-locales\Qwen3-0.6B-Q8_0.gguf` a la carpeta externa de la
   app en `modelos\` (la app comprueba tamaño y formato y lo reporta
   en pantalla; hoy eso solo confirma que el archivo está).
5. Elige una opción de runtime de arriba y el siguiente slice enchufa
   el motor sin tocar texto, voz ni identidad.

## Verificado / no probado

- Verificado en la VM del segundo agente: 38 tests puros OK con
  kotlinc 1.9.10 + JUnit (28 anteriores de identidad + 10 nuevos de
  conversación: invitado nunca pide contexto, dueño sí, sin sesión =
  invitado, sin motor no simula, entrada no falsifica turnos, revisor
  bloquea fuga, parser Vosk, validador GGUF). Hashes de Vosk y Qwen
  verificados al descargar de la fuente oficial; script de descarga
  probado en copia con archivos ya presentes; JSON de config y XML de
  strings válidos; API de Vosk verificada contra el AAR real.
- No probado: compilación de la app (sin SDK en la VM; Vosk/JNA con
  AGP 8.2/Kotlin 1.9.10 se verifica en tu PC), nada en el POCO
  (micrófono con Vosk, latencia, WER en español mexicano, tamaño del
  APK con Vosk ~13 MB de librerías), y generación real de Qwen
  (sin motor todavía).
