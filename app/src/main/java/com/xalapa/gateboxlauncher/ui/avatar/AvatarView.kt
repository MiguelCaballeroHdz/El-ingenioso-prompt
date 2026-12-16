package com.xalapa.gateboxlauncher.ui.avatar

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xalapa.gateboxlauncher.R
import androidx.compose.ui.res.stringResource
import com.xalapa.gateboxlauncher.domain.agent.Estado

/**
 * Sprint 1 — Avatar vectorial con los 5 gestos del V2 §5.
 *
 * NO es Live2D: no hay modelo .moc3 en el repo (ver SPRINT-1-GESTOS.md).
 * Es un busto dibujado con Canvas de Compose que cumple lo que el V2 pide
 * que se VEA: respira siempre (escala 1.00 → 1.025 en ciclo de 2 s, nunca
 * quieto más de 2 s), parpadea cada ~3.5 s, y cambia de pose por gesto:
 * - ESCUCHANDO: cabeza inclinada, mirada al frente.
 * - GUARDANDO: cabeza baja, mirada abajo (1 s, lo maneja AnimadorAvatar).
 * - PENSANDO: cabeza arriba, mirada arriba (cubre la espera del modelo).
 * - CONTESTANDO: boca que se abre y se cierra hablando.
 * - DURMIENDO: cabeza ladeada, ojos cerrados, luz baja y "Z z z".
 * - IDLE: solo respira y parpadea.
 *
 * Tocar el avatar recorre los gestos (prueba en el teléfono, ver
 * SPRINT-1-GESTOS.md). En modo discreto no se muestra: solo texto.
 */

data class ColoresAvatar(
    val primario: Color, // capucha / hombros (color del personaje)
    val fondo: Color, // fondo del círculo detrás del busto
    val piel: Color = Color(0xFFF2E3C9)
)

fun coloresPersonaje(personaje: String): ColoresAvatar = when (personaje.lowercase()) {
    "dulcinea" -> ColoresAvatar(
        primario = Color(0xFFE8A0B4),
        fondo = Color(0xFF3A2430)
    )
    "mist" -> ColoresAvatar(
        primario = Color(0xFF9B7ED9),
        fondo = Color(0xFF241B3A)
    )
    "numi" -> ColoresAvatar(
        primario = Color(0xFF2EC4B6),
        fondo = Color(0xFF0E2A2E)
    )
    else -> ColoresAvatar( // quijote (y cualquier nombre desconocido)
        primario = Color(0xFFD4AF37),
        fondo = Color(0xFF2A2410)
    )
}

@Composable
fun nombreGesto(estado: Estado): String = stringResource(
    when (estado) {
        Estado.IDLE -> R.string.gesto_idle
        Estado.ESCUCHANDO -> R.string.gesto_escuchando
        Estado.GUARDANDO -> R.string.gesto_guardando
        Estado.PENSANDO -> R.string.gesto_pensando
        Estado.CONTESTANDO -> R.string.gesto_contestando
        Estado.DURMIENDO -> R.string.gesto_durmiendo
    }
)

/**
 * Expresión ilustrada según el gesto, para cualquier personaje con
 * ilustraciones en assets/personajes/<id>/ (Numi en el PR #10; Quijote,
 * Dulcinea y Mist góticos anime 90 desde 2026-12-13).
 * Mapeo: reposo en IDLE/ESCUCHANDO (con parpadeo en el ciclo de parpadeo),
 * pensando en PENSANDO, hablando en CONTESTANDO, feliz en GUARDANDO
 * (guardado hecho) y parpadeo en DURMIENDO (ojos cerrados). ESCUCHANDO,
 * GUARDANDO y DURMIENDO no tienen ilustración propia: decisión anotada
 * para revisión.
 */
