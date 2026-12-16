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

## Estado actual (2026-12-11)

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
- Avatares en pausa: primero código.

## Siguiente paso

Miguel decide entre las opciones numeradas de
`INVESTIGACION-MODELOS-CARA-VOZ.md` (recomendada: SFace + WeSpeaker
ResNet34-LM con ONNX Runtime único). Con la decisión: alineación facial
por landmarks, runtime, extractores reales y calibración de umbrales en
el POCO (cierra el reconocimiento real del Sprint 2). Después,
**Sprint 3: Qwen 0.6B + Vosk + entrada de texto** siempre disponible
(V2 §14).

## Pendientes de Miguel

- Build de PR #1, PR #2 y el PR del Sprint 2 en su PC; prueba de gestos
  tocando el avatar y de la pantalla Identidad en su POCO (debe vivir en
  modo invitado y decir por qué, sin fingir reconocimiento).
- PR #1 y PR #2 ya fusionados por Miguel el 2026-12-15 (main
  `72f714f`); la cadena sigue en orden desde el PR #3, re-resuelta
  contra esa main en la revista 20:30 del 2026-12-15.
- Decidir con el agente principal el modelo de embeddings cara+voz
  entre las opciones de `INVESTIGACION-MODELOS-CARA-VOZ.md`.
- Revisar el borrador de personalidad Quijote.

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
