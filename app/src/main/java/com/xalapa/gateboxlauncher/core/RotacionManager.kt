package com.xalapa.gateboxlauncher.core

import android.content.Context
import android.content.res.Configuration

/**
 * Sprint 0.4 — Rotación real (mínima).
 * La actividad declara configChanges="orientation|screenSize|keyboardHidden", así que Android
 * NO la recrea al girar: MainActivity.onConfigurationChanged avisa aquí y la UI se adapta
 * (retrato = columna, horizontal = fila). Antes era un stub vacío que nadie llamaba.
 * El Live2D que se re-centra es Sprint 1; aquí solo se adapta el layout.
 */
class RotacionManager(context: Context) {

    var horizontal: Boolean = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        private set

    fun onConfigChanged(nueva: Configuration) {
        horizontal = nueva.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    fun esHorizontal(config: Configuration): Boolean =
        config.orientation == Configuration.ORIENTATION_LANDSCAPE
}
