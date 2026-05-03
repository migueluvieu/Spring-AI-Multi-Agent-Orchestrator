package com.springai.apps.openai.multiagent.state;

/**
 * Define los eventos que disparan transiciones en la máquina de estados.
 * Cada evento representa una señal de éxito, fallo o decisión humana.
 */
public enum AgentEvent {
    /** Dispara el inicio del workflow desde el estado IDLE. */
    START,
    
    /** Notifica que un agente ha completado su tarea técnica y espera validación o cambio de turno. */
    FINISH_TASK,
    
    /** Acción del usuario (HITL) para aprobar el entregable actual y avanzar. */
    APPROVE,
    
    /** Acción del usuario (HITL) para rechazar el entregable y solicitar corrección. */
    REJECT,
    
    /** Señal de éxito emitida por el Tester tras validar la implementación. */
    SUCCESS,
    
    /** Señal de fallo emitida por el Tester si las pruebas no pasan. */
    FAIL,
    
    /** Evento de seguridad que escala el flujo si se superan los reintentos automáticos. */
    MAX_RETRIES
}
