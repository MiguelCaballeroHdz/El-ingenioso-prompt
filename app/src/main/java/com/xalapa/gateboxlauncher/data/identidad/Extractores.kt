package com.xalapa.gateboxlauncher.data.identidad

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.xalapa.gateboxlauncher.domain.identidad.CalidadCara
import com.xalapa.gateboxlauncher.domain.identidad.CalidadCaraEntrada
import com.xalapa.gateboxlauncher.domain.identidad.CalidadVoz
import com.xalapa.gateboxlauncher.domain.identidad.CalidadVozResultado
import com.xalapa.gateboxlauncher.domain.identidad.Embedding
import com.xalapa.gateboxlauncher.domain.identidad.ExtractorCara
import com.xalapa.gateboxlauncher.domain.identidad.ExtractorVoz
import com.xalapa.gateboxlauncher.domain.identidad.VeredictoCalidad
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter

/**
 * Sprint 2 — Sensores reales de identidad, con honestidad sobre el modelo.
 *
 * Cara: ML Kit (dependencia que ya estaba en el proyecto) detecta el
 * rostro y su calidad — eso SÍ es real hoy. Identificar (embedding) lo
 * hace un modelo TensorFlow Lite en assets/modelos/cara_embedding.tflite
 * cuando exista uno con licencia verificada; el contrato de entrada es
 * 112x112 RGB normalizado a [-1, 1] y la salida es el vector embedding.
 * Sin ese archivo, [ExtractorCaraTflite.disponible] es false y no se
 * simula ningún reconocimiento.
 *
 * Voz: la captura con AudioRecord y la puerta de calidad son reales hoy;
 * el embedding de voz espera su modelo (misma regla: sin modelo, null).
 * Ni la foto ni el audio se guardan en disco en ningún paso.
 */

class DetectorCaraMlKit {
    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.15f)
            .build()
    )

    /** Calidad del rostro en la foto en memoria. La foto no se guarda. */
    suspend fun evaluar(foto: Bitmap): VeredictoCalidad {
        val rostros = suspendCancellableCoroutine { continuacion ->
            detector.process(InputImage.fromBitmap(foto, 0))
                .addOnSuccessListener { continuacion.resume(it) }
                .addOnFailureListener { continuacion.resume(emptyList()) }
        }
        val rostro = rostros.firstOrNull()
        val entrada = CalidadCaraEntrada(
            rostrosDetectados = rostros.size,
            anchoRelativo = if (rostro != null && foto.width > 0) {
                rostro.boundingBox.width().toFloat() / foto.width
            } else {
                0f
            },
            anguloYGrados = rostro?.headEulerAngleY ?: 0f,
            anguloZGrados = rostro?.headEulerAngleZ ?: 0f,
            ojoIzquierdoAbierto = rostro?.leftEyeOpenProbability,
            ojoDerechoAbierto = rostro?.rightEyeOpenProbability
        )
        return CalidadCara.evaluar(entrada)
    }
}

class ExtractorCaraTflite(private val context: Context) : ExtractorCara {

    override fun disponible(): Boolean = try {
        context.assets.list("modelos")?.contains(ARCHIVO_MODELO) == true
    } catch (e: Exception) {
        false
    }

    override fun motivoNoDisponible(): String =
        "Todavía no hay modelo de reconocimiento de cara en la app " +
            "(assets/modelos/$ARCHIVO_MODELO). Sin modelo no se simula: modo invitado."

    override suspend fun extraer(foto: Bitmap): Embedding? {
        if (!disponible()) return null
        return withContext(Dispatchers.Default) {
            try {
                val interprete = Interpreter(cargarModelo())
                try {
                    val dimension = interprete.getOutputTensor(0).shape().last()
                    val entrada = prepararEntrada(foto)
                    val salida = Array(1) { FloatArray(dimension) }
                    interprete.run(entrada, salida)
                    val embedding = Embedding(salida[0])
                    if (embedding.esValido()) embedding else null
                } finally {
                    interprete.close()
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun cargarModelo(): ByteBuffer {
        val descriptor = context.assets.openFd("modelos/$ARCHIVO_MODELO")
        FileInputStream(descriptor.fileDescriptor).use { flujo ->
            return flujo.channel.map(
                FileChannel.MapMode.READ_ONLY,
                descriptor.startOffset,
                descriptor.declaredLength
            )
        }
    }

    private fun prepararEntrada(foto: Bitmap): ByteBuffer {
        val escalada = Bitmap.createScaledBitmap(foto, LADO, LADO, true)
        val buffer = ByteBuffer.allocateDirect(LADO * LADO * 3 * 4)
            .order(ByteOrder.nativeOrder())
        val pixeles = IntArray(LADO * LADO)
        escalada.getPixels(pixeles, 0, LADO, 0, 0, LADO, LADO)
        for (pixel in pixeles) {
            buffer.putFloat(((pixel shr 16) and 0xFF) / 127.5f - 1f)
            buffer.putFloat(((pixel shr 8) and 0xFF) / 127.5f - 1f)
            buffer.putFloat((pixel and 0xFF) / 127.5f - 1f)
        }
        buffer.rewind()
        return buffer
    }

    companion object {
        const val ARCHIVO_MODELO = "cara_embedding.tflite"
        const val LADO = 112
    }
}

/**
 * Captura de voz real con AudioRecord (solo en sesión despierta y con
 * permiso RECORD_AUDIO ya concedido; si falta, devuelve null y la sesión
 * queda invitado). El audio vive solo en memoria.
 */
class CapturadorVoz(private val context: Context) {

    data class Captura(val pcm: ShortArray, val frecuenciaHz: Int, val calidad: CalidadVozResultado)

    suspend fun capturar(segundos: Int = 3): Captura? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return null
        }
        return withContext(Dispatchers.IO) {
            val frecuencia = 16000
            val minimo = AudioRecord.getMinBufferSize(
                frecuencia, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            )
            if (minimo <= 0) return@withContext null
            val grabadora = try {
                @Suppress("MissingPermission")
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    frecuencia,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minimo, frecuencia * 2)
                )
            } catch (e: Exception) {
                return@withContext null
            }
            try {
                if (grabadora.state != AudioRecord.STATE_INITIALIZED) return@withContext null
                val total = frecuencia * segundos
                val pcm = ShortArray(total)
                var leidos = 0
                grabadora.startRecording()
                while (leidos < total) {
                    val n = grabadora.read(pcm, leidos, total - leidos)
                    if (n <= 0) break
                    leidos += n
                }
                val recorte = pcm.copyOf(leidos)
                Captura(recorte, frecuencia, CalidadVoz.analizar(recorte, frecuencia))
            } catch (e: Exception) {
                null
            } finally {
                try {
                    grabadora.stop()
                } catch (e: Exception) {
                    // Ya estaba detenida; nada que limpiar.
                }
                grabadora.release()
            }
        }
    }
}

/**
 * Embedding de voz: pendiente de modelo con licencia verificada, igual
 * que la cara. Devuelve null siempre (fail-closed) y dice por qué.
 */
class ExtractorVozPendiente : ExtractorVoz {
    override fun disponible(): Boolean = false
    override fun motivoNoDisponible(): String =
        "Todavía no hay modelo de huella de voz en la app. " +
            "La captura y la calidad de voz ya funcionan; sin modelo no se simula: modo invitado."
    override suspend fun extraer(pcm: ShortArray, frecuenciaHz: Int): Embedding? = null
}
