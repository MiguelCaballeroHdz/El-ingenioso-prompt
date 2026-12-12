package com.xalapa.gateboxlauncher.domain.identidad

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Integración WeSpeaker — fbank Kaldi en Kotlin puro (Ruta A, 2026-12-11).
 *
 * Reproduce el frente que WeSpeaker/pyannote usan al entrenar e inferir:
 * torchaudio.compliance.kaldi.fbank con num_mel_bins=80, frame_length=25 ms,
 * frame_shift=10 ms, dither=0, window_type="hamming", use_energy=false,
 * muestra a 16 kHz en rango int16 (la forma de onda normalizada ×32768),
 * y después CMN: restar la media por bin sobre todo el enunciado
 * (el ONNX de sherpa-onnx lo declara en sus metadatos:
 * feature_normalize_type=global-mean, normalize_samples=0).
 *
 * Detalles que importan y están copiados de la referencia:
 * - snip_edges: solo tramas completas; 5 s a 16 kHz = 498 tramas.
 * - Quitar DC por trama ANTES de la pre-énfasis 0.97; el primer elemento
 *   de la trama se pre-enfatiza contra sí mismo (réplica), no contra cero.
 * - Ventana Hamming 0.54 − 0.46·cos(2πn/(N−1)), FFT de 512 (400→512),
 *   espectro de potencia sin escalar.
 * - Bancos mel triangulares en escala mel de Kaldi
 *   (1127·ln(1+f/700)), low_freq=20, high_freq=8000, pico 1 (sin
 *   normalización por área), bins FFT 0..255 (el bin Nyquist pesa 0).
 * - log con piso épsilon de float (1.1920929e-7).
 *
 * La paridad se prueba en FbankKaldiTest contra valores generados con
 * torchaudio (referencia) sobre una señal sintética determinista, con
 * tolerancia declarada. Sin audio real no se afirma nada más.
 */
object FbankKaldi {
    const val FRECUENCIA_HZ = 16000
    const val BINS_MEL = 80
    private const val LARGO_TRAMA = 400        // 25 ms a 16 kHz
    private const val SALTO_TRAMA = 160        // 10 ms a 16 kHz
    private const val TAMANO_FFT = 512
    private const val PREENFASIS = 0.97
    private const val FREQ_BAJA = 20.0
    private const val FREQ_ALTA = 8000.0
    private const val EPSILON = 1.1920928955078125e-07

    /** Tramas completas que salen de [muestras] muestras (snip_edges). */
    fun numeroTramas(muestras: Int): Int =
        if (muestras < LARGO_TRAMA) 0 else 1 + (muestras - LARGO_TRAMA) / SALTO_TRAMA

    /**
     * fbank + CMN listo para WeSpeaker: FloatArray plano [tramas × 80]
     * en orden fila-mayor, o null si el audio no alcanza ni una trama o
     * la frecuencia no es 16 kHz (fail-closed: no se remuestrea a ciegas).
     * [pcm] va en rango int16, tal como lo entrega AudioRecord.
     */
    fun extraer(pcm: ShortArray, frecuenciaHz: Int): FloatArray? {
        if (frecuenciaHz != FRECUENCIA_HZ) return null
        val tramas = numeroTramas(pcm.size)
        if (tramas <= 0) return null
        val bancos = bancosMel()
        val ventana = DoubleArray(LARGO_TRAMA) { n ->
            0.54 - 0.46 * cos(2.0 * PI * n / (LARGO_TRAMA - 1))
        }
        val salida = FloatArray(tramas * BINS_MEL)
        val trama = DoubleArray(LARGO_TRAMA)
        val real = DoubleArray(TAMANO_FFT)
        val imag = DoubleArray(TAMANO_FFT)
        for (t in 0 until tramas) {
            val inicio = t * SALTO_TRAMA
            var media = 0.0
            for (i in 0 until LARGO_TRAMA) {
                trama[i] = pcm[inicio + i].toDouble()
                media += trama[i]
            }
            media /= LARGO_TRAMA
            var anterior = trama[0] - media
            for (i in 0 until LARGO_TRAMA) {
                val sinDc = trama[i] - media
                val enfatizada = sinDc - PREENFASIS * anterior
                anterior = sinDc
                trama[i] = enfatizada * ventana[i]
            }
            real.fill(0.0)
            imag.fill(0.0)
            trama.copyInto(real)
            fft(real, imag)
            for (bin in 0 until BINS_MEL) {
                var energia = 0.0
                val pesos = bancos[bin]
                for (k in pesos.indices) {
                    val peso = pesos[k]
                    if (peso != 0.0) {
                        energia += peso * (real[k] * real[k] + imag[k] * imag[k])
                    }
                }
                salida[t * BINS_MEL + bin] = ln(max(energia, EPSILON)).toFloat()
            }
        }
        // CMN: restar la media por bin sobre todo el enunciado.
        for (bin in 0 until BINS_MEL) {
            var media = 0.0
            for (t in 0 until tramas) media += salida[t * BINS_MEL + bin]
            media /= tramas
            for (t in 0 until tramas) {
                salida[t * BINS_MEL + bin] = (salida[t * BINS_MEL + bin] - media).toFloat()
            }
        }
        return salida
    }

    /** Bancos mel triangulares de Kaldi: [80][256] pesos sobre bins FFT. */
    private fun bancosMel(): Array<DoubleArray> {
        val numBinsFft = TAMANO_FFT / 2
        val anchoBinFft = FRECUENCIA_HZ.toDouble() / TAMANO_FFT
        val melBajo = escalaMel(FREQ_BAJA)
        val melAlto = escalaMel(FREQ_ALTA)
        val deltaMel = (melAlto - melBajo) / (BINS_MEL + 1)
        return Array(BINS_MEL) { bin ->
            val izquierda = melBajo + bin * deltaMel
            val centro = melBajo + (bin + 1) * deltaMel
            val derecha = melBajo + (bin + 2) * deltaMel
            DoubleArray(numBinsFft) { k ->
                val mel = escalaMel(anchoBinFft * k)
                val subida = (mel - izquierda) / (centro - izquierda)
                val bajada = (derecha - mel) / (derecha - centro)
                max(0.0, min(subida, bajada))
            }
        }
    }

    private fun escalaMel(freq: Double): Double = 1127.0 * ln(1.0 + freq / 700.0)

    /** FFT radix-2 iterativa en sitio (512 puntos). */
    private fun fft(real: DoubleArray, imag: DoubleArray) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j or bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }
        var largo = 2
        while (largo <= n) {
            val angulo = -2.0 * PI / largo
            val wr = cos(angulo)
            val wi = sin(angulo)
            var i = 0
            while (i < n) {
                var cwr = 1.0
                var cwi = 0.0
                for (k in 0 until largo / 2) {
                    val u = i + k
                    val v = i + k + largo / 2
                    val vr = real[v] * cwr - imag[v] * cwi
                    val vi = real[v] * cwi + imag[v] * cwr
                    real[v] = real[u] - vr
                    imag[v] = imag[u] - vi
                    real[u] += vr
                    imag[u] += vi
                    val siguienteWr = cwr * wr - cwi * wi
                    cwi = cwr * wi + cwi * wr
                    cwr = siguienteWr
                }
                i += largo
            }
            largo = largo shl 1
        }
    }
}
