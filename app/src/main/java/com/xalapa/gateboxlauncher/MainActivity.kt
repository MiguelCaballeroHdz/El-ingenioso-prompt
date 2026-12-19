package com.xalapa.gateboxlauncher

import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.xalapa.gateboxlauncher.core.CrashTracker
import com.xalapa.gateboxlauncher.core.PermissionManager
import com.xalapa.gateboxlauncher.core.RotacionManager
import com.xalapa.gateboxlauncher.core.SettingsStore
import com.xalapa.gateboxlauncher.data.memoria.DB
import com.xalapa.gateboxlauncher.domain.agent.AprobadorPendiente
import com.xalapa.gateboxlauncher.domain.agent.BuscadorPendiente
import com.xalapa.gateboxlauncher.domain.agent.MemoriaPendiente
import com.xalapa.gateboxlauncher.data.identidad.AlmacenBiometrico
import com.xalapa.gateboxlauncher.data.identidad.CapturadorVoz
import com.xalapa.gateboxlauncher.data.identidad.DetectorCaraMlKit
import com.xalapa.gateboxlauncher.data.identidad.ExtractorCaraOnnx
import com.xalapa.gateboxlauncher.data.identidad.ExtractorVozOnnx
import com.xalapa.gateboxlauncher.data.conversacion.EstadoModelosLocales
import com.xalapa.gateboxlauncher.data.conversacion.MotorQwenLlama
import com.xalapa.gateboxlauncher.data.conversacion.TranscriptorVosk
import com.xalapa.gateboxlauncher.domain.agent.Estado
import com.xalapa.gateboxlauncher.domain.agent.Orquestador
import com.xalapa.gateboxlauncher.domain.conversacion.Conversador
import com.xalapa.gateboxlauncher.domain.conversacion.EntradaUsuario
import com.xalapa.gateboxlauncher.domain.conversacion.OrigenEntrada
import com.xalapa.gateboxlauncher.domain.agent.PersonalidadPendiente
import com.xalapa.gateboxlauncher.domain.identidad.Embedding
import com.xalapa.gateboxlauncher.domain.identidad.ModoAcceso
import com.xalapa.gateboxlauncher.domain.identidad.PerceptorIdentidad
import com.xalapa.gateboxlauncher.domain.identidad.PoliticaIdentidad
import com.xalapa.gateboxlauncher.domain.identidad.RecolectorRegistro
import com.xalapa.gateboxlauncher.domain.identidad.ResultadoRegistro
import com.xalapa.gateboxlauncher.domain.agent.RevisorPendiente
import com.xalapa.gateboxlauncher.domain.avatar.AnimadorAvatar
import com.xalapa.gateboxlauncher.ui.IdentidadScreen
import com.xalapa.gateboxlauncher.ui.LauncherScreen
import com.xalapa.gateboxlauncher.ui.SettingsScreen
import com.xalapa.gateboxlauncher.ui.textoMotivo
import kotlinx.coroutines.launch

/**
 * Sprint 0 — MainActivity.
 * - 0.2: instala el contador de crashes ANTES que nada.
 * - 0.1: pide los permisos que faltan una sola vez (sin loop) y guarda el estado real.
 * - 0.3: navegación simple por estado entre launcher y ajustes.
 * - 0.4: avisa a RotacionManager cuando gira la pantalla.
 * - 0.7: crea el Orquestador y abre la base Room una sola vez. No se arranca ningún
 *   agente en Sprint 0: los agentes son placeholders explícitos (AgentesPendientes.kt)
 *   y orquestar() nunca se llama.
 * - 1: el Animador ya es real (AnimadorAvatar, 5 gestos del V2 §5) y se muestra
 *   en LauncherScreen; los otros 6 agentes siguen siendo placeholders.
 * - 2: el Perceptor ya es real (PerceptorIdentidad): registro cara+voz con
 *   consentimiento, modo invitado por defecto y nunca fallar abierto.
 *   Integración 2026-12-11: SFace + WeSpeaker en ONNX Runtime (pesos
 *   descargados con hash antes del build, no van en git). Sin pesos en
 *   la app, el reconocimiento no se simula: invitado y la pantalla dice
 *   por qué. Umbrales provisionales hasta calibrar en el POCO.
 * - 3: conversación local: entrada de texto siempre disponible y voz a
 *   texto con Vosk en español (en el teléfono, solo al tocar Hablar).
 *   Escribir/hablar NO concede identidad. El motor Qwen aún no corre
 *   (runtime por decidir): la respuesta lo dice sin simular. El
 *   contexto del Maestro no se pide como invitado y todavía no hay
 *   memoria que guardar (Sprint 5).
 */
