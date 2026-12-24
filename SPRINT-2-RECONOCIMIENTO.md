# Sprint 2 — Reconocimiento cara+voz con modo invitado (rama `sprint-2-reconocimiento`)

Sprint 2 del V2 §14: "reconocimiento de cara+voz con modo invitado y regla
de nunca fallar a tu favor". Base: rama `sprint-1-gestos` (PR #2, aún sin
fusionar). Este PR se apila sobre ella y se fusiona después del PR #2
(que a su vez va después del PR #1).

**NO SE AFIRMA QUE COMPILA LA APP.** Esta VM no corre `assembleDebug` de
forma fiable (sin SDK de Android). El build solo se verifica en la PC de
Miguel. Lo que sí se corrió aquí: los tests unitarios puros de identidad
y calidad de señales con kotlinc + JUnit locales: **17 tests, OK**.

## La verdad primero: qué hay y qué falta

En el repo **no existe todavía ningún modelo de embeddings** de cara ni
de voz, y ML Kit (ya en dependencias) detecta rostros pero **no
identifica personas**. Este sprint NO simula reconocimiento:

- Todo el sistema de identidad está construido y probado: política
  fail-closed, registro con consentimiento y mayoría de edad, almacén
  cifrado, puertas de calidad, sesión que caduca, modo invitado que no
  toca el Maestro, pantalla completa y borrado de datos biométricos.
- Los extractores de embeddings quedan enchufables: la cara corre un
  modelo TensorFlow Lite en `assets/modelos/cara_embedding.tflite`
  (entrada 112x112 RGB en [-1, 1], salida = vector) en cuanto exista uno
  con licencia verificada; la voz espera su modelo equivalente.
- Mientras no haya modelo, la app vive en **modo invitado** y la pantalla
  de Identidad dice exactamente por qué. Nunca se finge un "te reconozco".

Decisión pendiente de Miguel / agente principal: elegir modelos de
embeddings cara+voz con licencia apta para uso comercial (como se hizo
con Qwen Apache 2.0) y calibrar los umbrales con muestras reales.

## Reglas que se hacen cumplir (V2 §8, §12, §15)

| Regla | Cómo |
|---|---|
| Nunca fallar a favor | Dueño solo si cara **Y** voz superan su umbral; duda, falta o error = invitado con motivo |
| Invitado no ve ni guarda | El Orquestador ni siquiera pide contexto a la memoria sin sesión dueño vigente |
| Menores nunca se registran | Registro exige declaración de mayoría de edad + consentimiento expreso |
| Solo embeddings, en el teléfono | Nunca se guarda foto ni audio; centroides cifrados AES-GCM con llave del Android Keystore, en almacenamiento privado |
| Borrable | Botón "Borrar mis datos biométricos": elimina archivo **y** llave |
| Solo sesiones despiertas | El reconocimiento lo dispara el usuario con el botón; nada ambiental ni en segundo plano |
| Sesión que caduca | Modo dueño dura 5 minutos; al abrir la app siempre se empieza invitado |
| Muestras de verdad | Registro con 3 muestras de cara + 3 de voz, consistentes entre sí (si parecen dos personas, no se guarda) |
| Calidad antes que identidad | Cara: un solo rostro, cerca, de frente, ojos abiertos (ML Kit). Voz: ≥1.5 s, volumen suficiente, sin saturar (análisis PCM) |

## Qué se hizo

- `domain/identidad/Identidad.kt` — Política pura y probada: embeddings,
  similitud coseno fail-closed, registro (consentimiento/mayoría de
  edad/muestras/consistencia), reconocimiento cara+voz, sesión con
  caducidad, recolector de muestras y códec versionado del registro
  (lo corrupto = sin registro = invitado).
- `domain/identidad/CalidadSenales.kt` — Puertas de calidad puras de
  cara y de voz (PCM), con motivos claros para el usuario.
- `domain/identidad/PerceptorIdentidad.kt` — El Perceptor real sustituye
  a `PerceptorPendiente`: responde dueño/invitado al Orquestador.
- `data/identidad/AlmacenBiometrico.kt` — Guardado cifrado en reposo
  (AES-GCM + Keystore) y borrado completo.
- `data/identidad/Extractores.kt` — Detector de rostro ML Kit real,
  extractor de cara TFLite enchufable, captura de voz real con
  AudioRecord (solo en memoria) y extractor de voz pendiente declarado.
- `ui/IdentidadScreen.kt` — Pantalla de identidad: modo real,
  consentimiento, mayoría de edad, avance de muestras, reconocerme,
  volver a invitado y borrar datos. Cada motivo se explica en palabras.
- `MainActivity` / `LauncherScreen` — Botón Identidad, modo siempre
  visible en el launcher, foto en memoria vía cámara del sistema
  (miniatura; la captura frontal guiada llega con el modelo) y cableado
  del Perceptor real + sesión en el Orquestador.
- `Orquestador` — Sin sesión dueño vigente no se toca la memoria.
- 17 tests unitarios nuevos (`IdentidadTest`, `CalidadSenalesTest`).
  Regla 7 del V2: Non progredi sine teste.

## Decisiones del segundo agente (para revisión)

1. **Umbrales 0.75 cara / 0.75 voz**, conservadores a propósito: sin
   modelo real contra el que calibrar, bajarlos sería fallar abierto.
   Se calibran con muestras reales en el POCO cuando exista modelo.
2. **Cara Y voz obligatorias** (no basta una señal fuerte): es la lectura
   directa de "nunca fallar a tu favor" + "cara + voz juntas valen más".
   El contexto (horario/lugar) no concede acceso por sí solo.
3. **Sesión dueño de 5 minutos** y arranque siempre invitado.
4. **Foto vía miniatura de la cámara del sistema** por ahora: sin
   CameraX ni modelo, una captura guiada frontal sería escenografía.
   Limitación declarada en código y aquí.

## Qué queda para Miguel

1. En su PC: fusionar en orden PR #1 → PR #2 → este PR, correr
   `assembleDebug` y `testDebugUnitTest` (deben pasar los 6 tests del
   Sprint 1 + los 17 de este sprint).
2. En su POCO: abrir la app (debe decir "Identidad: invitado"), entrar a
   Identidad, probar Muestra de cara (debe evaluar el rostro y avisar
   que falta el modelo, sin fingir registro), Muestra de voz (debe
   grabar 3 s y avisar lo mismo), Reconocerme (debe quedar invitado con
   motivo claro) y, si algún día hay registro, Borrar mis datos.
3. Decidir con el agente principal el modelo de embeddings cara+voz
   (licencia comercial verificada) para cerrar el reconocimiento real.

## Qué NO se probó

- Compilación de la app (sin SDK en esta VM).
- Nada en la PC ni en el POCO de Miguel: cámara, micrófono, ML Kit,
  Keystore y la pantalla en dispositivo real.
- Reconocimiento real de una persona: imposible sin modelo de
  embeddings; no se afirma en ninguna parte que ya reconoce.
