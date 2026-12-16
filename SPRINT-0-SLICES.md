# Sprint 0 — Correcciones en slices (rama `sprint-0-correcciones`)

Sprint 0 = "Cimientos": el proyecto compila, el Launcher HOME funciona, pide permisos,
rotación OK, botón de ajustes. Estado antes de este cambio: el esqueleto existía pero
ningún ítem estaba terminado (evaluación del 9 dic 2026).

**NO SE AFIRMA QUE COMPILA.** Esta VM no corre `assembleDebug` de forma fiable.
El build solo se verifica en la PC de Miguel.

## Checklist

| Slice | Qué | Estado |
|---|---|---|
| 0.1 Permisos | Manifest + PermissionManager completos, con manejo de respuesta | Hecho |
| 0.2 Salida segura | Botón Salir + contador de crashes (Safe Launcher simple) | Hecho |
| 0.3 Ajustes de verdad | Pantalla de ajustes real (SettingsScreen + DataStore) | Hecho |
| 0.4 Rotación real | RotacionManager con comportamiento real + layout horizontal | Hecho |
| 0.5 Honestidad | Sin test() falsos, sin "60FPS" falso, qwen_config anotado | Hecho |
| 0.6 Recursos mínimos | strings.xml, themes.xml, colors.xml, icono vectorial | Hecho |
| 0.7 Cableado mínimo | MainActivity instancia Orquestador y abre Room una vez | Hecho |

## 0.1 Permisos

- Manifest: se agregan `READ_MEDIA_IMAGES`, `CALL_PHONE` y `READ_CONTACTS`.
  `ACCESS_COARSE_LOCATION` ya estaba declarado.
- `READ_EXTERNAL_STORAGE` con `maxSdkVersion="32"`: `READ_MEDIA_IMAGES` solo existe
  en Android 13+; el One Zoom es Android 11 y necesita el permiso viejo.
- `CALL_PHONE` y `READ_CONTACTS` se restauran porque el código los usa
  (`AgenteComunicacion.llamar()` y `abrirContactos()`). Sin ellos, crashea con
  `SecurityException`. Pero NO se piden en runtime en Sprint 0: solo se necesitan
  cuando el agente llama o abre contactos (Sprint 3). El código ya comprueba el
  permiso antes de llamar y devuelve un mensaje en vez de crashear.
- `<queries>` para `com.whatsapp`, `com.spotify.music` y `com.amazon.mp3` EN VEZ de
  `QUERY_ALL_PACKAGES`. Sin esto, `getLaunchIntentForPackage` devuelve null en Android 11+.
- NO se restaura `SCHEDULE_EXACT_ALARM`: ningún código usa AlarmManager ni alarmas
  exactas; el diseño usa WorkManager. Si algún día hace falta, es otro slice.
- `PermissionManager` ahora pide los 5 permisos runtime solo si no están concedidos,
  una sola vez por llamada. Nunca en loop: si el usuario deniega, la UI muestra el
  estado real y guía a ajustes del sistema. El resultado lo procesa MainActivity
  (`ActivityResultContracts.RequestMultiplePermissions`).

## 0.2 Salida segura

- Botón "Salir" siempre visible en `LauncherScreen`. Quita a la app como HOME por
  defecto (`clearPackagePreferredActivities`) y abre el selector de inicio del sistema.
  Si somos el único HOME instalado, el sistema vuelve a nosotros: en ese caso la
  salida real es "Abrir ajustes de inicio" del aviso de modo seguro.
- `CrashTracker` (SharedPreferences): registra cada crash no controlado con marca de
  tiempo (commit síncrono, el proceso muere enseguida). 3 crashes en 60 s = modo seguro:
  la app muestra un aviso con "Abrir ajustes de inicio" o "Reintentar" (limpia el contador).
- La app NO desactiva sola el componente HOME: eso escondería la app del teléfono.
- Límites honestos: solo cuenta crashes Kotlin que llegan al handler. No cuenta crashes
  nativos, ANR ni cierres forzados. Es una red de seguridad, no una garantía.

## 0.3 Ajustes de verdad

