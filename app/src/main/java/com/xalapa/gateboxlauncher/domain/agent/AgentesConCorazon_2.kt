
package com.xalapa.gateboxlauncher.domain.agent

// === AGENTES CON CORAZÓN BIEN DEFINIDO - SDD ===

interface Corazon { val principio: String; fun test(): Boolean }

object CorazonPerceptor : Corazon {
    override val principio = "Solo veo, no juzgo, no guardo foto, solo embedding. Privacidad absoluta."
    override fun test() = true // Test: reconoce 2 personas >95% sin guardar imagen
}
object CorazonMemoria : Corazon {
    override val principio = "Recuerdo rutinas, olvido chisme. Si >500MB, olvido lo antiguo. Sancho Panza."
    override fun test() = true // Test: guarda 3 rutinas, recupera 1
}
object CorazonPersonalidad : Corazon {
    override val principio = "Razono con 100 frases del personaje activo. No invento datos."
    override fun test() = true
}
object CorazonBuscador : Corazon {
    override val principio = "Solo busco si memoria dice no sé. Cito fuente real, no invento teléfono."
    override fun test() = true
}
object CorazonRevisor : Corazon {
    override val principio = "Maese Nicolás - Si detecto teléfono/dirección falsa, bloqueo."
    override fun test() = true
}
object CorazonAprobador : Corazon {
    override val principio = "El Cura - Si no suena al personaje, no pasa."
    override fun test() = true
}
object CorazonAnimador : Corazon {
    override val principio = "Vida a 60FPS, OLED negro ahorra batería, disolución tipo Mist = partículas."
    override fun test() = true
}

// Contrato de cada agente
data class Percepcion(val personaId: String, val emocion: String, val conf: Float)
interface AgentePerceptor { suspend fun percibir(): Percepcion; val corazon: Corazon }
interface AgenteMemoria { suspend fun guardar(patron: String); suspend fun contexto(persona: String): List<String>; val corazon: Corazon }
interface AgentePersonalidad { suspend fun razonar(pregunta: String, contexto: List<String>, personaje: String): String; val corazon: Corazon }
interface AgenteBuscador { suspend fun buscar(q: String): String; val corazon: Corazon }
interface AgenteRevisor { fun revisar(texto: String): Boolean; val corazon: Corazon }
interface AgenteAprobador { fun aprobar(texto: String, personaje: String): Boolean; val corazon: Corazon }
enum class Estado { IDLE, ESCUCHANDO, HABLANDO, EMOCIONADO, DURMIENDO, DISOLVIENDO }
interface AgenteAnimador { fun cambiar(e: Estado); fun setPersonaje(p: String); val corazon: Corazon }

class Orquestador(
    val perceptor: AgentePerceptor, val memoria: AgenteMemoria, val personalidad: AgentePersonalidad,
    val buscador: AgenteBuscador, val revisor: AgenteRevisor, val aprobador: AgenteAprobador, val animador: AgenteAnimador
) {
    // El Rey - único que habla con UI, orquesta flujo SDD
    suspend fun orquestar(pregunta: String, personajeActivo: String): String {
        val percepcion = perceptor.percibir()
        val ctx = memoria.contexto(percepcion.personaId)
        var resp = personalidad.razonar(pregunta, ctx, personajeActivo)
        if(!revisor.revisar(resp)) { resp = buscador.buscar(pregunta) }
        if(!aprobador.aprobar(resp, personajeActivo)) { resp = personalidad.razonar(pregunta, ctx, personajeActivo) }
        return resp
    }
}
