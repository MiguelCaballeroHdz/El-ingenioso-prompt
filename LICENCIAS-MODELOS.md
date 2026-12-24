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
