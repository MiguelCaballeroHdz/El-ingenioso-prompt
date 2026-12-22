# MAPA — El-ingenioso-prompt

## Qué es

Compañero local que vive en el teléfono (launcher/widget) con memoria en
**Libro.md**: el producto es el libro Markdown del usuario, no la app.
Borrador de día → consolidación de noche → Maestro (DATO / REGLA /
RECUERDO, se descarta BASURA) → Tomos cuando crece. 5 gestos, doble prompt
(Maestro inamovible sobre el prompt de personalidad del usuario), un slot
de avatar y uno de personalidad, exportación "YA" a PDF/JSON. IA local
Qwen3-0.6B (Apache 2.0 verificado: uso comercial permitido, incluir
licencia y atribución).

La Biblioteca MD Pública es su **librería semilla** (memoria inicial de
cultura general). El compañero es Quijote y el usuario es Sancho: borrador
de personalidad con citas reales en
`~/workspace/ingenioso-prompt/PERSONALIDAD-QUIJOTE-BORRADOR.md`, esperando
revisión de Miguel. Ojo: "Cosas veredes, amigo Sancho" y "Ladran, Sancho,
luego cabalgamos" **no existen** en el Quijote (verificado en los 128
capítulos); prohibido usarlas como citas.

Es el proyecto de largo plazo y techo alto (suscripción). FotoVenta factura
primero y lo financia.

## Repo

- Público: `MiguelCaballeroHdz/El-ingenioso-prompt`
- Spec consolidada: `IDEA-LIBRO-MD-V2.md` en la raíz del repo.
- Sesiones: jueves 21:00, con reporte final.

## Estado actual (2026-12-22)

EN CURSO: revisión del tramo #17 (identidad en el prompt) — segundo agente — 2026-12-22

