package com.xalapa.gateboxlauncher.domain.identidad

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin

/** Sprint 2 — Tests de las puertas de calidad de cara y voz. */
class CalidadSenalesTest {

    @Test
    fun `rostro unico de frente y cerca es apto`() {
        val v = CalidadCara.evaluar(
            CalidadCaraEntrada(1, 0.45f, 5f, -3f, 0.9f, 0.85f)
        )
        assertTrue(v.apta)
        assertTrue(v.motivos.isEmpty())
    }

    @Test
    fun `dos rostros, lejos o de perfil no son aptos`() {
        assertFalse(CalidadCara.evaluar(CalidadCaraEntrada(2, 0.45f, 0f, 0f, 0.9f, 0.9f)).apta)
        assertFalse(CalidadCara.evaluar(CalidadCaraEntrada(0, 0.45f, 0f, 0f, null, null)).apta)
        assertFalse(CalidadCara.evaluar(CalidadCaraEntrada(1, 0.05f, 0f, 0f, 0.9f, 0.9f)).apta)
        assertFalse(CalidadCara.evaluar(CalidadCaraEntrada(1, 0.45f, 60f, 0f, 0.9f, 0.9f)).apta)
        assertFalse(CalidadCara.evaluar(CalidadCaraEntrada(1, 0.45f, 0f, 0f, 0.05f, 0.9f)).apta)
    }

    private fun tono(segundos: Float, amplitud: Float, frecuenciaHz: Int = 16000): ShortArray {
        val n = (segundos * frecuenciaHz).toInt()
        return ShortArray(n) { i ->
            (sin(2.0 * Math.PI * 220.0 * i / frecuenciaHz) * amplitud * 32767).toInt().toShort()
        }
    }

    @Test
    fun `voz clara de cinco segundos es apta`() {
        val r = CalidadVoz.analizar(tono(5f, 0.5f), 16000)
        assertTrue(r.veredicto.apta)
        assertTrue(r.duracionSegundos > 4.9f)
        assertTrue(r.duracionVozNetaSegundos >= CalidadVoz.VOZ_NETA_MINIMA_SEGUNDOS)
    }

    @Test
    fun `cinco segundos con poca voz neta no es apta`() {
        // 1 s de tono + 4 s de silencio: dura 5 s pero no alcanza la voz
        // neta que WeSpeaker necesita; se pide repetir (fail-closed).
        val pcm = ShortArray(16000 * 5)
        tono(1f, 0.5f).copyInto(pcm)
        val r = CalidadVoz.analizar(pcm, 16000)
        assertFalse(r.veredicto.apta)
        assertTrue(r.duracionVozNetaSegundos < CalidadVoz.VOZ_NETA_MINIMA_SEGUNDOS)
        // Y 2 s de tono continuo tampoco: voz neta insuficiente.
        assertFalse(CalidadVoz.analizar(tono(2f, 0.5f), 16000).veredicto.apta)
    }

    @Test
    fun `silencio, susurro, corto y saturado no son aptos`() {
        assertFalse(CalidadVoz.analizar(ShortArray(32000), 16000).veredicto.apta)
        assertFalse(CalidadVoz.analizar(tono(2f, 0.005f), 16000).veredicto.apta)
        assertFalse(CalidadVoz.analizar(tono(0.5f, 0.5f), 16000).veredicto.apta)
        val saturado = ShortArray(32000) { if (it % 2 == 0) 32767 else -32768 }
        assertFalse(CalidadVoz.analizar(saturado, 16000).veredicto.apta)
        assertFalse(CalidadVoz.analizar(ShortArray(0), 16000).veredicto.apta)
    }
}
