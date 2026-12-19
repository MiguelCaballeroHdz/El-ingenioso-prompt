package com.xalapa.gateboxlauncher.data.conversacion

import android.content.Context
import com.xalapa.gateboxlauncher.domain.conversacion.EstadoMotorLenguaje
import com.xalapa.gateboxlauncher.domain.conversacion.MotorLenguaje
import com.xalapa.gateboxlauncher.domain.conversacion.MotorNoDisponibleException
import java.io.Closeable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Sprint 3 (cierre) — Motor Qwen3-0.6B con llama.cpp oficial vía JNI.
 *
 * Miguel eligió la opción 1 el 2026-12-11: llama.cpp oficial
 * (ggml-org, MIT, tag b13209 fijado) integrado por nosotros, sin
 * librería comunitaria. El fuente nativo no va en git: se baja con
 * scripts/descargar-llama-cpp.* verificando SHA-256, igual que los
 * pesos. Guía completa en MOTOR-LLAMA-CPP.md.
 *
 * El GGUF (639 MB) tampoco va en el APK ni en git: vive copiado en el
 * teléfono (ver EstadoModelosLocales). Este motor carga perezoso en la
 * primera respuesta y se queda en memoria hasta [close]; cargar 639 MB
 * al abrir el launcher sería castigar cada arranque.
 *
 * Fail-closed como todo el proyecto: sin librería nativa, sin archivo
 * o con archivo dañado, [estado] dice la verdad y [generar] lanza
 * [MotorNoDisponibleException]. Nunca se simula una respuesta.
 * La identidad no pasa por aquí: generar texto no concede sesión.
 */
class MotorQwenLlama(context: Context) : MotorLenguaje, Closeable {

    private val appContext: Context = context.applicationContext

    @Volatile
    private var handle: Long = 0L

    @Volatile
    private var errorCarga: String? = null

    /** Receptor de texto parcial; lo llama el hilo nativo de generación. */
    fun interface ReceptorTokens {
        fun alToken(textoParcial: String)
    }

    override fun estado(): EstadoMotorLenguaje {
        if (!libreriaCargada) {
            return EstadoMotorLenguaje(
                false,
                "El motor nativo llama.cpp no cargó en este teléfono " +
                    "(¿build sin la librería?). No te invento respuestas."
            )
        }
        errorCarga?.let { return EstadoMotorLenguaje(false, it) }
        val estadoArchivo = EstadoModelosLocales.estadoQwen(appContext)
        return EstadoMotorLenguaje(estadoArchivo.presente, estadoArchivo.detalle)
    }

    override suspend fun generar(
        prompt: String,
        maxTokens: Int,
        alParcial: (String) -> Unit
    ): String {
        if (!libreriaCargada) {
            throw MotorNoDisponibleException(estado().motivo)
        }
        val ruta = EstadoModelosLocales.rutaQwen(appContext)
            ?: throw MotorNoDisponibleException(
                EstadoModelosLocales.estadoQwen(appContext).detalle
            )
        return withContext(Dispatchers.Default) {
            val h = asegurarCargado(ruta.absolutePath)
            val receptor = ReceptorTokens { parcial -> alParcial(parcial) }
            try {
                val texto = nativeGenerar(h, prompt, maxTokens, receptor)
                currentCoroutineContext().ensureActive()
                texto ?: throw MotorNoDisponibleException(
                    nativeUltimoError(h).ifBlank {
                        "Qwen no pudo responder esta vez. Reintenta."
                    }
                )
            } catch (e: CancellationException) {
                nativeCancelar(h)
                throw e
            }
        }
    }

    /** Cancela la generación en curso, si hay una. */
    fun cancelar() {
        val h = handle
        if (h != 0L && libreriaCargada) nativeCancelar(h)
    }

    override fun close() {
        val h = handle
        handle = 0L
        if (h != 0L && libreriaCargada) nativeLiberar(h)
    }

    @Synchronized
    private fun asegurarCargado(ruta: String): Long {
        val actual = handle
        if (actual != 0L && nativeListo(actual)) return actual
        if (actual != 0L) {
            nativeLiberar(actual)
            handle = 0L
        }
        // Parámetros conservadores para POCO gama media (qwen_config.json):
        // contexto 2048, 4 hilos, CPU. Temperatura/top_p/top_k viven en
        // el sampler nativo con la recomendación Qwen3 /no_think.
        val nuevo = nativeCargar(ruta, N_CONTEXTO, HILOS)
        if (nuevo == 0L || !nativeListo(nuevo)) {
            val motivo = if (nuevo != 0L) {
                nativeUltimoError(nuevo)
            } else {
                "No pude cargar el modelo Qwen del teléfono."
            }
            if (nuevo != 0L) nativeLiberar(nuevo)
            errorCarga = motivo.ifBlank { "No pude cargar el modelo Qwen del teléfono." }
            throw MotorNoDisponibleException(errorCarga!!)
        }
        errorCarga = null
        handle = nuevo
        return nuevo
    }

    private external fun nativeCargar(ruta: String, nCtx: Int, hilos: Int): Long
    private external fun nativeListo(handle: Long): Boolean
    private external fun nativeUltimoError(handle: Long): String
    private external fun nativeGenerar(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        receptor: ReceptorTokens?
    ): String?
    private external fun nativeCancelar(handle: Long)
    private external fun nativeLiberar(handle: Long)

    companion object {
        const val N_CONTEXTO = 2048
        const val HILOS = 4

        /** false si el APK se armó sin la librería nativa o el ABI no
         *  coincide: la app sigue viva y lo dice, no truena al abrir. */
        val libreriaCargada: Boolean = try {
            System.loadLibrary("ingenioso_llama")
            true
        } catch (e: UnsatisfiedLinkError) {
            false
        } catch (e: SecurityException) {
            false
        }
    }
}
