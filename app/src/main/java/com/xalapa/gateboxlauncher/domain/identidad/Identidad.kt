package com.xalapa.gateboxlauncher.domain.identidad

import java.util.Locale
import kotlin.math.sqrt

/**
 * Sprint 2 — Identidad cara+voz con modo invitado (V2 §8 y §14).
 *
 * Reglas duras que este archivo hace cumplir (V2 §15.4 y §15.5):
 * - Nunca fallar a favor: ante duda, falta de señal o error, INVITADO.
 * - Dueño SOLO si cara Y voz coinciden por encima de su umbral. Una sola
 *   señal, por fuerte que sea, no abre el Maestro. El contexto (horario /
 *   lugar) nunca concede acceso por sí solo; ni siquiera se evalúa aquí.
 * - Menores nunca se registran: el registro exige declaración de mayoría
 *   de edad y consentimiento expreso (V2 §12, LFPDPPP).
 * - Solo embeddings: aquí no existe foto ni audio, solo vectores Float.
 *   Nada biométrico sale del teléfono (este código no tiene red).
 * - La sesión de dueño caduca: el reconocimiento vale solo en la sesión
 *   despierta en la que se hizo (V2 §8, nada ambiental).
 *
 * UMBRALES PROVISIONALES (integración SFace+WeSpeaker, 2026-12-11):
 * los 0.75/0.75 del Sprint 2 NO se heredan; cada modelo tiene su escala.
 * Cara: 0.363 es el umbral coseno oficial de SFace (OpenCV). Voz: 0.50,
 * por encima del punto de igual error reportado para WeSpeaker (~0.34)
 * y en el rango de los ejemplos de sherpa-onnx (0.5–0.6): conservador a
 * propósito. Ninguno está calibrado con la cara/voz de Miguel en su
 * POCO: hasta calibrar con muestras reales (dueño e impostores adultos
 * con consentimiento, solo puntajes), estos números son punto de
 * partida, no garantía. La pantalla de Identidad muestra los puntajes
 * para calibrar; bajar umbrales sin datos sería fallar abierto.
 */
enum class ModoAcceso { DUENO, INVITADO }

enum class MotivoIdentidad {
    DUENO_CARA_Y_VOZ,
    SIN_REGISTRO,
    FALTA_CARA,
    FALTA_VOZ,
    CARA_NO_COINCIDE,
    VOZ_NO_COINCIDE,
    MUESTRA_INVALIDA,
    SIN_CONSENTIMIENTO,
    MENOR_NO_SE_REGISTRA,
    MUESTRAS_INSUFICIENTES,
    MUESTRAS_INCONSISTENTES,
    SESION_CADUCADA
}

/** Un embedding biométrico (cara o voz). Nunca una foto ni un audio. */
class Embedding(val valores: FloatArray) {
    val dimension: Int get() = valores.size

    /** Válido = no vacío, todo finito y norma no cero. */
    fun esValido(): Boolean {
        if (valores.isEmpty()) return false
        var suma = 0.0
        for (v in valores) {
            if (v.isNaN() || v.isInfinite()) return false
            suma += v.toDouble() * v.toDouble()
        }
        return suma > 0.0
    }

    /** Copia normalizada a norma 1, o null si el embedding no es válido. */
    fun normalizado(): Embedding? {
        if (!esValido()) return null
        var suma = 0.0
        for (v in valores) suma += v.toDouble() * v.toDouble()
        val norma = sqrt(suma)
        return Embedding(FloatArray(valores.size) { (valores[it] / norma).toFloat() })
    }
}

/**
 * Similitud coseno en [-1, 1]. Dimensiones distintas o embeddings
 * inválidos devuelven -1 (nunca coinciden): fallar cerrado, no abierto.
 */
fun similitudCoseno(a: Embedding, b: Embedding): Float {
    if (a.dimension != b.dimension) return -1f
    val na = a.normalizado() ?: return -1f
    val nb = b.normalizado() ?: return -1f
    var suma = 0.0
    for (i in na.valores.indices) suma += na.valores[i].toDouble() * nb.valores[i].toDouble()
    return suma.toFloat().coerceIn(-1f, 1f)
}

/** Registro del dueño: centroides de cara y voz + consentimiento. */
class RegistroBiometrico(
    val centroideCara: Embedding,
    val centroideVoz: Embedding,
    val consentimientoMs: Long,
    val muestrasCara: Int,
    val muestrasVoz: Int
)

sealed class ResultadoRegistro {
    class Exito(val registro: RegistroBiometrico) : ResultadoRegistro()
    class Error(val motivo: MotivoIdentidad) : ResultadoRegistro()
}

data class ResultadoReconocimiento(
    val modo: ModoAcceso,
    val motivo: MotivoIdentidad,
    val similitudCara: Float,
    val similitudVoz: Float
) {
    val esDueno: Boolean get() = modo == ModoAcceso.DUENO
}

