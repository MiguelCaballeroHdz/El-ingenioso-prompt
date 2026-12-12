package com.xalapa.gateboxlauncher.domain.identidad

import com.xalapa.gateboxlauncher.data.identidad.AlmacenBiometrico
import com.xalapa.gateboxlauncher.domain.agent.AgentePerceptor
import com.xalapa.gateboxlauncher.domain.agent.Corazon
import com.xalapa.gateboxlauncher.domain.agent.CorazonPerceptor
import com.xalapa.gateboxlauncher.domain.agent.Percepcion

/**
 * Sprint 2 — El Perceptor real sustituye a PerceptorPendiente.
 *
 * Contrato de extracción: un extractor convierte una muestra (foto en
 * memoria / audio en memoria) en embedding, o devuelve null si no puede
 * (sin modelo, muestra mala). Null siempre significa invitado.
 *
 * Modelos (integración 2026-12-11, opción 1 de Miguel): SFace para la
 * cara y WeSpeaker ResNet34-LM para la voz, un solo motor ONNX Runtime.
 * Los pesos no van en git: se descargan con hash fijado antes del build
 * (INTEGRACION-MODELOS-CARA-VOZ.md). Sin pesos en la app, los extractores
 * devuelven null con motivo claro y la app vive en modo invitado:
 * fail-closed, sin reconocimiento simulado. Los umbrales son
 * provisionales hasta calibrar con muestras reales en el POCO.
 */
interface ExtractorCara {
    /** True si hay modelo disponible para extraer embeddings de cara. */
    fun disponible(): Boolean
    fun motivoNoDisponible(): String
    /**
     * Embedding de la cara alineada por sus 5 landmarks, o null.
     * La foto no se guarda y nunca se escala completa: sin landmarks
     * no hay embedding.
     */
    suspend fun extraer(foto: android.graphics.Bitmap, puntos: List<Punto2D>): Embedding?
}

interface ExtractorVoz {
    fun disponible(): Boolean
    fun motivoNoDisponible(): String
    /** Embedding del audio PCM en memoria, o null. El audio no se guarda. */
    suspend fun extraer(pcm: ShortArray, frecuenciaHz: Int): Embedding?
}

/**
 * Perceptor de identidad: mantiene la sesión (invitado por defecto) y
 * responde al Orquestador quién está enfrente. El reconocimiento en sí
 * lo dispara la UI en la sesión despierta (botón Identidad), nunca en
 * segundo plano ni ambiental (V2 §8).
 */
class PerceptorIdentidad(
    private val almacen: AlmacenBiometrico,
    val sesion: SesionIdentidad = SesionIdentidad()
) : AgentePerceptor {

    override val corazon: Corazon = CorazonPerceptor

    /** Último resultado, para mostrarlo en pantalla con su motivo. */
    var ultimoResultado: ResultadoReconocimiento? = null
        private set

    override suspend fun percibir(): Percepcion {
        return if (sesion.modo() == ModoAcceso.DUENO) {
            Percepcion(personaId = "dueno", emocion = "neutro", conf = sesion.confianza())
        } else {
            Percepcion(personaId = "invitado", emocion = "neutro", conf = 0f)
        }
    }

    /**
     * Evalúa muestras ya extraídas contra el registro guardado y aplica
     * el resultado a la sesión. Sin registro o sin muestras: invitado.
     */
    fun reconocer(muestraCara: Embedding?, muestraVoz: Embedding?): ResultadoReconocimiento {
        val resultado = PoliticaIdentidad.reconocer(almacen.cargar(), muestraCara, muestraVoz)
        sesion.aplicar(resultado)
        ultimoResultado = resultado
        return resultado
    }

    /**
     * Modo medición para calibración: calcula los puntajes contra el
     * registro SIN tocar la sesión (nunca concede dueño). Solo devuelve
     * números para que Miguel calibre umbrales en su POCO con muestras
     * suyas y de impostores adultos con consentimiento; no se guarda
     * foto, audio ni embedding de la medición.
     */
    fun medir(muestraCara: Embedding?, muestraVoz: Embedding?): ResultadoReconocimiento =
        PoliticaIdentidad.reconocer(almacen.cargar(), muestraCara, muestraVoz)

    fun hayRegistro(): Boolean = almacen.existe() && almacen.cargar() != null

    /** Cierra la sesión de dueño (volver a invitado) sin borrar el registro. */
    fun cerrarSesion() {
        sesion.cerrar()
    }
}
