# Libro.md — El-ingenioso-prompt

Compañero local que vive en el teléfono (launcher/widget) con memoria en
**Libro.md**: el producto es el libro Markdown del usuario, no la app.
Borrador de día → consolidación de noche → Maestro (DATO / REGLA /
RECUERDO, se descarta BASURA) → Tomos cuando crece. El compañero es
Quijote y el usuario es Sancho; lo acompañan Dulcinea, Mist y Numi
(representante del sector esotérico). Todo corre en el teléfono:
identidad cara+voz con modo invitado, conversación con modelo local y
voz a texto local. Sin nube para lo personal: si no está en el libro,
dice «no lo tengo guardado», nunca inventa recuerdos.

La Biblioteca MD Pública es su librería semilla (memoria inicial de
cultura general). Es el proyecto de largo plazo de Miguel; FotoVenta
factura primero y lo financia.

## Estado actual (2026-12-22)

- **Estado hoy:** código completo en cadena de PRs hasta el #12
  (Sprints 0-3, identidad SFace+WeSpeaker, motor Qwen con llama.cpp
  oficial, Numi y avatares ilustrados góticos), más los PR #13 y
  #14 de orden y documentación, el #15, que absorbe en la
  cadena los 5 `webp` de Numi del #10 (decisión de Miguel del
  2026-12-18), y el #16, que corrige los dos gates que
  fallaron en el rebuild del #15 (Vosk sobrescribía la
  respuesta tras su timeout; el modelo afirmaba recuerdos
  como invitado), y el #17 (sesión Saul 2026-12-21), que mete
  la identidad de cada personaje en el Prompt Maestro: hasta
  aquí el prompt solo decía «Personaje activo: quijote» y la
  identidad oficial nunca llegaba al modelo, por eso el gate
  del 2026-12-20 contestó genérico a «¿Dónde estás?». **PR #1
  y PR #2 ya fusionados por
  Miguel el 2026-12-15** (`main` en `72f714f`); el resto de la
  cadena sigue abierto y re-resuelto contra esa `main` (revista
  20:30 del 2026-12-15), con la fila única y la disposición de
  los PR #8/#10 escritas el 2026-12-16 y actualizada el
  2026-12-18. El rebuild del #15 corrió el 2026-12-18 en la
  PC/POCO de Miguel: 48/48, Qwen empujado con hash idéntico y
  primera respuesta real en 8.11 s; el test de las
  correcciones va sobre la punta de código del #17 (`6b42bef`; el #18 es solo documentos con la revisión de Takamura del #17). La identidad oficial vigente es `IDENTIDAD.md` en
  `main`: biblia de personaje, voz es-ES e historia verdadera contada
  en redonda; si otro documento la contradice, manda `IDENTIDAD.md`.
- **Versión:** app `0.2.0-launcher` (versionCode 1), Android minSdk 26 /
  targetSdk 34, solo arm64-v8a.
- **Modelo:** Qwen3-0.6B Q8_0 oficial (639 MB, Apache-2.0), fuera de
  git y fuera del APK; se copia al teléfono con
  `scripts/empujar-qwen-al-poco.ps1`. Voz a texto: Vosk español
  small-es-0.42. Identidad: SFace (cara) + WeSpeaker (voz), un solo
  motor ONNX. Licencias y atribución: `LICENCIAS-MODELOS.md`.
- **Probado en el POCO de Miguel:** compilación, instalación y
  arranque (2026-12-13); y en el rebuild del #15 (2026-12-18,
  reporte de opencode): 48/48 pruebas, Qwen en el teléfono con
  hash verificado, primera respuesta real («Hola, soy el
  quijote. ¿Te ayudan?», 8.11 s), los 4 personajes ilustrados
  con toque largo, gestos/respiración/parpadeo y
  calor/memoria sin cierres. Fallaron Vosk (timeout que
  pisaba la respuesta; frases TTS mal transcritas) y el
  invitado (el modelo afirmó recuerdos): el #16 los corrige
  en código, sin probar aún en el POCO.
- **No probado todavía:** las correcciones del #16 y la
  identidad en el prompt del #17 en PC/POCO,
  dictación con voz humana real, reconocimiento real con
  umbrales calibrados (provisionales cara 0.363 / voz 0.50) y
  el Libro.md en flujo de dueño.
- **Siguiente paso:** opencode recompila sobre la punta de
  código del #17 (`6b42bef`; el #18 es solo documentos), corre
  pruebas con conteo (48 + 7 del #16 + 3 del #17 = 58
  esperadas), instala y repite los gates (voz real esperando
  30 s tras la respuesta; invitado preguntando por su libro;
  «¿Dónde estás?» a Quijote contestada en personaje). La
  revisión de Takamura del #17 ya pasó sin corrección de
  código (revista 2026-12-22 08:30, tramo #18); fusión en
  orden por Miguel tras los gates. Detalle en el MAPA.
- **Mapa del proyecto:** [`MAPA.md`](MAPA.md) — estado, fila de fusión,
  reportes de sesión y notas de revisión. Si este README y el MAPA
  difieren, manda el MAPA.

### Fila de fusión única vigente

#3 → #4 → #5 → #6 → #7 → #9 → #11 → #12 → #13 → #14 → #15 →
#16 → #17 → #18. El #10
no se fusiona: el cableado de las ilustraciones de Numi viaja en
el #11 y sus 5 `webp` entraron a la cadena en el #15 con los
mismos blobs (verificado en vivo el 2026-12-18); se cierra con
nota tras la fusión. El #8 tampoco se fusiona: quedó absorbido
por completo en el #9 (mismos `personality.json`/`voice.json`,
verificado por blob) y se cierra con nota. El #1 y el #2 ya se fusionaron el
2026-12-15. Ninguna otra fila manda; las menciones históricas en
los documentos de sprint son historial, no la fila vigente.

