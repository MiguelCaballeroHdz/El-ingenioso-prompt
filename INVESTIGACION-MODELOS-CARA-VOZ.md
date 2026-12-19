# Investigación de modelos de embeddings cara+voz — 2026-12-11

Segundo agente (Takamura), a petición de Miguel mientras prueba/fusiona
los PR #1 → #2 → #3. Solo investigación: **no se subió ningún peso de
modelo al repo ni se integró código de reconocimiento**. La decisión es
de Miguel con el agente principal.

## La verdad primero

1. **El problema no es el código, son los pesos.** Casi todos los modelos
   famosos de cara tienen código MIT/Apache pero pesos "non-commercial
   research only" o sin grant comercial. Para un producto con
   suscripción eso es descartado, no un detalle.
2. **En voz la historia es mejor:** VoxCeleb es **CC-BY-4.0 con uso
   comercial permitido** (no CC-BY-NC, como se repite por error), y hay
   pesos ONNX listos con licencia comercial verificada.
3. **Ningún candidato de cara sirve con el extractor actual tal cual:**
   todos exigen rostro recortado y alineado a 112×112 por 5 landmarks.
   Hoy se escala la foto completa. Agregar detección + alineación (ML Kit
   ya está en dependencias y da landmarks) es un slice obligatorio, sea
   cual sea el modelo. Sin alineación, las métricas publicadas no aplican.
4. **Los umbrales 0.75/0.75 no se heredan.** Cada modelo tiene su escala
   de coseno (SFace: 0.363 oficial; voz tipo WeSpeaker: mismo-hablante
   típico muy por debajo de 0.75). Con 0.75 en voz, lo probable es
   rechazar al dueño casi siempre. Se calibra con muestras reales o no
   se abre el Maestro: fail-closed.
5. **Tamaño:** la pareja recomendada suma ~63 MB de modelos + runtime
   antes de compresión/cuantización. Es el costo real de hacerlo local y
   legal; hay rutas para bajarlo (int8/fp16) que hay que medir, no asumir.

## Restricciones reales del PR #3 (verificadas en la rama)

- Android minSdk 26, compile/target 34. TensorFlow Lite 2.14.0 y ML Kit
  face-detection 16.1.5 ya en dependencias. ONNX Runtime **no** está.
- Cara: `assets/modelos/cara_embedding.tflite`, entrada foto completa
  escalada a 112×112 RGB float en [-1, 1], salida vector de cualquier
  dimensión, similitud coseno, umbral 0.75 sin calibrar. Sin recorte ni
  alineación hoy.
- Voz: captura AudioRecord 16 kHz mono PCM 16-bit, 3 s, puerta de
  calidad ≥1.5 s. Extractor de voz pendiente (devuelve null): falta
  preproceso + modelo. Umbral 0.75 sin calibrar.
- Registro 3+3 muestras consistentes, centroides cifrados, sesión dueño
  de 5 min, invitado no toca el Maestro (V2 §8, §12, §15).

## Recomendación principal

### Cara: SFace (OpenCV Zoo) — `face_recognition_sface_2021dec.onnx`

- **Licencia de pesos VERIFICADA en fuente primaria:** el directorio del
  OpenCV Zoo dice "All files in this directory are licensed under Apache
  2.0 License", incluido el ONNX:
  https://github.com/opencv/opencv_zoo/tree/master/models/face_recognition_sface
- MobileFaceNet con pérdida SFace, ONNX de 36.9 MB, entrada 112×112
  alineada RGB 0–255 (normalización dentro del grafo; **no** [-1, 1]
  como la interfaz actual), salida 128-d. LFW 99.60% con umbral coseno
  oficial **0.363**; CALFW 93.95%, AgeDB-30 94.90%, CFP-FP 94.80%
  (docs de OpenCV): https://docs.opencv.org/5.x/tutorials/dnn/dnn_face/dnn_face.html
- **Hueco honesto:** OpenCV no documenta con qué dataset se entrenó ese
  peso exacto; el issue #313 del zoo pide aclaración comercial y de
  procedencia (el paper de SFace usa CASIA-WebFace, VGGFace2, MS1MV2) y
  no se verificó respuesta del mantenedor:
  https://github.com/opencv/opencv_zoo/issues/313
  El grant Apache-2.0 sobre el archivo es explícito; la procedencia no
  está documentada. Riesgo residual bajo-medio, no cero. Antes de
  cobrar suscripción: dejar licencia + hash fijados en el repo y, si se
  quiere cero sombra, preguntar en ese issue.
- Hay variante int8 en el zoo (accuracy 0.9932–0.9942 en su eval);
  tamaño exacto no verificado. Latencia en el POCO no verificada.