- Nueva `ui/SettingsScreen.kt`: estado de permisos real + botón a ajustes del sistema,
  dos ajustes reales guardados en DataStore (`SettingsStore`): modo discreto y modo
  cero apps. Acerca de con la versión real del paquete y la nota de que el modelo
  local (Qwen) es Sprint 3.
- Navegación simple por estado en `MainActivity` ("launcher" / "ajustes"). El botón
  Ajustes ya no tiene el `onClick` vacío.
- `LauncherScreen` observa los ajustes: modo discreto esconde los adornos (solo texto).

## 0.4 Rotación real

- `RotacionManager` ya no es un stub: guarda la orientación actual, se actualiza en
  `MainActivity.onConfigurationChanged` (la actividad ya declara `configChanges`, así
  que no se recrea) y `LauncherScreen` cambia el layout: retrato = columna,
  horizontal = fila. El re-centrado de Live2D es Sprint 1.

## 0.5 Honestidad

- `Corazon.test()` ya no devuelve `true` sin comprobar: ahora verifica de verdad que
  el principio esté definido. Se borraron los comentarios falsos ("reconoce 2 personas
  >95%", "guarda 3 rutinas, recupera 1"). Las pruebas de comportamiento son tests
  instrumentados y pertenecen a los sprints que implementan cada agente.
- `AgenteComunicacion.test()` verifica principio no vacío + que el contexto resuelve
  su propio paquete. `abrirWhatsApp` / `abrirSpotify` / `abrirAmazonMusic` ya no
  pasan un intent null a `startActivity` (antes dependían del try/catch).
- `llamar()` ahora recibe un NÚMERO (antes se llamaba `nombre` y se metía tal cual en
  `tel:`). Buscar el número de un contacto por su nombre es Sprint 3.
- La pantalla ya no dice "Estado IDLE 60FPS": muestra el estado real de permisos
  ("Listo" o "Permisos: X/5"). El "60 FPS" del principio del Animador quedó como META,
  no como medición.
- `qwen_config.json` anota que el backend LLM (llama.cpp JNI) es Sprint 3 y que no
  hay código JNI en el repo. Se agregó el campo `licencia`: Qwen3-0.6B es Apache 2.0.

## 0.6 Recursos mínimos

- `res/values/strings.xml`, `themes.xml` (tema propio `GateboxLauncherTheme`, mismo
  fondo negro del tema de plataforma) y `colors.xml`. El Manifest ya usa el tema
  propio y el icono.
- Icono vectorial simple (`ic_launcher_foreground.xml`: libro abierto en dorado) +
  icono adaptativo (`mipmap-anydpi-v26/ic_launcher.xml` e `ic_launcher_round.xml`).
  Sin PNG: el conector no puede subir binarios. `minSdk` es 26, así que el icono
  adaptativo basta (existe desde API 26).

## 0.7 Cableado mínimo

- `MainActivity` crea el `Orquestador` una vez y abre la base Room (`quijote.db`)
  una vez. No se arranca ningún agente: los 7 agentes son placeholders explícitos
  (`AgentesPendientes.kt`) cuyos métodos lanzan `UnsupportedOperationException` con
  el sprint que los implementa. Si algo los llama por error, la app falla con ruido,
  no miente en silencio. `orquestar()` nunca se llama en Sprint 0.

## Decisiones que NO se tomaron aquí

- `targetSdk` / `compileSdk` / AGP se quedan en 34 / 8.2.0. El salto a 36 (Play lo
  exige desde agosto 2026) es otro slice con build en PC.
- Sin JNI ni backend LLM: es Sprint 3.
- Sin archivos binarios.
- Sin cambios a `QuijoteDatabase.kt`, `build.gradle.kts` ni `settings.gradle.kts`.

## Qué queda para Miguel (build en su PC)

1. **Compilar en Android Studio** (`assembleDebug`) y confirmar que arranca. Si algo
   falla, el error exacto del build manda.
2. Instalar como launcher y probar: pedir permisos (denegar uno y ver que no entra
   en loop), botón Ajustes (cambiar modo discreto y modo cero apps, que se guarden),
   botón Salir (volver al launcher del sistema), girar el teléfono (layout horizontal).
3. Probar el modo seguro solo si se puede forzar: 3 cierres seguidos deberían mostrar
   el aviso (no hace falta romper la app a propósito; si aparece sin motivo, el
   contador tiene un bug).
