package com.xalapa.gateboxlauncher.domain.identidad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sprint 2 — Tests de la política de identidad (regla 7 del V2).
 * Lo que se protege aquí es la regla dura: nunca fallar a favor.
 * Si un cambio futuro abre el Maestro con una sola señal, con un menor,
 * sin consentimiento o con la sesión caducada, estos tests lo cazan.
 */
class IdentidadTest {

    private fun emb(vararg valores: Float) = Embedding(floatArrayOf(*valores))

    private fun registroValido(): RegistroBiometrico {
        val resultado = PoliticaIdentidad.crearRegistro(
            muestrasCara = listOf(emb(1f, 0f, 0f), emb(0.99f, 0.05f, 0f), emb(0.98f, 0f, 0.05f)),
            muestrasVoz = listOf(emb(0f, 1f, 0f), emb(0.05f, 0.99f, 0f), emb(0f, 0.98f, 0.05f)),
            consentimientoExpreso = true,
            declaraMayoriaEdad = true,
            ahoraMs = 1000L
        )
        assertTrue(resultado is ResultadoRegistro.Exito)
        return (resultado as ResultadoRegistro.Exito).registro
    }

    @Test
    fun `dueno solo con cara y voz coincidiendo`() {
        val r = PoliticaIdentidad.reconocer(registroValido(), emb(1f, 0f, 0f), emb(0f, 1f, 0f))
        assertEquals(ModoAcceso.DUENO, r.modo)
        assertEquals(MotivoIdentidad.DUENO_CARA_Y_VOZ, r.motivo)
    }

    @Test
    fun `umbrales provisionales por modelo, no los 0 75 heredados`() {
        // Cara coseno 0.40 (> 0.363 oficial SFace) y voz 0.60 (> 0.50
        // provisional WeSpeaker): dueño. Con los viejos 0.75/0.75 esto
        // rechazaba al dueño casi siempre.
        val registro = registroValido()
        val cara = emb(0.40f, 0.9165f, 0f)   // coseno ~0.40 contra (1,0,0)
        val voz = emb(0.8f, 0.60f, 0f)       // coseno 0.60 contra (0,1,0)
        assertEquals(ModoAcceso.DUENO, PoliticaIdentidad.reconocer(registro, cara, voz).modo)
        // Voz 0.40, bajo el provisional: invitado aunque la cara pase.
        val vozBaja = emb(0.9165f, 0.40f, 0f)
        val r = PoliticaIdentidad.reconocer(registro, cara, vozBaja)
        assertEquals(ModoAcceso.INVITADO, r.modo)
        assertEquals(MotivoIdentidad.VOZ_NO_COINCIDE, r.motivo)
        // Cara 0.30, bajo el oficial SFace: invitado aunque la voz pase.
        val caraBaja = emb(0.30f, 0.9539f, 0f)
        assertEquals(
            MotivoIdentidad.CARA_NO_COINCIDE,
            PoliticaIdentidad.reconocer(registro, caraBaja, voz).motivo
        )
    }

    @Test
    fun `cara sola no abre el Maestro`() {
        val r = PoliticaIdentidad.reconocer(registroValido(), emb(1f, 0f, 0f), null)
        assertEquals(ModoAcceso.INVITADO, r.modo)
        assertEquals(MotivoIdentidad.FALTA_VOZ, r.motivo)
    }

    @Test
    fun `voz sola no abre el Maestro`() {
        val r = PoliticaIdentidad.reconocer(registroValido(), null, emb(0f, 1f, 0f))
        assertEquals(ModoAcceso.INVITADO, r.modo)
        assertEquals(MotivoIdentidad.FALTA_CARA, r.motivo)
    }

    @Test
    fun `sin registro siempre invitado`() {
        val r = PoliticaIdentidad.reconocer(null, emb(1f, 0f, 0f), emb(0f, 1f, 0f))
        assertEquals(ModoAcceso.INVITADO, r.modo)
        assertEquals(MotivoIdentidad.SIN_REGISTRO, r.motivo)
    }

    @Test
    fun `otra cara u otra voz quedan invitados`() {
        val registro = registroValido()
        val otraCara = PoliticaIdentidad.reconocer(registro, emb(0f, 0f, 1f), emb(0f, 1f, 0f))
        assertEquals(ModoAcceso.INVITADO, otraCara.modo)
        assertEquals(MotivoIdentidad.CARA_NO_COINCIDE, otraCara.motivo)
        val otraVoz = PoliticaIdentidad.reconocer(registro, emb(1f, 0f, 0f), emb(0f, 0f, 1f))
        assertEquals(ModoAcceso.INVITADO, otraVoz.modo)
        assertEquals(MotivoIdentidad.VOZ_NO_COINCIDE, otraVoz.motivo)
    }

    @Test
    fun `muestra invalida o de otra dimension nunca coincide`() {
        val registro = registroValido()
        val nan = PoliticaIdentidad.reconocer(
            registro, emb(Float.NaN, 0f, 0f), emb(0f, 1f, 0f)
        )
        assertEquals(ModoAcceso.INVITADO, nan.modo)
        assertEquals(-1f, similitudCoseno(emb(1f, 0f), emb(1f, 0f, 0f)), 0.001f)
        assertEquals(-1f, similitudCoseno(emb(0f, 0f), emb(1f, 0f)), 0.001f)
    }

