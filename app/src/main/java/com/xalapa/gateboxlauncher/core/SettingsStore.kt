package com.xalapa.gateboxlauncher.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ajustesDataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

/**
 * Sprint 0.3 — Ajustes persistentes (DataStore).
 * Dos ajustes reales: modo discreto (solo texto, sin voz ni animaciones) y modo cero apps
 * (el launcher no muestra dock). La pantalla de ajustes los lee y escribe aquí;
 * LauncherScreen los observa y se adapta. Sin valores inventados: el valor por
 * defecto de modo cero apps es true, como estaba en LauncherScreen.
 */
class SettingsStore(private val context: Context) {

    companion object {
        private val MODO_DISCRETO = booleanPreferencesKey("modo_discreto")
        private val MODO_CERO_APPS = booleanPreferencesKey("modo_cero_apps")
    }

    val modoDiscreto: Flow<Boolean> =
        context.ajustesDataStore.data.map { it[MODO_DISCRETO] ?: false }

    val modoCeroApps: Flow<Boolean> =
        context.ajustesDataStore.data.map { it[MODO_CERO_APPS] ?: true }

    suspend fun setModoDiscreto(valor: Boolean) {
        context.ajustesDataStore.edit { it[MODO_DISCRETO] = valor }
    }

    suspend fun setModoCeroApps(valor: Boolean) {
        context.ajustesDataStore.edit { it[MODO_CERO_APPS] = valor }
    }
}
