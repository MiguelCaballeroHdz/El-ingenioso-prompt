
package com.xalapa.gateboxlauncher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LauncherScreen() {
    var personaje by remember { mutableStateOf("quijote") } // quijote, dulcinea, mist
    var modoCeroApps by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A0A))) {
        // Live2DView(personaje) - Sprint 1
        Text("Personaje activo: $personaje - Estado IDLE 60FPS", color = Color(0xFFD4AF37))
        
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Bottom) {
            // Botón ajustes - visible siempre, dice "abre ajustes" por voz también
            Button(onClick = { /* abre pergamino ajustes */ }) { Text("Ajustes") }
            if(!modoCeroApps) {
                // Dock de apps reales - si modoCeroApps=false
                Row { Text("Dock apps aquí", color = Color.White) }
            }
        }
    }
}
