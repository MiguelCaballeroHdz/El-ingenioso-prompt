package com.xalapa.gateboxlauncher.data.identidad

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.xalapa.gateboxlauncher.domain.identidad.AlineacionFacial
import com.xalapa.gateboxlauncher.domain.identidad.CalidadCara
import com.xalapa.gateboxlauncher.domain.identidad.CalidadCaraEntrada
import com.xalapa.gateboxlauncher.domain.identidad.CalidadVoz
import com.xalapa.gateboxlauncher.domain.identidad.CalidadVozResultado
import com.xalapa.gateboxlauncher.domain.identidad.Embedding
import com.xalapa.gateboxlauncher.domain.identidad.ExtractorCara
import com.xalapa.gateboxlauncher.domain.identidad.ExtractorVoz
import com.xalapa.gateboxlauncher.domain.identidad.FbankKaldi
import com.xalapa.gateboxlauncher.domain.identidad.Punto2D
import com.xalapa.gateboxlauncher.domain.identidad.VeredictoCalidad
import java.nio.FloatBuffer
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * Integración SFace + WeSpeaker, Ruta A (2026-12-11): un solo motor,
 * ONNX Runtime Android, para cara y voz. Miguel eligió la opción 1 de
 * INVESTIGACION-MODELOS-CARA-VOZ.md.
 *
 * Cara: ML Kit detecta rostro + 5 landmarks; la alineación pura
 * (AlineacionFacial) recorta a 112×112 sobre la plantilla y SFace
 * (assets/modelos/face_recognition_sface_2021dec.onnx, entrada RGB
 * 0–255 NCHW, salida 128-d) produce el embedding. Nunca se escala la
 * foto completa.
 *
 * Voz: captura AudioRecord 16 kHz de ~5 s, fbank Kaldi en Kotlin
 * (FbankKaldi, paridad probada contra torchaudio) + CMN, y WeSpeaker
 * ResNet34-LM (assets/modelos/wespeaker_en_voxceleb_resnet34_LM.onnx,
 * entrada [1, tramas, 80], salida 256-d).
 *
 * Los pesos NO van en git: se descargan de la fuente oficial con
 * scripts/descargar-modelos.* verificando SHA-256 (ver
 * INTEGRACION-MODELOS-CARA-VOZ.md y LICENCIAS-MODELOS.md). Sin pesos, o
 * con un archivo de tamaño distinto al fijado, el extractor se declara
 * no disponible y la sesión queda invitado: fail-closed, sin simular.
 * Ni la foto ni el audio se guardan en disco en ningún paso.
 */

/** Resultado del detector: calidad + los 5 puntos para alinear, si hay. */
data class AnalisisCara(val veredicto: VeredictoCalidad, val puntos: List<Punto2D>?)

class DetectorCaraMlKit {
    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.15f)
            .build()
    )

    /**
     * Calidad y landmarks del rostro en la foto en memoria. La foto no
     * se guarda. Los puntos salen en el orden de AlineacionFacial
     * (lados del sujeto: ojo derecho, ojo izquierdo, nariz, comisura
     * derecha, comisura izquierda); ML Kit nombra los lados relativos
     * al sujeto, así que el mapeo es directo.
     */
    suspend fun analizar(foto: Bitmap): AnalisisCara {
        // Tipo explícito (quinto fallo de primer build, 2026-12-13):
        // sin él, el compilador no infiere el retorno entre la lista
        // de rostros del éxito y la lista vacía del fallo, y rostro y
        // sus landmarks quedan sin tipo.
        val rostros: List<Face> = suspendCancellableCoroutine { continuacion ->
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
        var veredicto = CalidadCara.evaluar(entrada)
        var puntos: List<Punto2D>? = null
        if (rostros.size == 1 && rostro != null) {
            fun punto(tipo: Int): Punto2D? =
                rostro.getLandmark(tipo)?.position?.let { Punto2D(it.x, it.y) }
            val lista = listOf(
                punto(FaceLandmark.RIGHT_EYE),
                punto(FaceLandmark.LEFT_EYE),
                punto(FaceLandmark.NOSE_BASE),
                punto(FaceLandmark.MOUTH_RIGHT),
                punto(FaceLandmark.MOUTH_LEFT)
            )
            if (lista.all { it != null }) {
                puntos = lista.filterNotNull()
            } else if (veredicto.apta) {
                veredicto = VeredictoCalidad(
                    false,
                    listOf("No se ven bien los ojos, la nariz y la boca: busca mejor luz y mira de frente.")
                )
            }
        }
        return AnalisisCara(veredicto, puntos)
    }
}

/**
 * Base ONNX: sesión perezosa y cacheada, disponibilidad por existencia
 * y tamaño exacto del asset (el hash SHA-256 lo verifica el script de
 * descarga antes del build; aquí no se hashean 63 MB en cada arranque).
 * Cualquier error devuelve null: invitado.
 */