object PoliticaIdentidad {
    /** Coseno oficial SFace (OpenCV), provisional hasta calibrar en el POCO. */
    const val UMBRAL_CARA = 0.363f
    /** Provisional conservador WeSpeaker, hasta calibrar en el POCO. */
    const val UMBRAL_VOZ = 0.50f
    /** Mínimo de muestras por señal para registrar (V2 §8: varias muestras). */
    const val MUESTRAS_MINIMAS = 3
    /**
     * Las muestras del registro deben parecerse entre sí al menos esto,
     * por señal y por encima de su umbral de reconocimiento: registrar
     * dos personas mezcladas no debe pasar. Provisional, como los umbrales.
     */
    const val CONSISTENCIA_MINIMA_CARA = 0.50f
    const val CONSISTENCIA_MINIMA_VOZ = 0.60f
    /** La sesión de dueño caduca a los 5 minutos sin re-reconocer. */
    const val DURACION_SESION_MS = 5 * 60 * 1000L

    /**
     * Crea el registro del dueño. Falla cerrado: sin consentimiento, con
     * menor declarado, con pocas muestras, con muestras inválidas o
     * inconsistentes (¿dos personas distintas frente a la cámara?) no hay
     * registro.
     */
    fun crearRegistro(
        muestrasCara: List<Embedding>,
        muestrasVoz: List<Embedding>,
        consentimientoExpreso: Boolean,
        declaraMayoriaEdad: Boolean,
        ahoraMs: Long
    ): ResultadoRegistro {
        if (!declaraMayoriaEdad) return ResultadoRegistro.Error(MotivoIdentidad.MENOR_NO_SE_REGISTRA)
        if (!consentimientoExpreso) return ResultadoRegistro.Error(MotivoIdentidad.SIN_CONSENTIMIENTO)
        if (muestrasCara.size < MUESTRAS_MINIMAS || muestrasVoz.size < MUESTRAS_MINIMAS) {
            return ResultadoRegistro.Error(MotivoIdentidad.MUESTRAS_INSUFICIENTES)
        }
        val centroideCara = centroide(muestrasCara)
            ?: return ResultadoRegistro.Error(MotivoIdentidad.MUESTRA_INVALIDA)
        val centroideVoz = centroide(muestrasVoz)
            ?: return ResultadoRegistro.Error(MotivoIdentidad.MUESTRA_INVALIDA)
        if (!esConsistente(muestrasCara, CONSISTENCIA_MINIMA_CARA) ||
            !esConsistente(muestrasVoz, CONSISTENCIA_MINIMA_VOZ)
        ) {
            return ResultadoRegistro.Error(MotivoIdentidad.MUESTRAS_INCONSISTENTES)
        }
        return ResultadoRegistro.Exito(
            RegistroBiometrico(centroideCara, centroideVoz, ahoraMs, muestrasCara.size, muestrasVoz.size)
        )
    }

    /**
     * Reconoce una sesión despierta. Dueño solo con cara Y voz sobre el
     * umbral; cualquier otra cosa es invitado con su motivo.
     */
    fun reconocer(
        registro: RegistroBiometrico?,
        muestraCara: Embedding?,
        muestraVoz: Embedding?
    ): ResultadoReconocimiento {
        if (registro == null) {
            return ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.SIN_REGISTRO, -1f, -1f)
        }
        if (muestraCara == null) {
            return ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.FALTA_CARA, -1f, -1f)
        }
        if (muestraVoz == null) {
            return ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.FALTA_VOZ, -1f, -1f)
        }
        if (!muestraCara.esValido() || !muestraVoz.esValido()) {
            return ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.MUESTRA_INVALIDA, -1f, -1f)
        }
        val simCara = similitudCoseno(registro.centroideCara, muestraCara)
        val simVoz = similitudCoseno(registro.centroideVoz, muestraVoz)
        return when {
            simCara < UMBRAL_CARA ->
                ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.CARA_NO_COINCIDE, simCara, simVoz)
            simVoz < UMBRAL_VOZ ->
                ResultadoReconocimiento(ModoAcceso.INVITADO, MotivoIdentidad.VOZ_NO_COINCIDE, simCara, simVoz)
            else ->
                ResultadoReconocimiento(ModoAcceso.DUENO, MotivoIdentidad.DUENO_CARA_Y_VOZ, simCara, simVoz)
        }
    }

    private fun centroide(muestras: List<Embedding>): Embedding? {
        val normalizadas = muestras.map { it.normalizado() ?: return null }
        val dim = normalizadas.first().dimension
        if (normalizadas.any { it.dimension != dim }) return null
        val suma = FloatArray(dim)
        for (m in normalizadas) for (i in 0 until dim) suma[i] += m.valores[i]
        return Embedding(suma).normalizado()
    }

    private fun esConsistente(muestras: List<Embedding>, minima: Float): Boolean {
        for (i in muestras.indices) {
            for (j in i + 1 until muestras.size) {
                if (similitudCoseno(muestras[i], muestras[j]) < minima) return false
            }
        }
        return true
    }
}

