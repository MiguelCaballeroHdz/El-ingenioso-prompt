package com.xalapa.gateboxlauncher.data.conversacion

import android.content.Context
import com.xalapa.gateboxlauncher.domain.conversacion.ValidadorGguf
import java.io.File

/**
 * Sprint 3 — Estado real de los modelos locales en este teléfono.
 *
 * Qwen3-0.6B GGUF oficial (Q8_0, 639 MB) NO va dentro del APK ni en git:
 * se baja con scripts/descargar-modelos.* a modelos-locales/ en la PC y
 * se copia al teléfono (guía en MOTOR-LLAMA-CPP.md). El motor nativo
 * llama.cpp oficial ya está integrado (MotorQwenLlama); aquí solo se
 * comprueba si el archivo está y si es un GGUF del tamaño fijado antes
 * de intentar cargarlo. Nada se afirma sin comprobar.
 */
object EstadoModelosLocales {
    const val ARCHIVO_QWEN = "Qwen3-0.6B-Q8_0.gguf"
    const val TAMANO_QWEN: Long = 639446688L
    const val SHA256_QWEN =
        "9465e63a22add5354d9bb4b99e90117043c7124007664907259bd16d043bb031"

    data class EstadoQwen(val presente: Boolean, val detalle: String)

    /** Archivo Qwen válido en el teléfono, o null si falta o no es el
     *  fijado. El motor solo carga desde esta ruta comprobada. */
    fun rutaQwen(context: Context): File? {
        val candidatos = listOfNotNull(
            context.getExternalFilesDir(null)?.let { File(it, "modelos/$ARCHIVO_QWEN") },
            File(context.filesDir, "modelos/$ARCHIVO_QWEN")
        )
        val archivo = candidatos.firstOrNull { it.isFile } ?: return null
        if (archivo.length() != TAMANO_QWEN) return null
        val magia = try {
            archivo.inputStream().use { entrada -> ByteArray(4).also { entrada.read(it) } }
        } catch (e: Exception) {
            ByteArray(0)
        }
        return if (ValidadorGguf.esGguf(magia)) archivo else null
    }

    fun estadoQwen(context: Context): EstadoQwen {
        val candidatos = listOfNotNull(
            context.getExternalFilesDir(null)?.let { File(it, "modelos/$ARCHIVO_QWEN") },
            File(context.filesDir, "modelos/$ARCHIVO_QWEN")
        )
        val archivo = candidatos.firstOrNull { it.isFile }
            ?: return EstadoQwen(
                false,
                "Qwen no está en este teléfono todavía (se copia desde tu PC, ver MOTOR-LLAMA-CPP.md)."
            )
        if (archivo.length() != TAMANO_QWEN) {
            return EstadoQwen(
                false,
                "El archivo Qwen está incompleto o es otro (${archivo.length()} bytes, " +
                    "esperados $TAMANO_QWEN). No lo uso."
            )
        }
        val magia = try {
            archivo.inputStream().use { entrada -> ByteArray(4).also { entrada.read(it) } }
        } catch (e: Exception) {
            ByteArray(0)
        }
        if (!ValidadorGguf.esGguf(magia)) {
            return EstadoQwen(false, "El archivo Qwen no es un GGUF válido. No lo uso.")
        }
        return EstadoQwen(
            true,
            "Qwen3-0.6B listo en el teléfono con motor llama.cpp; " +
                "la primera respuesta tarda en cargar el modelo."
        )
    }
}