## Cómo correr y probar (honesto)

Requisitos: PC con Android Studio (SDK 34, NDK 26.1.10909125, CMake
3.22.1), JDK 17 y un teléfono Android arm64 (el de Miguel es un POCO
X7 Pro). El repo aún no trae el jar del wrapper de Gradle: se genera
en la PC antes del primer build.

1. Bajar la punta de código de la cadena (PR #17, `6b42bef`; el #18 es solo documentos; el código es el del #12
   más las correcciones de Vosk e invitado del #16 y la
   identidad en el prompt del #17, y los
   `webp` de Numi ya viajan en la cadena: no hay que mezclar
   el #10 en local).
2. Descargar los pesos fuera de git con hash verificado:
   `scripts/descargar-modelos.ps1` (SFace, WeSpeaker, Vosk, Qwen) y
   `scripts/descargar-llama-cpp.ps1` (motor, tag fijado).
3. Correr las pruebas unitarias y el build debug; instalar en el
   teléfono.
4. Copiar Qwen al teléfono con `scripts/empujar-qwen-al-poco.ps1` y
   confirmar en la app que el estado de modelos dice Qwen listo.
5. Probar: texto y voz, invitado sin libro, toque largo para recorrer
   personajes, gestos e Identidad (registro, reconocerme, medición).

Guía completa del motor y fallos comunes: `MOTOR-LLAMA-CPP.md`.
Las pruebas en PC y teléfono las hace Miguel; ningún reporte afirma
probado lo que él no confirmó.

## Qué trae hoy, por sprint

- **Sprint 0 — cimientos:** launcher HOME, permisos, rotación, ajustes,
  modo seguro tras 3 cierres en 1 minuto.
- **Sprint 1 — avatar vivo:** 5 gestos (respirando, escuchando,
  pensando, contestando, guardando, durmiendo) con avatar vectorial e
  ilustraciones por personaje y gesto, con respaldo vectorial si la
  imagen falta.
- **Sprint 2 — identidad cara+voz:** registro con consentimiento y
  mayoría de edad, solo embeddings cifrados (nunca fotos ni audios),
  sesión de dueño que caduca, modo invitado que no ve ni guarda nada
  del libro, y medición para calibrar umbrales sin abrir sesión.
  Regla dura: fail-closed, dueño solo con cara **y** voz sobre umbral.
- **Sprint 3 — conversación local:** entrada de texto siempre
  disponible, voz a texto Vosk en español (escucha solo al tocar, el
  audio nunca se guarda), doble prompt con el Maestro inamovible sobre
  la personalidad, y Qwen3 local con llama.cpp oficial (streaming,
  cancelación, carga perezosa). Sin modelo, responde sin simular.
- **Personajes:** Quijote, Dulcinea y Mist con ilustraciones góticas
  anime de los 90 (5 expresiones cada uno) y Numi con sus
  ilustraciones; selector real en Sprint 6, hoy el toque largo recorre
  los 4 como gancho de prueba.
- **Sigue:** Sprint 4 (Catalejo: buscar solo si la memoria dice «no
  sé»), Sprint 5 (el Libro.md: diario y consolidación) y Sprint 6
  (launcher completo y selector). Spec: `IDEA-LIBRO-MD-V2.md`.

## Índice de documentos y decisiones

- [`MAPA.md`](MAPA.md) — estado vigente, fila de fusión, reportes y
  notas de revisión. Empieza aquí.
- [`IDEA-LIBRO-MD-V2.md`](IDEA-LIBRO-MD-V2.md) — spec consolidada del
  producto y sus sprints.
- [`LICENCIAS-MODELOS.md`](LICENCIAS-MODELOS.md) — licencias,
  atribución y hashes de cada modelo y del motor, con los huecos
  honestos de procedencia.
- [`MOTOR-LLAMA-CPP.md`](MOTOR-LLAMA-CPP.md) — guía del motor Qwen:
  descarga, build nativo, copia al teléfono y fallos comunes.
- [`SPRINT-0-SLICES.md`](SPRINT-0-SLICES.md),
  [`SPRINT-1-GESTOS.md`](SPRINT-1-GESTOS.md),
  [`SPRINT-2-RECONOCIMIENTO.md`](SPRINT-2-RECONOCIMIENTO.md),
  [`SPRINT-3-QWEN-VOSK-TEXTO.md`](SPRINT-3-QWEN-VOSK-TEXTO.md) — qué se
  hizo en cada sprint y por qué.
- [`INVESTIGACION-MODELOS-CARA-VOZ.md`](INVESTIGACION-MODELOS-CARA-VOZ.md)
  y [`INTEGRACION-MODELOS-CARA-VOZ.md`](INTEGRACION-MODELOS-CARA-VOZ.md)
  — por qué SFace + WeSpeaker y cómo quedaron integrados.

## Reglas que no se rompen

- Rama + PR, nunca directo a `main`; Miguel fusiona y prueba en su PC
  y su POCO.
- Nunca inventar recuerdos: sin libro no hay respuesta personal.
- Embeddings solamente, en el dispositivo, con consentimiento
  explícito; reconocimiento solo al despertar, nunca ambiental.
- Sin material con copyright de terceros como producto: modelos y
  librerías con licencia verificada y atribución en
  `LICENCIAS-MODELOS.md`; los hallazgos de marca/copyright y la
  propuesta de licencia del repo están en el reporte 2026-12-14 del
  MAPA, pendientes de decisión de Miguel.
