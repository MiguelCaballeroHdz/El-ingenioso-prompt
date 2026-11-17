
package com.xalapa.gateboxlauncher.domain.agent

import android.content.Context
import android.content.Intent
import android.net.Uri

class AgenteComunicacion(private val ctx: Context) : Corazon {
    override val principio = "No hago la llamada yo, ordeno al dispositivo que la haga. Nivel 1."
    override fun test() = true

    fun abrirWhatsApp(nombre: String? = null): String {
        return try {
            val pkg = "com.whatsapp"
            val intent = if (nombre != null) {
                Intent(Intent.ACTION_SEND).setPackage(pkg).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "Hola $nombre")
            } else {
                ctx.packageManager.getLaunchIntentForPackage(pkg)
            }
            ctx.startActivity(intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "¡Sea! Abro vuestra paloma mensajera de WhatsApp para escribir a ${nombre ?: "vuestros contactos"}."
        } catch (e: Exception) {
            "No hallo WhatsApp en este aparato, mi señor. ¿Deseáis instalarlo?"
        }
    }

    fun abrirContactos(): String {
        val intent = Intent(Intent.ACTION_VIEW).setType("vnd.android.cursor.dir/contact").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return "¡Zas! Abro el libro de linajes de vuestros contactos, como pedisteis a Dulcinea."
    }

    fun abrirTelefono(): String {
        val intent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        return "¡Al habla! Abro el cuerno de llamadas, señor."
    }

    fun llamar(nombre: String) {
        // Busca en contactos y llama - pide permiso CALL_PHONE
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$nombre")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
    }

    fun abrirSpotify(query: String? = null): String {
        return try {
            val intent = if (query != null) {
                Intent(Intent.ACTION_SEARCH).setPackage("com.spotify.music").putExtra("query", query)
            } else {
                ctx.packageManager.getLaunchIntentForPackage("com.spotify.music")
            }
            ctx.startActivity(intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "¡Que suenen vihuelas! Abro Spotify con $query"
        } catch (e: Exception) {
            "No hallo esa taberna de música. ¿Instalamos Spotify?"
        }
    }

    fun abrirAmazonMusic(query: String? = null): String {
        return try {
            val intent = ctx.packageManager.getLaunchIntentForPackage("com.amazon.mp3")
            ctx.startActivity(intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Abro Amazon Music, mi buen Dulcinea os espera en melodía."
        } catch (e: Exception) {
            "No hallo Amazon Music, señor."
        }
    }
}