class MainActivity : ComponentActivity() {

    private lateinit var permissionManager: PermissionManager
    private lateinit var rotacionManager: RotacionManager
    private lateinit var settingsStore: SettingsStore
    private lateinit var crashTracker: CrashTracker

    private var permisosConcedidos by mutableStateOf(0)
    private var permanentes by mutableStateOf<List<String>>(emptyList())
    private var horizontal by mutableStateOf(false)
    private var modoSeguro by mutableStateOf(false)

    // Sprint 2: estado de identidad. Empieza SIEMPRE invitado.
    private lateinit var almacenBiometrico: AlmacenBiometrico
    private lateinit var perceptor: PerceptorIdentidad
    private lateinit var detectorCara: DetectorCaraMlKit
    private lateinit var extractorCara: ExtractorCaraOnnx
    private lateinit var extractorVoz: ExtractorVozOnnx
    private lateinit var capturadorVoz: CapturadorVoz
    private val recolector = RecolectorRegistro()
    private var modoIdentidad by mutableStateOf(ModoAcceso.INVITADO)
    private var hayRegistro by mutableStateOf(false)
    private var mensajeIdentidad by mutableStateOf("")
    private var consentimiento by mutableStateOf(false)
    private var mayoriaEdad by mutableStateOf(false)
    private var muestrasCara by mutableStateOf(0)
    private var muestrasVoz by mutableStateOf(0)
    private var accionFoto = AccionFoto.NINGUNA

    // Sprint 3: conversación local.
    private lateinit var transcriptorVosk: TranscriptorVosk
    private var textoEntrada by mutableStateOf("")
    private var respuestaCompanero by mutableStateOf("")
    private var escuchandoVoz by mutableStateOf(false)
    private var estadoModelosTexto by mutableStateOf("")
    private var motorQwen: MotorQwenLlama? = null
    private var caraParaReconocer: Embedding? = null

    private enum class AccionFoto { NINGUNA, REGISTRAR, RECONOCER, MEDIR }

