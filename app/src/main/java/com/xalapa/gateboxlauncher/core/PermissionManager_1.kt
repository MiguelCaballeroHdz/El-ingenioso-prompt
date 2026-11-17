
package com.xalapa.gateboxlauncher.core

import android.Manifest
import android.app.Activity
import androidx.core.app.ActivityCompat

class PermissionManager(private val activity: Activity) {
    fun requestAllOnInstall() {
        // Desde ya, al estilo launcher serio
        ActivityCompat.requestPermissions(activity, arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION
        ), 1001)
    }
}
