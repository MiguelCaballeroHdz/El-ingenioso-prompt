package com.xalapa.gateboxlauncher.domain.avatar

import com.xalapa.gateboxlauncher.domain.agent.Estado
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Sprint 1 — Tests unitarios de la máquina de gestos (regla 7 del V2:
 * "Non progredi sine teste"). Cubren las transiciones, no el dibujo: lo que
 * se ve en pantalla se verifica en el teléfono (ver SPRINT-1-GESTOS.md).
 * El retorno automático de GUARDANDO usa un delay corto inyectado para que
 * el test no espere el segundo real.
 */
class AnimadorAvatarTest {

    private fun animador() = AnimadorAvatar(
        scope = CoroutineScope(Dispatchers.Unconfined),
        duracionGuardandoMs = 50L
    )

    @Test
    fun `empieza en IDLE con Quijote`() {
        val a = animador()
        assertEquals(Estado.IDLE, a.estado.value)
        assertEquals("quijote", a.personaje.value)
    }

    @Test
    fun `cambiar fija cada gesto`() {
        val a = animador()
        for (gesto in Estado.values()) {
            a.cambiar(gesto)
            assertEquals(gesto, a.estado.value)
        }
    }

    @Test
    fun `siguienteGesto recorre los 5 gestos y vuelve a IDLE`() {
        val a = animador()
        val esperado = listOf(
            Estado.ESCUCHANDO,
            Estado.GUARDANDO,
            Estado.PENSANDO,
            Estado.CONTESTANDO,
            Estado.DURMIENDO,
            Estado.IDLE
        )
        // GUARDANDO programa un retorno a IDLE a los 50 ms: se avanza de
        // inmediato al siguiente gesto para que no interfiera.
        for (gesto in esperado) {
            a.siguienteGesto()
            assertEquals(gesto, a.estado.value)
        }
    }

    @Test
    fun `setPersonaje acepta los 4 y rechaza desconocidos`() {
        val a = animador()
        a.setPersonaje("dulcinea")
        assertEquals("dulcinea", a.personaje.value)
        a.setPersonaje("MIST")
        assertEquals("mist", a.personaje.value)
        a.setPersonaje("Numi")
        assertEquals("numi", a.personaje.value)
        a.setPersonaje("gandalf")
        assertEquals("quijote", a.personaje.value)
    }

    @Test
    fun `siguientePersonaje recorre los 4 y vuelve a quijote`() {
        val a = animador()
        assertEquals("quijote", a.personaje.value)
        a.siguientePersonaje()
        assertEquals("dulcinea", a.personaje.value)
        a.siguientePersonaje()
        assertEquals("mist", a.personaje.value)
        a.siguientePersonaje()
        assertEquals("numi", a.personaje.value)
        a.siguientePersonaje()
        assertEquals("quijote", a.personaje.value)
    }

    @Test
    fun `GUARDANDO vuelve solo a IDLE tras su duracion`() {
        val a = animador()
        a.cambiar(Estado.GUARDANDO)
        assertEquals(Estado.GUARDANDO, a.estado.value)
        Thread.sleep(300)
        assertEquals(Estado.IDLE, a.estado.value)
    }

    @Test
    fun `un gesto nuevo cancela el retorno de GUARDANDO`() {
        val a = animador()
        a.cambiar(Estado.GUARDANDO)
        a.cambiar(Estado.PENSANDO)
        Thread.sleep(300)
        assertEquals(Estado.PENSANDO, a.estado.value)
    }
}
