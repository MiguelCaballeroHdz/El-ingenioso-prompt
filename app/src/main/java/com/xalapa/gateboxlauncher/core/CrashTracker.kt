package com.xalapa.gateboxlauncher.core

import android.content.Context

/**
 * Sprint 0.2 — Contador de crashes para el Safe Launcher (simple).
 * Guarda en SharedPreferences las marcas de tiempo de cada crash no controlado.
 * MainActivity instala un UncaughtExceptionHandler que llama a registrarCrash()
 * antes de dejar que el sistema cierre la app.
 *
 * Regla: 3 crashes en 60 segundos = modo seguro (hayRiesgo() = true). La app NO
 * desactiva sola el componente HOME (eso escondería la app del teléfono); en modo
 * seguro muestra un aviso con dos salidas: abrir los ajustes de inicio del sistema
 * o reintentar (limpia el contador).
 *
 * Límites honestos: solo cuenta crashes Kotlin que llegan al handler. No cuenta
 * crashes nativos, ANR ni cierres forzados por el sistema. El conteo es una red
 * de seguridad, no una garantía.
 */
class CrashTracker(context: Context) {

    private val prefs = context.getSharedPreferences("seguridad", Context.MODE_PRIVATE)

    companion object {
        private const val CLAVE_CRASHES = "crashes"
        private const val VENTANA_MS = 60_000L
        private const val LIMITE_CRASHES = 3
    }

    /** Registra un crash ahora. commit() síncrono: el proceso muere enseguida. */
    fun registrarCrash() {
        val ahora = System.currentTimeMillis()
        val recientes = crashesRecientes(ahora).toMutableSet()
        recientes.add(ahora)
        prefs.edit()
            .putStringSet(CLAVE_CRASHES, recientes.map { it.toString() }.toSet())
            .commit()
    }

    /** Cuántos crashes hay dentro de la ventana de 60 s (poda los viejos). */
    fun crashesRecientes(ahora: Long = System.currentTimeMillis()): List<Long> {
        val guardados = prefs.getStringSet(CLAVE_CRASHES, emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.filter { ahora - it < VENTANA_MS }
            ?: emptyList()
        // Poda en segundo plano conceptual: se guarda la lista podada en la próxima escritura.
        return guardados
    }

    fun hayRiesgo(): Boolean = crashesRecientes().size >= LIMITE_CRASHES

    fun limpiar() {
        prefs.edit().remove(CLAVE_CRASHES).commit()
    }
}
