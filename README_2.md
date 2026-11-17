
# GATEBOX LAUNCHER - ONE ZOOM EDITION
## Visión / Norte del proyecto
"Crear un compañero vivo que viva en tu teléfono, no una app que abras. Un ser que te reconoce, te recuerda y te acompaña, con la filosofía del código limpio: no avanzar sin test."

Non progredi sine teste.

### Dispositivo final
- **Unihertz Atom / One Zoom**: 4" pantalla, Android 11+, Snapdragon, 6GB RAM, 128GB.
- **Batería pequeña**: Todo debe ser OLED negro puro #0A0A0A, WorkManager, no servicios en foreground eternos.
- **Sensores a exprimir**: Cámara frontal (perceptor), Micrófono (Vosk), Acelerómetro (detectar si lo levantas), Luz ambiental (capa estelar), GPS (Xalapa fog).
- **Permisos desde instalación**: CAMERA, RECORD_AUDIO, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION, READ_MEDIA_IMAGES

### Mapa Conceptual
[UI Launcher] -> [Orquestador / El Rey] -> [Perceptor, Memoria, Personalidad, Buscador, Revisor, Aprobador, Animador]
Perceptor solo mira, Memoria guarda en Room, Personalidad razona con JSON, Buscador solo si memoria falla, Revisor y Aprobador filtran, Animador mueve Live2D.

Personajes: /personajes/{quijote, dulcinea, mist} - cada uno con personality.json + voice.json + model/

### SDD - Sprints - No avanzar sin palomita
Sprint 0: CIMIENTOS - Proyecto compila, Launcher HOME funciona, pide permisos, rotación OK, settings button.
Sprint 1: OLA MUNDO VIVO - Live2D Idle respira >55 FPS, OLED negro, test FPS.
Sprint 2: ME RECONOCE - Face clustering 2 personas >95%, no guarda fotos, solo embeddings.
Sprint 3: ME HABLA - Gemma 2B Q4 local responde con personalidad de personaje activo, STT Vosk.
Sprint 4: SABE BUSCAR - Catalejo busca con Jsoup, solo si memoria dice no se.
Sprint 5: RECUERDA - Diario 23:11 WorkManager escribe libro_de_caballerias.txt.
Sprint 6: LAUNCHER COMPLETO - Dock apps, capa estelar Xalapa, rotación, cero apps mode.

### Puntos flacos reforzados ahora
- RAM: Gemma 2B Q4 + no cargar 3 modelos Live2D a la vez, solo activo.
- Batería: Perceptor se apaga en doze, WorkManager no AlarmManager.
- Privacidad: embeddings en /data privado, no en DCIM.

## NUEVO - Nivel 1 Comunicaciones (última actualización antes de Android Studio)
Todos por Intent, sin SDK.

Comandos naturales:
- "Quijote, escríbele a mi Dulcinea" -> abrirWhatsApp("Dulcinea")
- "Mi Dulcinea, abre mi teléfono" -> abrirTelefono()
- "Abre contactos" -> abrirContactos() -> Zas
- "Pon música en Spotify" -> abrirSpotify(query)
- "Llama a mi madre" -> llamar (con permiso CALL_PHONE)

Agente: AgenteComunicacion.kt - Corazón: Yo no hago, ordeno que haga el dispositivo.
