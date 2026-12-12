package com.xalapa.gateboxlauncher.domain.identidad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Integración SFace — Tests de la alineación por 5 landmarks con datos
 * sintéticos. Protegen que la plantilla se respete y que los puntos
 * degenerados fallen cerrados (null = invitado), nunca una cara inventada.
 */
class AlineacionFacialTest {

    @Test
    fun `puntos ya en la plantilla dan transformacion identidad`() {
        val t = AlineacionFacial.ajustar(AlineacionFacial.PLANTILLA)
        assertNotNull(t)
        assertEquals(1.0, t!!.a, 1e-6)
        assertEquals(0.0, t.b, 1e-6)
        assertEquals(0.0, t.tx, 1e-4)
        assertEquals(0.0, t.ty, 1e-4)
    }

    @Test
    fun `escala rotacion y traslacion se recuperan`() {
        // Transformación conocida aplicada a la plantilla: el ajuste debe
        // invertirla y devolver cada punto a su lugar de la plantilla.
        val conocida = TransformacionSimilitud(a = 1.732, b = 1.0, tx = 40.0, ty = -15.0)
        val movidos = AlineacionFacial.PLANTILLA.map { conocida.aplicar(it) }
        val ajuste = AlineacionFacial.ajustar(movidos)
        assertNotNull(ajuste)
        for (i in 0 until 5) {
            val vuelta = ajuste!!.aplicar(movidos[i])
            assertEquals(AlineacionFacial.PLANTILLA[i].x.toDouble(), vuelta.x.toDouble(), 0.01)
            assertEquals(AlineacionFacial.PLANTILLA[i].y.toDouble(), vuelta.y.toDouble(), 0.01)
        }
    }

    @Test
    fun `puntos degenerados o invalidos fallan cerrados`() {
        assertNull(AlineacionFacial.ajustar(List(5) { Punto2D(10f, 10f) }))
        assertNull(AlineacionFacial.ajustar(AlineacionFacial.PLANTILLA.drop(1)))
        assertNull(
            AlineacionFacial.ajustar(
                AlineacionFacial.PLANTILLA.toMutableList().also { it[2] = Punto2D(Float.NaN, 0f) }
            )
        )
        assertNull(AlineacionFacial.entradaSFace(IntArray(100), 10, 10, List(5) { Punto2D(1f, 1f) }))
        assertNull(AlineacionFacial.entradaSFace(IntArray(0), 0, 0, AlineacionFacial.PLANTILLA))
    }

    @Test
    fun `entrada SFace es NCHW RGB 0 a 255 y respeta la posicion`() {
        // Foto sintética 224×224: mitad izquierda roja, mitad derecha azul.
        // Landmarks = plantilla ×2, así que la salida 112×112 debe quedar
        // roja a la izquierda y azul a la derecha, en canales separados.
        val ancho = 224
        val alto = 224
        val rojo = (0xFF shl 24) or (255 shl 16)
        val azul = (0xFF shl 24) or 255
        val pixeles = IntArray(ancho * alto) { i -> if (i % ancho < ancho / 2) rojo else azul }
        val puntos = AlineacionFacial.PLANTILLA.map { Punto2D(it.x * 2, it.y * 2) }
        val entrada = AlineacionFacial.entradaSFace(pixeles, ancho, alto, puntos)
        assertNotNull(entrada)
        assertEquals(3 * 112 * 112, entrada!!.size)
        val lado = AlineacionFacial.LADO
        fun canal(c: Int, x: Int, y: Int) = entrada[c * lado * lado + y * lado + x]
        // Lejos de la frontera para no pelear con el bilineal.
        assertTrue(canal(0, 10, 56) > 250f)   // R izquierda
        assertTrue(canal(2, 10, 56) < 5f)     // B izquierda
        assertTrue(canal(0, 100, 56) < 5f)    // R derecha
        assertTrue(canal(2, 100, 56) > 250f)  // B derecha
        assertTrue(entrada.all { it in 0f..255f })
    }

    @Test
    fun `un rostro desplazado cae sobre la plantilla`() {
        // Degradado horizontal: el valor R crece con x. Con landmarks
        // desplazados +50 en x, el centro de la salida debe muestrear
        // cerca de x=106 de la foto (56 de plantilla + 50).
        val ancho = 300
        val alto = 200
        val pixeles = IntArray(ancho * alto) { i ->
            val x = i % ancho
            (0xFF shl 24) or (x.coerceAtMost(255) shl 16)
        }
        val puntos = AlineacionFacial.PLANTILLA.map { Punto2D(it.x + 50f, it.y + 20f) }
        val entrada = AlineacionFacial.entradaSFace(pixeles, ancho, alto, puntos)!!
        val centro = entrada[56 * AlineacionFacial.LADO + 56]
        assertTrue("centro=$centro", abs(centro - 106f) < 2f)
    }
}
