package com.xalapa.gateboxlauncher.data.identidad

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.xalapa.gateboxlauncher.domain.identidad.CodecRegistro
import com.xalapa.gateboxlauncher.domain.identidad.RegistroBiometrico
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Sprint 2 — Guardado del registro biométrico en el teléfono.
 *
 * - Solo embeddings (centroides), nunca fotos ni audios (V2 §8).
 * - Cifrado en reposo con AES-GCM y llave del Android Keystore: la llave
 *   no sale del hardware/almacén seguro y el archivo cifrado vive en el
 *   almacenamiento privado de la app (filesDir, sin respaldo: el manifest
 *   ya trae allowBackup=false).
 * - Borrable por completo con [borrar] ("borrar mis datos biométricos",
 *   V2 §12): se elimina el archivo Y la llave del Keystore.
 * - Cualquier error al leer (archivo corrupto, llave perdida) devuelve
 *   null = sin registro = modo invitado. Nunca se falla abierto.
 */
class AlmacenBiometrico(context: Context) {

    private val archivo: File = File(File(context.filesDir, "biometria"), "registro.bin")

    fun existe(): Boolean = archivo.exists()

    /** Guarda el registro cifrado. Devuelve false si algo falló. */
    fun guardar(registro: RegistroBiometrico): Boolean {
        return try {
            val texto = CodecRegistro.codificar(registro)
            val cipher = Cipher.getInstance(TRANSFORMACION)
            cipher.init(Cipher.ENCRYPT_MODE, llaveOCrear())
            val iv = cipher.iv
            val cifrado = cipher.doFinal(texto.toByteArray(Charsets.UTF_8))
            archivo.parentFile?.mkdirs()
            // Formato: 1 byte de largo del IV + IV + datos cifrados.
            archivo.outputStream().use { salida ->
                salida.write(iv.size)
                salida.write(iv)
                salida.write(cifrado)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Lee y descifra el registro, o null si no hay o no se puede leer. */
    fun cargar(): RegistroBiometrico? {
        return try {
            if (!archivo.exists()) return null
            val bytes = archivo.readBytes()
            if (bytes.size < 2) return null
            val largoIv = bytes[0].toInt()
            if (largoIv <= 0 || bytes.size <= 1 + largoIv) return null
            val iv = bytes.copyOfRange(1, 1 + largoIv)
            val cifrado = bytes.copyOfRange(1 + largoIv, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMACION)
            cipher.init(Cipher.DECRYPT_MODE, llaveExistente() ?: return null, GCMParameterSpec(128, iv))
            val texto = String(cipher.doFinal(cifrado), Charsets.UTF_8)
            CodecRegistro.decodificar(texto)
        } catch (e: Exception) {
            null
        }
    }

    /** Borra archivo y llave. Después de esto no queda dato biométrico. */
    fun borrar(): Boolean {
        var ok = true
        try {
            if (archivo.exists() && !archivo.delete()) ok = false
        } catch (e: Exception) {
            ok = false
        }
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (keyStore.containsAlias(ALIAS_LLAVE)) keyStore.deleteEntry(ALIAS_LLAVE)
        } catch (e: Exception) {
            ok = false
        }
        return ok
    }

    private fun llaveExistente(): SecretKey? {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return keyStore.getKey(ALIAS_LLAVE, null) as? SecretKey
    }

    private fun llaveOCrear(): SecretKey {
        llaveExistente()?.let { return it }
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS_LLAVE,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    companion object {
        private const val ALIAS_LLAVE = "el_ingenioso_prompt_biometria"
        private const val TRANSFORMACION = "AES/GCM/NoPadding"
    }
}
