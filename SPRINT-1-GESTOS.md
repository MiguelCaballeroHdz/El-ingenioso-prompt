# Sprint 1 — Live2D respira + 5 gestos (rama `sprint-1-gestos`)

Sprint 1 del V2 §14: "Live2D respira + 5 gestos definidos". Base: rama
`sprint-0-correcciones` (PR #1, aún sin fusionar). Este PR se apila sobre
ella y se fusiona después del PR #1.

**NO SE AFIRMA QUE COMPILA.** Esta VM no corre `assembleDebug` de forma
fiable. El build solo se verifica en la PC de Miguel.

## Los 5 gestos (V2 §5)

| Gesto | Qué se ve | Cuándo (hoy) |
|---|---|---|
| ESCUCHANDO | Cabeza inclinada, mirada al frente | Tocando el avatar |
| GUARDANDO | Cabeza baja, mirada abajo; dura 1 s y vuelve solo a IDLE | Tocando el avatar |
| PENSANDO | Cabeza arriba, mirada arriba | Tocando el avatar (en Sprint 3 cubrirá la espera del modelo) |
| CONTESTANDO | Boca que se abre y cierra hablando | Tocando el avatar |
| DURMIENDO | Cabeza ladeada, ojos cerrados, luz baja, "Z z z" | Tocando el avatar |
| IDLE (base) | Solo respira y parpadea | Siempre que no hay gesto activo |

Además, siempre: **respiración** (escala 1.00 → 1.025 en ciclo de 2 s, el
avatar nunca se queda quieto más de 2 s) y **parpadeo cada ~3.5 s**.

## Qué se hizo

- `domain/avatar/AnimadorAvatar.kt` — Animador REAL que sustituye a
  `AnimadorPendiente`. Máquina de estados con los 5 gestos + IDLE, personaje
  activo (quijote / dulcinea / mist, desconocido → quijote), retorno
  automático de GUARDANDO a IDLE a los 1000 ms (cancelable por otro gesto) y
  `siguienteGesto()` como recorrido de prueba.
- `ui/avatar/AvatarView.kt` — Avatar vectorial dibujado con Canvas de
  Compose (sin dependencias nuevas): busto con capucha del color del
  personaje, ojos con parpadeo y mirada por gesto, boca que habla en
  CONTESTANDO, luz baja + "Z z z" en DURMIENDO. Tocar el avatar recorre los
  gestos. En modo discreto no se muestra (solo texto, como manda el V2 §2).
- `AgentesConCorazon.kt` — `Estado` ahora es el set del V2: IDLE,
  ESCUCHANDO, GUARDANDO, PENSANDO, CONTESTANDO, DURMIENDO. El set viejo
  (HABLANDO, EMOCIONADO, DISOLVIENDO) se retira: HABLANDO es CONTESTANDO,
  EMOCIONADO no está en el V2, y DISOLVIENDO (disolución tipo Mist) es un
  efecto de transición, no un gesto: queda para un slice de pulido cuando
  exista modelo Live2D real.
- `LauncherScreen.kt` — el avatar aparece centrado arriba, con el nombre del
  gesto actual y el aviso "Toca el avatar para probar el siguiente gesto".
  En horizontal el avatar sigue centrado; solo los botones pasan a fila
  (regla del Sprint 0.4, y el re-centrado que ese slice dejó para el Sprint 1
  queda cubierto: el avatar es un composable centrado, no una vista con
  coordenadas fijas).
- `MainActivity.kt` — crea `AnimadorAvatar` una vez y lo pasa al Orquestador
  (ya no `AnimadorPendiente`) y a `LauncherScreen`. `orquestar()` sigue sin
  llamarse: los gestos los dispara el toque, no la conversación (eso es
  Sprint 3).
- `app/src/test/.../AnimadorAvatarTest.kt` + `testImplementation("junit")` —
  6 tests unitarios de la máquina de gestos (regla 7 del V2). Cubren
  transiciones, recorrido, personaje válido/inválido y el retorno de
  GUARDANDO. El dibujo no se testea en JVM: se verifica en el teléfono.
- `strings.xml` — nombres de los 6 estados + aviso de prueba; la nota de
  "Acerca de" ahora dice Sprint 1.

## Live2D: lo que NO se hizo (y por qué)

No hay modelo Live2D real en este sprint, a propósito:

1. **No existe ningún archivo `.moc3` en el repo.** Los personajes solo
   tienen `personality.json` y `voice.json`. Sin modelo no hay nada que
   animar con el SDK.
2. **La licencia del SDK de Live2D Cubism hay que verificarla antes de
   publicar o comercializar** (V2 §12). Integrar el SDK ahora, sin modelo
   y sin esa verificación, sería humo.
3. El contrato es el mismo: cuando exista un modelo, la vista Live2D se
   enchufa a `Estado` + `AgenteAnimador` sin tocar la máquina de estados.
   El avatar vectorial es la capa "respira" que el V2 pedía primero.

## Decisiones que NO se tomaron aquí

- Sin dependencias nuevas en la app (solo JUnit para los tests).
- Sin selector de personaje en la UI (el personaje sigue siendo "quijote"
  por defecto; el selector es Sprint 6 / ajustes).
- Sin movimientos de baile (V2 §5: prioridad baja, deleite, no cimiento).
- Sin cambios a `build.gradle.kts` de la raíz, `settings.gradle.kts`,
  Manifest ni base de datos.

## Qué queda para Miguel (build en su PC)

1. **Compilar en Android Studio** (`assembleDebug` y también
   `testDebugUnitTest` para los 6 tests nuevos) y confirmar que arranca.
   Si algo falla, el error exacto del build manda.
2. Instalar y abrir el launcher: el avatar debe **respirar** (movimiento
   leve continuo) y **parpadear** cada pocos segundos sin tocar nada.
3. **Tocar el avatar** 6 veces y ver el recorrido completo: Escuchando →
   Guardando (vuelve solo a "Respirando" al segundo) → Pensando →
   Contestando (boca hablando) → Durmiendo ("Z z z", luz baja) →
   Respirando. El texto del gesto debe cambiar con cada toque.
4. Activar modo discreto en Ajustes: el avatar desaparece y queda solo
   texto. Volver: el avatar reaparece.
5. Girar el teléfono: el avatar sigue centrado y no se corta.

## Pendiente de verificación (no afirmar como hecho)

- PR #1 (Sprint 0) sigue abierto sin build confirmado en PC: este sprint
  se apila sobre esa rama y hereda esa verificación pendiente.
- El build de este PR en la PC de Miguel (assembleDebug + tests).
- Modelo Live2D real (.moc3 + texturas) y verificación de la licencia del
  SDK de Live2D: sin eso no hay Live2D de verdad, solo el avatar vectorial.
- Selector de personaje (Dulcinea / Mist) y gestos disparados por la
  conversación real: Sprint 3.

## Qué sigue (próxima sesión)

Sprint 2 (V2 §14): reconocimiento de cara+voz con modo invitado y regla
de "nunca fallar a tu favor" (ML Kit Face Detection ya está en dependencias;
Vosk para voz se agrega entonces).