### Voz: WeSpeaker ResNet34-LM vía sherpa-onnx

`wespeaker_en_voxceleb_resnet34_LM.onnx` (26.5 MB, 256-d).

- **Licencia de pesos VERIFICADA:** CC-BY-4.0 (uso comercial con
  atribución). La política de WeSpeaker: el modelo preentrenado sigue la
  licencia de su dataset; VoxCeleb es CC-BY-4.0 comercial:
  https://huggingface.co/pyannote/wespeaker-voxceleb-resnet34-LM/raw/main/README.md
  https://github.com/wenet-e2e/wespeaker/blob/master/docs/pretrained.md
- Matiz sin suavizar: Oxford licencia CC-BY el dataset que distribuye;
  el copyright de los videos originales sigue con sus dueños. La cadena
  práctica (dataset CC-BY + pesos CC-BY) es la que usan pyannote,
  WeSpeaker, NVIDIA y SpeechBrain; queda el riesgo de fondo de todo
  modelo entrenado con audio de YouTube sin consentimiento de hablantes.
- EER 0.797% en VoxCeleb1-O limpio con coseno (protocolo de enunciados
  largos; con 3 s será peor). El fine-tuning LM rinde mejor con audios
  >3 s: la captura actual de 3 s está en el borde; conviene subir a ~5 s.
- Preproceso: fbank Kaldi log-mel 80 bins, 25/10 ms, CMN por enunciado.
  Con **sherpa-onnx** no hay que escribir el fbank: su
  `SpeakerEmbeddingExtractor` recibe la onda y hace las features según
  los metadatos del ONNX; hay app Android oficial de speaker ID.
  sherpa-onnx es Apache-2.0 y avisa que hay que revisar la licencia del
  modelo elegido: https://k2-fsa.github.io/sherpa/onnx/speaker-identification/apk-cn.html
- Español: entrenado en VoxCeleb (mayoría inglés). Ningún candidato
  publica EER en español. El embedding es en gran parte independiente
  del idioma, pero el error real en español mexicano con micrófono de
  POCO solo se sabe midiendo.

### La decisión de runtime (hay que probarla, no asumirla)

Ambos modelos recomendados son ONNX y hoy la app solo trae TFLite.
Dos rutas serias:

- **Ruta A — ONNX Runtime único:** agregar `onnxruntime-android`
  (AAR completo 24.4 MB con todas las ABI; `libonnxruntime.so` arm64
  ~16.3 MB sin comprimir, docs ORT 1.18) y escribir el fbank Kaldi en
  Kotlin validándolo contra la referencia de WeSpeaker. Un solo
  runtime para cara+voz; el riesgo es equivocarse en el fbank, y se
  mitiga con tests de paridad (audios conocidos: mismo hablante coseno
  alto, distinto bajo).
- **Ruta B — sherpa-onnx para voz + SFace convertido a TFLite:**
  sherpa resuelve el fbank de voz; SFace se convierte ONNX→TFLite
  (onnx2tf) validando paridad de embeddings (coseno ≥0.999 contra el
  ONNX en un set fijo). Riesgos: la conversión no está probada para
  este archivo, y meter sherpa (que trae su propio ONNX Runtime) junto
  al AAR de ORT puede duplicar `libonnxruntime.so`; por eso en esta
  ruta la cara va en TFLite, que ya está en dependencias.

Costo estimado en APK sin cuantizar: SFace 36.9 + voz 26.5 + runtime
~16 ≈ **+79 MB** antes de compresión (splits por ABI ayudan).
Cuantización int8/fp16 puede bajar los modelos a ~1/4–1/2, con pérdida
de accuracy **no verificada** en estos checkpoints: experimento con
medición, no promesa.

## Alternativas

1. **Cara AuraFace-v1 (fal.ai):** licencia la más limpia — Apache-2.0 y
   declaración explícita de entrenamiento con datos comerciales para
   uso comercial; LFW 99.65%, entrada 112×112 [-1, 1] → 512-d (encaja
   con la interfaz actual salvo alineación):
   https://huggingface.co/fal/AuraFace-v1
   Pero es un ResNet100 de ~260 MB: tamaño y latencia probablemente
   inaceptables en un POCO gama media sin cuantización agresiva, y
   convertir un R100 a TFLite es lo más riesgoso. Ojo: su repo empaqueta
   también el detector SCRFD de InsightFace, que sigue non-commercial;
   solo el modelo de reconocimiento es Apache-2.0. Es la opción si el
   hueco de procedencia de SFace no convence y se acepta el costo.
