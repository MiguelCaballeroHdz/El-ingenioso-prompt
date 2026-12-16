package com.xalapa.gateboxlauncher.domain.agent

/**
 * Sprint 0.7 — Placeholders EXPLÍCITOS para el cableado mínimo.
 * MainActivity instancia el Orquestador una vez, pero en Sprint 0 NUNCA se llama
 * a orquestar(): ningún agente arranca. Cada método lanza UnsupportedOperationException
 * con el sprint que lo implementa de verdad. No hay datos falsos ni comportamiento
 * simulado: si algo los llama por error, la app falla con ruido, no miente en silencio.
 * Sprint 1: el Animador ya es real (AnimadorAvatar) y sale de esta lista.
 * Sprint 2: el Perceptor ya es real (PerceptorIdentidad, cara+voz con
 * modo invitado) y también sale de esta lista.
 * Sprint 3: la conversación real vive en domain/conversacion
 * (Conversador + Vosk + texto). Personalidad/Revisor/Aprobador de este
 * archivo siguen siendo placeholders del Orquestador viejo, que no se
 * llama: el motor Qwen espera decisión de runtime y no se simula.
 */
object MemoriaPendiente : AgenteMemoria {
    override val corazon: Corazon = CorazonMemoria
    override suspend fun guardar(patron: String): Unit =
        throw UnsupportedOperationException("Memoria real: Sprint 5 (diario y Maestro)")
    override suspend fun contexto(persona: String): List<String> =
        throw UnsupportedOperationException("Memoria real: Sprint 5 (diario y Maestro)")
}

object PersonalidadPendiente : AgentePersonalidad {
    override val corazon: Corazon = CorazonPersonalidad
    override suspend fun razonar(pregunta: String, contexto: List<String>, personaje: String): String =
        throw UnsupportedOperationException("Personalidad real: Sprint 3 (modelo local Qwen)")
}

object BuscadorPendiente : AgenteBuscador {
    override val corazon: Corazon = CorazonBuscador
    override suspend fun buscar(q: String): String =
        throw UnsupportedOperationException("Buscador real: Sprint 4 (Catalejo)")
}

object RevisorPendiente : AgenteRevisor {
    override val corazon: Corazon = CorazonRevisor
    override fun revisar(texto: String): Boolean =
        throw UnsupportedOperationException("Revisor real: Sprint 3 (filtra la respuesta del modelo)")
}

object AprobadorPendiente : AgenteAprobador {
    override val corazon: Corazon = CorazonAprobador
    override fun aprobar(texto: String, personaje: String): Boolean =
        throw UnsupportedOperationException("Aprobador real: Sprint 3 (filtra la respuesta del modelo)")
}
