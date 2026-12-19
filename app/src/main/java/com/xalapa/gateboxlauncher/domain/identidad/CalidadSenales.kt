package com.xalapa.gateboxlauncher.domain.identidad

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Sprint 2 — Puertas de calidad de cara y voz antes de extraer embeddings.
 *
 * Reconocer con una muestra mala (oscuridad, ángulo, ruido, susurro) es
 * como se falla abierto. Estas funciones puras deciden si una muestra
 * sirve; si no sirve, no hay embedding y la sesión queda invitado
 * (V2 §8: "si duda, invitado"). Se prueban sin cámara ni micrófono.
 */

/** Datos de calidad de un rostro detectado (los llena el detector ML Kit). */
data class CalidadCaraEntrada(
    val rostrosDetectados: Int,
    /** Ancho del rostro / ancho de la imagen, en [0, 1]. */
    val anchoRelativo: Float,
    val anguloYGrados: Float,
    val anguloZGrados: Float,
    /** Probabilidad de ojo abierto [0, 1], o null si no se clasificó. */
    val ojoIzquierdoAbierto: Float?,
    val ojoDerechoAbierto: Float?
)

data class VeredictoCalidad(val apta: Boolean, val motivos: List<String>)

object CalidadCara {
    const val ANCHO_RELATIVO_MINIMO = 0.20f
    const val ANGULO_MAXIMO_GRADOS = 25f
    const val OJO_ABIERTO_MINIMO = 0.30f

    fun evaluar(entrada: CalidadCaraEntrada): VeredictoCalidad {
        val motivos = mutableListOf<String>()
        if (entrada.rostrosDetectados != 1) {
            motivos += "Debe verse exactamente un rostro (se ven ${entrada.rostrosDetectados})."
        }
        if (entrada.anchoRelativo < ANCHO_RELATIVO_MINIMO) {
            motivos += "Acércate: el rostro se ve muy chico."
        }
        if (abs(entrada.anguloYGrados) > ANGULO_MAXIMO_GRADOS ||
            abs(entrada.anguloZGrados) > ANGULO_MAXIMO_GRADOS
        ) {
            motivos += "Mira de frente a la cámara."
        }
        val ojos = listOfNotNull(entrada.ojoIzquierdoAbierto, entrada.ojoDerechoAbierto)
        if (ojos.isNotEmpty() && ojos.reduce { a, b -> minOf(a, b) } < OJO_ABIERTO_MINIMO) {
            motivos += "Abre los ojos y busca mejor luz."
        }
        return VeredictoCalidad(motivos.isEmpty(), motivos)
    }
}

/** Calidad de una grabación de voz PCM 16-bit mono. */
data class CalidadVozResultado(
    val duracionSegundos: Float,
    /** Segundos con voz neta estimada (ventanas de 10 ms sobre el piso). */
    val duracionVozNetaSegundos: Float,
    val rms: Float,
    val pico: Float,
    val fraccionSaturada: Float,
    val veredicto: VeredictoCalidad
)

object CalidadVoz {
    const val DURACION_MINIMA_SEGUNDOS = 1.5f
    /**
     * Voz neta mínima para verificar identidad con WeSpeaker: la captura
     * es de ~5 s y se exigen 2.5 s hablando de verdad (investigación de
     * modelos, 2026-12-11). Con menos, se pide repetir: fail-closed.
     */
    const val VOZ_NETA_MINIMA_SEGUNDOS = 2.5f
    const val RMS_MINIMO = 0.02f
    /** Piso RMS por ventana de 10 ms para contar como voz neta. */
    const val RMS_VENTANA_VOZ = 0.015f
    const val FRACCION_SATURADA_MAXIMA = 0.01f

    fun analizar(pcm: ShortArray, frecuenciaHz: Int): CalidadVozResultado {
        if (pcm.isEmpty() || frecuenciaHz <= 0) {
            return CalidadVozResultado(
                0f, 0f, 0f, 0f, 0f,
                VeredictoCalidad(false, listOf("No se grabó nada."))
            )
        }
        var sumaCuadrados = 0.0
        var pico = 0f
        var saturadas = 0
        for (muestra in pcm) {
            val normalizada = muestra / 32768f
            sumaCuadrados += normalizada.toDouble() * normalizada.toDouble()
            val magnitud = abs(normalizada)
            if (magnitud > pico) pico = magnitud
            if (magnitud >= 0.999f) saturadas++
        }
        val rms = sqrt(sumaCuadrados / pcm.size).toFloat()
        val duracion = pcm.size.toFloat() / frecuenciaHz
        val fraccionSaturada = saturadas.toFloat() / pcm.size

        // Voz neta: ventanas de 10 ms cuyo RMS supera el piso. Es una
        // estimación simple y honesta, no un detector de actividad serio.
        val ventana = maxOf(1, frecuenciaHz / 100)
        var ventanasVoz = 0
        var inicio = 0
        while (inicio < pcm.size) {
            val fin = minOf(pcm.size, inicio + ventana)
            var sumaVentana = 0.0
            for (i in inicio until fin) {
                val normalizada = pcm[i] / 32768f
                sumaVentana += normalizada.toDouble() * normalizada.toDouble()
            }
            val rmsVentana = sqrt(sumaVentana / (fin - inicio)).toFloat()
            if (rmsVentana >= RMS_VENTANA_VOZ) ventanasVoz++
            inicio = fin
        }
        val vozNeta = ventanasVoz * ventana.toFloat() / frecuenciaHz

        val motivos = mutableListOf<String>()
        if (duracion < DURACION_MINIMA_SEGUNDOS) motivos += "Habla un poco más (mínimo 1.5 s)."
        if (vozNeta < VOZ_NETA_MINIMA_SEGUNDOS) {
            motivos += "Habla durante casi toda la grabación: se necesitan " +
                "2.5 s de voz neta y se escucharon " +
                String.format(java.util.Locale.US, "%.1f", vozNeta) + " s."
        }
        if (rms < RMS_MINIMO) motivos += "Se escucha muy bajito: acércate o habla más fuerte."
        if (fraccionSaturada > FRACCION_SATURADA_MAXIMA) {
            motivos += "La voz satura: aléjate un poco del micrófono."
        }
        return CalidadVozResultado(
            duracion, vozNeta, rms, pico, fraccionSaturada,
            VeredictoCalidad(motivos.isEmpty(), motivos)
        )
    }
}
