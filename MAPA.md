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

EN CURSO: Sprint 2 reconocimiento cara+voz con modo invitado — segundo agente — 2026-12-11

- Sprint 0 correcciones hecho: **PR #1 abierto** (rama
  `sprint-0-correcciones`, 7 slices, un commit). Sin build confirmado en
  la PC de Miguel.
- Sprint 1 gestos hecho: **PR #2 abierto**, apilado sobre PR #1 (rama
  `sprint-1-gestos`): AnimadorAvatar real, AvatarView vectorial (respira
  2 s, parpadea ~3,5 s), 6 tests. Sin modelo Live2D `.moc3` ni SDK
  todavía; licencia Live2D por verificar antes de publicar/comercializar.
- Avatares en pausa: primero código.

## Siguiente paso

**Sprint 2: reconocimiento de cara+voz**, con modo invitado y regla de
nunca fallar abierto (sin reconocimiento no hay acceso al Maestro; menores
nunca se registran).

## Pendientes de Miguel

- Build de PR #1 y PR #2 en su PC y prueba de gestos tocando el avatar.
- Revisar y fusionar PR #1 y luego PR #2 (en ese orden, van apilados).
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

(Sin reportes todavía. El primer agente que trabaje aquí deja el suyo.)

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