2. **Voz NVIDIA TitaNet-Small vía sherpa** (40.3 MB ONNX, 192-d, EER
   1.08%): entrenado también con telefonía (Fisher/Switchboard), puede
   aguantar mejor canal/ruido. Pero la licencia del *small* es ambigua
   entre fuentes (NGC dice licencia NeMo; el *large* es CC-BY-4.0
   explícito) y la cadena incluye corpus LDC restrictivos. Solo si
   ResNet34 rinde mal en la prueba en español, resolviendo antes la
   licencia.
3. **Voz 3D-Speaker CAM++ en_voxceleb** (29.6 MB, 192-d, Apache-2.0
   declarado, EER 0.65–0.73%): si CC-BY incomoda. Antes hay que
   verificar si el ONNX de sherpa es el checkpoint LM y un riesgo
   técnico concreto: el pooling por segmentos de CAM++ en el export
   ONNX estándar puede degradar el embedding cuando la longitud no es
   múltiplo de 100 (con 3 s no lo es).
4. **Pagar licencia:** InsightFace vende licencia comercial de sus
   packs (buffalo_l/s) y MSU la de AdaFace. Precios no verificados;
   exigen contacto comercial. Técnicamente serían modelos excelentes
   (el `w600k_mbf` de buffalo_s: ~13.6 MB, 112×112 [-1, 1], 512-d),
   pero hoy, sin pagar, están prohibidos para suscripción.

## Descartados y por qué (verificado en fuente primaria salvo nota)

Cara:
- **InsightFace buffalo_l/s, glintr100:** código MIT, pesos
  "non-commercial research purposes only":
  https://pypi.org/project/insightface/1.0.1/ y
  https://www.insightface.ai/solutions/face-recognition-licensing
- **EdgeFace (Idiap):** CC BY-NC-SA 4.0 en su card oficial, entrenado en
  WebFace260M: https://huggingface.co/Idiap/EdgeFace-Base
- **AdaFace:** "commercial use requires a license from Michigan State
  University": https://github.com/mk-minchul/AdaFace
- **MobileFaceNet sirius-ai / .tflite que circulan:** repo Apache-2.0
  sin grant separado de pesos; entrenamiento MS1M/VGGFace2. Encajaría
  perfecto en lo técnico (~5 MB, TFLite, [-1, 1]) y aun así: riesgo.
  https://github.com/sirius-ai/MobileFaceNet_TF
- **FaceNet (davidsandberg/timesler):** MIT de código, pesos
  VGGFace2/CASIA sin grant comercial; 160×160 y ~110 MB, mal encaje
  móvil. https://github.com/timesler/facenet-pytorch
- **GhostFaceNet / MagFace:** MIT/Apache de repo, pesos MS1MV2/3 o
  CASIA sin grant comercial separado.
  https://github.com/HamadYA/GhostFaceNets ·
  https://github.com/IrvingMeng/MagFace
- **dlib ResNet:** pesos en dominio público según su autor, pero
  formato `.dat` propio sin ONNX/TFLite oficial; portarlo es
  reimplementación y es más débil. Solo si todo lo demás falla.
- **YuNet / MediaPipe:** detectan y dan landmarks, no identifican. No
  son candidatos de embedding.

Voz:
- **SpeechBrain ECAPA-TDNN:** licencia Apache-2.0 la más limpia y EER
  0.80%, pero sin ONNX/TFLite oficial: conversión propia desde
  checkpoint PyTorch de ~85 MB. No compensa frente a ONNX listo.
  https://huggingface.co/speechbrain/spkrec-ecapa-voxceleb/raw/main/README.md
- **3D-Speaker variantes zh (CAM++ zh_en_advanced, ERes2NetV2):**
  Apache-2.0 declarado, pero entrenadas con un dataset propietario de
  200k hablantes no divulgado: procedencia no verificable.
- **Resemblyzer:** sin EER oficial, LSTM de 2019, dormido, conversión
  incómoda. **Vosk spk-0.4:** dataset no divulgado, sin EER, x-vector
  viejo con runtime Kaldi propio. **clovaai ResNetSE34:** sin ONNX ni
  licencia de pesos, dormido. **Kaldi x-vector:** EER ~3%+, obsoleto.
  **pyannote/embedding original:** gated, sustituido por el wrapper
  WeSpeaker CC-BY.

Datasets de cara que contaminan casi todo: MS-Celeb-1M/MS1MV2/3
(retirado por Microsoft en 2019, solo investigación), Glint360K
("non-commercial research purposes only" textual), VGGFace2 y
CASIA-WebFace (investigación/no comercial), WebFace260M/42M
(investigación con acuerdo). Matiz honesto: si la restricción del
dataset contamina jurídicamente los pesos no está resuelto en general;
pero cuando el autor pone "non-commercial" sobre los pesos no hay
matiz, y sin grant alguno cobrar suscripción es apostar.

