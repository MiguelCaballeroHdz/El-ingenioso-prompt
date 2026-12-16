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
import androidx.room.Room
import com.xalapa.gateboxlauncher.core.CrashTracker
import com.xalapa.gateboxlauncher.core.PermissionManager
import com.xalapa.gateboxlauncher.core.RotacionManager
import com.xalapa.gateboxlauncher.core.SettingsStore
import com.xalapa.gateboxlauncher.data.memoria.DB
import com.xalapa.gateboxlauncher.domain.agent.AprobadorPendiente
import com.xalapa.gateboxlauncher.domain.agent.BuscadorPendiente
import com.xalapa.gateboxlauncher.domain.agent.MemoriaPendiente
import com.xalapa.gateboxlauncher.domain.agent.Orquestador
import com.xalapa.gateboxlauncher.domain.agent.PerceptorPendiente
import com.xalapa.gateboxlauncher.domain.agent.PersonalidadPendiente
import com.xalapa.gateboxlauncher.domain.agent.RevisorPendiente
import com.xalapa.gateboxlauncher.domain.avatar.AnimadorAvatar
import com.xalapa.gateboxlauncher.ui.LauncherScreen
import com.xalapa.gateboxlauncher.ui.SettingsScreen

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

    private val lanzadorPermisos =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
            permisosConcedidos = permissionManager.permisosConcedidos()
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
            // Sprint 1: el Animador ya es real (5 gestos). Los otros 6 agentes
            // siguen siendo placeholders y orquestar() nunca se llama todavía.
            val animador = remember { AnimadorAvatar() }
            val orquestador = remember {
                Orquestador(
                    PerceptorPendiente, MemoriaPendiente, PersonalidadPendiente,
                    BuscadorPendiente, RevisorPendiente, AprobadorPendiente, animador
                )
            }
            // Referencia explícita: en Sprint 0 solo se cablea, no se usa todavía.
            @Suppress("UNUSED_VARIABLE")
            val cableadoSprint0 = db to orquestador

            if (pantalla == "ajustes") {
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
                    onAvatarClick = { animador.siguienteGesto() },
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