fun expresionAvatar(estado: Estado, parpadeando: Boolean): String = when (estado) {
    Estado.PENSANDO -> "pensando"
    Estado.CONTESTANDO -> "hablando"
    Estado.GUARDANDO -> "feliz"
    Estado.DURMIENDO -> "parpadeo"
    Estado.IDLE, Estado.ESCUCHANDO -> if (parpadeando) "parpadeo" else "reposo"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AvatarView(
    estado: Estado,
    personaje: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    val colores = coloresPersonaje(personaje)

    // Respiración: el avatar nunca se queda quieto más de 2 s (V2 §5).
    val respiracion = rememberInfiniteTransition(label = "respiracion")
    val escala by respiracion.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala"
    )

    // Parpadeo cada ~3.5 s: ojos cerrados solo al final del ciclo.
    val parpadeo = rememberInfiniteTransition(label = "parpadeo")
    val cicloParpadeo by parpadeo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ciclo"
    )
    val ojosAbiertos = when {
        estado == Estado.DURMIENDO -> 0.05f
        cicloParpadeo > 0.94f -> 0.12f
        else -> 1f
    }

    // Inclinación de cabeza por gesto (grados, animada).
    val anguloObjetivo = when (estado) {
        Estado.ESCUCHANDO -> -8f
        Estado.GUARDANDO -> 12f
        Estado.PENSANDO -> -6f
        Estado.CONTESTANDO -> 0f
        Estado.DURMIENDO -> 16f
        Estado.IDLE -> 0f
    }
    val angulo by animateFloatAsState(
        targetValue = anguloObjetivo,
        animationSpec = tween(400),
        label = "angulo"
    )

    // Boca hablando: se abre y cierra solo en CONTESTANDO.
    val habla = rememberInfiniteTransition(label = "habla")
    val bocaHablando by habla.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(280, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boca"
    )
    val aperturaBoca = if (estado == Estado.CONTESTANDO) bocaHablando else 0.12f

    // Mirada: arriba en PENSANDO, abajo en GUARDANDO, al frente en el resto.
    val miradaY = when (estado) {
        Estado.PENSANDO -> -1f
        Estado.GUARDANDO -> 1f
        else -> 0f
    }

    // Avatar ilustrado: si el personaje tiene ilustraciones en
    // assets/personajes/<id>/ (Numi en el PR #10; Quijote, Dulcinea y
    // Mist góticos desde 2026-12-13), se muestra la imagen del gesto;
    // si falta o no decodifica, se cae al busto vectorial de siempre.
    // Nunca truena por una imagen.
    val contexto = LocalContext.current
    val expresion = expresionAvatar(estado, cicloParpadeo > 0.94f)
    val bitmapIlustrado = remember(personaje, expresion) {
        runCatching {
            contexto.assets.open("personajes/${personaje.lowercase()}/$expresion.webp").use {
                BitmapFactory.decodeStream(it)
            }
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .size(200.dp)
            .clipToBounds()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmapIlustrado != null) {
            Image(
                bitmap = bitmapIlustrado.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .graphicsLayer {
                        scaleX = escala
                        scaleY = escala
                    }
            )
        } else Canvas(
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                }
        ) {
            val w = size.width
            val h = size.height
            val centro = Offset(w / 2f, h / 2f)
            val radioCabeza = w * 0.26f
            val centroCabeza = Offset(w / 2f, h * 0.40f)

            // Fondo: círculo con el color del personaje.
            drawCircle(color = colores.fondo, radius = w * 0.48f, center = centro)

            // Hombros / busto.
            drawRoundRect(
                color = colores.primario,
                topLeft = Offset(w * 0.18f, h * 0.72f),
                size = Size(w * 0.64f, h * 0.28f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.32f, w * 0.32f)
            )

            rotate(degrees = angulo, pivot = centroCabeza) {
                // Capucha: círculo del color del personaje.
                drawCircle(color = colores.primario, radius = radioCabeza, center = centroCabeza)
                // Cara: círculo marfil, un poco más chico y más abajo (deja banda de capucha arriba).
                drawCircle(
                    color = colores.piel,
                    radius = radioCabeza * 0.88f,
                    center = centroCabeza + Offset(0f, radioCabeza * 0.14f)
                )

                val separacionOjos = radioCabeza * 0.42f
                val ojosY = centroCabeza.y + radioCabeza * 0.10f + miradaY * radioCabeza * 0.12f
                val ojoAncho = radioCabeza * 0.13f
                val ojoAlto = radioCabeza * 0.16f * ojosAbiertos
                // Ojos.
                drawOval(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(centroCabeza.x - separacionOjos - ojoAncho, ojosY - ojoAlto),
                    size = Size(ojoAncho * 2f, (ojoAlto * 2f).coerceAtLeast(1f))
                )
                drawOval(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(centroCabeza.x + separacionOjos - ojoAncho, ojosY - ojoAlto),
                    size = Size(ojoAncho * 2f, (ojoAlto * 2f).coerceAtLeast(1f))
                )

                // Nariz: línea corta.
                drawLine(
                    color = Color(0xFFB09A72),
                    start = Offset(centroCabeza.x, centroCabeza.y + radioCabeza * 0.12f),
                    end = Offset(centroCabeza.x, centroCabeza.y + radioCabeza * 0.32f),
                    strokeWidth = w * 0.012f
                )

                // Boca: elipse que se abre al hablar; sonrisa si no.
                val bocaY = centroCabeza.y + radioCabeza * 0.52f
                if (estado == Estado.CONTESTANDO) {
                    drawOval(
                        color = Color(0xFF5A2E2E),
                        topLeft = Offset(
                            centroCabeza.x - radioCabeza * 0.16f,
                            bocaY - radioCabeza * 0.14f * aperturaBoca
                        ),
                        size = Size(
                            radioCabeza * 0.32f,
                            (radioCabeza * 0.28f * aperturaBoca).coerceAtLeast(1f)
                        )
                    )
                } else {
                    drawArc(
                        color = Color(0xFF5A2E2E),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(
                            centroCabeza.x - radioCabeza * 0.18f,
                            bocaY - radioCabeza * 0.10f
                        ),
                        size = Size(radioCabeza * 0.36f, radioCabeza * 0.20f),
                        style = Stroke(width = w * 0.012f)
                    )
                }
            }

            // DURMIENDO: baja la luz sobre todo el avatar.
            if (estado == Estado.DURMIENDO) {
                drawRect(color = Color.Black, alpha = 0.35f)
            }
        }

        if (estado == Estado.DURMIENDO) {
            Text(
                text = "Z z z",
                color = Color(0xFFD4AF37),
                fontSize = 20.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-16).dp, y = 12.dp)
            )
        }
    }
}
