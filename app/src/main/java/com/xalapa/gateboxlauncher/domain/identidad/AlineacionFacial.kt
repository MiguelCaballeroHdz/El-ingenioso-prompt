package com.xalapa.gateboxlauncher.domain.identidad

import kotlin.math.floor

/**
 * Integración SFace — alineación facial por 5 landmarks (2026-12-11).
 *
 * SFace (como todo modelo de embeddings de cara serio) NO acepta la foto
 * completa escalada: espera el rostro recortado y alineado a 112×112 con
 * los ojos/nariz/boca en posiciones fijas (plantilla de OpenCV
 * FaceRecognizerSF::alignCrop, la misma familia ArcFace). Sin esta
 * alineación, las métricas publicadas del modelo no aplican.
 *
 * Orden de puntos esperado (el de YuNet/OpenCV, lados DEL SUJETO):
 *   0 ojo derecho del sujeto (queda a la izquierda en la imagen)
 *   1 ojo izquierdo del sujeto
 *   2 punta/base de la nariz
 *   3 comisura derecha de la boca del sujeto
 *   4 comisura izquierda de la boca del sujeto
 * ML Kit nombra izquierda/derecha relativos al sujeto, así que el mapeo
 * es directo: RIGHT_EYE→0, LEFT_EYE→1, NOSE_BASE→2, MOUTH_RIGHT→3,
 * MOUTH_LEFT→4. Matiz honesto: ML Kit da la BASE de la nariz y la
 * plantilla espera la PUNTA; es un desplazamiento chico y constante que
 * la calibración en el POCO debe absorber. Se anota para revisión.
 *
 * Todo es puro (sin Android) para probarlo con datos sintéticos: la
 * transformación de similitud (escala+rotación+traslación, sin espejo)
 * por mínimos cuadrados y el remuestreo bilineal inverso.
 */
data class Punto2D(val x: Float, val y: Float)

/** Transformación de similitud: destino = [a -b; b a] · origen + (tx, ty). */
data class TransformacionSimilitud(val a: Double, val b: Double, val tx: Double, val ty: Double) {
    fun aplicar(p: Punto2D): Punto2D = Punto2D(
        (a * p.x - b * p.y + tx).toFloat(),
        (b * p.x + a * p.y + ty).toFloat()
    )

    /** Inversa, o null si la escala es cero (puntos degenerados). */
    fun inversa(): TransformacionSimilitud? {
        val det = a * a + b * b
        if (det <= 1e-12) return null
        val ia = a / det
        val ib = -b / det
        return TransformacionSimilitud(
            ia, ib,
            -(ia * tx - ib * ty),
            -(ib * tx + ia * ty)
        )
    }
}

object AlineacionFacial {
    const val LADO = 112

    /** Plantilla destino 112×112 de OpenCV FaceRecognizerSF (alignCrop). */
    val PLANTILLA: List<Punto2D> = listOf(
        Punto2D(38.2946f, 51.6963f),
        Punto2D(73.5318f, 51.5014f),
        Punto2D(56.0252f, 71.7366f),
        Punto2D(41.5493f, 92.3655f),
        Punto2D(70.7299f, 92.2041f)
    )

    /**
     * Ajusta la similitud origen→plantilla por mínimos cuadrados
     * (equivalente a Umeyama sin reflexión). Null si los puntos no son 5,
     * no son finitos o están degenerados (todos iguales): fail-closed.
     */
    fun ajustar(puntos: List<Punto2D>): TransformacionSimilitud? {
        if (puntos.size != 5) return null
        if (puntos.any { !it.x.isFinite() || !it.y.isFinite() }) return null
        val mx = puntos.fold(0.0) { acc, p -> acc + p.x } / 5
        val my = puntos.fold(0.0) { acc, p -> acc + p.y } / 5
        val dx = PLANTILLA.fold(0.0) { acc, p -> acc + p.x } / 5
        val dy = PLANTILLA.fold(0.0) { acc, p -> acc + p.y } / 5
        var numeradorA = 0.0
        var numeradorB = 0.0
        var denominador = 0.0
        for (i in 0 until 5) {
            val sx = puntos[i].x - mx
            val sy = puntos[i].y - my
            val tx = PLANTILLA[i].x - dx
            val ty = PLANTILLA[i].y - dy
            // (a + i·b) = Σ destino·conj(origen) / Σ |origen|²
            numeradorA += tx * sx + ty * sy
            numeradorB += ty * sx - tx * sy
            denominador += sx * sx + sy * sy
        }
        if (denominador <= 1e-9) return null
        val a = numeradorA / denominador
        val b = numeradorB / denominador
        if (a * a + b * b <= 1e-12) return null
        return TransformacionSimilitud(
            a, b,
            dx - (a * mx - b * my),
            dy - (b * mx + a * my)
        )
    }

    /**
     * Produce la entrada SFace: FloatArray NCHW [1,3,112,112] en RGB
     * 0–255 (la normalización va dentro del grafo ONNX; NO es [-1,1]).
     * [pixeles] son píxeles ARGB de la foto en memoria (ancho×alto).
     * Fuera de la foto se rellena con negro. Null si algo no cuadra.
     */
    fun entradaSFace(pixeles: IntArray, ancho: Int, alto: Int, puntos: List<Punto2D>): FloatArray? {
        if (ancho <= 0 || alto <= 0 || pixeles.size < ancho * alto) return null
        val inversa = ajustar(puntos)?.inversa() ?: return null
        val salida = FloatArray(3 * LADO * LADO)
        for (y in 0 until LADO) {
            for (x in 0 until LADO) {
                val origen = inversa.aplicar(Punto2D(x.toFloat(), y.toFloat()))
                val rgb = muestrearBilineal(pixeles, ancho, alto, origen.x, origen.y)
                val indice = y * LADO + x
                salida[indice] = rgb[0]
                salida[LADO * LADO + indice] = rgb[1]
                salida[2 * LADO * LADO + indice] = rgb[2]
            }
        }
        return salida
    }

    private fun muestrearBilineal(
        pixeles: IntArray, ancho: Int, alto: Int, x: Float, y: Float
    ): FloatArray {
        if (x < -1f || y < -1f || x > ancho || y > alto) return floatArrayOf(0f, 0f, 0f)
        val x0 = floor(x.toDouble()).toInt()
        val y0 = floor(y.toDouble()).toInt()
        val fx = x - x0
        val fy = y - y0
        val resultado = FloatArray(3)
        for (dy in 0..1) {
            for (dx in 0..1) {
                val px = x0 + dx
                val py = y0 + dy
                val peso = (if (dx == 0) 1f - fx else fx) * (if (dy == 0) 1f - fy else fy)
                if (peso == 0f) continue
                if (px in 0 until ancho && py in 0 until alto) {
                    val pixel = pixeles[py * ancho + px]
                    resultado[0] += peso * ((pixel shr 16) and 0xFF)
                    resultado[1] += peso * ((pixel shr 8) and 0xFF)
                    resultado[2] += peso * (pixel and 0xFF)
                }
            }
        }
        return resultado
    }
}
