package com.xalapa.gateboxlauncher.domain.avatar

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.xalapa.gateboxlauncher.domain.agent.AgenteAnimador
import com.xalapa.gateboxlauncher.domain.agent.Corazon
import com.xalapa.gateboxlauncher.domain.agent.CorazonAnimador
import com.xalapa.gateboxlauncher.domain.agent.Estado
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Sprint 1 — Animador REAL (sin Live2D todavía).
 *
 * El V2 §5 define 5 gestos: ESCUCHANDO, GUARDANDO, PENSANDO, CONTESTANDO y
 * DURMIENDO, sobre una base IDLE que respira y parpadea. Este agente es la
 * máquina de estados de esos gestos: guarda el gesto actual y el personaje
 * activo como estado de Compose, así la vista reacciona sola.
 *
 * Reglas que cumple:
 * - GUARDANDO dura [duracionGuardandoMs] (1 s por defecto) y no interrumpe:
 *   al terminar vuelve solo al estado base IDLE. Si llega otro gesto antes,
 *   el retorno se cancela.
 * - setPersonaje solo acepta quijote / dulcinea / mist / numi. Un nombre desconocido
 *   deja el personaje en el defecto (quijote), nunca crashea.
 * - siguienteGesto() es el recorrido de PRUEBA (tocar el avatar en el
 *   launcher): IDLE → ESCUCHANDO → GUARDANDO → PENSANDO → CONTESTANDO →
 *   DURMIENDO → IDLE. En Sprint 3 los gestos los disparará la conversación
 *   real, no el toque.
 *
 * Live2D: NO hay modelo .moc3 en el repo ni SDK integrado (ver
 * SPRINT-1-GESTOS.md). La vista de este sprint es un avatar vectorial de
 * Compose que respira, parpadea y cambia de gesto. Cuando exista un modelo
 * Live2D real, se enchufa al mismo contrato (Estado + AgenteAnimador) sin
 * tocar esta máquina de estados.
 */
class AnimadorAvatar(
    private val scope: CoroutineScope =
        CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
    private val duracionGuardandoMs: Long = 1000L
) : AgenteAnimador {

    override val corazon: Corazon = CorazonAnimador

    private val _estado = mutableStateOf(Estado.IDLE)
    val estado: State<Estado> = _estado

    private val _personaje = mutableStateOf(PERSONAJE_DEFECTO)
    val personaje: State<String> = _personaje

    private var retornoGuardando: Job? = null

    override fun cambiar(e: Estado) {
        retornoGuardando?.cancel()
        retornoGuardando = null
        _estado.value = e
        if (e == Estado.GUARDANDO) {
            retornoGuardando = scope.launch {
                delay(duracionGuardandoMs)
                _estado.value = Estado.IDLE
            }
        }
    }

    override fun setPersonaje(p: String) {
        _personaje.value =
            PERSONAJES_VALIDOS.find { it == p.lowercase() } ?: PERSONAJE_DEFECTO
    }

    /**
     * Recorrido de PRUEBA de personajes (mantener presionado el avatar):
     * quijote → dulcinea → mist → numi → quijote. Es un gancho de prueba
     * para ver cada personaje en el teléfono; el selector real es
     * Sprint 6 / ajustes y lo reemplaza.
     */
    fun siguientePersonaje() {
        val i = PERSONAJES_VALIDOS.indexOf(_personaje.value)
        _personaje.value = PERSONAJES_VALIDOS[(i + 1) % PERSONAJES_VALIDOS.size]
    }

    /** Recorrido de prueba de los 5 gestos + base, en el orden del V2 §5. */
    fun siguienteGesto() {
        val orden = listOf(
            Estado.IDLE,
            Estado.ESCUCHANDO,
            Estado.GUARDANDO,
            Estado.PENSANDO,
            Estado.CONTESTANDO,
            Estado.DURMIENDO
        )
        cambiar(orden[(orden.indexOf(_estado.value) + 1) % orden.size])
    }

    companion object {
        const val PERSONAJE_DEFECTO = "quijote"
        val PERSONAJES_VALIDOS = listOf("quijote", "dulcinea", "mist", "numi")
    }
}
