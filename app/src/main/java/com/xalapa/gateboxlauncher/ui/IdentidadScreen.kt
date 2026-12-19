package com.xalapa.gateboxlauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xalapa.gateboxlauncher.R
import com.xalapa.gateboxlauncher.domain.identidad.ModoAcceso
import com.xalapa.gateboxlauncher.domain.identidad.MotivoIdentidad

/**
 * Sprint 2 — Pantalla de identidad (V2 §8 y §12).
 *
 * Muestra el modo real (dueño/invitado), el consentimiento expreso y la
 * declaración de mayoría de edad antes de registrar, el avance de
 * muestras (3 de cara + 3 de voz), el reconocimiento de la sesión
 * despierta y el botón de borrar los datos biométricos. Si falta el
 * modelo de embeddings, lo dice claro: no se simula reconocimiento.
 */
@Composable
fun IdentidadScreen(
    modo: ModoAcceso,
    hayRegistro: Boolean,
    mensaje: String,
    consentimiento: Boolean,
    mayoriaEdad: Boolean,
    muestrasCara: Int,
    muestrasVoz: Int,
    muestrasNecesarias: Int,
    puedeGuardarRegistro: Boolean,
    onConsentimiento: (Boolean) -> Unit,
    onMayoriaEdad: (Boolean) -> Unit,
    onRegistrarCara: () -> Unit,
    onRegistrarVoz: () -> Unit,
    onGuardarRegistro: () -> Unit,
    onReconocerme: () -> Unit,
    onMedir: () -> Unit,
    onCerrarSesion: () -> Unit,
    onBorrarDatos: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.identidad_titulo), color = Color(0xFFD4AF37))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(
                if (modo == ModoAcceso.DUENO) R.string.identidad_modo_dueno
                else R.string.identidad_modo_invitado
            ),
            color = Color.White
        )
        Text(
            stringResource(
                if (hayRegistro) R.string.identidad_con_registro
                else R.string.identidad_sin_registro
            ),
            color = Color.White
        )
        if (mensaje.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(mensaje, color = Color(0xFFFFD54F))
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.identidad_consentimiento_texto), color = Color.White)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = consentimiento, onCheckedChange = onConsentimiento)
            Text(stringResource(R.string.identidad_consentimiento), color = Color.White)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = mayoriaEdad, onCheckedChange = onMayoriaEdad)
            Text(stringResource(R.string.identidad_mayoria_edad), color = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(
                R.string.identidad_muestras,
                muestrasCara, muestrasNecesarias, muestrasVoz, muestrasNecesarias
            ),
            color = Color.White
        )
        Row {
            Button(onClick = onRegistrarCara) {
                Text(stringResource(R.string.identidad_registrar_cara))
            }
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Button(onClick = onRegistrarVoz) {
                Text(stringResource(R.string.identidad_registrar_voz))
            }
        }
        Button(onClick = onGuardarRegistro, enabled = puedeGuardarRegistro) {
            Text(stringResource(R.string.identidad_guardar_registro))
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onReconocerme) {
            Text(stringResource(R.string.identidad_reconocerme))
        }
        // Calibración: mide puntajes contra el registro sin abrir sesión.
        Button(onClick = onMedir) {
            Text(stringResource(R.string.identidad_medir))
        }
        Text(stringResource(R.string.identidad_calibracion_texto), color = Color.Gray)
        if (modo == ModoAcceso.DUENO) {
            Button(onClick = onCerrarSesion) {
                Text(stringResource(R.string.identidad_cerrar_sesion))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (hayRegistro) {
            Button(onClick = onBorrarDatos) {
                Text(stringResource(R.string.identidad_borrar_datos))
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(stringResource(R.string.identidad_licencias_modelos), color = Color.Gray)
        Button(onClick = onVolver) { Text(stringResource(R.string.volver)) }
    }
}

/** Texto claro para cada motivo: el compañero dice por qué es invitado. */
fun textoMotivo(motivo: MotivoIdentidad): String = when (motivo) {
    MotivoIdentidad.DUENO_CARA_Y_VOZ -> "Te reconozco: cara y voz coinciden. Modo dueño."
    MotivoIdentidad.SIN_REGISTRO -> "No te reconozco: todavía no hay registro. Hablo contigo como invitado."
    MotivoIdentidad.FALTA_CARA -> "No te reconozco: falta la muestra de cara. Modo invitado."
    MotivoIdentidad.FALTA_VOZ -> "No te reconozco: falta la muestra de voz. Modo invitado."
    MotivoIdentidad.CARA_NO_COINCIDE -> "No te reconozco: la cara no coincide. Modo invitado."
    MotivoIdentidad.VOZ_NO_COINCIDE -> "No te reconozco: la voz no coincide. Modo invitado."
    MotivoIdentidad.MUESTRA_INVALIDA -> "La muestra no sirvió. Modo invitado."
    MotivoIdentidad.SIN_CONSENTIMIENTO -> "Sin consentimiento expreso no se registra nada."
    MotivoIdentidad.MENOR_NO_SE_REGISTRA -> "Los menores nunca se registran: solo modo invitado."
    MotivoIdentidad.MUESTRAS_INSUFICIENTES -> "Faltan muestras: se necesitan 3 de cara y 3 de voz."
    MotivoIdentidad.MUESTRAS_INCONSISTENTES ->
        "Las muestras no se parecen entre sí: ¿había otra persona? No se guardó nada."
    MotivoIdentidad.SESION_CADUCADA -> "La sesión de dueño caducó. Modo invitado."
}
