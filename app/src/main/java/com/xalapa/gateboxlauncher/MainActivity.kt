
package com.xalapa.gateboxlauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.xalapa.gateboxlauncher.ui.LauncherScreen
import com.xalapa.gateboxlauncher.core.PermissionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PermissionManager(this).requestAllOnInstall()
        setContent { LauncherScreen() }
    }
}
