package com.springai.apps.openai.multiagent.state;

/**
 * Representa los estados posibles en la máquina de estados del flujo
 * multi-agente.
 * Define el ciclo de vida desde la recepción del requerimiento hasta la
 * finalización del proyecto.
 */
public enum AgentState {
    /** Estado inicial, el sistema está esperando una nueva petición. */
    IDLE,

    /**
     * El Product Owner (PO) está analizando y definiendo los requisitos
     * funcionales.
     */
    PO,

    /**
     * Pausa de validación humana (Human In The Loop) para aprobar los requisitos
     * del PO.
     */
    HITL_PO,

    /**
     * El Analista está inspeccionando el código existente y generando el diseño
     * técnico.
     */
    ANALISTA,

    /** Pausa de validación humana para aprobar el diseño técnico propuesto. */
    HITL_ANALISTA,

    /**
     * El Desarrollador (DEV) está implementando los cambios en el código fuente.
     */
    DEV,

    /** El Tester está generando y ejecutando el plan de pruebas. */
    TESTER,

    /** Estado espencial para validaciones que requiere escalado de decisión. */
    HITL_ESCALADO,

    /** Pausa final de validación humana antes del cierre del flujo. */
    HITL_CIERRE,

    /** El flujo ha terminado exitosamente y el workspace está listo. */
    FINALIZADO
}
