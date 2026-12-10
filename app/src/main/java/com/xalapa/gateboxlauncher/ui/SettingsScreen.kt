package com.xalapa.gateboxlauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xalapa.gateboxlauncher.R
import com.xalapa.gateboxlauncher.core.SettingsStore
import kotlinx.coroutines.launch

/**
 * Sprint 0.3 — Pantalla de ajustes real.
 * - Estado de permisos de verdad + botón a los ajustes del sistema.
 * - Dos ajustes reales guardados en DataStore: modo discreto y modo cero apps.
 * - Acerca de: nombre, versión real del paquete y nota honesta de que el modelo
 *   local (Qwen) es Sprint 3, no Sprint 0.
 */
@Composable
fun SettingsScreen(
    store: SettingsStore,
    modoDiscreto: Boolean,
    modoCeroApps: Boolean,
    permisosConcedidos: Int,
    permisosTotales: Int,
    versionNombre: String,
    onVolver: () -> Unit,
    onAbrirAjustesSistema: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.ajustes), color = Color(0xFFD4AF37))
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.permisos), color = Color.White)
        Text(
            stringResource(R.string.estado_faltan_permisos, permisosConcedidos, permisosTotales),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onAbrirAjustesSistema) {
            Text(stringResource(R.string.abrir_ajustes_sistema))
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.modo_discreto),
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = modoDiscreto,
                onCheckedChange = { scope.launch { store.setModoDiscreto(it) } }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.modo_cero_apps),
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = modoCeroApps,
                onCheckedChange = { scope.launch { store.setModoCeroApps(it) } }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.acerca_de), color = Color.White)
        Text(
            stringResource(R.string.acerca_de_texto, versionNombre),
            color = Color.White
        )
        Text(stringResource(R.string.acerca_de_modelo), color = Color.White)

        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onVolver) { Text(stringResource(R.string.volver)) }
    }
}
