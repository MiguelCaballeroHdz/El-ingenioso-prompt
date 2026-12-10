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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xalapa.gateboxlauncher.R

/**
 * Sprint 0 — Pantalla del launcher.
 * - 0.2: botón de salida siempre visible + aviso de modo seguro (3 crashes en 1 min).
 * - 0.3: el botón Ajustes navega de verdad a la pantalla de ajustes.
 * - 0.4: en horizontal el layout cambia a fila (texto a la izquierda, botones a la derecha).
 * - 0.5: el estado que se muestra es real: permisos concedidos de verdad y modo discreto
 *   de verdad. Ya no dice "60FPS" sin medir nada.
 * - Modo discreto: solo texto, sin adornos.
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
    onAjustes: () -> Unit,
    onSalir: () -> Unit,
    onAbrirAjustesSistema: () -> Unit,
    onReintentarSeguro: () -> Unit
) {
    var personaje by remember { mutableStateOf("quijote") } // quijote, dulcinea, mist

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
                Text(
                    stringResource(R.string.personaje_activo, personaje),
                    color = Color(0xFFD4AF37)
                )
            }
            Text(estadoPermisos, color = Color.White)
            if (permisosPermanentes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(R.string.permisos_bloqueados), color = Color(0xFFFF8A80))
                Button(onClick = onAbrirAjustesSistema) {
                    Text(stringResource(R.string.abrir_ajustes_sistema))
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
                        Button(onClick = onAjustes) { Text(stringResource(R.string.ajustes)) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onSalir) { Text(stringResource(R.string.salir)) }
                    }
                }
            }
        }
    }
}