    private val lanzadorFoto =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
            val accion = accionFoto
            accionFoto = AccionFoto.NINGUNA
            if (foto == null) {
                mensajeIdentidad = "No se tomó la foto. Sigues como invitado."
                return@registerForActivityResult
            }
            lifecycleScope.launch { procesarFoto(foto, accion) }
        }

    private val lanzadorPermisos =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
            permisosConcedidos = permissionManager.permisosConcedidos()

        // Sprint 2: identidad. Solo se lee si hay registro; nadie queda
        // reconocido al abrir la app (sesión nueva = invitado).
        almacenBiometrico = AlmacenBiometrico(applicationContext)
        perceptor = PerceptorIdentidad(almacenBiometrico)
        detectorCara = DetectorCaraMlKit()
        extractorCara = ExtractorCaraOnnx(applicationContext)
        extractorVoz = ExtractorVozOnnx(applicationContext)
        capturadorVoz = CapturadorVoz(applicationContext)
        hayRegistro = perceptor.hayRegistro()
            permanentes = PermissionManager.permisosNecesarios().filter { permiso ->
                resultado[permiso] == false &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(this, permiso)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 0.2: contador de crashes antes que nada (si la app muere al arrancar, queda registrado).
        val defecto = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { hilo, error ->
            try {
                CrashTracker(applicationContext).registrarCrash()
            } catch (_: Exception) {
                // Si ni el registro funciona, no hay nada más que hacer.
            }
            defecto?.uncaughtException(hilo, error)
        }
        super.onCreate(savedInstanceState)

        permissionManager = PermissionManager(this)
        rotacionManager = RotacionManager(this)
        settingsStore = SettingsStore(applicationContext)
        crashTracker = CrashTracker(applicationContext)
        horizontal = rotacionManager.horizontal
        modoSeguro = crashTracker.hayRiesgo()
        permisosConcedidos = permissionManager.permisosConcedidos()

        // Sprint 2: identidad. Solo se lee si hay registro; nadie queda
        // reconocido al abrir la app (sesión nueva = invitado).
        almacenBiometrico = AlmacenBiometrico(applicationContext)
        perceptor = PerceptorIdentidad(almacenBiometrico)
        detectorCara = DetectorCaraMlKit()
        extractorCara = ExtractorCaraOnnx(applicationContext)
        extractorVoz = ExtractorVozOnnx(applicationContext)
        capturadorVoz = CapturadorVoz(applicationContext)
        hayRegistro = perceptor.hayRegistro()
        transcriptorVosk = TranscriptorVosk(applicationContext)
        // Sprint 3 cierre: motor Qwen con llama.cpp oficial. Carga
        // perezosa: el modelo de 639 MB solo entra a memoria en la
        // primera respuesta, no al abrir el launcher.
        motorQwen = MotorQwenLlama(applicationContext)
        estadoModelosTexto = textoEstadoModelos()

        // 0.1: solo los que faltan, una sola vez. Si el usuario deniega, no se insiste:
        // la UI muestra el estado y guía a ajustes del sistema.
        permissionManager.solicitarSiFaltan(lanzadorPermisos)

        setContent {
            val modoDiscreto by settingsStore.modoDiscreto.collectAsState(initial = false)
            val modoCeroApps by settingsStore.modoCeroApps.collectAsState(initial = true)
            var pantalla by remember { mutableStateOf("launcher") }

            // 0.7: cableado mínimo. Se crean una vez y quedan listos; Sprint 1+ los usa.
            // Room no toca el disco hasta el primer uso del DAO; Orquestador no se ejecuta.
            val db = remember { Room.databaseBuilder(applicationContext, DB::class.java, "quijote.db").build() }
            // Sprint 1: el Animador ya es real (5 gestos). Sprint 2: el
            // Perceptor también (identidad cara+voz). Los otros 5 agentes
            // siguen siendo placeholders y orquestar() nunca se llama todavía.
            val animador = remember { AnimadorAvatar() }
            val orquestador = remember {
                Orquestador(
                    perceptor, MemoriaPendiente, PersonalidadPendiente,
                    BuscadorPendiente, RevisorPendiente, AprobadorPendiente, animador,
                    sesion = perceptor.sesion
                )
            }
            // Referencia explícita: en Sprint 0 solo se cablea, no se usa todavía.
            @Suppress("UNUSED_VARIABLE")
            val cableadoSprint0 = db to orquestador
            // Sprint 3: conversador con la sesión de identidad real y
            // motor Qwen/llama.cpp. Sin archivo en el teléfono responde
            // honesto, no simula.
            // Sin proveedor de contexto todavía (Maestro es Sprint 5) y
            // como invitado ni se pediría.
            val conversador = remember {
                Conversador(
                    motor = motorQwen ?: MotorQwenLlama(applicationContext),
                    sesion = perceptor.sesion
                )
            }

            if (pantalla == "identidad") {
                IdentidadScreen(
                    modo = modoIdentidad,
                    hayRegistro = hayRegistro,
                    mensaje = mensajeIdentidad,
                    consentimiento = consentimiento,
                    mayoriaEdad = mayoriaEdad,
                    muestrasCara = muestrasCara,
                    muestrasVoz = muestrasVoz,
                    muestrasNecesarias = PoliticaIdentidad.MUESTRAS_MINIMAS,
                    puedeGuardarRegistro = recolector.listo() && consentimiento && mayoriaEdad,
                    onConsentimiento = { consentimiento = it },
                    onMayoriaEdad = { mayoriaEdad = it },
                    onRegistrarCara = { pedirFoto(AccionFoto.REGISTRAR) },
                    onRegistrarVoz = { registrarVoz() },
                    onGuardarRegistro = { guardarRegistro() },
                    onReconocerme = { pedirFoto(AccionFoto.RECONOCER) },
                    onMedir = { pedirFoto(AccionFoto.MEDIR) },
                    onCerrarSesion = {
                        perceptor.cerrarSesion()
                        modoIdentidad = ModoAcceso.INVITADO
                        mensajeIdentidad = "Sesión cerrada. Modo invitado."
                    },
                    onBorrarDatos = { borrarDatosBiometricos() },
                    onVolver = { pantalla = "launcher" }
                )
            } else if (pantalla == "ajustes") {
                SettingsScreen(
                    store = settingsStore,
                    modoDiscreto = modoDiscreto,
                    modoCeroApps = modoCeroApps,
                    permisosConcedidos = permisosConcedidos,
                    permisosTotales = permissionManager.totalPermisos(),
                    versionNombre = versionNombre(),
                    onVolver = { pantalla = "launcher" },
                    onAbrirAjustesSistema = { abrirAjustesSistema() }
                )
            } else {
                LauncherScreen(
                    modoDiscreto = modoDiscreto,
                    modoCeroApps = modoCeroApps,
                    horizontal = horizontal,
                    permisosConcedidos = permisosConcedidos,
                    permisosTotales = permissionManager.totalPermisos(),
                    permisosPermanentes = permanentes,
                    modoSeguro = modoSeguro,
                    // Sprint 1: gesto y personaje vivos del Animador real.
                    estadoAvatar = animador.estado.value,
                    personaje = animador.personaje.value,
                    identidadTexto = if (modoIdentidad == ModoAcceso.DUENO) {
                        "Identidad: dueño"
                    } else {
                        "Identidad: invitado"
                    },
                    respuestaCompanero = respuestaCompanero,
                    estadoModelosTexto = estadoModelosTexto,
                    textoEntrada = textoEntrada,
                    escuchando = escuchandoVoz,
                    onTextoEntrada = { textoEntrada = it },
                    onEnviarTexto = {
                        val texto = textoEntrada
                        textoEntrada = ""
                        responderConversacion(conversador, animador, texto, OrigenEntrada.TEXTO)
                    },
                    onHablar = { alternarEscuchaVoz(conversador, animador) },
                    onAvatarClick = { animador.siguienteGesto() },
                    onAvatarLongClick = { animador.siguientePersonaje() },
                    onIdentidad = { pantalla = "identidad" },
                    onAjustes = { pantalla = "ajustes" },
                    onSalir = { salirAlLauncherSistema() },
                    onAbrirAjustesSistema = { abrirAjustesSistema() },
                    onReintentarSeguro = {
                        crashTracker.limpiar()
                        modoSeguro = false
                        recreate()
                    }
                )
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        rotacionManager.onConfigChanged(newConfig)
        horizontal = rotacionManager.horizontal
    }


    // === Sprint 2: identidad cara+voz ===

    private fun pedirFoto(accion: AccionFoto) {
        accionFoto = accion
        // TakePicturePreview: foto en memoria, nunca se guarda en disco.
        // Limitación honesta: es la miniatura de la cámara del sistema;
        // la captura frontal guiada llega con el modelo de embeddings.
        lanzadorFoto.launch(null)
    }

    private suspend fun procesarFoto(foto: android.graphics.Bitmap, accion: AccionFoto) {
        val analisis = detectorCara.analizar(foto)
        if (!analisis.veredicto.apta || analisis.puntos == null) {
            mensajeIdentidad = analisis.veredicto.motivos.joinToString(" ")
                .ifBlank { "No se vio bien el rostro. Sigues como invitado." }
            if (accion == AccionFoto.RECONOCER) reconocerCon(null, null)
            return
        }
        if (!extractorCara.disponible()) {
            mensajeIdentidad = extractorCara.motivoNoDisponible()
            if (accion == AccionFoto.RECONOCER) reconocerCon(null, null)
            return
        }
        val embedding = extractorCara.extraer(foto, analisis.puntos)
        when (accion) {
            AccionFoto.REGISTRAR -> {
                if (embedding != null && recolector.agregarCara(embedding)) {
                    muestrasCara = recolector.muestrasCara
                    mensajeIdentidad = "Muestra de cara guardada en memoria " +
                        "($muestrasCara/${PoliticaIdentidad.MUESTRAS_MINIMAS})."
                } else {
                    mensajeIdentidad = "Esa muestra de cara no sirvió; inténtalo de nuevo."
                }
            }
            AccionFoto.RECONOCER, AccionFoto.MEDIR -> {
                caraParaReconocer = embedding
                mensajeIdentidad = "Cara lista. Ahora habla durante 5 segundos."
                reconocerConVoz(medir = accion == AccionFoto.MEDIR)
            }
            AccionFoto.NINGUNA -> Unit
        }
    }

    private fun registrarVoz() {
        lifecycleScope.launch {
            val captura = capturarVozOAvisar() ?: return@launch
            if (!extractorVoz.disponible()) {
                mensajeIdentidad = extractorVoz.motivoNoDisponible()
                return@launch
            }
            val embedding = extractorVoz.extraer(captura.pcm, captura.frecuenciaHz)
            if (embedding != null && recolector.agregarVoz(embedding)) {
                muestrasVoz = recolector.muestrasVoz
                mensajeIdentidad = "Muestra de voz guardada en memoria " +
                    "($muestrasVoz/${PoliticaIdentidad.MUESTRAS_MINIMAS})."
            } else {
                mensajeIdentidad = "Esa muestra de voz no sirvió; inténtalo de nuevo."
            }
        }
    }

    private suspend fun reconocerConVoz(medir: Boolean = false) {
        val captura = capturarVozOAvisar()
        val embeddingVoz = if (captura != null && extractorVoz.disponible()) {
            extractorVoz.extraer(captura.pcm, captura.frecuenciaHz)
        } else {
            if (captura != null) mensajeIdentidad = extractorVoz.motivoNoDisponible()
            null
        }
        if (medir) {
            // Calibración: solo puntajes, la sesión no se toca.
            val resultado = perceptor.medir(caraParaReconocer, embeddingVoz)
            mensajeIdentidad = "Medición (no abre sesión): " + textoPuntajes(resultado)
        } else {
            reconocerCon(caraParaReconocer, embeddingVoz)
        }
        caraParaReconocer = null
    }

    private suspend fun capturarVozOAvisar(): CapturadorVoz.Captura? {
        mensajeIdentidad = "Escuchando… habla durante 5 segundos."
        val captura = capturadorVoz.capturar(segundos = CapturadorVoz.SEGUNDOS_CAPTURA)
        if (captura == null) {
            mensajeIdentidad = "No pude grabar: revisa el permiso de micrófono. Modo invitado."
            return null
        }
        if (!captura.calidad.veredicto.apta) {
            mensajeIdentidad = captura.calidad.veredicto.motivos.joinToString(" ")
            return null
        }
        return captura
    }

    private fun reconocerCon(cara: Embedding?, voz: Embedding?) {
        val resultado = perceptor.reconocer(cara, voz)
        modoIdentidad = resultado.modo
        mensajeIdentidad = textoMotivo(resultado.motivo) + " " + textoPuntajes(resultado)
    }

    /** Puntajes y umbrales provisionales, para calibrar en el POCO. */
    private fun textoPuntajes(
        resultado: com.xalapa.gateboxlauncher.domain.identidad.ResultadoReconocimiento
    ): String {
        fun fmt(valor: Float) = String.format(java.util.Locale.US, "%.3f", valor)
        return "Puntajes: cara " + fmt(resultado.similitudCara) +
            " (umbral " + fmt(PoliticaIdentidad.UMBRAL_CARA) + "), voz " +
            fmt(resultado.similitudVoz) +
            " (umbral " + fmt(PoliticaIdentidad.UMBRAL_VOZ) + ")."
    }

    private fun guardarRegistro() {
        when (val resultado = recolector.construir(
            consentimientoExpreso = consentimiento,
            declaraMayoriaEdad = mayoriaEdad,
            ahoraMs = System.currentTimeMillis()
        )) {
            is ResultadoRegistro.Exito -> {
                if (almacenBiometrico.guardar(resultado.registro)) {
                    hayRegistro = true
                    recolector.limpiar()
                    muestrasCara = 0
                    muestrasVoz = 0
                    mensajeIdentidad = "Registro guardado cifrado en este teléfono. " +
                        "Ahora usa Reconocerme para entrar como dueño."
                } else {
                    mensajeIdentidad = "No se pudo guardar el registro. No quedó nada guardado."
                }
            }
            is ResultadoRegistro.Error -> mensajeIdentidad = textoMotivo(resultado.motivo)
        }
    }

    private fun borrarDatosBiometricos() {
        val ok = almacenBiometrico.borrar()
        perceptor.cerrarSesion()
        modoIdentidad = ModoAcceso.INVITADO
        hayRegistro = false
        recolector.limpiar()
        muestrasCara = 0
        muestrasVoz = 0
        mensajeIdentidad = if (ok) {
            "Datos biométricos borrados de este teléfono."
        } else {
            "Algo no se pudo borrar; revisa e inténtalo de nuevo."
        }
    }

    override fun onDestroy() {
        // Liberar el modelo Qwen (639 MB mapeados) al morir la activity.
        motorQwen?.cancelar()
        motorQwen?.close()
        motorQwen = null
        // Cerrar también Vosk: sin esto el servicio de escucha y el
        // modelo de voz quedan vivos tras la activity.
        if (::transcriptorVosk.isInitialized) transcriptorVosk.cerrar()
        super.onDestroy()
    }

    // === Sprint 3: conversación local (texto + Vosk + Qwen/llama.cpp) ===

    private fun textoEstadoModelos(): String {
        val vosk = if (transcriptorVosk.modeloEnAssets()) {
            "Voz a texto en español lista (Vosk, en el teléfono)."
        } else {
            "Voz a texto sin modelo todavía; el texto sí funciona."
        }
        return vosk + " " + EstadoModelosLocales.estadoQwen(applicationContext).detalle
    }

    private fun responderConversacion(
        conversador: Conversador,
        animador: AnimadorAvatar,
        texto: String,
        origen: OrigenEntrada
    ) {
        if (texto.isBlank()) {
            respuestaCompanero = "No te leí nada. Escríbeme o dime algo y te respondo."
            return
        }
        animador.cambiar(Estado.PENSANDO)
        lifecycleScope.launch {
            val resultado = conversador.responder(
                EntradaUsuario(texto, origen),
                personaje = animador.personaje.value,
                alParcial = { parcial ->
                    // Streaming: la respuesta nace en pantalla. Ya viene
                    // limpia y revisada desde el Conversador.
                    respuestaCompanero = parcial
                }
            )
            respuestaCompanero = resultado.respuesta
            modoIdentidad = if (resultado.esDueno) ModoAcceso.DUENO else ModoAcceso.INVITADO
            animador.cambiar(Estado.CONTESTANDO)
        }
    }

    private fun alternarEscuchaVoz(conversador: Conversador, animador: AnimadorAvatar) {
        if (escuchandoVoz) {
            transcriptorVosk.detener()
            escuchandoVoz = false
            animador.cambiar(Estado.IDLE)
            return
        }
        escuchandoVoz = true
        animador.cambiar(Estado.ESCUCHANDO)
        val arranco = transcriptorVosk.escuchar(
            alParcial = { parcial -> textoEntrada = parcial },
            alFinal = { texto ->
                escuchandoVoz = false
                if (texto.isBlank()) {
                    respuestaCompanero =
                        "No te entendí. Inténtalo de nuevo o escríbeme por texto."
                    animador.cambiar(Estado.IDLE)
                } else {
                    textoEntrada = ""
                    responderConversacion(conversador, animador, texto, OrigenEntrada.VOZ)
                }
            },
            alError = { motivo ->
                escuchandoVoz = false
                respuestaCompanero = motivo
                animador.cambiar(Estado.IDLE)
            }
        )
        if (!arranco) {
            escuchandoVoz = false
            animador.cambiar(Estado.IDLE)
        }
    }

    private fun versionNombre(): String {
        return try {
            if (Build.VERSION.SDK_INT >= 33) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0)).versionName
                    ?: "0.2.0-launcher"
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0).versionName ?: "0.2.0-launcher"
            }
        } catch (e: Exception) {
            "0.2.0-launcher"
        }
    }

    private fun abrirAjustesSistema() {
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /**
     * 0.2 — Salida del launcher. Quita a esta app como HOME por defecto y abre el
     * selector de inicio del sistema. Si somos el único HOME instalado, el sistema
     * vuelve a nosotros: en ese caso la salida real es "Abrir ajustes de inicio"
     * (modo seguro) para elegir otro launcher.
     */
    private fun salirAlLauncherSistema() {
        try {
            packageManager.clearPackagePreferredActivities(packageName)
        } catch (_: Exception) {
            // Si no se puede limpiar la preferencia, igual se intenta el intent HOME.
        }
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
