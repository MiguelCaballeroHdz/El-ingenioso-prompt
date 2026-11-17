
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


## V4 PULIDO - ANTES DE DARLE - Con Qwen 0.6B 484MB

Modelo elegido: qwen3-0.6b-q4_k_m.gguf (484MB) - El usuario lo tiene. 
Por qué sirve:
- RAM: 484MB modelo + 300MB KV cache = ~800MB total vs 2.2GB Gemma. Nos deja 2GB libres en One Zoom 4GB.
- Velocidad: En Snapdragon 675 (Adreno 612) inferencia ~ 18 tok/s vs 5 tok/s de Gemma. Responde en <1s.
- Español: Qwen3 está entrenado en ES, maneja bien "vos" cervantino y "wey" xalapeño.
- Contras: Menos poesía profunda, hay que darle 100 frases ejemplo en prompt para que no se vaya.

Fallas pulidas ahora:

1. Anti Burn-in OLED: Live2D shift 3px cada 60s + auto-brightness 60% tras 5min idle + Modo Siesta (solo farol).
2. Safe Launcher: Si crashea 3 veces en 1min -> desactiva HOME y vuelve a Moto Launcher. Vol + Power 5s = kill.
3. Sensores:
   - Proximidad: si <2cm + oscuridad -> bloquea toques, modo bolsillo.
   - Luz: <10 lux -> modo noche, Dulcinea manda a dormir.
   - Giroscopio: detecta base (quieto horizontal) vs mano (vertical) -> cambia pose.
   - Acelerómetro: shake -> Mist "me mareas".
4. Cámara trasera: Solo on-demand "Mira lo que veo", no siempre prendida.
5. Batería: WorkManager, no foreground eterno. Perceptor se apaga en Doze.

Instrucción para instalar modelo: Pon qwen3-0.6b-q4_k_m.gguf en /sdcard/Download y la app al iniciar lo mueve a files/.

Agentes actualizados: AgentePersonalidad ahora usa prompt con frases coléricas + personalidad + contexto Room.
