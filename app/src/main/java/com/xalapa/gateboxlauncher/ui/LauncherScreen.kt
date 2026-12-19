package com.xalapa.gateboxlauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xalapa.gateboxlauncher.R
import com.xalapa.gateboxlauncher.domain.agent.Estado
import com.xalapa.gateboxlauncher.ui.avatar.AvatarView
import com.xalapa.gateboxlauncher.ui.avatar.nombreGesto

/**
 * Sprint 0 — Pantalla del launcher.
 * - 0.2: botón de salida siempre visible + aviso de modo seguro (3 crashes en 1 min).
 * - 0.3: el botón Ajustes navega de verdad a la pantalla de ajustes.
 * - 0.4: en horizontal el layout cambia a fila (texto a la izquierda, botones a la derecha).
 * - 0.5: el estado que se muestra es real: permisos concedidos de verdad y modo discreto
 *   de verdad. Ya no dice "60FPS" sin medir nada.
 * - Modo discreto: solo texto, sin adornos.
 * - Sprint 1: el avatar con los 5 gestos del V2 §5 (respira, parpadea, cambia
 *   de gesto al tocarlo). En modo discreto no se muestra.
 * - Sprint 2: el modo de identidad real (dueño/invitado) siempre visible y
 *   botón Identidad. Por defecto invitado: el Maestro no se abre sin
 *   reconocimiento cara+voz (V2 §8).
 * - Sprint 3: entrada de texto SIEMPRE disponible (V2 §11: en ruido la
 *   voz falla) + botón Hablar (Vosk local) + respuesta del compañero y
 *   estado honesto de los modelos. Escribir o hablar no concede
 *   identidad: eso sigue siendo cara+voz.
 */
@Composable
fun LauncherScreen(
    modoDiscreto: Boolean,
    modoCeroApps: Boolean,
    horizontal: Boolean,
    permisosConcedidos: Int,
    permisosTotales: Int,
    permisosPermanentes: List<String>,
    modoSeguro: Boolean,
    estadoAvatar: Estado,
    personaje: String,
    identidadTexto: String,
    respuestaCompanero: String,
    estadoModelosTexto: String,
    textoEntrada: String,
    escuchando: Boolean,
    onTextoEntrada: (String) -> Unit,
    onEnviarTexto: () -> Unit,
    onHablar: () -> Unit,
    onAvatarClick: () -> Unit,
    onAvatarLongClick: () -> Unit = {},
    onIdentidad: () -> Unit,
    onAjustes: () -> Unit,
    onSalir: () -> Unit,
    onAbrirAjustesSistema: () -> Unit,
    onReintentarSeguro: () -> Unit
) {
    // Sprint 1: el personaje activo lo lleva AnimadorAvatar (parámetro
    // `personaje`); el selector de personaje es Sprint 6 / ajustes.
    val estadoPermisos = if (permisosConcedidos >= permisosTotales) {
        stringResource(R.string.estado_listo)
    } else {
        stringResource(R.string.estado_faltan_permisos, permisosConcedidos, permisosTotales)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A0A))) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            if (modoSeguro) {
                // 0.2: aviso de modo seguro. No se esconde solo: el usuario decide.
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF4A0000))
                        .padding(12.dp)
                ) {
                    Text(stringResource(R.string.modo_seguro_titulo), color = Color.White)
                    Text(stringResource(R.string.modo_seguro_texto), color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        Button(onClick = onAbrirAjustesSistema) {
                            Text(stringResource(R.string.abrir_ajustes_inicio))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onReintentarSeguro) {
                            Text(stringResource(R.string.reintentar))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!modoDiscreto) {
                // Sprint 1: avatar con los 5 gestos. Tocar el avatar recorre
                // los gestos (prueba en el teléfono, ver SPRINT-1-GESTOS.md).
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarView(
                        estado = estadoAvatar,
                        personaje = personaje,
                        onClick = onAvatarClick,
                        onLongClick = onAvatarLongClick,
                        modifier = Modifier.size(200.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.gesto_actual, nombreGesto(estadoAvatar)),
                        color = Color(0xFFD4AF37)
                    )
                    Text(
                        stringResource(R.string.gesto_toca_avatar),
                        color = Color.White
                    )
                    Text(
                        stringResource(R.string.gesto_manten_avatar),
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (!modoDiscreto) {
                Text(
                    stringResource(R.string.personaje_activo, personaje),
                    color = Color(0xFFD4AF37)
                )
            }
            Text(estadoPermisos, color = Color.White)
            // Sprint 2: modo de identidad siempre a la vista.
            Text(identidadTexto, color = Color(0xFFD4AF37))
            if (permisosPermanentes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(R.string.permisos_bloqueados), color = Color(0xFFFF8A80))
                Button(onClick = onAbrirAjustesSistema) {
                    Text(stringResource(R.string.abrir_ajustes_sistema))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // Sprint 3: conversación. Texto siempre disponible + voz local.
            Text(stringResource(R.string.conversacion_titulo), color = Color(0xFFD4AF37))
            if (respuestaCompanero.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(respuestaCompanero, color = Color.White)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(estadoModelosTexto, color = Color(0xFF9E9E9E))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = textoEntrada,
                onValueChange = onTextoEntrada,
                placeholder = { Text(stringResource(R.string.conversacion_entrada)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(onClick = onEnviarTexto) {
                    Text(stringResource(R.string.conversacion_enviar))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onHablar) {
                    Text(
                        stringResource(
                            if (escuchando) R.string.conversacion_detener
                            else R.string.conversacion_hablar
                        )
                    )
                }
                if (escuchando) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.conversacion_escuchando), color = Color.White)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (horizontal) {
                // 0.4: en horizontal, botones en fila.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!modoCeroApps) {
                        Text(stringResource(R.string.dock_sprint6), color = Color.White)
                    }
                    Row {
                        Button(onClick = onIdentidad) { Text(stringResource(R.string.identidad_boton)) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onAjustes) { Text(stringResource(R.string.ajustes)) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onSalir) { Text(stringResource(R.string.salir)) }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (!modoCeroApps) {
                        Text(stringResource(R.string.dock_sprint6), color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row {
                        Button(onClick = onIdentidad) { Text(stringResource(R.string.identidad_boton)) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onAjustes) { Text(stringResource(R.string.ajustes)) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onSalir) { Text(stringResource(R.string.salir)) }
                    }
                }
            }
        }
    }
}