abstract class ExtractorOnnxBase(
    private val context: Context,
    private val archivo: String,
    private val tamanoEsperado: Long,
    private val nombreModelo: String
) {
    @Volatile
    private var sesion: OrtSession? = null

    @Volatile
    private var disponibleCache: Boolean? = null

    open fun disponible(): Boolean {
        disponibleCache?.let { return it }
        val ok = try {
            context.assets.openFd("modelos/$archivo").use { it.declaredLength == tamanoEsperado }
        } catch (e: Exception) {
            false
        }
        disponibleCache = ok
        return ok
    }

    open fun motivoNoDisponible(): String =
        "Falta el modelo $nombreModelo en la app (assets/modelos/$archivo) " +
            "o no es el archivo fijado. En la PC se baja con el script de " +
            "descarga de modelos antes de compilar. Sin modelo no se simula: modo invitado."

    protected fun sesion(): OrtSession? {
        sesion?.let { return it }
        if (!disponible()) return null
        return synchronized(this) {
            sesion ?: try {
                val bytes = context.assets.open("modelos/$archivo").use { it.readBytes() }
                val opciones = OrtSession.SessionOptions().apply {
                    setIntraOpNumThreads(2)
                    setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                }
                OrtEnvironment.getEnvironment().createSession(bytes, opciones)
                    .also { sesion = it }
            } catch (e: Exception) {
                null
            }
        }
    }

    /** Corre el modelo con una entrada float y devuelve la salida plana. */
    protected fun inferir(entrada: FloatArray, forma: LongArray, dimensionSalida: Int): Embedding? {
        val sesion = sesion() ?: return null
        return try {
            val entorno = OrtEnvironment.getEnvironment()
            val nombreEntrada = sesion.inputNames.firstOrNull() ?: return null
            OnnxTensor.createTensor(entorno, FloatBuffer.wrap(entrada), forma).use { tensor ->
                sesion.run(mapOf(nombreEntrada to tensor)).use { resultado ->
                    val salida = resultado.get(0) as? OnnxTensor ?: return null
                    val buffer = salida.floatBuffer ?: return null
                    if (buffer.remaining() != dimensionSalida) return null
                    val valores = FloatArray(dimensionSalida)
                    buffer.get(valores)
                    val embedding = Embedding(valores)
                    if (embedding.esValido()) embedding else null
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}

/** SFace: cara alineada 112×112 RGB 0–255 → embedding 128-d. */
class ExtractorCaraOnnx(context: Context) :
    ExtractorOnnxBase(context, ARCHIVO_MODELO, TAMANO_BYTES, "de cara SFace"), ExtractorCara {

    override fun disponible(): Boolean = super.disponible()
    override fun motivoNoDisponible(): String = super.motivoNoDisponible()

    override suspend fun extraer(foto: Bitmap, puntos: List<Punto2D>): Embedding? {
        if (!disponible()) return null
        return withContext(Dispatchers.Default) {
            try {
                val pixeles = IntArray(foto.width * foto.height)
                foto.getPixels(pixeles, 0, foto.width, 0, 0, foto.width, foto.height)
                val entrada = AlineacionFacial.entradaSFace(pixeles, foto.width, foto.height, puntos)
                    ?: return@withContext null
                inferir(
                    entrada,
                    longArrayOf(1, 3, AlineacionFacial.LADO.toLong(), AlineacionFacial.LADO.toLong()),
                    DIMENSION
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    companion object {
        const val ARCHIVO_MODELO = "face_recognition_sface_2021dec.onnx"
        const val TAMANO_BYTES = 38696353L
        const val DIMENSION = 128
        const val SHA256 = "0ba9fbfa01b5270c96627c4ef784da859931e02f04419c829e83484087c34e79"
    }
}

/** WeSpeaker ResNet34-LM: fbank [1, tramas, 80] → embedding 256-d. */
class ExtractorVozOnnx(context: Context) :
    ExtractorOnnxBase(context, ARCHIVO_MODELO, TAMANO_BYTES, "de voz WeSpeaker"), ExtractorVoz {

    override fun disponible(): Boolean = super.disponible()
    override fun motivoNoDisponible(): String = super.motivoNoDisponible()

    override suspend fun extraer(pcm: ShortArray, frecuenciaHz: Int): Embedding? {
        if (!disponible()) return null
        return withContext(Dispatchers.Default) {
            try {
                val fbank = FbankKaldi.extraer(pcm, frecuenciaHz) ?: return@withContext null
                val tramas = FbankKaldi.numeroTramas(pcm.size)
                inferir(
                    fbank,
                    longArrayOf(1, tramas.toLong(), FbankKaldi.BINS_MEL.toLong()),
                    DIMENSION
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    companion object {
        const val ARCHIVO_MODELO = "wespeaker_en_voxceleb_resnet34_LM.onnx"
        const val TAMANO_BYTES = 26530589L
        const val DIMENSION = 256
        const val SHA256 = "ce2c5db3fb2c438f1d58de35577c951bc27ea0d41ef74968de4a480a1a59e39b"
    }
}

/**
 * Captura de voz real con AudioRecord (solo en sesión despierta y con
 * permiso RECORD_AUDIO ya concedido; si falta, devuelve null y la sesión
 * queda invitado). El audio vive solo en memoria. La captura es de ~5 s:
 * el modelo de voz rinde mal con enunciados cortos (investigación).
 */
class CapturadorVoz(private val context: Context) {

    data class Captura(val pcm: ShortArray, val frecuenciaHz: Int, val calidad: CalidadVozResultado)

    suspend fun capturar(segundos: Int = SEGUNDOS_CAPTURA): Captura? {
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

    companion object {
        const val SEGUNDOS_CAPTURA = 5
    }
}
