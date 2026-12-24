package com.xalapa.gateboxlauncher.data.conversacion

import android.content.Context
import com.xalapa.gateboxlauncher.domain.conversacion.ControlEscuchaVoz
import com.xalapa.gateboxlauncher.domain.conversacion.ParserVosk
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService
import java.io.IOException

/**
 * Sprint 3 — Voz a texto local con Vosk (español, en el dispositivo).
 *
 * - Modelo: vosk-model-small-es-0.42 (39 MB, Apache 2.0), fuera de git:
 *   lo baja scripts/descargar-modelos.* con SHA-256 fijado a
 *   assets/modelos/vosk-model-small-es-0.42 (+ archivo uuid que
 *   StorageService exige para desempaquetar).
 * - Solo escucha cuando el usuario toca el botón (sesión despierta,
 *   V2 §8/§15): nada ambiental. El audio no se guarda; solo sale texto.
 * - Sin modelo en la app no se simula transcripción: [disponible] es
 *   false y la UI lo dice; la entrada de texto sigue siempre disponible.
 * - Transcribir NO concede identidad: el texto entra a la conversación
 *   como invitado o dueño según la sesión cara+voz ya vigente.
 */
class TranscriptorVosk(context: Context) {
    private val appContext = context.applicationContext
    private var modelo: Model? = null
    private var servicio: SpeechService? = null
    private var reconocedor: Recognizer? = null
    private var cargando = false
    // Una sola entrega por escucha: el primer final con texto detiene el
    // servicio y ningún timeout/final tardío sobrescribe la respuesta.
    private val control = ControlEscuchaVoz()

    fun modeloEnAssets(): Boolean = try {
        appContext.assets.list(RUTA_ASSETS)?.isNotEmpty() == true
    } catch (e: Exception) {
        false
    }

    fun motivoNoDisponible(): String =
        "Falta el modelo de voz en español (Vosk). Bájalo con " +
            "scripts/descargar-modelos en tu PC antes de compilar; " +
            "mientras, escríbeme por texto."

    /**
     * Escucha una frase. [alParcial] recibe texto en curso, [alFinal] el
     * texto cerrado (puede ser "" si no se entendió) y [alError] el
     * motivo en palabras. Devuelve false si ni siquiera pudo arrancar.
     */
    fun escuchar(
        alParcial: (String) -> Unit,
        alFinal: (String) -> Unit,
        alError: (String) -> Unit
    ): Boolean {
        control.reiniciar()
        if (!modeloEnAssets()) {
            alError(motivoNoDisponible())
            return false
        }
        val listo = modelo
        if (listo != null) {
            arrancar(listo, alParcial, alFinal, alError)
            return true
        }
        if (cargando) {
            alError("El modelo de voz se está cargando; inténtalo en unos segundos.")
            return false
        }
        cargando = true
        StorageService.unpack(
            appContext,
            RUTA_ASSETS,
            "vosk",
            { cargado: Model ->
                cargando = false
                modelo = cargado
                arrancar(cargado, alParcial, alFinal, alError)
            },
            { error: IOException ->
                cargando = false
                alError("No pude cargar el modelo de voz: ${error.message ?: "error desconocido"}. Escríbeme por texto.")
            }
        )
        return true
    }

    private fun arrancar(
        modelo: Model,
        alParcial: (String) -> Unit,
        alFinal: (String) -> Unit,
        alError: (String) -> Unit
    ) {
        detener()
        try {
            val rec = Recognizer(modelo, FRECUENCIA_HZ)
            reconocedor = rec
            val srv = SpeechService(rec, FRECUENCIA_HZ)
            servicio = srv
            val ok = srv.startListening(object : RecognitionListener {
                override fun onPartialResult(hypothesis: String) {
                    if (control.entregado) return
                    val parcial = ParserVosk.textoParcial(hypothesis)
                    if (parcial.isNotBlank()) alParcial(parcial)
                }

                override fun onResult(hypothesis: String) {
                    // Frase cerrada: detener la escucha de inmediato para
                    // que el timeout de 30 s no pise la respuesta.
                    val entrega = control.alResultado(ParserVosk.textoFinal(hypothesis))
                    if (entrega != null) {
                        detener()
                        alFinal(entrega)
                    }
                }

                override fun onFinalResult(hypothesis: String) {
                    val entrega = control.alFinal(ParserVosk.textoFinal(hypothesis))
                    detener()
                    if (entrega != null) alFinal(entrega)
                }

                override fun onError(exception: Exception) {
                    val reportar = control.alError()
                    detener()
                    if (reportar) {
                        alError("La voz a texto falló: ${exception.message ?: "error desconocido"}. Escríbeme por texto.")
                    }
                }

                override fun onTimeout() {
                    val entrega = control.alTimeout()
                    detener()
                    if (entrega != null) alFinal(entrega)
                }
            }, TIEMPO_LIMITE_MS)
            if (!ok) {
                detener()
                alError("No pude abrir el micrófono. Revisa el permiso o escríbeme por texto.")
            }
        } catch (e: Exception) {
            detener()
            alError("No pude arrancar la voz a texto: ${e.message ?: "error desconocido"}. Escríbeme por texto.")
        }
    }

    /** Para la escucha en curso sin cerrar el modelo cargado. */
    fun detener() {
        try { servicio?.stop() } catch (e: Exception) { /* ya parado */ }
        try { servicio?.shutdown() } catch (e: Exception) { /* ya parado */ }
        servicio = null
        try { reconocedor?.close() } catch (e: Exception) { /* ya cerrado */ }
        reconocedor = null
    }

    fun cerrar() {
        detener()
        try { modelo?.close() } catch (e: Exception) { /* ya cerrado */ }
        modelo = null
    }

    companion object {
        const val RUTA_ASSETS = "modelos/vosk-model-small-es-0.42"
        const val FRECUENCIA_HZ = 16000f
        const val TIEMPO_LIMITE_MS = 30000
    }
}
