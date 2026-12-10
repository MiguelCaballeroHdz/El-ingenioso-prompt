package com.xalapa.gateboxlauncher.domain.agent

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

class AgenteComunicacion(private val ctx: Context) : Corazon {
    override val principio = "No hago la llamada yo, ordeno al dispositivo que la haga. Nivel 1."

    /**
     * Sprint 0.5 — Comprobación real mínima: el principio está definido y el
     * contexto pertenece a una app instalada (resuelve su propio paquete).
     * Antes devolvía true sin comprobar nada.
     */
    override fun test(): Boolean {
        if (principio.isBlank()) return false
        return try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(ctx, permiso) == PackageManager.PERMISSION_GRANTED

    fun abrirWhatsApp(nombre: String? = null): String {
        return try {
            val pkg = "com.whatsapp"
            val intent = if (nombre != null) {
                Intent(Intent.ACTION_SEND).setPackage(pkg).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Hola $nombre")
            } else {
                ctx.packageManager.getLaunchIntentForPackage(pkg)
                    ?: return "No hallo WhatsApp en este aparato, mi señor. ¿Deseáis instalarlo?"
            }
            ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "¡Sea! Abro vuestra paloma mensajera de WhatsApp para escribir a ${nombre ?: "vuestros contactos"}."
        } catch (e: Exception) {
            "No hallo WhatsApp en este aparato, mi señor. ¿Deseáis instalarlo?"
        }
    }

    fun abrirContactos(): String {
        // Sprint 0.1: READ_CONTACTS está declarado en el Manifest pero NO se pide en
        // runtime en Sprint 0 (solo se necesita cuando el agente abre contactos, Sprint 3).
        // Sin esta comprobación, esto crasheaba con SecurityException.
        if (!tienePermiso(Manifest.permission.READ_CONTACTS)) {
            return "No tengo permiso para ver vuestros contactos. Actívalo en Ajustes del sistema."
        }
        val intent = Intent(Intent.ACTION_VIEW).setType("vnd.android.cursor.dir/contact").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return "¡Zas! Abro el libro de linajes de vuestros contactos, como pedisteis a Dulcinea."
    }

    fun abrirTelefono(): String {
        // ACTION_DIAL solo abre el marcador, no necesita CALL_PHONE.
        val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return "¡Al habla! Abro el cuerno de llamadas, señor."
    }

    fun llamar(numero: String): String {
        // Sprint 0.1: CALL_PHONE está declarado en el Manifest pero NO se pide en runtime
        // en Sprint 0. Sin esta comprobación, esto crasheaba con SecurityException.
        // NOTA: este método recibe un NÚMERO, no un nombre; buscar el número de un
        // contacto por su nombre es Sprint 3.
        if (!tienePermiso(Manifest.permission.CALL_PHONE)) {
            return "No tengo permiso para llamar. Actívalo en Ajustes del sistema."
        }
        return try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$numero")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            "Llamando a $numero."
        } catch (e: Exception) {
            "No pude hacer la llamada."
        }
    }

    fun abrirSpotify(query: String? = null): String {
        return try {
            val intent = if (query != null) {
                Intent(Intent.ACTION_SEARCH).setPackage("com.spotify.music").putExtra("query", query)
            } else {
                ctx.packageManager.getLaunchIntentForPackage("com.spotify.music")
                    ?: return "No hallo esa taberna de música. ¿Instalamos Spotify?"
            }
            ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "¡Que suenen vihuelas! Abro Spotify con $query"
        } catch (e: Exception) {
            "No hallo esa taberna de música. ¿Instalamos Spotify?"
        }
    }

    fun abrirAmazonMusic(query: String? = null): String {
        return try {
            val intent = ctx.packageManager.getLaunchIntentForPackage("com.amazon.mp3")
                ?: return "No hallo Amazon Music, señor."
            ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Abro Amazon Music, mi buen Dulcinea os espera en melodía."
        } catch (e: Exception) {
            "No hallo Amazon Music, señor."
        }
    }
}
