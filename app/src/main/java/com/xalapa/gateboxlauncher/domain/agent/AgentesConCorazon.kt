package com.xalapa.gateboxlauncher.domain.agent

// === AGENTES CON CORAZÓN BIEN DEFINIDO - SDD ===

/**
 * Sprint 0.5 — test() es una comprobación real mínima: el corazón tiene un
 * principio definido (no vacío). ANTES cada test() devolvía true sin comprobar
 * nada, con comentarios que afirmaban cosas falsas ("reconoce 2 personas >95%",
 * "guarda 3 rutinas, recupera 1"). Las pruebas de comportamiento de verdad son
 * tests instrumentados y pertenecen a los sprints que implementan cada agente.
 */
interface Corazon { val principio: String; fun test(): Boolean }

object CorazonPerceptor : Corazon {
    override val principio = "Solo veo, no juzgo, no guardo foto, solo embedding. Privacidad absoluta."
    override fun test() = principio.isNotBlank()
}
object CorazonMemoria : Corazon {
    override val principio = "Recuerdo rutinas, olvido chisme. Si >500MB, olvido lo antiguo. Sancho Panza."
    override fun test() = principio.isNotBlank()
}
object CorazonPersonalidad : Corazon {
    override val principio = "Razono con 100 frases del personaje activo. No invento datos."
    override fun test() = principio.isNotBlank()
}
object CorazonBuscador : Corazon {
    override val principio = "Solo busco si memoria dice no sé. Cito fuente real, no invento teléfono."
    override fun test() = principio.isNotBlank()
}
object CorazonRevisor : Corazon {
    override val principio = "Maese Nicolás - Si detecto teléfono/dirección falsa, bloqueo."
    override fun test() = principio.isNotBlank()
}
object CorazonAprobador : Corazon {
    override val principio = "El Cura - Si no suena al personaje, no pasa."
    override fun test() = principio.isNotBlank()
}
object CorazonAnimador : Corazon {
    // "60 FPS" es la META de fluidez, no una medición: hoy no hay Live2D que medir.
    override val principio = "Vida fluida como meta (60 FPS), OLED negro ahorra batería, disolución tipo Mist = partículas."
    override fun test() = principio.isNotBlank()
}

// Contrato de cada agente
data class Percepcion(val personaId: String, val emocion: String, val conf: Float)
interface AgentePerceptor { suspend fun percibir(): Percepcion; val corazon: Corazon }
interface AgenteMemoria { suspend fun guardar(patron: String); suspend fun contexto(persona: String): List<String>; val corazon: Corazon }
interface AgentePersonalidad { suspend fun razonar(pregunta: String, contexto: List<String>, personaje: String): String; val corazon: Corazon }
interface AgenteBuscador { suspend fun buscar(q: String): String; val corazon: Corazon }
interface AgenteRevisor { fun revisar(texto: String): Boolean; val corazon: Corazon }
interface AgenteAprobador { fun aprobar(texto: String, personaje: String): Boolean; val corazon: Corazon }
/**
 * Sprint 1 — Gestos del V2 §5: los 5 gestos definidos + IDLE como base
 * (respira + parpadea). Sustituye al set viejo (HABLANDO, EMOCIONADO,
 * DISOLVIENDO): HABLANDO es ahora CONTESTANDO; EMOCIONADO no está en el V2;
 * DISOLVIENDO (disolución tipo Mist) es un efecto de transición, no un
 * gesto, y queda para un slice de pulido cuando exista modelo Live2D real.
 */
enum class Estado { IDLE, ESCUCHANDO, GUARDANDO, PENSANDO, CONTESTANDO, DURMIENDO }
interface AgenteAnimador { fun cambiar(e: Estado); fun setPersonaje(p: String); val corazon: Corazon }

class Orquestador(
    val perceptor: AgentePerceptor, val memoria: AgenteMemoria, val personalidad: AgentePersonalidad,
    val buscador: AgenteBuscador, val revisor: AgenteRevisor, val aprobador: AgenteAprobador, val animador: AgenteAnimador,
    // Sprint 2: la sesión de identidad decide si se toca el Maestro.
    // Sin sesión (null) se trata como invitado: nunca fallar abierto.
    val sesion: com.xalapa.gateboxlauncher.domain.identidad.SesionIdentidad? = null
) {
    // El Rey - único que habla con UI, orquesta flujo SDD
    suspend fun orquestar(pregunta: String, personajeActivo: String): String {
        val percepcion = perceptor.percibir()
        // Sprint 2 (V2 §8): invitado y menores no ven el Maestro ni
        // guardan nada. Sin modo dueño vigente ni siquiera se le pide
        // contexto a la memoria: se platica con contexto vacío.
        val ctx = if (sesion?.puedeVerMaestro() == true) {
            memoria.contexto(percepcion.personaId)
        } else {
            emptyList()
        }
        var resp = personalidad.razonar(pregunta, ctx, personajeActivo)
        if(!revisor.revisar(resp)) { resp = buscador.buscar(pregunta) }
        if(!aprobador.aprobar(resp, personajeActivo)) { resp = personalidad.razonar(pregunta, ctx, personajeActivo) }
        return resp
    }
}