    @Test
    fun `menor nunca se registra`() {
        val r = PoliticaIdentidad.crearRegistro(
            listOf(emb(1f, 0f), emb(1f, 0f), emb(1f, 0f)),
            listOf(emb(0f, 1f), emb(0f, 1f), emb(0f, 1f)),
            consentimientoExpreso = true,
            declaraMayoriaEdad = false,
            ahoraMs = 0L
        )
        assertTrue(r is ResultadoRegistro.Error)
        assertEquals(
            MotivoIdentidad.MENOR_NO_SE_REGISTRA,
            (r as ResultadoRegistro.Error).motivo
        )
    }

    @Test
    fun `sin consentimiento no hay registro`() {
        val r = PoliticaIdentidad.crearRegistro(
            listOf(emb(1f, 0f), emb(1f, 0f), emb(1f, 0f)),
            listOf(emb(0f, 1f), emb(0f, 1f), emb(0f, 1f)),
            consentimientoExpreso = false,
            declaraMayoriaEdad = true,
            ahoraMs = 0L
        )
        assertEquals(
            MotivoIdentidad.SIN_CONSENTIMIENTO,
            (r as ResultadoRegistro.Error).motivo
        )
    }

    @Test
    fun `pocas muestras o muestras de dos personas no registran`() {
        val pocas = PoliticaIdentidad.crearRegistro(
            listOf(emb(1f, 0f)),
            listOf(emb(0f, 1f), emb(0f, 1f), emb(0f, 1f)),
            true, true, 0L
        )
        assertEquals(
            MotivoIdentidad.MUESTRAS_INSUFICIENTES,
            (pocas as ResultadoRegistro.Error).motivo
        )
        val dosPersonas = PoliticaIdentidad.crearRegistro(
            listOf(emb(1f, 0f, 0f), emb(0f, 1f, 0f), emb(0f, 0f, 1f)),
            listOf(emb(0f, 1f, 0f), emb(0f, 1f, 0f), emb(0f, 1f, 0f)),
            true, true, 0L
        )
        assertEquals(
            MotivoIdentidad.MUESTRAS_INCONSISTENTES,
            (dosPersonas as ResultadoRegistro.Error).motivo
        )
    }

    @Test
    fun `la sesion empieza invitada, sube a dueno y caduca`() {
        var ahora = 0L
        val sesion = SesionIdentidad { ahora }
        assertEquals(ModoAcceso.INVITADO, sesion.modo())
        assertFalse(sesion.puedeVerMaestro())
        assertFalse(sesion.puedeGuardar())

        val dueno = PoliticaIdentidad.reconocer(registroValido(), emb(1f, 0f, 0f), emb(0f, 1f, 0f))
        sesion.aplicar(dueno)
        assertEquals(ModoAcceso.DUENO, sesion.modo())
        assertTrue(sesion.puedeVerMaestro())
        assertTrue(sesion.puedeGuardar())

        ahora = PoliticaIdentidad.DURACION_SESION_MS + 1
        assertEquals(ModoAcceso.INVITADO, sesion.modo())
        assertFalse(sesion.puedeVerMaestro())
    }

    @Test
    fun `un reconocimiento invitado cierra la sesion de dueno`() {
        val sesion = SesionIdentidad { 0L }
        sesion.aplicar(
            PoliticaIdentidad.reconocer(registroValido(), emb(1f, 0f, 0f), emb(0f, 1f, 0f))
        )
        assertEquals(ModoAcceso.DUENO, sesion.modo())
        sesion.aplicar(PoliticaIdentidad.reconocer(null, null, null))
        assertEquals(ModoAcceso.INVITADO, sesion.modo())
    }

    @Test
    fun `el recolector exige tres y tres muestras validas`() {
        val recolector = RecolectorRegistro()
        assertFalse(recolector.agregarCara(emb(Float.NaN, 0f)))
        repeat(3) { assertTrue(recolector.agregarCara(emb(1f, 0f, 0f))) }
        assertFalse(recolector.listo())
        repeat(3) { assertTrue(recolector.agregarVoz(emb(0f, 1f, 0f))) }
        assertTrue(recolector.listo())
        // Otra dimensión no se mezcla con las ya juntadas.
        assertFalse(recolector.agregarCara(emb(1f, 0f)))
        assertTrue(recolector.construir(true, true, 5L) is ResultadoRegistro.Exito)
    }

    @Test
    fun `codec guarda y recupera, y lo corrupto es sin registro`() {
        val registro = registroValido()
        val recuperado = CodecRegistro.decodificar(CodecRegistro.codificar(registro))
        assertNotNull(recuperado)
        assertEquals(registro.consentimientoMs, recuperado!!.consentimientoMs)
        assertTrue(similitudCoseno(registro.centroideCara, recuperado.centroideCara) > 0.999f)
        assertNull(CodecRegistro.decodificar("basura"))
        assertNull(CodecRegistro.decodificar(""))
        assertNull(
            CodecRegistro.decodificar(
                "registro-biometrico-v1\n1\n3\n3\nNaN,0\n0,1"
            )
        )
    }
}