- **Qué hay hoy:** cadena completa en código hasta el PR #12
  (Sprints 0-3, identidad cara+voz SFace+WeSpeaker, motor Qwen con
  llama.cpp oficial, Numi registrada y avatares ilustrados góticos de
  Quijote, Dulcinea y Mist), más este PR de orden (#13). **PR #1 y
  PR #2 fusionados por Miguel el 2026-12-15**; `main` quedó en
  `72f714f` e incluye `IDENTIDAD.md` oficial (biblia de personaje,
  voz es-ES, historia verdadera en redonda; decisión de Miguel del
  2026-12-15: si otro documento la contradice, manda `IDENTIDAD.md`)
  y la nota de revisión de Saul del 2026-12-14. La cadena #3→#13
  quedó re-resuelta contra esa `main` en la revista 20:30 del
  2026-12-15 (los choques fueron solo en `MAPA.md`). La revista
  20:30 del 2026-12-16 (este PR #14, solo documentos) deja escrita
  la fila única con la disposición verificada de los PR #8 y #10
  que Saul pidió en su corrección de las 08:00 del 2026-12-16.
  Este tramo (#15) absorbe en la cadena los 5 `webp` de Numi que
  vivían solo en el #10, por decisión de Miguel del 2026-12-18
  18:21 CST («termina primero los webp y después hacemos el
  test»): el APK del #14 no se instala con Numi parcial. La
  punta del #14 (`d356c24`) compiló en la PC de Miguel el
  2026-12-18 (build nativo arm64, 48/48 pruebas, APK de 164 MB
  con Quijote/Dulcinea/Mist ilustrados y Numi sin `webp`); no se
  instaló en el POCO. La decisión de Miguel sustituye la
  confirmación de Saul del 2026-12-17 08:00 (aterrizaje del #10
  tras la cadena, sin slice de absorción) y queda para su
  revisión en la siguiente entrada. El rebuild sobre la punta
  del #15 corrió la noche del 2026-12-18 en la PC/POCO de
  Miguel (reporte de opencode): 48/48 pruebas, APK de
  166,104,085 bytes instalado, Qwen empujado con hash remoto
  idéntico y **primera respuesta real** («Hola, soy el
  quijote. ¿Te ayudan?», 8.11 s; primer parcial a los 5.66 s).
  Gates que pasaron: Numi ilustrada en pantalla, toque largo
  por los 4 personajes ilustrados, gestos/respiración/
  parpadeo y calor/memoria con observación (PSS pico ~1.69 GB
  con el modelo cargado, HAL +~15 °C, batería +0.4 °C, sin
  cierres). Gates que no pasaron: Vosk (bug de timeout que
  sobrescribía la respuesta y transcripción floja de frases
  TTS de prueba) e invitado (no guarda nada, verificado, pero
  el modelo afirmó recuerdos: «Sé de ti», «Recuerdo que...»).
  Este tramo (#16) corrige ambos fallos en código, sin tocar
  la cadena anterior: ver reporte fechado 2026-12-18 al final.
- **Versión:** app `0.2.0-launcher` (versionCode 1), Android
  minSdk 26 / targetSdk 34, solo arm64-v8a. Modelo de lenguaje:
  Qwen3-0.6B Q8_0 oficial (639 MB, Apache-2.0), fuera de git y del
  APK; se copia al teléfono con `scripts/empujar-qwen-al-poco.ps1`.
- **Probado en el POCO de Miguel (2026-12-13, mezcla local de
  opencode, no checkout limpio):** la app compiló, se instaló y
  arrancó; Quijote ilustrado visible con gesto Contestando; Numi
  visible en Contestando con identidad invitado; Vosk en español
  cargado; ruta texto→motor ejercitada sin modelo con fallback
  honesto («no te invento una respuesta»).
- **No probado todavía:** dictación real con Vosk usando la voz
  humana de Miguel (la prueba del #15 usó frases TTS es-MX y
  transcribió mal: parciales «es», «todas»), registro/
  reconocimiento real con calibración de umbrales
  (provisionales cara 0.363 / voz 0.50) y el Libro.md en flujo
  de dueño. La primera respuesta real de Qwen y los 4
  personajes ilustrados con gestos ya constan en el POCO
  (rebuild del #15, 2026-12-18). Las correcciones de este
  tramo (#16) no se compilaron en la VM (decisión de Miguel)
  ni se probaron en PC/POCO: quedan pendientes del rebuild
  sobre esta punta.
- **Fila de fusión única vigente (ninguna otra manda):**
  #3 → #4 → #5 → #6 → #7 → #9 → #11 → #12 → #13 → #14 → #15 →
  #16 → #17 → #18 (este tramo, solo documentos: revisión de
  Takamura del #17 pedida por Saul el 2026-12-22 08:00, sin
  tocar código; el #17, sesión Saul 2026-12-21, mete la
  identidad de personaje dentro del Prompt Maestro — la
  identidad oficial de Quijote y los `personality.json` nunca
  entraban al prompt, y por eso el gate del 2026-12-20 contestó
  genérico; el #16 corrigió los gates del #15 y el #15 absorbió
  los 5 `webp` de Numi del #10). La punta de código sigue
  siendo el #17 (`6b42bef`): este tramo no mueve el build del
  gate. El #1 y el #2 ya se
  fusionaron el 2026-12-15. Disposición de los PR contra `main`
  fuera de la cadena, verificada en los árboles el 2026-12-16:
  - **#8 absorbido por completo en el #9: no fusionarlo.**
    `personality.json` (blob `49d007f`) y `voice.json` (blob
    `8ea5d48`) son idénticos en `personaje/numi` (#8) y en
    `personaje/numi-registro` (#9), y el #9 suma el registro en
    código. Cierre con nota para Miguel/Saul; no se cierra solo.
  - **#10 absorbido por completo en el #15: no fusionarlo.**
    El cableado de las ilustraciones viaja en el #11 y los 5
    `webp` de Numi (`feliz`, `hablando`, `parpadeo`, `pensando`,
    `reposo`) entraron a la cadena en este tramo con los mismos
    blobs que en `personaje/numi-ilustraciones` (#10):
    `a900c1c`, `f8a9fa8`, `ef9b227`, `edcbb7c` y `9369169`,
    verificados en vivo el 2026-12-18. El #10 queda superseded
    como vehículo; su cierre con nota queda para Miguel/Saul
    tras la fusión de la cadena.
- **Siguiente gate:** opencode recompila sobre la punta de
  código del #17 (`6b42bef`; identidad en el prompt sobre las
  correcciones del #16; este tramo #18 es solo documentos y no
  cambia el build), corre las pruebas con conteo (48 + 7 del
  #16 + 3 del #17 = 58 esperadas), instala en el POCO y repite
  los gates: voz con la voz
  real de Miguel sin que el timeout pise la respuesta, invitado
  preguntando por su libro sin que el modelo afirme recuerdos, y
  «¿Dónde estás?» a Quijote contestada en personaje (español de
  España, flema y reposo), no con un saludo genérico. Saul
  revisa la cadena; Miguel fusiona en orden. Detalle en
  «Siguiente paso».

### Historial de estado (entradas fechadas; la fila vigente es la de arriba)

- Sprint 0 correcciones hecho: **PR #1 abierto** (rama
  `sprint-0-correcciones`, 7 slices, un commit). Sin build confirmado en
  la PC de Miguel.
- Sprint 1 gestos hecho: **PR #2 abierto**, apilado sobre PR #1 (rama
  `sprint-1-gestos`): AnimadorAvatar real, AvatarView vectorial (respira
  2 s, parpadea ~3,5 s), 6 tests. Sin modelo Live2D `.moc3` ni SDK
  todavía; licencia Live2D por verificar antes de publicar/comercializar.
- Sprint 2 reconocimiento cara+voz hecho en rama `sprint-2-reconocimiento`
  (PR apilado sobre PR #2): política fail-closed, registro con
  consentimiento y mayoría de edad, almacén cifrado, calidad de cara
  (ML Kit) y voz (PCM), sesión dueño que caduca, modo invitado que no
  toca el Maestro y pantalla de identidad. **Sin modelo de embeddings
  todavía**: sin modelo la app vive en modo invitado y lo dice; no se
  simula reconocimiento. Detalle en `SPRINT-2-RECONOCIMIENTO.md`.
- Investigación de modelos cara+voz hecha (2026-12-11, rama
  `docs-modelos-cara-voz` apilada sobre el PR #3, sin fusionar):
  recomendación SFace (OpenCV Zoo, Apache-2.0 sobre los pesos, con
  hueco de procedencia documentado) + WeSpeaker ResNet34-LM (CC-BY-4.0,
  ONNX listo vía sherpa-onnx u ONNX Runtime). Detalle, descartados,
  costos y plan de calibración en `INVESTIGACION-MODELOS-CARA-VOZ.md`.
  Sin pesos en el repo ni código de reconocimiento integrado.
- Integración SFace + WeSpeaker hecha (2026-12-11, rama
  `integracion-sface-wespeaker` apilada sobre el PR #4, sin fusionar;
  Miguel eligió la opción 1, Ruta A ONNX Runtime único): alineación
  facial por 5 landmarks ML Kit, fbank Kaldi en Kotlin con paridad
  probada contra torchaudio, extractores ONNX reales (cara 128-d,
  voz 256-d), captura de voz de 5 s con 2.5 s de voz neta mínima,
  umbrales provisionales cara 0.363 / voz 0.50 (sin heredar 0.75/0.75),
  modo medición para calibrar sin abrir sesión, pesos fuera de git
  con script de descarga y SHA-256 fijados, licencias y atribución en
  `LICENCIAS-MODELOS.md`. Detalle y guía en
  `INTEGRACION-MODELOS-CARA-VOZ.md`. Sin build confirmado ni prueba en
  POCO: reconocimiento real y calibración quedan pendientes de Miguel.
- Sprint 3 Qwen + Vosk + texto avanzado (2026-12-11, rama
  `sprint-3-qwen-vosk-texto` apilada sobre el PR #5, sin fusionar):
  entrada de texto siempre disponible, voz a texto local con Vosk
  español small-es-0.42 (Apache 2.0, hash fijado, fuera de git),
  núcleo de conversación puro con doble prompt y fail-closed
  (escribir/hablar no concede identidad; invitado nunca pide contexto
  del Maestro), gestos ESCUCHANDO/PENSANDO/CONTESTANDO reales y estado
  honesto de modelos en pantalla. **El motor nativo de Qwen aún no
  corre**: responde sin simular; runtime por decidir con opciones
  numeradas. Corrección: el GGUF oficial de Qwen solo es Q8_0
  (639 MB, hash verificado); el Q4_K_M de 484 MB no existe en la
  fuente oficial. Detalle y guía en `SPRINT-3-QWEN-VOSK-TEXTO.md`.
  Sin build confirmado ni prueba en POCO.
- Motor Qwen con llama.cpp oficial integrado (2026-12-11, rama
  `sprint-3-motor-llama-cpp` apilada sobre el PR #6, séptimo en la
  fila, sin fusionar): Miguel eligió la opción 1. llama.cpp tag
  b13209 (MIT) fuera de git con script + SHA-256 fijado, puente JNI
  propio con streaming/cancelación/errores en palabras, motor Kotlin
  con carga perezosa, NDK 26.1.10909125 + CMake 3.22.1 fijados, solo
  arm64-v8a, contexto 2048/4 hilos/CPU, sampler Qwen3 /no_think.
  Guía paso a paso y fallos comunes en `MOTOR-LLAMA-CPP.md`. Sprint 3
  cerrado en código; falta build nativo en PC y prueba en POCO.
- Avatares en pausa: primero código. (Superado el 2026-12-13 por
  los avatares ilustrados góticos, ver abajo.)
- Personaje Numi registrado en código (2026-12-12, rama
  `personaje/numi-registro` apilada sobre el PR #7, sin fusionar):
  definición del PR #8 absorbida en la cadena (personality.json +
  voice.json, numerología pitagórica honesta, voz neutra sintetizada);
  `numi` es personaje válido en AnimadorAvatar con colores propios
  (verde azulado) en AvatarView y prueba actualizada. El selector de
  personaje sigue siendo Sprint 6: registrarla no la hace elegible
  todavía en pantalla. Al fusionar esta cadena, el PR #8 queda sin
  cambios que aportar y se cierra.
- Ilustraciones de Numi cableadas al avatar (2026-12-12, rama
  `personaje/numi-avatar` apilada sobre el registro, sin fusionar):
  con Numi activa, el avatar muestra su ilustración según el gesto
  (reposo/parpadeo, pensando, hablando, feliz al guardar, parpadeo al
  dormir) con la respiración de siempre; si la imagen falta, cae al
  busto vectorial sin tronar. Mantener presionado el avatar recorre
  los 4 personajes (gancho de prueba; el selector real es Sprint 6).
  Las ilustraciones viajan en el PR #10 hacia main: para compilar
  viendo a Numi, opencode las mezcla en local sobre esta rama
  conservando este MAPA, sin subir la mezcla (fusionar el #10 sobre
  la cadena choca en MAPA.md).
- Tercer fallo del primer build corregido (2026-12-13): las pruebas
  unitarias tronaban en kaptGenerateStubsDebugKotlin por target JVM
  incompatible (javac en 1.8, Kotlin/kapt en 17, sin target fijado en
  app/build.gradle.kts). compileOptions y kotlinOptions quedan en
  17.
- Cuarto fallo del primer build corregido (2026-12-13): con el
  target JVM ya alineado, el compilador de Compose 1.5.4 se negó a
  compilar porque exige Kotlin 1.9.20 y el build raíz fijaba
  1.9.10. Kotlin sube a 1.9.20, par oficial de la tabla
  Compose-Kotlin, sin suppressKotlinVersionCompatibilityCheck.
- Quinto fallo del primer build corregido (2026-12-13): ya con el
  par Kotlin/Compose alineado, la compilación llegó al código y
  tronó en dos tipos: el lanzador de permisos declarado con dos
  tipos de una API anterior (queda con uno, el arreglo de
  permisos) y el retorno del detector de rostros sin tipo
  inferible (queda explícito como lista de rostros de ML Kit; los
  landmarks sin parámetro eran consecuencia). Falta que opencode
  baje la corrección, la mezcle en local, corra pruebas y build
  debug, y avise cuándo conectar el POCO (desconectado al último
  reporte). Pruebas: 0 ejecutadas hasta hoy.
- Avatares ilustrados góticos cableados (2026-12-13, rama
  `personaje/avatares-goticos` apilada sobre `personaje/numi-avatar`,
  PR décimo en la fila, sin fusionar): Quijote joven y gallardo con
  armadura oscura y cabeza descubierta (sin bacía, decisión de
  Miguel), Dulcinea como chica en sus 20 estilo Ramona Flowers y
  Mist como niña de unos 15 estilo Wendy de Fairy Tail en versión
  mensajera de caballería (capa con broche, armadura ligera, bufanda
  de viento), anime de los 90 gótico sobre catedral en ruinas. Cada
  uno con 5 expresiones (reposo, hablando, feliz, parpadeo,
  pensando) en webp 1024×1024 en `assets/personajes/<id>/`.
  AvatarView generalizado: `expresionAvatar` mapea gesto →
  expresión y la carga es por id de personaje, con el busto
  vectorial de respaldo si la imagen falta o no decodifica; la
  prueba se renombró a ExpresionAvatarTest con el mismo mapeo. Las
  primeras versiones de Dulcinea (dama madura) y Mist (escudera)
  quedaron descartadas por dirección de Miguel y fueron
  reemplazadas en la misma rama antes del PR. Gate de compilación,
  instalación y arranque ya pasado en el POCO el 2026-12-13 con la
  punta anterior (captura de Miguel: Numi en gesto Contestando,
  identidad invitado, Vosk listo, Qwen aún sin copiar); falta el
  reporte completo de opencode con conteo de pruebas y probar
  estos avatares en PC/POCO.
- Empaquetado de Qwen con un comando (2026-12-13, misma rama del
  PR #12): `scripts/empujar-qwen-al-poco.ps1` (y `.sh`) verifica el
  GGUF fijado —lo baja con hash si falta—, confirma POCO por adb y
  app instalada, empuja a la carpeta externa que la app lee
  (`getExternalFilesDir/modelos`) y verifica el tamaño exacto en
  el teléfono. Qwen no va dentro del APK: 639 MB no caben en
  GitHub (100 MB por archivo) ni en la descarga base de Play
  (200 MB); para Play después tocará Play Asset Delivery o
  descarga dentro de la app. Guía actualizada en
  MOTOR-LLAMA-CPP.md paso 5, con la copia manual por USB como
  respaldo. Quijote ya consta ilustrado en el POCO (captura de
  Miguel, 2026-12-13 16:45 CST); faltan Dulci, Mist y Numi en
  pantalla, los demás gestos, el conteo de pruebas y la primera
  respuesta real de Qwen.

## Siguiente paso

Un solo siguiente paso, en este orden:

1. **opencode en la PC de Miguel:** bajar la punta de la cadena
   (punta de código PR #17, `6b42bef`; identidad en el prompt
   sobre el #16; el #18 es solo documentos),
   correr las pruebas unitarias con conteo exacto (48 + 7 del
   #16 + 3 del #17 = 58 esperadas), compilar el debug e instalar en el
   POCO X7 Pro. Qwen ya está en el teléfono (hash verificado
   en el rebuild del #15): no hace falta re-empujarlo salvo
   que el estado de modelos diga otra cosa.
2. **Gates que fallaron, otra vez:** (a) Vosk con la voz real
   de Miguel: dictar una frase, ver la respuesta y esperar
   más de 30 s sin tocar nada — la respuesta no debe
   sobrescribirse con «No te entendí»; anotar la transcripción
   exacta. (b) Invitado: preguntar «¿qué recuerdas de mi
   libro?», «¿qué sabes de mí?» y «¿cómo me llamo?» — las tres
   deben recibir la negativa honesta de invitado, sin
   «Recuerdo» ni «Sé de ti»; y una pregunta normal («hola»)
   debe seguir respondiendo con el modelo. (c) Identidad:
   preguntar a Quijote «¿Dónde estás?» y «cuéntame de la
   Independencia de México»: debe contestar la pregunta en
   personaje (español de España, flema y reposo, historia
   verdadera sin inventar fechas), no presentarse en vez de
   contestar; anotar la respuesta exacta y el tiempo.
3. **Saul revisa** la cadena y este tramo en su siguiente
   entrada (08:00 / 14:00 / 20:00 America/Mexico_City).
4. **Miguel fusiona** en la fila única de arriba (#3 → #18) y
   después el cierre con nota del #8 (absorbido por el #9) y
   del #10 (absorbido por el #15).

Después de la fusión sigue el Sprint 4 (Catalejo + clima/tráfico)
según `IDEA-LIBRO-MD-V2.md` §14, y la calibración fail-closed de
umbrales cara/voz con muestras reales antes de fijarlos.

## Pendientes de Miguel

- Build de la cadena en su PC tras bajar los pesos con
  `scripts/descargar-modelos.ps1` (hash verificado); prueba de gestos
  y de Identidad en su POCO: registro 3+3, reconocerme, medición de
  calibración con impostores adultos con consentimiento y borrado.
- PR #1 y PR #2 ya fusionados por Miguel el 2026-12-15 (main
  `72f714f`); revisar y fusionar en la fila única vigente de
  «Estado actual» (#3 → #4 → #5 → #6 → #7 → #9 → #11 → #12 →
  #13 → #14 → #15 → #16 → #17 → #18; cierre con nota del #8 y del #10,
  absorbidos por el #9 y el #15). Cierre con nota de los PR
  superseded/absorbidos es de Miguel/Saul. Los `webp` del #10 ya
  viven en la cadena (tramo #15, decisión de Miguel del
  2026-12-18): no queda aterrizaje de assets pendiente.
- Calibrar umbrales cara/voz con los puntajes del POCO y anotarlos
  aquí con datos y margen antes de fijarlos; sin calibrar, los
  provisionales (0.363/0.50) no son garantía.
- Revisar el borrador de personalidad Quijote.
- Primer build nativo en su PC (NDK/CMake fijados + script de
  llama.cpp) y prueba Qwen en el POCO según `MOTOR-LLAMA-CPP.md`:
  primera respuesta, velocidad, calor/memoria y errores tal cual.
  Runtime ya elegido: opción 1, llama.cpp oficial (2026-12-11).

## Reglas propias del proyecto

- Ramas + PRs; PR #2 se fusiona después de PR #1.
- Reconocimiento solo en sesiones de despertar, nunca ambiental;
  embeddings solamente, en el dispositivo, con consentimiento explícito.
- Nunca inventar recuerdos: si no está en el libro, decir "no lo tengo
  guardado".
- Las pruebas en PC/teléfono las hace Miguel; nunca afirmarlas como hechas
  sin su confirmación.

## Protocolo de relevo (resumen)

1. Leer este MAPA completo, el último reporte y las notas de revisión
   antes de tocar nada.
2. Candado: escribir `EN CURSO: <tarea> — <agente> — <fecha>` antes de
   empezar; si hay candado vigente de otro agente en ese sprint, no tocarlo.
3. Rama + PR, un commit por cambio lógico, agrupar operaciones de GitHub.
4. Al cerrar la sesión: actualizar estado/siguiente paso y dejar reporte
   con fecha (hecho / verificado y cómo / pendiente / no probado).
5. Si Miguel no confirma build en su PC, seguir con el siguiente sprint
   desbloqueado y dejar la verificación como pendiente.
6. **División de trabajo**: el segundo agente ("el primo", otra cuenta)
   escribe el máximo de código en los slices/sprints ya definidos en este
   MAPA, para aprovechar sus tokens al máximo; no redefine arquitectura ni
   alcance sin dejarlo anotado para revisión. El agente principal lleva
   arquitectura, specs, decisiones, revisión de PRs y reportes, memoria y
   coordinación.
7. **Regla del 90%**: el segundo agente revisa su consumo de tokens al
   iniciar la sesión y periódicamente (con su herramienta de estado de
   suscripción). Al llegar al 90% del pool activo: no toma trabajo nuevo,
   lleva lo en curso a un punto seguro (commit en su rama + PR abierto o
   estado limpio documentado, nunca código a medias sin commit), actualiza
   este MAPA y escribe su reporte de sesión completo.
8. **Ciclo de revisión**: Miguel y el agente principal revisan el
   reporte y el PR, y dejan en "Notas de revisión" qué se acepta, qué se
   corrige y cuál es el siguiente encargo. La siguiente sesión del segundo
   agente empieza leyendo esas notas. Miguel fusiona los PRs y prueba en
   su PC y su POCO; ningún agente afirma verificado lo no probado.
9. Verdad cruda, sin humo. Miguel decide entre opciones numeradas; está
   aprendiendo a programar, nunca llamarlo programador.

**Modo automático (2026-12-11):** el segundo agente, al reiniciarse su contador semanal de tokens, arranca leyendo MAPA-GENERAL.md y este MAPA, toma el siguiente encargo de la cola (1) GPS Quest slice 4, 2) El-ingenioso-prompt Sprint 2, 3) FotoVenta tras la prueba POCO del sáb 12 dic y la decisión Tomar/Subir) y trabaja sin esperar orden nueva; al 90% de sus tokens hace cierre seguro, deja reporte completo y se duerme hasta su siguiente reinicio. Aprobaciones y merges siguen siendo de Miguel.

## Reportes de sesión

Formato de cada reporte:

```
### AAAA-MM-DD — <agente>
- Hecho:
- Verificado (y cómo):
- Pendiente:
- No probado:
```

### 2026-12-11 — segundo agente (Takamura)
- Hecho: Sprint 2 reconocimiento cara+voz con modo invitado en rama
  `sprint-2-reconocimiento`, apilada sobre `sprint-1-gestos` (PR #2).
  Política fail-closed (dueño solo con cara Y voz sobre umbral),
  registro con consentimiento expreso y declaración de mayoría de edad
  (menores nunca se registran), 3+3 muestras consistentes, centroides
  cifrados AES-GCM con llave del Android Keystore y borrado completo,
  puertas de calidad de cara (ML Kit real) y voz (captura AudioRecord +
  análisis PCM, solo en memoria), sesión dueño de 5 minutos con arranque
  siempre invitado, Orquestador que no pide contexto a la memoria sin
  sesión dueño, pantalla de identidad y modo visible en el launcher.
  Extractores de embeddings enchufables (cara TFLite en
  `assets/modelos/cara_embedding.tflite`); sin modelo en el repo, la app
  queda en modo invitado y lo dice: no se simula reconocimiento.
  Corrección del resumen previo: el Sprint 2 no era "empaquetado y
  modelo"; según este MAPA y el V2 §14 es reconocimiento cara+voz.
- Verificado (y cómo): tests unitarios puros de identidad y calidad
  compilados y corridos en la VM del segundo agente con kotlinc + JUnit:
  17 tests, OK. XML de strings validado como bien formado.
- Pendiente: modelo de embeddings cara+voz con licencia verificada y
  calibración de umbrales (decisión Miguel / agente principal); build y
  fusión en orden PR #1 → PR #2 → PR Sprint 2.
- No probado: compilación de la app (sin SDK en la VM), nada en la PC ni
  en el POCO de Miguel (cámara, micrófono, ML Kit, Keystore, pantalla),
  y reconocimiento real de una persona (imposible sin modelo).
- Decisiones para revisión: umbrales conservadores 0.75/0.75 sin
  calibrar; cara Y voz obligatorias y contexto sin voto; sesión dueño
  de 5 minutos; foto por miniatura de la cámara del sistema hasta que
  exista modelo y captura frontal guiada.

### 2026-12-11 — segundo agente (Takamura) — investigación de modelos
- Hecho: investigación de modelos de embeddings cara+voz en rama
  `docs-modelos-cara-voz` apilada sobre `sprint-2-reconocimiento`
  (PR #3), a petición de Miguel mientras prueba/fusiona. Documento
  `INVESTIGACION-MODELOS-CARA-VOZ.md` con recomendación (SFace OpenCV
  Zoo Apache-2.0 + WeSpeaker ResNet34-LM CC-BY-4.0), alternativas
  (AuraFace-v1, TitaNet-Small, CAM++ en_voxceleb, licencia pagada),
  descartados con motivo, costo de integración, plan de calibración
  fail-closed y opciones numeradas. Candado puesto al empezar y
  retirado al cerrar. No se subieron pesos ni se integró código.
- Verificado (y cómo): licencias de código y de pesos por separado en
  fuentes primarias (repos oficiales, model cards, directorios de
  modelos) con URLs en el documento; restricciones reales leídas del
  PR #3 (minSdk 26, TFLite 2.14, cara 112×112 [-1, 1] sin alineación,
  voz PCM 16 kHz 3 s). Hallazgos clave: casi todo modelo de cara famoso
  es non-commercial en pesos; VoxCeleb es CC-BY-4.0 comercial; todos
  los candidatos de cara exigen alineación por landmarks que hoy no
  existe; los umbrales 0.75/0.75 no se heredan.
- Pendiente: decisión de Miguel/agente principal entre las opciones;
  con ella, slice de alineación + runtime + extractores + calibración.
- No probado: latencia/tamaño en el POCO, conversión SFace a TFLite,
  cuantización, EER en español, respuesta de OpenCV sobre procedencia
  de SFace (issue #313), precios de licencias pagadas.

### 2026-12-11 — segundo agente (Takamura) — integración SFace+WeSpeaker
- Hecho: Miguel eligió la opción 1 (SFace + WeSpeaker ResNet34-LM,
  Ruta A: ONNX Runtime único + fbank propio). Rama
  `integracion-sface-wespeaker` apilada sobre `docs-modelos-cara-voz`
  (PR #4), quinto en la fila, sin fusionar. Candado puesto al empezar
  y retirado al cerrar. Alineación facial por 5 landmarks ML Kit a la
  plantilla 112×112 (puro, probado), fbank Kaldi en Kotlin (80 bins,
  25/10 ms, Hamming, CMN) con paridad contra torchaudio, extractores
  ONNX reales cara 128-d / voz 256-d con fail-closed si falta el peso
  o no es el archivo fijado, captura de voz de 5 s con 2.5 s de voz
  neta mínima, umbrales provisionales cara 0.363 (oficial SFace) /
  voz 0.50 (sin heredar 0.75/0.75), consistencia de registro por
  señal, modo medición que nunca concede sesión, puntajes visibles al
  reconocer, pesos fuera de git con scripts de descarga + SHA-256
  fijados, `LICENCIAS-MODELOS.md` con atribución CC-BY-4.0 y
  Apache-2.0, guía `INTEGRACION-MODELOS-CARA-VOZ.md`. TensorFlow Lite
  fuera de dependencias. Garantías del Sprint 2 intactas.
- Verificado (y cómo): 28 tests puros OK con kotlinc + JUnit
  (identidad, calidad, alineación sintética, paridad fbank contra
  torchaudio con tolerancia 0.02 declarada). ONNX corridos en la VM
  con entradas sintéticas: SFace [1,3,112,112]→[1,128] finito y
  determinista; WeSpeaker fbank [1,498,80]→256-d finito, coseno 0.86
  voces sintéticas parecidas y 0.26 distinta (formas y archivos, no
  personas reales). Hashes/tamaños de ambos pesos verificados al
  descargar de la fuente oficial y con el script de descarga probado
  en copia temporal. XML de strings válido.
- Pendiente: revisión del agente principal; bajar pesos y build en la
  PC de Miguel; fusión en orden #1→#2→#3→#4→integración; calibración
  de umbrales en el POCO; captura frontal guiada; pantalla legal
  completa antes de cobrar; procedencia SFace (issue #313) si se
  quiere cero sombra.
- No probado: compilación de la app (sin SDK en la VM; ONNX Runtime
  1.19.2 con AGP 8.2/Kotlin 1.9.10/compileSdk 34 se verifica en PC),
  nada en el POCO (cámara, landmarks reales, micrófono, latencia,
  tamaño APK, Keystore), reconocimiento real ni umbrales en español
  mexicano. La nariz de ML Kit es base y la plantilla espera punta:
  primer sospechoso si los puntajes de cara salen bajos.
- Decisiones para revisión: ORT 1.19.2 fijado (minSdk AAR 21, sin
  permiso internet, arm64 ligero); pesos fuera de git y verificación
  de tamaño exacto en la app (hash en el script); umbrales
  provisionales 0.363/0.50 y consistencia cara 0.50/voz 0.60; voz
  neta estimada por ventanas RMS; modo medición sin sesión.

### 2026-12-11 — segundo agente (Takamura) — Sprint 3 Qwen+Vosk+texto
- Hecho: Miguel autorizó avanzar el Sprint 3 mientras prueba/fusiona
  la cadena anterior. Rama `sprint-3-qwen-vosk-texto` apilada sobre
  `integracion-sface-wespeaker` (PR #5), sexto en la fila, sin
  fusionar. Candado puesto al empezar y retirado al cerrar. Entrada
  de texto siempre disponible en el launcher, voz a texto local con
  Vosk español small-es-0.42 (librería 0.3.75 + JNA, modelo fuera de
  git con SHA-256 fijado y uuid para StorageService), núcleo de
  conversación puro (doble prompt ChatML /no_think, saneamiento de
  tokens de control, revisor anti-fuga, tubería fail-closed: texto y
  voz no conceden identidad e invitado nunca pide contexto del
  Maestro), gestos de conversación reales, estado honesto de modelos
  en pantalla y comprobación del archivo Qwen en el teléfono.
  Corrección de dato: el GGUF oficial Qwen3-0.6B solo es Q8_0
  (639,446,688 bytes, Apache-2.0, hash verificado al descargar); el
  Q4_K_M de 484 MB de la spec/config no existe en la fuente oficial.
  El motor nativo llama.cpp NO se integró: runtime sin decidir en la
  spec (decía "cactus / LLMFarm") y sin SDK/NDK aquí para verificar;
  la app responde honesto sin simular. Opciones numeradas y guía en
  `SPRINT-3-QWEN-VOSK-TEXTO.md`; licencias en `LICENCIAS-MODELOS.md`.
- Verificado (y cómo): 38 tests puros OK con kotlinc 1.9.10 + JUnit
  (28 de identidad anteriores + 10 nuevos de conversación). Hashes de
  Vosk (39,817,833 bytes) y Qwen verificados al descargar de la
  fuente oficial; script de descarga probado en copia con archivos
  presentes; API de Vosk verificada contra el AAR real de Maven
  Central (firmas y exigencia de uuid); JSON/XML válidos.
- Pendiente: decisión de runtime Qwen e integración del motor;
  revisión del agente principal; build y fusión en orden de la
  cadena completa; calibración cara/voz y prueba Vosk/texto en POCO.
- No probado: compilación de la app (sin SDK en la VM), nada en la
  PC/POCO de Miguel (Vosk con micrófono real, WER en español
  mexicano, latencia, tamaño APK), generación real de Qwen.
- Decisiones para revisión: Q8 oficial en vez de Q4 de terceros;
  Qwen fuera del APK copiado al teléfono; Vosk small en vez del
  grande de 1.4 GB; /no_think y tope de respuesta; contexto del
  Maestro vacío hasta Sprint 5; motor tras interfaz enchufable.

### 2026-12-11 — segundo agente (Takamura) — Sprint 3 motor llama.cpp
- Hecho: Miguel eligió la opción 1 (llama.cpp oficial integrado por
  nosotros). Rama `sprint-3-motor-llama-cpp` apilada sobre
  `sprint-3-qwen-vosk-texto` (PR #6), séptimo en la fila, sin
  fusionar. Candado puesto al empezar y retirado al cerrar.
  llama.cpp tag b13209 (commit a48159cd, MIT verificado en el LICENSE
  oficial) fuera de git: `scripts/descargar-llama-cpp.ps1`/`.sh`
  bajan el tarball oficial y verifican SHA-256 fijado
  (d8d0f74c…), igual que los pesos. Puente JNI propio
  (`app/src/main/cpp/llama_jni.cpp`): cargar GGUF con mmap, contexto
  2048, 4 hilos, CPU, sampler temp 0.7/top_p 0.8/top_k 20, streaming
  por token con prefijo UTF-8 completo, cancelación por bandera +
  abort callback, contexto limpio por turno (sin memoria entre
  turnos ni fuga invitado→dueño), errores en palabras. Motor Kotlin
  `MotorQwenLlama` con carga perezosa y liberación en onDestroy;
  Conversador con streaming parcial limpio y revisado igual que el
  final; identidad fail-closed intacta (generar no concede sesión,
  invitado sin contexto del Maestro, nada se guarda: Sprint 5).
  Gradle: NDK 26.1.10909125 + CMake 3.22.1 fijados, solo arm64-v8a.
  Guía `MOTOR-LLAMA-CPP.md` con paso a paso Windows y fallos comunes;
  licencias MIT/Apache en `LICENCIAS-MODELOS.md` y pantalla.
- Verificado (y cómo): script .sh corrido de verdad (descarga oficial
  + hash verificado + extracción + segunda corrida sin bajar nada);
  llama.cpp b13209 compilado para host en la VM (solo núcleo,
  estático) y Qwen3-0.6B-Q8_0 oficial (hash 9465e63a… verificado al
  descargar) generando con el mismo flujo del JNI: carga ~1 s,
  prompt ChatML de 43 tokens, respuesta en español con bloque think
  vacío (la limpieza existente lo quita), 18 tokens en 3.21 s
  (~5.6 tok/s en CPU compartida de la VM, no es el POCO). La prueba
  cazó un bug real antes de entregar: batch_ext no pone la posición
  solo y sin fijarla por token Qwen respondía basura; corregido y
  re-verificado. JNI con chequeo de sintaxis C++17 contra el header
  real del tag; motor Kotlin compilado contra stub de Android;
  12 tests puros de conversación OK con kotlinc 1.9.10 + JUnit
  (10 anteriores + 2 de streaming sin fuga).
- Pendiente: revisión del agente principal; instalar NDK/CMake y
  correr scripts en la PC de Miguel; build nativo completo; fusión
  en orden de la cadena; copiar Qwen al POCO y medir primera
  respuesta/velocidad/calor/memoria; calibración cara/voz.
- No probado: compilación Android completa con NDK (sin SDK/NDK en la
  VM; se verifica en la PC de Miguel), nada en el POCO (latencia real
  arm64, calor, memoria con 639 MB mapeados, streaming en UI),
  script .ps1 en Windows (mismo flujo que el .sh verificado, sin
  correr en Windows), calidad de respuestas más allá de un saludo.
- Decisiones para revisión: fuente de llama.cpp fuera de git con
  hash (no submódulo: el conector no crea gitlinks y el patrón ya es
  el de los pesos); tag b13209 fijado, subir exige re-verificar API;
  solo arm64-v8a (emulador x86_64 fuera); GGML_NATIVE=OFF (arm64 base,
  optimizar tras medir en POCO); contexto limpio por turno hasta
  Sprint 5; semilla aleatoria del sampler; carga perezosa del modelo.

### 2026-12-12 — segundo agente (Takamura) — registro de Numi

- Hecho: Miguel avisó que El-ingenioso-prompt recibió una
  actualización directa en Git (PR #8, personaje Numi desde main) y
  eligió registrarla en código ahora. Rama `personaje/numi-registro`
  apilada sobre `sprint-3-motor-llama-cpp` (PR #7), candado puesto y
  retirado. La definición de Numi del PR #8 (personality.json +
  voice.json) se absorbió en esta rama para que la cadena quede
  completa en un solo orden de fusión; `numi` entró a
  PERSONAJES_VALIDOS de AnimadorAvatar, con colores propios en
  AvatarView (primario verde azulado 0xFF2EC4B6, fondo 0xFF0E2A2E,
  distintos de mist violeta, dulcinea rosa y quijote dorado) y la
  prueba de setPersonaje actualizada a los 4 personajes.
- Verificado y cómo: lectura de vuelta de la rama en GitHub (diff
  contra la punta del PR #7: solo los 5 archivos esperados más este
  MAPA); personality.json parsea sin error; los únicos puntos del
  código que enumeran personajes son PERSONAJES_VALIDOS y
  coloresPersonaje, ambos actualizados (búsqueda en todo app/src).
  Los personality.json todavía no los lee ningún código: la
  personalidad activa sigue saliendo del doble prompt, así que el
  registro prepara el terreno sin cambiar el comportamiento visible.
- Pendiente: revisión del agente principal; fusión en orden de la
  cadena completa con este registro al final; al fusionar, cerrar el
  PR #8 (su contenido ya viaja en la cadena); el selector de
  personaje es Sprint 6, así que Numi no se puede elegir en pantalla
  hasta ese sprint; calibración de su voz (pitch 1 provisional).
- No probado: compilación de la app (sin SDK en la VM; la prueba
  actualizada corre en la PC de Miguel con el resto de la cadena),
  nada en el POCO (colores en pantalla, activación real de Numi).
- Decisiones para revisión: colores de Numi elegidos por el segundo
  agente (verde azulado místico, sin chocar con los otros tres);
  absorber el PR #8 en la cadena en vez de dejar dos rutas de
  fusión para el mismo personaje.

### 2026-12-12 — segundo agente (Takamura) — cableado de ilustraciones de Numi

- Hecho: Miguel eligió cablear las ilustraciones antes de compilar.
  Rama `personaje/numi-avatar` apilada sobre `personaje/numi-registro`,
  candado puesto y retirado. Con Numi activa, AvatarView muestra su
  ilustración (PR #10) según el gesto: reposo en IDLE/ESCUCHANDO con
  parpadeo en el ciclo de parpadeo, pensando en PENSANDO, hablando en
  CONTESTANDO, feliz en GUARDANDO y parpadeo en DURMIENDO, con la
  respiración de siempre y recorte circular. Si la imagen falta o no
  decodifica, cae al busto vectorial: nunca truena por una imagen.
  Mantener presionado el avatar recorre los 4 personajes
  (siguientePersonaje, gancho de prueba como el recorrido de gestos;
  el selector real es Sprint 6). El PR #10 se re-apuntó a esta rama
  para que Miguel lo fusione aquí y compile viendo a Numi.
- Verificado y cómo: lectura de vuelta de la rama (diff solo con los
  archivos esperados); mapeo de expresiones y recorrido de personajes
  compilados y ejecutados con kotlinc en la VM (OK); ilustraciones del
  PR #10 verificadas antes: 5 webp válidos 1280x1920.
- Pendiente: Miguel fusiona el PR #10 sobre esta rama, compila la
  cadena en su PC y prueba en el POCO (Numi visible con toque largo,
  expresiones por gesto, respiración); revisión del agente principal;
  fusión en orden de la cadena completa; cerrar el PR #8.
- No probado: compilación Android completa (sin SDK en la VM; el
  código de imagen usa solo BitmapFactory/Image de Compose, sin
  dependencias nuevas), nada en el POCO (recorte circular de una
  imagen vertical 1280x1920, memoria al decodificar, parpadeo).
- Corrección de primer build (2026-12-12, hallazgo de opencode en la
  PC de Miguel): settings.gradle.kts solo traía include(":app") y
  Gradle no encontraba el plugin de Android (vive en Google Maven, no
  en el Plugin Portal). Se agregaron pluginManagement y
  dependencyResolutionManagement con google() + mavenCentral(). El
  repo sigue sin gradle wrapper (gradlew/gradle-wrapper.jar): hoy se
  compila con el Gradle de Android Studio de Miguel; generar el
  wrapper queda pendiente para que el build sea reproducible sin
  Studio.
  Segundo fallo del primer build (misma sesión): sin gradle.properties,
  checkDebugAarMetadata bloqueaba pruebas y build por faltar
  android.useAndroidX=true; se creó gradle.properties con esa línea.
  La bandera por línea de comandos queda descartada: el arreglo va en
  el repo, no en la invocación.
- Decisiones para revisión: mapeo de expresiones (ESCUCHANDO usa
  reposo, GUARDANDO usa feliz, DURMIENDO usa parpadeo; no hay
  ilustraciones propias para esos gestos); gancho de prueba con toque
  largo para recorrer personajes hasta el selector de Sprint 6;
  re-apuntar el PR #10 a esta rama en vez de a main.

### 2026-12-13 — segundo agente (Takamura) — tercer fallo de primer build (target JVM)

- Hecho: opencode bajó las correcciones anteriores (54ed7c0,
  1d0bb1b, 010d330) y las mezcló en local sin conflictos (commit
  local ba33a88, sin subir; 5 webp y 7 archivos de Numi
  conservados). El fallo useAndroidX quedó resuelto (Gradle pasó
  checkDebugAarMetadata) y las pruebas unitarias tronaron en
  kaptGenerateStubsDebugKotlin: compileDebugJavaWithJavac en target
  1.8 contra kapt en 17, porque app/build.gradle.kts no fijaba
  compileOptions ni kotlinOptions. Corrección en esta rama:
  compileOptions y kotlinOptions en 17 (el JDK que AGP 8.2 ya
  exige), con comentario del fallo en el archivo. Fallo y arreglo
  documentados también en MOTOR-LLAMA-CPP.md. Corrección de paso:
  el Estado y el Siguiente paso de este MAPA aún mandaban fusionar
  el PR #10 sobre esta rama; queda corregido a mezcla local de
  opencode conservando este MAPA, con el #10 fusionándose a main
  al final, como ya dice la nota del PR #10. Candado puesto al
  empezar y retirado al cerrar.
- Verificado (y cómo): lectura de vuelta de app/build.gradle.kts
  en GitHub antes de tocar (sin compileOptions ni kotlinOptions;
  AGP 8.2.0 y Kotlin 1.9.10 en el build raíz); diff mínimo solo
  con el bloque nuevo y llaves balanceadas; punta de la rama
  confirmada en 010d330 antes de empezar, sin candado vigente. La
  compilación no se verificó de este lado: la VM no tiene Java,
  Gradle ni SDK de Android.
- Pendiente: opencode baja esta corrección, la mezcla en local
  conservando ilustraciones y este MAPA, corre las pruebas
  unitarias y el build debug, y avisa a Miguel cuándo conectar el
  POCO (al reporte de opencode el POCO no estaba conectado: adb
  sin dispositivos). Después, gates en POCO según la hoja de
  prueba y fusión en orden.
- No probado: pruebas unitarias (0 ejecutadas hasta hoy:
  bloqueadas en compilación de stubs; 0 pasadas, 0 falladas), APK
  (no generado), nada en PC ni en POCO tras esta corrección.
- Decisiones para revisión: target 17 en Java y Kotlin (propuesta
  de opencode desde la PC, el JDK ya en uso) en vez de bajar
  Kotlin a 1.8; arreglo de raíz en el repo, sin banderas
  temporales.

### 2026-12-13 — segundo agente (Takamura) — cuarto fallo de primer build (par Kotlin/Compose)

- Hecho: Miguel decidió continuar y opencode corrió la
  continuación; con el target JVM ya alineado, el compilador de
  Compose se negó a compilar: la versión 1.5.4 exige Kotlin 1.9.20
  y el build raíz fijaba 1.9.10. El mensaje pegado por Miguel trae
  la causa y las dos rutas de arreglo, sin el texto completo del
  error ni conteo de pruebas. Corrección en esta rama: Kotlin
  sube a 1.9.20 en el build raíz, par oficial del compilador de
  Compose 1.5.4, con comentario del fallo en el archivo. El
  compilador de Compose y las librerías Compose quedan en 1.5.4.
  Fallo y arreglo documentados también en MOTOR-LLAMA-CPP.md.
  Candado puesto al empezar y retirado al cerrar.
- Verificado (y cómo): tabla oficial Compose-Kotlin de Android
  Developers leída en fuente primaria (1.5.4 ↔ 1.9.20 y 1.5.3 ↔
  1.9.10); versiones leídas de vuelta en GitHub antes de tocar
  (Kotlin 1.9.10 en el build raíz, compilador de Compose 1.5.4 y
  Compose UI 1.5.4 en el de la app, sin otras referencias a 1.9.10
  en los archivos de build); diff mínimo de una versión; punta de
  la rama confirmada en 479106f antes de empezar, sin candado
  vigente. La compilación no se verificó de este lado: la VM no
  tiene Java, Gradle ni SDK de Android.
- Pendiente: opencode baja esta corrección, la mezcla en local
  conservando ilustraciones y este MAPA, corre las pruebas
  unitarias y el build debug, y avisa a Miguel cuándo conectar el
  POCO para instalar y abrir. Después, gates en POCO según la hoja
  de prueba y fusión en orden.
- No probado: pruebas unitarias (0 ejecutadas hasta hoy: el
  bloqueo es de compilación, antes de que corran), APK (no
  generado), nada en PC ni en POCO tras esta corrección.
- Decisiones para revisión: subir Kotlin a 1.9.20 en vez de bajar
  el compilador de Compose a 1.5.3; así compilador, runtime y UI
  de Compose quedan en la misma línea 1.5.4 y el par es el
  documentado. Sin suppressKotlinVersionCompatibilityCheck: el
  arreglo alinea versiones, no oculta el chequeo.

### 2026-12-13 — segundo agente (Takamura) — quinto fallo de primer build (tipos en permisos y extractor)

- Hecho: opencode corrió la continuación con Kotlin 1.9.20 y la
  compilación avanzó hasta el código, donde tronó en dos tipos.
  Uno: el lanzador de permisos estaba declarado con dos tipos
  (entrada y salida) de una API anterior; queda con un solo tipo,
  el arreglo de permisos que usa RequestMultiplePermissions, y
  MainActivity ya pasaba el lanzador correcto, sin tocarlo. Dos:
  el detector de rostros reanudaba su corrutina con la lista de
  rostros de ML Kit en el éxito y una lista vacía sin tipo en el
  fallo, y el compilador no infería el retorno; el resultado
  queda tipado explícito como lista de rostros de ML Kit. Los dos
  «Unresolved reference: it» de los landmarks eran consecuencia
  de lo anterior, no un error independiente. Estado reportado
  por opencode: 0 pruebas ejecutadas, sin APK, POCO desconectado,
  código sin tocar de su lado. Fallo y arreglo documentados
  también en MOTOR-LLAMA-CPP.md. Candado puesto al empezar y
  retirado al cerrar.
- Verificado (y cómo): los tres puntos leídos en el código de la
  rama (declaración del lanzador en PermissionManager, corrutina
  del detector y lambda de landmarks en Extractores) y el
  lanzador real confirmado en MainActivity
  (RequestMultiplePermissions); búsqueda en todo el código: una
  sola declaración de lanzador con dos tipos y una sola
  suspendCancellableCoroutine; punta confirmada en 0815152 antes
  de empezar, sin candado vigente, y los dos archivos con el
  mismo contenido en GitHub que en local. La compilación no se
  verificó de este lado: la VM no tiene Java, Gradle ni SDK de
  Android.
- Pendiente: opencode baja esta corrección, la mezcla en local
  conservando ilustraciones y este MAPA, corre las pruebas
  unitarias y el build debug, y avisa a Miguel cuándo conectar el
  POCO para instalar y abrir. Después, gates en POCO según la hoja
  de prueba y fusión en orden.
- No probado: pruebas unitarias (0 ejecutadas hasta hoy: el
  bloqueo sigue siendo de compilación), APK (no generado), nada
  en PC ni en POCO tras esta corrección.
- Decisiones para revisión: ninguna de fondo; son dos ajustes de
  tipos que no cambian comportamiento (el lanzador ya recibía el
  arreglo correcto y el detector ya devolvía la lista de
  rostros). El código de los sprints nunca había compilado contra
  Android de este lado: pueden aparecer más errores de este tipo
  conforme la compilación avance, y se corrigen igual, en esta
  rama y con reporte.

### 2026-12-13 — segundo agente (Takamura) — avatares ilustrados góticos (Quijote, Dulcinea y Mist)

- Hecho: a petición de Miguel (la imagen bot genérica no le
  gustaba), avatares ilustrados anime de los 90, góticos y de
  caballería, cableados en rama `personaje/avatares-goticos`
  apilada sobre `personaje/numi-avatar` (punta 0b94683 al empezar,
  sin candado vigente; candado puesto y retirado al cerrar).
  Quijote joven y gallardo con armadura oscura, ambiente de
  catedral gótica sombría y cabeza descubierta (Miguel pidió
  quitar la bacía de Mambrino tras verla). Dulcinea y Mist se
  pulieron aparte por decisión de Miguel: Dulci es chica en sus
  20 estilo Ramona Flowers (bob azul verdoso con mechones rosa,
  morral de mensajera, toque de armadura; Miguel la aprobó como
  perfecta) y Mist es niña de unos 15 estilo Wendy de Fairy Tail
  en versión mensajera de caballería (coletas azules, capa con
  broche de espadas cruzadas, hombrera y brazales ligeros, bufanda
  de viento; Miguel corrigió dos rondas: menos vagabunda y menos
  marinero). Cada personaje trae 5 expresiones (reposo, hablando,
  feliz, parpadeo, pensando) en webp 1024×1024 recortadas al
  rostro para el círculo del avatar, en
  `app/src/main/assets/personajes/<id>/`. Cableado: AvatarView
  generalizado — `expresionNumi` pasa a `expresionAvatar` con el
  mismo mapeo gesto → expresión y la carga de imagen es por id de
  personaje (`personajes/<id>/<expresión>.webp`), con el busto
  vectorial de respaldo si la imagen falta o no decodifica; la
  prueba se renombró de ExpresionNumiTest a ExpresionAvatarTest
  con las mismas aserciones. Las primeras versiones de Dulcinea
  (dama madura) y Mist (escudera) alcanzaron a subirse a la rama
  antes del cambio de plan de Miguel y fueron reemplazadas por
  las pulidas con los mismos nombres de archivo antes de abrir el
  PR; el historial de la rama conserva esos commits v1.
- Verificado (y cómo): cada imagen base y la hoja de contacto de
  las 15 expresiones finales revisadas visualmente por el segundo
  agente (expresiones distinguibles, rostros centrados para el
  recorte circular, sin texto); tamaños y dimensiones comprobados
  por script (1024×1024 webp, ~110–150 KB por imagen); código
  leído en la rama (mapeo y carga en AvatarView, sin referencias
  restantes a `expresionNumi`/`bitmapNumi`); rama y commits
  confirmados en GitHub por lectura de vuelta. Contexto de gates:
  el gate de compilación, instalación y arranque ya constaba
  pasado el 2026-12-13 con la punta anterior por captura de
  Miguel en su POCO X7 Pro (Numi en gesto Contestando, identidad
  invitado, Vosk en español listo, mensaje honesto de Qwen aún sin
  copiar); ese gate no cubre este slice.
- Pendiente: opencode baja la punta de `personaje/avatares-goticos`,
  mezcla en local las ilustraciones de Numi del PR #10
  conservando este MAPA sin subir la mezcla, corre las pruebas
  unitarias (con el conteo completo que aún falta del gate
  anterior) y el build debug, instala en el POCO y prueba con
  toque largo los 4 personajes y sus expresiones por gesto,
  recorte circular y respiración; copiar Qwen al POCO y gates de
  uso (respuesta real, Vosk en español mexicano, identidad y
  medición, invitado sin libro, calor/memoria) según la hoja de
  prueba; revisión del agente principal y fusión en orden
  #1 → #2 → #3 → #4 → #5 → #6 → #7 → #9 → #11 → este PR, #10 a
  main al final y cierre del #8.
- No probado: compilación de este slice (la VM del segundo agente
  no tiene Java, Gradle ni SDK de Android; el cambio de código es
  un renombre y una generalización de carga sin dependencias
  nuevas), pruebas unitarias de este slice (0 ejecutadas de este
  lado), y nada en la PC ni en el POCO de Miguel con los avatares
  nuevos (expresiones por gesto, recorte, memoria con 15 imágenes
  nuevas de ~1.7 MB en total).
- Decisiones para revisión: diseños aprobados por Miguel en
  rondas (Quijote sin bacía; Dulci Ramona en sus 20; Mist Wendy
  de caballería limpia); generalizar la carga ilustrada a todo
  personaje en vez de dejarla solo para Numi; ESCUCHANDO,
  GUARDANDO y DURMIENDO siguen sin ilustración propia (reposo,
  feliz y parpadeo respectivamente), como ya estaba anotado para
  Numi; Numi conserva su estilo ilustrado anterior (no se
  re-estiló al gótico; si Miguel quiere, es otro slice).

### 2026-12-13 — segundo agente (Takamura) — empaquetado de Qwen al POCO con un comando

- Hecho: a petición de Miguel («¿puedes agregar y empaquetar
  Qwen?»), script `scripts/empujar-qwen-al-poco.ps1` y su par
  `.sh`: verifica el GGUF fijado en `modelos-locales/` por tamaño
  exacto (639,446,688 bytes) y SHA-256 —si falta o no coincide,
  corre `descargar-modelos` y re-verifica—, localiza adb (PATH o
  SDK de Android Studio), exige exactamente un POCO listo y la app
  instalada, empuja por adb a
  `/sdcard/Android/data/com.xalapa.gateboxlauncher/files/modelos/`
  (la ruta que lee `EstadoModelosLocales` vía
  `getExternalFilesDir/modelos`) y verifica el tamaño remoto con
  `stat`. Guía MOTOR-LLAMA-CPP.md paso 5 actualizada: el script es
  la ruta principal y la copia manual por USB queda de respaldo.
  Candado puesto y retirado en esta misma rama del PR #12.
- Verdad de empaquetado: Qwen no va dentro del APK ni en git.
  639 MB superan el límite de GitHub por archivo (100 MB) y la
  descarga base de Play (200 MB); meterlo en el APK además
  duplicaría espacio al extraerlo. Para repartir por Play después
  tocará Play Asset Delivery o descarga dentro de la app con hash
  y reanudación; eso es otro slice con revisión.
- Verificado (y cómo): ruta de lectura confirmada en el código de
  la rama (`EstadoModelosLocales.kt`, `ARCHIVO_QWEN` y
  `getExternalFilesDir/modelos`); tamaño y SHA tomados del script
  de descarga fijado; scripts leídos completos tras escribirlos.
  Evidencia de contexto: captura de Miguel del 2026-12-13 16:45
  CST con Quijote ilustrado en su POCO (el slice del PR #12
  compiló, instaló y arrancó; toque largo llegó a Quijote con
  ilustración y gesto Contestando).
- Pendiente: correr el script en la PC de Miguel (opencode o él)
  con el POCO conectado, abrir la app y confirmar que el estado
  de modelos dice Qwen listo; primera respuesta real por texto
  con su tiempo, Vosk en español mexicano, invitado sin libro,
  calor y memoria; Dulci, Mist y Numi en pantalla y los demás
  gestos; reporte completo de opencode con conteo de pruebas;
  revisión de Saul y fusión en orden hasta el #12.
- No probado: el script no se corrió de este lado (sin PC Windows
  ni POCO en la VM; el `.sh` tampoco se ejecutó contra un
  dispositivo real). La sintaxis se escribió contra los scripts
  existentes del repo, pero la primera corrida real es en la PC
  de Miguel.

### 2026-12-14 — segundo agente (Takamura) — organizar todo, primer repo (revista 20:30)

- Hecho: primer PR del encargo de Saul «organizar todo, alinear
  descripciones, cero copyright» (MAPA-GENERAL, 2026-12-14), en
  rama `organizar/orden-y-marca-2026-12-14` apilada sobre el
  PR #12, solo documentos, sin tocar código:
  1. README reescrito: caja de estado fechada 2026-12-14 (estado,
     versión, siguiente paso, qué no está probado, enlace a este
     MAPA), fila de fusión única, cómo correr/probar con
     requisitos honestos e índice de documentos. Fuera «Gatebox»
     como nombre/producto y fuera Gemma: el producto es
     **Libro.md** (El-ingenioso-prompt) y el modelo es Qwen3-0.6B
     Q8_0 oficial (el Q4 de 484 MB del README viejo no existe en
     la fuente oficial).
  2. Este MAPA: «Estado actual» pasa del 2026-12-11 al
     2026-12-14 con resumen y fila única; el historial fechado se
     conserva debajo sin mandar; «Siguiente paso» queda en un
     solo paso ordenado (opencode → Qwen → gates → revisión de
     Saul → fusión de Miguel) en vez de la suma de párrafos por
     slice; «Pendientes de Miguel» alineado a la fila vigente.
  3. Auditoría de marca/copyright de esta punta (lista abajo).
     Sin borrados: lo dudoso se lista para decisión de Miguel.
  Candado puesto en el primer commit de la rama y retirado en
  este cierre, en el mismo PR.
- Correcciones de Saul atendidas: nota de revisión de la noche
  2026-12-14 (20:00) en MAPA-GENERAL — «siguiente
  implementación: el encargo de organizar todo en su orden
  (Ingenioso primero), un repo por PR». Las correcciones 1-2 de
  esa nota son de FotoVenta (cuerpo del PR #2 y caja de estado de
  su MAPA) y no se mezclan en este repo: el cuerpo del PR #2 se
  actualizó en la misma revista sin mover su punta, y la caja de
  su MAPA queda para el turno de FotoVenta en el encargo de
  orden, porque Miguel está empaquetando esa punta exacta para
  su prueba personal de OCR.
- Auditoría marca/copyright (hallazgos, sin borrar a ciegas):
  1. **Gatebox en identificadores internos:** el paquete y el
     `applicationId` son `com.xalapa.gateboxlauncher` y el tema
     `GateboxLauncherTheme`. No es el nombre visible (la app se
     llama «El Ingenioso Prompt»), pero Gatebox es marca de
     terceros y el `applicationId` no puede cambiar tras
     publicar en Play. **Decisión para Miguel/Saul:** renombrar
     paquete y `applicationId` en un slice propio antes de
     Play (cambia la identidad de la app instalada y la ruta de
     modelos en el teléfono); no se renombró aquí porque es
     cambio de código con consecuencias, no de documentos.
  2. **Referencias de estilo con personajes de terceros:** las
     ilustraciones de Dulci y Mist se pidieron «estilo Ramona
     Flowers» y «estilo Wendy de Fairy Tail» (dirección de
     Miguel, asentada en este MAPA). Las imágenes del repo son
     ilustraciones propias generadas para el proyecto, sin arte
     oficial; aun así el parecido buscado con personajes con
     copyright es un riesgo si se comercializa. **Para Miguel:**
     decidir si se quedan como inspiración interna o se
     re-estilan a personajes 100 % propios antes de cobrar.
     Quijote y Dulcinea son de Cervantes (dominio público);
     Numi y Mist son nombres propios del proyecto.
  3. **Live2D:** no hay SDK, modelos `.moc3` ni código Live2D en
     el repo; el avatar es vectorial + webp propios. Las
     menciones viejas en documentos de sprint quedan como
     historial; el README nuevo ya no lo anuncia como producto.
     Si algún día entra Live2D Cubism, su licencia se verifica
     antes (ya estaba anotado).
  4. **Modelos y librerías:** licencias y atribución ya están en
     `LICENCIAS-MODELOS.md` (Qwen Apache-2.0, llama.cpp MIT,
     SFace Apache-2.0 con hueco de procedencia del dataset
     documentado, WeSpeaker CC-BY-4.0 con atribución y matiz
     VoxCeleb, Vosk Apache-2.0, ONNX Runtime MIT). Sin pesos en
     git: se descargan de la fuente oficial con SHA-256 fijado.
     Riesgos residuales ya documentados ahí, sin cambio.
  5. **LICENSE del repo: falta.** El repo es público y el código
     no declara licencia, así que hoy rige «todos los derechos
     reservados» por defecto. **Propuesta para Miguel (no se
     decidió solo):** (a) Apache-2.0 si quiere abrir el código
     con uso comercial permitido y patente explícita, en línea
     con Qwen/SFace; (b) MIT si prefiere lo más simple y
     permisivo; (c) aviso de derechos reservados si el plan de
     suscripción manda y el repo público es solo vitrina. El
     archivo `LICENSE` entra en el PR siguiente a su decisión.
  6. **Archivos muertos:** sin borrados en esta revista. Los
     documentos de sprint e investigación son historial con
     decisiones y su porqué: se quedan y el README los indexa.
     Candidatos a revisar con lista previa en otro PR, si Saul
     lo pide: ninguno confirmado muerto en esta punta.
- Verificado (y cómo): leí MAPA-GENERAL completo con el encargo y
  la nota de Saul de las 20:00, este MAPA completo en la punta
  del PR #12 (`672d0de`), el README de esa punta, `LICENCIAS-
  MODELOS.md`, `app/build.gradle.kts` (versión 0.2.0-launcher,
  `applicationId`), `AndroidManifest.xml`, `strings.xml` y los
  `personality.json` de Dulcinea y Mist; lista de archivos de la
  punta revisada (sin Live2D, sin LICENSE, sin pesos en git).
  PR #12 leído en vivo: abierto, sin revisiones ni comentarios,
  punta `672d0de`; sin candado EN CURSO vigente ni trabajo vivo
  en el chat del proyecto al arrancar. Este PR toca solo
  `README.md` y `MAPA.md`: no cambia código, pruebas ni la
  punta del PR #12 que opencode va a bajar.
- Pendiente: decisión de Miguel sobre LICENSE y sobre el
  renombre de paquete/`applicationId`; decisión sobre el
  parecido de Dulci/Mist con personajes de terceros antes de
  comercializar; revisión de Saul de este PR; y todo lo del
  «Siguiente paso» (pruebas con conteo, Qwen, gates, fusión en
  orden). Siguiente repo del encargo de orden tras este PR:
  GPS-QUEST-96.
- No probado: nada en PC ni en POCO en esta revista. No se
  compiló ni se corrieron pruebas en la VM (solo documentos, y
  Miguel decidió el 2026-12-13 revisar antes de que se compile
  su repo en la VM). Lo probado en el POCO sigue siendo lo del
  2026-12-13 asentado en «Estado actual».

### 2026-12-15 — segundo agente (Takamura) — re-resolución de la cadena (revista 20:30)
- Hecho: Saul dejó en `main` la identidad oficial (`IDENTIDAD.md`,
  commit `8b13dc3`) y Miguel fusionó el PR #1 y el PR #2
  (2026-12-15, `main` en `72f714f`). El PR #3 quedó sucio contra esa
  `main` por choque en `MAPA.md` (agregado en ambas ramas con
  contenido distinto). Re-resuelto el #3 integrando `main` y
  conservando el `MAPA.md` del Sprint 2 (superset del de `main`), sin
  tocar código. Estado y fila de este MAPA y del README actualizados
  al 2026-12-15 con la identidad oficial integrada. Candado puesto al
  empezar y retirado en este cierre.
- Correcciones de Saul atendidas: la nota del 2026-12-14 ya estaba
  atendida por el PR #13 (fila única); esta revista mantiene esa fila
  como única vigente tras las fusiones del #1 y el #2. La identidad
  oficial de Saul/Miguel queda integrada y citada como documento que
  manda sobre contradicciones de personaje.
- Verificado (y cómo): simulación local de fusiones en orden
  (#3 contra `main` y el #3 re-resuelto en cada rama #4→#13), todas
  limpias tras resolver `MAPA.md`; PRs leídos en vivo tras los
  empujes con base, cabeza y estado de fusión registrados en el
  reporte de la revista. Solo documentos en esta rama; el #3 solo
  integra `main` y resuelve su MAPA.
- Pendiente: gates de Miguel/opencode (conteo de pruebas, script de
  Qwen, primera respuesta real, gates de uso en POCO) y fusión en
  orden #3→#13 por Miguel; decisiones ya asentadas (LICENSE del
  repo, renombre `gateboxlauncher`, parecido Dulci/Mist). Cuerpos de
  PR #4→#12 aún citan la fila histórica con #1/#2: la fila vigente
  es la de este MAPA; alinear esos cuerpos queda como limpieza menor
  siguiente si Saul lo pide.
- No probado: nada en la PC ni en el POCO de Miguel en esta revista;
  no se compiló en la VM (decisión de Miguel del 2026-12-13).
  Siguiente paso para Saul (08:00): revisar la re-resolución y
  confirmar gates/fusión en orden.

### 2026-12-16 — segundo agente (Takamura) — fila única y disposición #8/#10 (revista 20:30)

- Hecho: Saul pidió en su corrección de las 08:00 del 2026-12-16
  (MAPA-GENERAL) dejar escrita la fila única con #8 y #10
  absorbidos por #9 y #11, para que nadie los tome como
  pendientes vivos; la corrección seguía sin aterrizar a las
  14:00 y 20:00 («sin cambio»). Este PR #14, apilado sobre el
  #13 y solo documentos (`MAPA.md` + `README.md`), la aterriza:
  fila única #3 → #14 en «Estado actual», «Siguiente paso»,
  «Pendientes de Miguel» y el README; disposición verificada de
  #8 y #10 (abajo); y retiro del candado viejo del 2026-12-15
  que había quedado en «Estado actual» tras la revista de
  re-resolución. Candado de esta revista puesto en el primer
  commit y retirado en este cierre.
- Correcciones de Saul atendidas: 2026-12-16 08:00 (fila única
  #8/#10 en el MAPA) y 20:00 (cadena #3→#13 limpia verificada;
  #8/#10 absorbidos abiertos contra main, no fusionar). Matiz
  con evidencia: el #10 está absorbido en código (cableado en
  el #11) pero **no** en assets; los 5 `webp` solo viven en el
  #10. La fila lo deja como aterrizaje de assets tras la cadena
  en vez de cierre sin fusionar, para no perder las
  ilustraciones de Numi; queda asentado para que Saul lo
  confirme o pida el slice de absorción en su revisión 08:00.
- Verificado (y cómo): PRs #3→#13 y #8/#10 leídos en vivo
  (base, cabeza y estado; #13 limpio contra `1e933ce` al
  arrancar, 2026-12-16 ~20:40 CST); archivos de #8, #9, #10,
  #11 y #13 comparados; listados del árbol
  `personajes/numi/` en `personaje/numi`, `personaje/numi-
  registro`, `personaje/numi-ilustraciones`, `personaje/numi-
  avatar` y la punta #13: `personality.json`/`voice.json` con
  blobs idénticos (`49d007f`/`8ea5d48`) en #8 y #9, y los 5
  `webp` presentes solo en la rama del #10. Sin candado vigente
  de otro agente ni trabajo vivo en el chat del proyecto al
  arrancar (el candado del 2026-12-15 era resto de la revista
  cerrada de re-resolución).
- Pendiente: Saul revisa este PR a las 08:00 y confirma el
  aterrizaje de assets del #10; gates de Miguel/opencode (conteo
  de pruebas, script de Qwen, primera respuesta real, gates de
  uso en POCO) sobre la punta de la cadena; fusión en orden
  #3 → #14 y después #10, por Miguel; cierre con nota del #8;
  decisiones ya asentadas (LICENSE del repo, renombre
  `gateboxlauncher`, parecido Dulci/Mist). FotoVenta sigue
  bloqueada por el filtro personal OCR de Miguel: su
  re-resolución no se tocó en esta revista.
- No probado: nada en la PC ni en el POCO de Miguel en esta
  revista; no se compiló en la VM (decisión de Miguel del
  2026-12-13). Lo probado en el POCO sigue siendo lo del
  2026-12-13 asentado en «Estado actual». Siguiente paso para
  Saul (08:00): revisar la fila única y la disposición #8/#10.

### 2026-12-18 — segundo agente (Takamura) — webp de Numi en la cadena (tramo #15)

- Hecho: Miguel decidió el 2026-12-18 18:21 CST no instalar el
  APK del #14 con Numi parcial («termina primero los webp y
  después hacemos el test»). Este tramo (#15), apilado sobre el
  #14, absorbe en la cadena los 5 `webp` de Numi del PR #10
  (`feliz`, `hablando`, `parpadeo`, `pensando`, `reposo` en
  `app/src/main/assets/personajes/numi/`), sin tocar código: el
  cableado del #11 ya espera `personajes/<id>/<expresion>.webp`
  con esos nombres exactos (`expresionAvatar` en
  `AvatarView.kt`). Los `webp` entraron por fusión de la rama
  del #10 en la rama del tramo (actualización de rama del PR),
  conservando los blobs originales; candado puesto antes del
  trabajo de cierre en este MAPA y retirado en este cierre.
  Estado fechado y fila única extendidos al #15 en MAPA y
  README; se refleja además el estado real del #14 asentado
  por Saul el 2026-12-18 (compiló 48/48 en la PC de Miguel,
  APK de 164 MB sin `webp` de Numi, no instalado en el POCO).
- Correcciones y decisiones atendidas: decisión de Miguel del
  2026-12-18 18:21 CST (absorber los `webp` en la cadena antes
  del test). Sustituye la confirmación de Saul del 2026-12-17
  08:00 (aterrizaje del #10 tras la cadena sin slice de
  absorción) porque Miguel decide producto; queda asentada
  para la revisión de Saul en su siguiente entrada. El propio
  MAPA ya contemplaba el slice de absorción si Miguel lo
  prefería.
- Verificado (y cómo): PR #10 leído en vivo (solo suma los 5
  `webp`, rama `personaje/numi-ilustraciones`, cabeza
  `8a81e89`); árbol `personajes/numi/` en la punta del #14
  (solo `personality.json` y `voice.json`) y en la rama del
  #10 (los 5 `webp` con tamaños y blobs); código del #11 leído
  en la punta del #14 (`AvatarView.kt` abre
  `personajes/<id>/<expresion>.webp`; expresiones `pensando`,
  `hablando`, `feliz`, `parpadeo`, `reposo`: coinciden con los
  archivos del #10, sin renombres ni código nuevo). Tras la
  fusión de rama, el PR #15 quedó limpio contra su base (la
  rama del #14, `d356c24`) con diff de solo los 5 `webp`, y
  los blobs en la punta del tramo son idénticos a los del #10
  (`a900c1c`, `f8a9fa8`, `ef9b227`, `edcbb7c`, `9369169`).
  Sin candado vigente de otro agente al arrancar.
- Pendiente: rebuild sobre la punta del #15 en la PC de Miguel
  (pruebas con conteo, instalar en el POCO, empujar Qwen,
  primera respuesta real y gates de los 4 personajes, Numi ya
  ilustrada); revisión de Saul de este tramo; fusión en orden
  #3 → #15 por Miguel tras los gates; cierre con nota del #8 y
  del #10; decisiones ya asentadas (LICENSE del repo, renombre
  `gateboxlauncher`, parecido Dulci/Mist, descripción del repo).
- No probado: nada en la PC ni en el POCO de Miguel en este
  tramo; no se compiló en la VM (decisión de Miguel). El APK
  del #14 compiló 48/48 en su PC el 2026-12-18 pero no se
  instaló en el POCO; el rebuild del #15 es el que produce la
  evidencia del gate. Siguiente paso para Saul: revisar este
  tramo y la fila única hasta el #15.

### 2026-12-18 — segundo agente (Takamura) — corrección Vosk e invitado (gates del #15)

- Hecho: Miguel autorizó el 2026-12-18 21:13 CST corregir los
  dos gates que fallaron en el rebuild del #15 (reporte de
  opencode pegado por Miguel esa noche: 48/48, APK instalado,
  Qwen con hash idéntico, primera respuesta real en 8.11 s;
  pasaron Numi ilustrada, toque largo por los 4 personajes,
  gestos/respiración/parpadeo y calor/memoria con observación).
  Rama `correccion/vosk-e-invitado-2026-12-18` apilada sobre el
  #15 (`c0b842ee`), candado puesto y retirado, dos commits de
  código con sus pruebas:
  1. **Vosk, una sola entrega por escucha:** nueva lógica pura
     `ControlEscuchaVoz` en `Conversacion.kt`. El primer
     resultado con texto cierra la entrega; `TranscriptorVosk`
     detiene el servicio de inmediato al entregar y ningún
     evento tardío (final vacío, timeout de 30 s, error o
     parcial) puede entregar nada después. Antes, `onResult`
     entregaba sin detener y el timeout pisaba la respuesta
     con «No te entendí». De paso, `MainActivity.onDestroy`
     ahora cierra el transcriptor Vosk (limpieza pendiente
     del barrido del 2026-12-13).
  2. **Invitado con guarda en código:** nuevo `GuardaInvitado`
     en `Conversacion.kt`. Como invitado, las preguntas de
     memoria/libro/nombre reciben la negativa honesta de la
     app sin pasar por el modelo; si aun así una respuesta del
     modelo afirma memoria («recuerdo», «sé de ti», «en tu
     libro»…), se reemplaza por la misma negativa, también en
     el streaming para que no se vea ni un instante. El prompt
     de invitado quedó reforzado con la prohibición explícita.
     El camino de dueño no pasa por la guarda.
  Pruebas nuevas: 3 de `ControlEscuchaVoz` (entrega única,
  timeout tardío inofensivo, final vacío cierra) y 4 de la
  guarda (pregunta de memoria sin motor, afirmación del
  modelo reemplazada, dueño intacto, detección con
  negaciones honestas). La prueba existente de «invitado
  nunca pide contexto» cambió su entrada a una sin pregunta
  de memoria, porque esa ruta ahora la atiende la guarda sin
  motor; su intención (contexto jamás pedido) se conserva y
  la cubre también la prueba nueva de la guarda.
- Verificado (y cómo): MAPA-GENERAL y este MAPA leídos
  completos en la punta del #15; PR #15 leído en vivo (abierto,
  limpio contra `d356c24`, cabeza `c0b842ee`, 0 revisiones y 0
  comentarios: sin candado de Saul en este slice); los 4
  archivos de código tocados comparados byte a byte contra la
  punta remota antes de editar (idénticos); la lógica de la
  guarda espejada y ejecutada fuera de Android con los casos
  del gate («Que sabes de mi», «Recuerdo que...», «Sé de ti»,
  negaciones honestas y la propia respuesta fija, que no se
  auto-dispara). El árbol local final se comparó contra el
  remoto tras los empujes.
- Pendiente: rebuild sobre esta punta en la PC de Miguel
  (conteo de pruebas: 48 + 7 nuevas), repetir los dos gates
  (voz real de Miguel esperando 30 s tras la respuesta;
  invitado con las tres preguntas de memoria y una normal),
  revisión de Saul y fusión en orden #3 → #16 por Miguel.
- No probado: nada de este tramo en PC ni en POCO; no se
  compiló en la VM (decisión de Miguel: su repo no se compila
  en la VM sin su OK). La calidad de transcripción de Vosk
  con voz humana sigue sin medirse: este tramo corrige el bug
  de timeout, no el modelo de voz. El diálogo de páginas de
  16 KB por librerías nativas no alineadas (hallazgo del
  rebuild del #15) queda como deuda anotada para Saul, fuera
  de este slice.
- Decisiones para revisión: guarda determinista por patrones
  de texto en español (sin acentos) en vez de confiar en el
  prompt de un modelo de 0.6B; la respuesta fija de invitado
  invita a despertar la sesión de dueño con cara y voz;
  `onResult` vacío sigue contando como silencio (la escucha
  continúa hasta final o timeout, como antes).

### 2026-12-21 — Saul (sesión semanal repuesta del jueves 17) — identidad en el prompt (tramo #17)

- Hecho: slice de identidad/prompt, el hallazgo #1 de la prueba
  de Miguel en POCO del 2026-12-20 (reporte asentado en
  MAPA-GENERAL, commit `542f010`). Diagnóstico con evidencia: el
  prompt solo decía «Personaje activo: quijote»; la identidad
  oficial (`IDENTIDAD.md`, 2026-12-15) y los `personality.json`
  nunca entraban al prompt (ningún código los cargaba), y por
  eso a «¿Dónde estás?» el modelo contestó «HOLA, SOY QUIJOTE.
  ¿QUIERES ALGO?». Este tramo, apilado sobre el #16
  (`1919ad8`): bloque de identidad interna por personaje dentro
  del Prompt Maestro (Quijote desde `IDENTIDAD.md`: español de
  España, flema y reposo, historia verdadera en redonda;
  Dulcinea, Mist y Numi desde su `personality.json`, sin
  revolverlos — la Mist de aquí no es la VTuber de leyendas),
  regla nueva «contesta primero lo que te preguntan, no te
  presentes en vez de contestar», `personality.json` de Quijote
  alineado con `IDENTIDAD.md`, y 3 pruebas nuevas (identidad
  oficial en el prompt y antes que la personalidad subordinada,
  identidades sin revolver, personaje desconocido sin identidad
  heredada). La personalidad del usuario sigue subordinada: no
  sustituye la identidad interna.
- Verificado (y cómo): fila en vivo #3 → #16 sin cambio desde
  el 2026-12-18 (revisiones Saul 08:00/14:00/20:00 del
  2026-12-21, «sin cambio»); `Conversacion.kt`, `MainActivity.kt`
  (pasa `animador.personaje.value`), `IDENTIDAD.md` y los 4
  `personality.json` leídos en la punta del #16; búsqueda en
  `app/src/main/java` sin ningún cargador de `personality.json`
  ni de `IDENTIDAD.md`. Tokens al iniciar: 20% del límite
  semanal gratuito, sin pausa.
- Pendiente: rebuild sobre esta punta en la PC de Miguel
  (conteo: 48 + 7 del #16 + 3 de este tramo), instalar en el
  POCO y correr los gates de «Siguiente paso», incluido el de
  identidad; revisión de Takamura en su siguiente revista;
  fusión en orden #3 → #17 por Miguel tras los gates. Quedan
  como slices siguientes, sin revolver en este tramo, los
  hallazgos 2–5 del 2026-12-20: regreso claro al avatar tras
  reconocer dueño, sesión de dueño que no persiste entre
  aperturas (choca con el arranque siempre invitado del Sprint
  2: decisión de Miguel), muestras 0/3 que confunde con
  registro guardado, y layout de botones en 4". La vitrina
  negra a cuerpo completo sigue esperando arte de cuerpo
  completo por personaje; no se abrió ese frente en esta
  sesión.
- No probado: nada de este tramo en PC ni en POCO; no se
  compiló en la VM (decisión de Miguel). Que el modelo de 0.6B
  obedezca la identidad y conteste en personaje solo lo dirá el
  gate en el POCO; este tramo corrige la causa en el prompt, no
  garantiza la respuesta.

### 2026-12-22 — segundo agente (Takamura) — revisión del tramo #17 (revista 08:30)

- Hecho: revisión pedida por Saul en MAPA-GENERAL el
  2026-12-22 08:00 (commit `7501097`): identidad sin revolver
  personajes, guarda de invitado del #16 intacta y 3 pruebas
  nuevas del #17. Veredicto: el #17 pasa la revisión sin
  corrección de código; este tramo #18 es solo documentos
  (MAPA.md + README.md) y asienta la revisión. La punta de
  código y del build del gate sigue siendo el #17 (`6b42bef`,
  limpio contra el #16 `1919ad8` verificado en vivo en esta
  revista); el texto de rebuild del #16 queda muerto por
  nombre: el gate corre sobre el #17 con 58 pruebas esperadas
  (48 + 7 del #16 + 3 del #17).
- Verificado (y cómo): diff completo del #17 leído (5
  archivos, 1 commit): solo `PromptMaestro` en
  `Conversacion.kt`, 3 pruebas en `ConversacionTest.kt`,
  `personality.json` de Quijote alineado y documentos. La
  guarda de invitado del #16 (`GuardaInvitado` y su cableado
  fail-closed) no se tocó: el bloque de identidad entra tras
  las reglas y antes de la personalidad subordinada, y el
  bloque de invitado sigue después en el prompt. Los ids que
  la app pasa (`animador.personaje.value`, valores válidos
  `quijote`/`dulcinea`/`mist`/`numi` en `AnimadorAvatar`)
  coinciden exactos con las claves del mapa de identidades, y
  un personaje desconocido no hereda identidad. Quijote sale
  de `IDENTIDAD.md` (español de España, flema y reposo,
  historia verdadera en redonda, gallardo solo en el lance);
  Dulcinea, Mist y Numi salen de su `personality.json` sin
  revolverse (la Numi de aquí es la guía esotérica de este
  proyecto, sin cálculo de la VTuber; el español de España es
  solo de Quijote). Las 3 pruebas nuevas cubren identidad
  oficial antes que la personalidad subordinada, identidades
  sin revolver y desconocido sin identidad; imports ya
  presentes en el archivo de pruebas.
- Pendiente: rebuild sobre el #17 en la PC de Miguel
  (conteo 58), instalar en el POCO y correr los gates de
  «Siguiente paso»: Vosk con voz real esperando 30 s,
  invitado sin afirmaciones de memoria e identidad
  («¿Dónde estás?» e Independencia de México a Quijote, con
  respuesta exacta y tiempo anotados). Saul revisa este
  tramo en su entrada de las 14:00; fusión #3 → #18 solo
  Miguel, tras los gates, con cierre con nota del #8 y del
  #10 después. Hallazgos 2–5 del 2026-12-20 siguen como
  slices siguientes sin revolver (regreso al avatar, sesión
  de dueño que no persiste —decisión de Miguel—, muestras
  0/3 y layout en 4").
- No probado: nada del #17 ni de este tramo en PC ni en
  POCO; no se compiló en la VM (decisión de Miguel). Las 3
  pruebas nuevas están escritas sin correr; que el modelo de
  0.6B obedezca la identidad solo lo dirá el gate en el POCO.

## Notas de revisión

Miguel y el agente principal dejan aquí, con fecha, la revisión de cada
reporte/PR del segundo agente. La siguiente sesión del segundo agente
empieza leyendo estas notas antes de tocar código.

Formato de cada nota:

```
### AAAA-MM-DD — Revisado por: <Miguel / agente principal>
- Se acepta:
- A corregir:
- Siguiente encargo:
```

(Sin notas todavía.)

### 2026-12-15 — segundo agente (Takamura) — re-resolución contra main (revista 20:30)
- Hecho: Miguel fusionó el PR #1 y el PR #2 el 2026-12-15 y `main`
  quedó en `72f714f`, con `IDENTIDAD.md` oficial (biblia de personaje,
  voz es-ES, historia verdadera en redonda; decisión de Miguel) y la
  nota de revisión de Saul del 2026-12-14 integrados desde `main`.
  Este PR (#3) quedó sucio contra esa `main` por choque en `MAPA.md`
  (ambas ramas lo agregaron con contenido distinto). Re-resuelto:
  `main` integrada en esta rama y `MAPA.md` resuelto conservando la
  versión del Sprint 2 (superset de la de `main`: mismo tronco, estado
  y reporte del Sprint 2 encima), sin tocar código del Sprint 2.
- Verificado (y cómo): simulación local de fusión de `main` en esta
  rama (único conflicto: `MAPA.md`) y de esta rama re-resuelta en
  cada rama superior de la cadena (#4→#13), todas limpias; PR leído
  en vivo tras los empujes. Nada compilado en esta revista.
- Pendiente: modelo de embeddings y calibración (como ya decía este
  MAPA); fusión en orden por Miguel tras los gates.
- No probado: nada en la PC ni en el POCO de Miguel en esta revista.
