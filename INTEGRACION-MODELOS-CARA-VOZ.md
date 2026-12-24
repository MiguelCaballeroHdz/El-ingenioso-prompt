# Integración SFace + WeSpeaker (Ruta A) — 2026-12-11

Miguel eligió la opción 1 de `INVESTIGACION-MODELOS-CARA-VOZ.md`:
**SFace (cara) + WeSpeaker ResNet34-LM (voz), un solo motor ONNX
Runtime + fbank propio en Kotlin validado por paridad.** Rama
`integracion-sface-wespeaker`, apilada sobre `docs-modelos-cara-voz`
(PR #4); se fusiona después de #1 → #2 → #3 → #4. Quinto en la fila.

**NO SE AFIRMA QUE COMPILA LA APP.** Sin SDK de Android en la VM del
segundo agente, el build se verifica en la PC de Miguel. Tampoco se
afirma reconocimiento real de una persona: eso solo se sabe en su POCO
con su cara y su voz, calibrando.

## Qué se integró

- **Motor único:** ONNX Runtime Android 1.19.2 fijado (ver
  `LICENCIAS-MODELOS.md` por qué esa versión). TensorFlow Lite salió
  de las dependencias: ya no se usa.
- **Cara real:** ML Kit con landmarks → alineación por similitud a la
  plantilla 112×112 de OpenCV (`AlineacionFacial`, puro y probado) →
  SFace ONNX (RGB 0–255 NCHW → 128-d). Nada de escalar la foto completa.
- **Voz real:** captura de ~5 s → fbank Kaldi en Kotlin
  (`FbankKaldi`: 80 bins, 25/10 ms, Hamming, pre-énfasis 0.97, DC
  fuera, FFT 512, log, CMN por bin) → WeSpeaker ONNX
  ([1, tramas, 80] → 256-d). Puerta de calidad nueva: se exigen
  **2.5 s de voz neta** estimada; con menos se pide repetir.
- **Pesos fuera de git:** `scripts/descargar-modelos.ps1` / `.sh`
  bajan los dos ONNX de la fuente oficial a
  `app/src/main/assets/modelos/` y verifican tamaño + SHA-256 fijados;
  si no coinciden, borran y truenan. `.gitignore` los excluye. En la
  app, el extractor verifica el tamaño exacto del asset; sin pesos (o
  con otro archivo) se declara no disponible y la sesión queda
  invitado con el motivo en pantalla. Fail-closed intacto.
- **Umbrales provisionales, sin heredar los 0.75/0.75:** cara 0.363
  (coseno oficial SFace), voz 0.50 (conservador, sobre el punto de
  igual error reportado ~0.34). Consistencia de registro por señal:
  cara ≥0.50, voz ≥0.60 entre muestras. **Nada de esto está calibrado**
  con Miguel en su POCO; son punto de partida, no garantía.
- **Modo medición para calibrar:** botón en Identidad que foto+voz
  contra el registro y solo muestra puntajes y umbrales. No abre
  sesión, no guarda foto/audio/vector. El reconocimiento normal
  también muestra sus puntajes.
- **Garantías del Sprint 2 intactas:** consentimiento expreso y
  mayoría de edad (menores nunca se registran), solo embeddings
  cifrados (nunca fotos ni audios), borrado biométrico completo,
  sesión dueño de 5 minutos, arranque invitado, invitado sin acceso
  al Maestro, cara Y voz obligatorias.

## Qué debe hacer Miguel en su PC

1. Fusionar en orden PR #1 → #2 → #3 → #4 → este PR.
2. Bajar los pesos (una vez, ~63 MB):
   `powershell -ExecutionPolicy Bypass -File scripts\descargar-modelos.ps1`
   Debe decir "OK verificado" en ambos. Si truena por hash, no
   compiles: avisa, algo cambió en la fuente.
3. Compilar y probar: `assembleDebug` y `testDebugUnitTest`
   (deben pasar los tests de gestos, identidad, calidad, alineación
   y paridad de fbank). Sin el paso 2 la app compila igual pero vive
   en modo invitado y lo dice; con el paso 2 ya reconoce de verdad.
4. Instalar en el POCO. La app crecerá: modelos ~63 MB sin comprimir
   + librería ONNX arm64 ~18 MB antes de compresión del APK.

## Qué probar en el POCO y cómo calibrar

1. **Sin registro:** Identidad debe decir invitado. Registra 3 caras
   y 3 voces (habla los 5 segundos completos en cada muestra; si
   callas, te pedirá repetir por voz neta). Guarda el registro.
2. **Reconocerme** contigo: debe decir dueño y mostrar puntajes.
   Anota cara y voz en varias sesiones: luz de día, luz baja, con y
   sin lentes si aplica, ángulos leves; voz con frase fija y libre,
   callado y con ruido típico.
3. **Impostores:** 5–10 adultos voluntarios con consentimiento
   expreso (nunca menores) usan **Medir puntajes** — no se registran,
   solo se miden contra tu registro. Anota sus puntajes.
4. **Regla de ajuste:** umbral por encima del impostor más alto
   observado más un margen, aceptando que a veces te rechace a ti
   antes que un solo falso positivo. Si tus puntajes y los de
   impostores se traslapan, no bajes el umbral a ciegas: mejora luz,
   distancia o registro, o se queda en invitado. Los umbrales viven
   en un solo lugar (`PoliticaIdentidad`) y el cambio se anota en el
   MAPA con los datos y el margen.
5. **Borrar datos** y confirmar que vuelve a invitado sin registro.

Límite declarado: no hay anti-suplantación (una foto impresa o una
grabación de tu voz pueden engañar a estos modelos). El modo dueño
protege el Maestro de curiosos, no de un atacante decidido. Si eso no
basta, es otro slice (reto de frase aleatoria + gesto), no bajar
umbrales.

## Verificado de este lado (VM del segundo agente)

- Tests puros con kotlinc + JUnit: **28 tests, OK** (identidad,
  calidad, alineación con datos sintéticos y paridad de fbank).
- **Paridad fbank:** valores de referencia generados con
  torchaudio.compliance.kaldi.fbank + CMN sobre señal sintética
  determinista; el Kotlin coincide dentro de la tolerancia declarada
  de 0.02 en log-energía en los puntos fijados del test.
- **ONNX en la VM (CPU, entradas sintéticas):** SFace acepta
  [1,3,112,112] y devuelve [1,128] finito y determinista; WeSpeaker
  acepta fbank [1,498,80] de 5 s y devuelve 256-d finito; dos voces
  sintéticas parecidas dan coseno 0.86 y una distinta 0.26. Esto
  verifica formas y que los archivos fijados corren; **no** prueba
  reconocimiento de personas reales ni el POCO.
- Hashes y tamaños de ambos pesos verificados al descargarlos de la
  fuente oficial; metadatos del ONNX de voz confirman
  `feature_normalize_type=global-mean` y `normalize_samples=0`
  (muestra en rango int16), que es lo que el fbank implementa.
- XML de strings validado como bien formado.

## No probado

- Compilación de la app (sin SDK en la VM): ONNX Runtime 1.19.2 con
  AGP 8.2 / Kotlin 1.9.10 / compileSdk 34 se verifica en la PC.
- Nada en el POCO: cámara, landmarks ML Kit en foto real, micrófono,
  latencia de ambos modelos, tamaño final del APK, Keystore.
- Reconocimiento real y umbrales: sin calibrar con cara/voz reales
  en español mexicano. El punto de la nariz de ML Kit es la base y la
  plantilla espera la punta: desplazamiento chico que la calibración
  debe absorber; si los puntajes de cara salen bajos, es el primer
  sospechoso.
- La foto sigue siendo la miniatura de la cámara del sistema (puede
  salir chica o de la cámara trasera según el teléfono): la captura
  frontal guiada sigue pendiente y puede importar para la calidad.

## Decisiones del segundo agente (para revisión)

1. ONNX Runtime **1.19.2** fijado (minSdk del AAR 21, sin permiso de
   internet, librería arm64 más ligera); subir exige re-verificar.
2. Pesos **fuera de git** con script + hash; en la app se verifica
   tamaño exacto, no hash en cada arranque.
3. Umbrales provisionales cara 0.363 / voz 0.50 y consistencia de
   registro cara 0.50 / voz 0.60, hasta calibrar.
4. Captura de voz de 5 s y exigencia de 2.5 s de voz neta estimada
   con ventanas RMS de 10 ms (estimación simple, declarada).
5. Modo medición que nunca concede sesión, y puntajes visibles al
   reconocer, para calibrar sin herramientas externas.
6. TensorFlow Lite fuera de dependencias (Ruta A: un solo motor).
