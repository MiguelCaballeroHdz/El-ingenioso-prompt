# Licencias y atribución de modelos cara+voz

Integración del 2026-12-11 (opción 1 de Miguel: SFace + WeSpeaker,
Ruta A ONNX Runtime único). Los pesos **no van en git**: se descargan
de la fuente oficial con `scripts/descargar-modelos.ps1` (Windows) o
`scripts/descargar-modelos.sh`, que verifican tamaño y SHA-256 fijados
aquí abajo. Si el hash no coincide, el script borra el archivo y truena.

## Cara: SFace (OpenCV Zoo)

- Archivo: `face_recognition_sface_2021dec.onnx`
  (38,696,353 bytes, entrada 112×112 alineada RGB 0–255, salida 128-d)
- SHA-256: `0ba9fbfa01b5270c96627c4ef784da859931e02f04419c829e83484087c34e79`
- Fuente oficial: https://github.com/opencv/opencv_zoo/tree/master/models/face_recognition_sface
  (descarga fijada a un commit del repo oficial en el script)
- Licencia: **Apache License 2.0** sobre todos los archivos del
  directorio, incluido el ONNX (declarado en el README del directorio
  del OpenCV Zoo). Uso comercial permitido conservando la licencia y
  los avisos de atribución. Texto completo:
  https://www.apache.org/licenses/LICENSE-2.0
- Hueco honesto (ver `INVESTIGACION-MODELOS-CARA-VOZ.md`): OpenCV no
  documenta con qué dataset se entrenó este peso exacto; el issue
  https://github.com/opencv/opencv_zoo/issues/313 pide aclaración y no
  se verificó respuesta del mantenedor. El grant Apache-2.0 sobre el
  archivo es explícito; la procedencia no está documentada. Riesgo
  residual bajo-medio, no cero. Antes de cobrar suscripción conviene
  preguntar en ese issue o cambiar a la alternativa sin sombra.

## Voz: WeSpeaker ResNet34-LM (VoxCeleb)

- Archivo: `wespeaker_en_voxceleb_resnet34_LM.onnx`
  (26,530,589 bytes, entrada fbank [1, tramas, 80], salida 256-d)
- SHA-256: `ce2c5db3fb2c438f1d58de35577c951bc27ea0d41ef74968de4a480a1a59e39b`
  (hash del archivo descargado de la fuente oficial el 2026-12-11)
- Fuente oficial del ONNX: release de sherpa-onnx
  https://github.com/k2-fsa/sherpa-onnx/releases/tag/speaker-recongition-models
  (el tag lleva la errata "recongition" tal cual; así resuelve)
- Modelo: WeSpeaker (wenet-e2e), ResNet34 con large-margin fine-tuning,
  entrenado con VoxCeleb2. Política de WeSpeaker: el modelo
  preentrenado sigue la licencia de su dataset.
- Licencia: **Creative Commons Attribution 4.0 International
  (CC-BY-4.0)**, uso comercial permitido **con atribución**:
  https://creativecommons.org/licenses/by/4.0/
