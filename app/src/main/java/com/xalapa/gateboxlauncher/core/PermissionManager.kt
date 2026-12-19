package com.xalapa.gateboxlauncher.core

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Sprint 0.1 — Permisos.
 * Pide los 5 permisos runtime SOLO si no están concedidos, y solo una vez por llamada.
 * Nunca se llama en loop: si el usuario deniega, no se vuelve a pedir solo; la UI
 * muestra el estado real y guía a ajustes del sistema (ver LauncherScreen / SettingsScreen).
 * El resultado lo procesa MainActivity con el lanzador de ActivityResultContracts.
 */
class PermissionManager(private val activity: Activity) {

    companion object {
        /**
         * Los 5 permisos runtime del launcher.
         * READ_MEDIA_IMAGES solo existe en Android 13+; en Android 11/12 (One Zoom)
         * la lectura de imágenes es READ_EXTERNAL_STORAGE.
         */
        fun permisosNecesarios(): List<String> {
            val base = mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (Build.VERSION.SDK_INT >= 33) {
                base += Manifest.permission.READ_MEDIA_IMAGES
            } else {
                base += Manifest.permission.READ_EXTERNAL_STORAGE
            }
            return base
        }
    }

    fun permisosFaltantes(): List<String> = permisosNecesarios().filter {
        ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
    }

    fun permisosConcedidos(): Int = permisosNecesarios().count {
        ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
    }

    fun totalPermisos(): Int = permisosNecesarios().size

    /** True si el permiso está denegado y el sistema ya no volverá a preguntar (ir a ajustes). */
    fun esDenegadoPermanente(permiso: String): Boolean {
        return ContextCompat.checkSelfPermission(activity, permiso) != PackageManager.PERMISSION_GRANTED &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso)
    }

    /**
     * Lanza la petición solo por los que faltan. Si no falta ninguno, no hace nada.
     * El lanzador de RequestMultiplePermissions lleva un solo tipo, el
     * arreglo de permisos; el mapa de resultados llega por el callback
     * de MainActivity. (Quinto fallo de primer build, 2026-12-13: la
     * declaración con dos tipos era de una API anterior y no compilaba.)
     */
    fun solicitarSiFaltan(lanzador: ActivityResultLauncher<Array<String>>) {
        val faltantes = permisosFaltantes()
        if (faltantes.isNotEmpty()) {
            lanzador.launch(faltantes.toTypedArray())
        }
    }
}