/**
 * Sesión de identidad de una sesión despierta. Empieza SIEMPRE como
 * invitado; solo un reconocimiento dueño la eleva, y caduca sola.
 * El reloj se inyecta para poder probarla sin esperar de verdad.
 */
class SesionIdentidad(private val relojMs: () -> Long = { System.currentTimeMillis() }) {
    private var concedidaMs: Long? = null
    private var confianza: Float = 0f

    /** Aplica un resultado: dueño eleva la sesión; invitado la cierra. */
    fun aplicar(resultado: ResultadoReconocimiento) {
        if (resultado.esDueno) {
            concedidaMs = relojMs()
            confianza = minOf(resultado.similitudCara, resultado.similitudVoz)
        } else {
            cerrar()
        }
    }

    fun cerrar() {
        concedidaMs = null
        confianza = 0f
    }

    fun modo(): ModoAcceso {
        val desde = concedidaMs ?: return ModoAcceso.INVITADO
        return if (relojMs() - desde <= PoliticaIdentidad.DURACION_SESION_MS) {
            ModoAcceso.DUENO
        } else {
            ModoAcceso.INVITADO
        }
    }

    /** El Maestro solo se ve y se guarda en modo dueño vigente. */
    fun puedeVerMaestro(): Boolean = modo() == ModoAcceso.DUENO
    fun puedeGuardar(): Boolean = modo() == ModoAcceso.DUENO
    fun confianza(): Float = if (modo() == ModoAcceso.DUENO) confianza else 0f
}

/**
 * Recolector de muestras para el registro: junta cara y voz por separado
 * y solo construye el registro cuando hay suficientes de ambas. La
 * política vuelve a validar todo al construir (defensa en profundidad).
 */
class RecolectorRegistro {
    private val caras = mutableListOf<Embedding>()
    private val voces = mutableListOf<Embedding>()

    val muestrasCara: Int get() = caras.size
    val muestrasVoz: Int get() = voces.size

    /** Devuelve false si la muestra es inválida o de otra dimensión. */
    fun agregarCara(muestra: Embedding): Boolean = agregar(caras, muestra)
    fun agregarVoz(muestra: Embedding): Boolean = agregar(voces, muestra)

    private fun agregar(lista: MutableList<Embedding>, muestra: Embedding): Boolean {
        if (!muestra.esValido()) return false
        if (lista.isNotEmpty() && lista.first().dimension != muestra.dimension) return false
        lista.add(muestra)
        return true
    }

    fun listo(): Boolean =
        caras.size >= PoliticaIdentidad.MUESTRAS_MINIMAS &&
            voces.size >= PoliticaIdentidad.MUESTRAS_MINIMAS

    fun construir(
        consentimientoExpreso: Boolean,
        declaraMayoriaEdad: Boolean,
        ahoraMs: Long
    ): ResultadoRegistro = PoliticaIdentidad.crearRegistro(
        caras.toList(), voces.toList(), consentimientoExpreso, declaraMayoriaEdad, ahoraMs
    )

    fun limpiar() {
        caras.clear()
        voces.clear()
    }
}

/**
 * Formato de guardado del registro (texto versionado). El cifrado en
 * disco lo hace AlmacenBiometrico; esto solo convierte a/desde texto y
 * valida al leer: un archivo corrupto o de otra versión se trata como
 * "sin registro" (invitado), nunca como dueño.
 */
object CodecRegistro {
    private const val VERSION = "registro-biometrico-v1"

    fun codificar(registro: RegistroBiometrico): String {
        fun linea(e: Embedding): String =
            e.valores.joinToString(",") { String.format(Locale.US, "%.6f", it) }
        return listOf(
            VERSION,
            registro.consentimientoMs.toString(),
            registro.muestrasCara.toString(),
            registro.muestrasVoz.toString(),
            linea(registro.centroideCara),
            linea(registro.centroideVoz)
        ).joinToString("\n")
    }

    fun decodificar(texto: String): RegistroBiometrico? {
        return try {
            val lineas = texto.trim().lines()
            if (lineas.size != 6 || lineas[0] != VERSION) return null
            fun embedding(linea: String): Embedding? {
                val valores = linea.split(",").map { it.toFloat() }.toFloatArray()
                val e = Embedding(valores)
                return if (e.esValido()) e else null
            }
            val cara = embedding(lineas[4]) ?: return null
            val voz = embedding(lineas[5]) ?: return null
            RegistroBiometrico(
                centroideCara = cara,
                centroideVoz = voz,
                consentimientoMs = lineas[1].toLong(),
                muestrasCara = lineas[2].toInt(),
                muestrasVoz = lineas[3].toInt()
            )
        } catch (e: Exception) {
            null
        }
    }
}
