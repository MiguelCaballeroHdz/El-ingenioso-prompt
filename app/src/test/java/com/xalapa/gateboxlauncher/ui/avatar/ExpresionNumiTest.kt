package com.xalapa.gateboxlauncher.ui.avatar

import com.xalapa.gateboxlauncher.domain.agent.Estado
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Mapeo gesto → expresión ilustrada de Numi (PR #10). Lo que se ve en
 * pantalla se verifica en el teléfono; aquí solo el mapeo puro.
 */
class ExpresionNumiTest {

    @Test
    fun `cada gesto tiene su expresion`() {
        assertEquals("reposo", expresionNumi(Estado.IDLE, parpadeando = false))
        assertEquals("parpadeo", expresionNumi(Estado.IDLE, parpadeando = true))
        assertEquals("reposo", expresionNumi(Estado.ESCUCHANDO, parpadeando = false))
        assertEquals("pensando", expresionNumi(Estado.PENSANDO, parpadeando = false))
        assertEquals("hablando", expresionNumi(Estado.CONTESTANDO, parpadeando = false))
        assertEquals("feliz", expresionNumi(Estado.GUARDANDO, parpadeando = false))
        assertEquals("parpadeo", expresionNumi(Estado.DURMIENDO, parpadeando = false))
    }
}
