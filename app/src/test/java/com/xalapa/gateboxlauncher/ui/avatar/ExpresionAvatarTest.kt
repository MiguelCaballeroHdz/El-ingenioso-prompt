package com.xalapa.gateboxlauncher.ui.avatar

import com.xalapa.gateboxlauncher.domain.agent.Estado
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Mapeo gesto → expresión ilustrada (Numi en el PR #10; Quijote,
 * Dulcinea y Mist góticos desde 2026-12-13). Lo que se ve en pantalla
 * se verifica en el teléfono; aquí solo el mapeo puro.
 */
class ExpresionAvatarTest {

    @Test
    fun `cada gesto tiene su expresion`() {
        assertEquals("reposo", expresionAvatar(Estado.IDLE, parpadeando = false))
        assertEquals("parpadeo", expresionAvatar(Estado.IDLE, parpadeando = true))
        assertEquals("reposo", expresionAvatar(Estado.ESCUCHANDO, parpadeando = false))
        assertEquals("pensando", expresionAvatar(Estado.PENSANDO, parpadeando = false))
        assertEquals("hablando", expresionAvatar(Estado.CONTESTANDO, parpadeando = false))
        assertEquals("feliz", expresionAvatar(Estado.GUARDANDO, parpadeando = false))
        assertEquals("parpadeo", expresionAvatar(Estado.DURMIENDO, parpadeando = false))
    }
}