- Atribución: modelo de embeddings de hablante WeSpeaker
  ResNet34-LM (equipo WeSpeaker, https://github.com/wenet-e2e/wespeaker),
  entrenado con el dataset VoxCeleb (A. Nagrani, J. S. Chung y
  A. Zisserman, Universidad de Oxford), exportado a ONNX por el
  proyecto sherpa-onnx (k2-fsa). Sin cambios a los pesos.
- Matiz sin suavizar: Oxford licencia CC-BY el dataset que distribuye;
  el copyright de los videos originales sigue con sus dueños. Queda el
  riesgo de fondo de todo modelo entrenado con audio de YouTube.

## Runtime: ONNX Runtime (Microsoft)

- Dependencia: `com.microsoft.onnxruntime:onnxruntime-android:1.19.2`
  (Maven Central), licencia **MIT**:
  https://github.com/microsoft/onnxruntime/blob/main/LICENSE
- Versión fijada a propósito: corre los opsets de ambos modelos,
  el AAR pide minSdk 21 (el proyecto usa 26), no agrega permiso de
  internet y su librería arm64 es la más ligera de las versiones
  comparadas. Subir de versión exige re-verificar minSdk, permisos
  (versiones nuevas agregan INTERNET y telemetría) y alineación de
  página de 16 KB antes de publicar.

## En la app

La pantalla de Identidad muestra la atribución corta de ambos modelos.
Esta pantalla de licencias completa y el aviso legal final antes de
cobrar suscripción quedan para revisión del agente principal.

## Voz a texto: Vosk + modelo español small-es-0.42 (Sprint 3)

- Librería: `com.alphacephei:vosk-android:0.3.75` (Maven Central) +
  `net.java.dev.jna:jna:5.18.1`, licencia **Apache License 2.0**
  (declarada en el POM oficial). Código: https://github.com/alphacep/vosk-api
- Modelo: `vosk-model-small-es-0.42` (39,817,833 bytes el zip),
  SHA-256 `09b239888f633ef2f0b4e09736e3d9936acfd810bc65d53fad45261762c6511f`,
  fuente oficial https://alphacephei.com/vosk/models.html — la página
  oficial de modelos lo lista con licencia **Apache 2.0** y WER 16.02
  (Common Voice test) / 11.21 (MLS). Uso comercial permitido con
  atribución a Alpha Cephei. El modelo grande es-0.42 (1.4 GB, WER
  7.50) queda descartado por tamaño para teléfono gama media.
- Los pesos no van en git: `scripts/descargar-modelos.*` los baja de la
  fuente oficial, verifica SHA-256 y los deja en
  `app/src/main/assets/modelos/vosk-model-small-es-0.42` con el archivo
  `uuid` que StorageService exige.

## Lenguaje: Qwen3-0.6B GGUF oficial (Sprint 3)

- Archivo: `Qwen3-0.6B-Q8_0.gguf` (639,446,688 bytes),
  SHA-256 `9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031`
  (verificado al descargarlo el 2026-12-11).
- Fuente oficial: https://huggingface.co/Qwen/Qwen3-0.6B-GGUF fijado al
  commit `23749fefcc72300e3a2ad315e1317431b06b590a`. Licencia
  **Apache License 2.0** sobre los pesos (LICENSE en el repo oficial):
  uso comercial permitido conservando licencia y atribución a Qwen
  (Alibaba Cloud).
- Verdad sin suavizar: el repo oficial solo publica la cuantización
  Q8_0 (639 MB). El Q4_K_M de ~484 MB que citaba la spec/config anterior
  no existe en la fuente oficial: sería de un tercero (licencia
  heredada Apache-2.0 pero procedencia de la cuantización ajena) o
  cuantizado por nosotros desde el oficial. Decisión para Miguel /
  agente principal en `SPRINT-3-QWEN-VOSK-TEXTO.md`.
- El GGUF no va en git ni dentro del APK: el script lo baja a
  `modelos-locales/` en la PC y se copia al teléfono.

## Motor: llama.cpp oficial (Sprint 3, cierre)

- Miguel eligió el 2026-12-11 la opción 1: llama.cpp oficial
  (ggml-org/llama.cpp) integrado por nosotros con JNI propio
  (`app/src/main/cpp/llama_jni.cpp`), sin librería comunitaria.
- Versión fijada: tag **b13209**, commit
  `a48159cd9903ccaaa585f393ec086a0a921d89b5`. Tarball oficial de
  codeload.github.com, SHA-256
  `d8d0f74cd33a7f45ae6f3af2a8faadedaa9a0b855572d1947680298f9e2115d3`
  (descargado y verificado el 2026-12-11).
- Licencia: **MIT** (Copyright (c) 2023-2026 The ggml authors),
  verificada en el LICENSE del repo oficial:
  https://github.com/ggml-org/llama.cpp/blob/master/LICENSE
  Uso comercial permitido conservando el aviso de copyright y la
  licencia. El aviso viaja en el fuente descargado y esta atribución
  queda en el repo y en la pantalla de Identidad.
- El fuente no va en git (~209 MB descomprimido):
  `scripts/descargar-llama-cpp.ps1`/`.sh` lo bajan de la fuente
  oficial, verifican el hash fijado y lo dejan en
  `app/src/main/cpp/llama.cpp/` (ignorado por git). Si el hash no
  coincide, el script borra y truena. Solo se compila el núcleo
  (libllama + ggml), estático, sin servidor ni herramientas.
- Subir de tag exige re-verificar API JNI, hash y licencias antes de
  publicar: la API de llama.cpp cambia seguido.
