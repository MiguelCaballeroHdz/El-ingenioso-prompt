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
 * HONESTIDAD (2026-12-11): en el repo todavía NO hay modelo de embeddings
 * de cara ni de voz. ML Kit (ya en dependencias) detecta rostros y su
 * calidad, pero NO identifica personas; TensorFlow Lite (también ya en
 * dependencias) puede correr un modelo de embeddings cuando exista uno
 * con licencia verificada en assets/modelos/. Hasta entonces los
 * extractores devuelven null con motivo claro y la app vive en modo
 * invitado: fail-closed, sin reconocimiento simulado.
 */
interface ExtractorCara {
    /** True si hay modelo disponible para extraer embeddings de cara. */
    fun disponible(): Boolean
    fun motivoNoDisponible(): String
    /** Embedding de la foto en memoria, o null. La foto no se guarda. */
    suspend fun extraer(foto: android.graphics.Bitmap): Embedding?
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

    fun hayRegistro(): Boolean = almacen.existe() && almacen.cargar() != null

    /** Cierra la sesión de dueño (volver a invitado) sin borrar el registro. */
    fun cerrarSesion() {
        sesion.cerrar()
    }
}
