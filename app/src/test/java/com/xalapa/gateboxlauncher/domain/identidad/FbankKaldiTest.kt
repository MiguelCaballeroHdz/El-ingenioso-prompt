package com.xalapa.gateboxlauncher.domain.identidad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Integración WeSpeaker — Paridad del fbank Kotlin contra la referencia.
 *
 * Valores esperados generados el 2026-12-11 con
 * torchaudio.compliance.kaldi.fbank (num_mel_bins=80, frame_length=25,
 * frame_shift=10, dither=0, window_type="hamming", use_energy=false,
 * muestra int16) + CMN por bin, sobre la misma señal sintética
 * determinista de [senalSintetica]. Tolerancia declarada: 0.02 en
 * log-energía (la diferencia float32/float64 y el orden de suma); si el
 * fbank se desvía más, el embedding deja de ser el que WeSpeaker espera
 * y este test debe tronar antes que el reconocimiento en el POCO.
 */
class FbankKaldiTest {

    private fun senalSintetica(): ShortArray {
        val sr = 16000
        return ShortArray(sr * 2) { i ->
            val t = i.toDouble() / sr
            val x = 0.35 * sin(2.0 * PI * 220.0 * t) +
                0.2 * sin(2.0 * PI * 440.0 * t + 0.5) +
                0.1 * sin(2.0 * PI * (300.0 + 200.0 * t) * t)
            (x * 32767).roundToInt().toShort()
        }
    }

    @Test
    fun `numero de tramas snip edges`() {
        assertEquals(0, FbankKaldi.numeroTramas(399))
        assertEquals(1, FbankKaldi.numeroTramas(400))
        assertEquals(198, FbankKaldi.numeroTramas(32000))
        assertEquals(498, FbankKaldi.numeroTramas(80000))
    }

    @Test
    fun `paridad contra torchaudio kaldi con CMN`() {
        val fbank = FbankKaldi.extraer(senalSintetica(), 16000)
        assertNotNull(fbank)
        assertEquals(198 * 80, fbank!!.size)
        // (trama, bin) -> valor de referencia torchaudio + CMN.
        val esperado = mapOf(
            (0 to 0) to 1.317655f,
            (0 to 10) to 4.866148f,
            (0 to 40) to 0.692060f,
            (0 to 79) to 0.877045f,
            (10 to 20) to -1.263913f,
            (100 to 40) to 1.298024f,
            (197 to 0) to 1.060799f,
            (197 to 79) to -2.075734f
        )
        for ((posicion, valor) in esperado) {
            val obtenido = fbank[posicion.first * 80 + posicion.second]
            assertEquals(
                "trama ${posicion.first} bin ${posicion.second}",
                valor.toDouble(), obtenido.toDouble(), 0.02
            )
        }
        // CMN: la media por bin debe quedar en cero.
        for (bin in 0 until 80) {
            var media = 0.0
            for (t in 0 until 198) media += fbank[t * 80 + bin]
            assertTrue("bin $bin media ${media / 198}", abs(media / 198) < 1e-4)
        }
    }

    @Test
    fun `frecuencia distinta o audio corto fallan cerrados`() {
        assertNull(FbankKaldi.extraer(senalSintetica(), 44100))
        assertNull(FbankKaldi.extraer(ShortArray(100), 16000))
        assertNull(FbankKaldi.extraer(ShortArray(0), 16000))
    }

    @Test
    fun `silencio produce fbank finito`() {
        val fbank = FbankKaldi.extraer(ShortArray(16000), 16000)
        assertNotNull(fbank)
        assertTrue(fbank!!.all { it.isFinite() })
    }
}