## Costo de integración estimado (trabajo, no dinero)

1. **Alineación facial** (obligatoria): landmarks ML Kit →
   transformación de similitud al template 112×112, captura frontal
   guiada en vez de miniatura, tests con fotos reales. Slice moderado.
2. **Runtime:** Ruta A (ORT + fbank Kotlin con tests de paridad) o
   Ruta B (sherpa + conversión SFace→TFLite con paridad). Slice
   moderado; incluye medir APK y latencia en el POCO.
3. **Extractores reales:** cara (entrada 0–255, 128-d) y voz (onda →
   embedding 256-d), captura de voz a ~5 s y puerta de calidad con voz
   neta ≥2.5–3 s tras recorte de silencios (1.5 s no alcanza para
   verificar identidad: se rechaza o se pide repetir).
4. **Registro más fuerte:** 3–5 tomas por señal en sesiones distintas
   (luz/ángulo/hora variados), centroide como ya hace el PR #3.
5. **Licencias en la app:** pantalla de licencias con Apache-2.0
   (SFace/OpenCV) y atribución CC-BY-4.0 (WeSpeaker/pyannote/VoxCeleb),
   más nota de procedencia y hash de cada modelo en el repo. Los pesos
   no se suben al repo sin decisión explícita: se descargan de la
   fuente oficial con hash fijado o se empaquetan en el APK según se
   decida al integrar.
6. **Calibración** (abajo): media jornada de Miguel en el POCO con
   voluntarios adultos que consientan; nunca menores.

## Plan de calibración de umbrales (fail-closed)

1. **Datos:** Miguel (dueño) en varias sesiones reales: luz de día,
   luz baja, con/sin lentes si aplica, ángulos leves; voz con frase
   fija y frase libre, ambiente callado y con ruido típico. Impostores:
   5–10 adultos voluntarios con consentimiento expreso, mismas
   condiciones. Nada se sube a la nube; las muestras de calibración no
   se guardan como registro (solo puntajes).
2. **Puntajes:** distribución de cosenos dueño-vs-registro e
   impostor-vs-registro por señal. Punto de partida: cara 0.363
   (oficial SFace), voz sin heredar el 0.75 (se espera mucho menor).
3. **Regla de elección:** umbral por encima del máximo impostor
   observado más un margen, aceptando rechazos al dueño antes que un
   solo falso positivo. Si las distribuciones se traslapan, no se baja
   el umbral a ciegas: se mejora captura/registro o se queda en
   invitado. Cara Y voz obligatorias se mantiene: dos señales débiles
   no suman acceso.
4. **Validación:** repetir en otro día y con otra luz/ruido antes de
   fijar los umbrales en `PoliticaIdentidad`; anotar en el MAPA los
   umbrales elegidos, con qué datos y qué margen quedó.
5. **Anti-suplantación (límite declarado):** foto impresa o grabación
   de la voz pueden engañar a estos modelos; no hay liveness en este
   alcance. El modo dueño protege el Maestro de curiosos, no de un
   atacante decidido. Si eso no basta, es otro slice (reto de frase
   aleatoria + gesto), no bajar umbrales.

## Qué no se verificó

- Latencia y tamaño real en el POCO de SFace (FP32/int8), WeSpeaker y
  del runtime elegido; tamaño exacto del AAR de sherpa-onnx arm64.
- Éxito y paridad de convertir SFace ONNX→TFLite; pérdida por
  cuantización int8/fp16 en ambos modelos.
- Respuesta de OpenCV sobre procedencia de SFace (issue #313).
- EER en español mexicano de cualquier candidato de voz; umbral de voz
  útil con captura de 3–5 s en el POCO.
- Precios de licencias comerciales InsightFace/MSU.
- Texto completo de la LICENSE de AuraFace (card y espejos sí).

## Opciones para Miguel

1. **Recomendada:** SFace + WeSpeaker ResNet34-LM, Ruta A (ONNX Runtime
   único + fbank propio validado). Legal con atribución, ONNX directo,
   costo: alineación + runtime + calibración.
2. SFace + WeSpeaker, Ruta B (sherpa-onnx voz + SFace convertido a
   TFLite). Menos riesgo de fbank, más riesgo de conversión.
3. AuraFace-v1 + WeSpeaker: licencia de cara sin sombra de
   procedencia, pagando tamaño/latencia de un ResNet100.
4. Pagar licencia comercial (InsightFace buffalo_s o AdaFace/MSU) +
   WeSpeaker: mejor modelo de cara móvil, costo en dinero por cotizar.
5. Esperar: seguir en modo invitado hasta fusionar y probar #1–#3; la
   investigación queda en el repo para decidir después.
