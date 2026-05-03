package com.springai.apps.openai.multiagent.config;

import com.springai.apps.openai.multiagent.state.AgentEvent;
import com.springai.apps.openai.multiagent.state.AgentState;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

/**
 * Configuración de la Máquina de Estados (Spring State Machine).
 * Define la topología del workflow multi-agente, estableciendo qué eventos (AgentEvent)
 * provocan el paso entre los diferentes estados (AgentState).
 */
@Configuration
@EnableStateMachine(name = "workflowStateMachine")
public class StateMachineConfig extends EnumStateMachineConfigurerAdapter<AgentState, AgentEvent> {

    /**
     * Configura los estados disponibles en el sistema.
     * Define el estado inicial (IDLE) y el estado final (FINALIZADO).
     */
    @Override
    public void configure(StateMachineStateConfigurer<AgentState, AgentEvent> states) throws Exception {
        states
            .withStates()
            .initial(AgentState.IDLE)
            .state(AgentState.PO)
            .state(AgentState.HITL_PO)
            .state(AgentState.ANALISTA)
            .state(AgentState.HITL_ANALISTA)
            .state(AgentState.DEV)
            .state(AgentState.TESTER)
            .state(AgentState.HITL_ESCALADO)
            .state(AgentState.HITL_CIERRE)
            .end(AgentState.FINALIZADO);
    }

    /**
     * Define el grafo de transiciones del sistema.
     * Establece las reglas de negocio sobre cómo se mueven los agentes a través del SDLC.
     */
    @Override
    public void configure(StateMachineTransitionConfigurer<AgentState, AgentEvent> transitions) throws Exception {
        transitions
            // --- INICIO DEL WORKFLOW ---
            // Al recibir START, el Product Owner toma el control
            .withExternal().source(AgentState.IDLE).target(AgentState.PO).event(AgentEvent.START)
            .and()
            
            // --- FLUJO DEL PRODUCT OWNER (PO) ---
            // Al terminar la tarea, se pasa a validación humana (HITL)
            .withExternal().source(AgentState.PO).target(AgentState.HITL_PO).event(AgentEvent.FINISH_TASK)
            .and()
            // Si el humano aprueba, el control pasa al Analista
            .withExternal().source(AgentState.HITL_PO).target(AgentState.ANALISTA).event(AgentEvent.APPROVE)
            .and()
            // Si el humano rechaza, el PO debe re-analizar (Feedback Loop)
            .withExternal().source(AgentState.HITL_PO).target(AgentState.PO).event(AgentEvent.REJECT)
            .and()
            
            // --- FLUJO DEL ANALISTA ---
            // El Analista genera el diseño y espera validación
            .withExternal().source(AgentState.ANALISTA).target(AgentState.HITL_ANALISTA).event(AgentEvent.FINISH_TASK)
            .and()
            // Aprobación -> El Desarrollador (DEV) comienza la implementación
            .withExternal().source(AgentState.HITL_ANALISTA).target(AgentState.DEV).event(AgentEvent.APPROVE)
            .and()
            // Rechazo -> El Analista debe corregir el diseño técnico
            .withExternal().source(AgentState.HITL_ANALISTA).target(AgentState.ANALISTA).event(AgentEvent.REJECT)
            .and()
            
            // --- FLUJO DE DESARROLLO (DEV) ---
            // Al terminar el código, el control pasa automáticamente al Tester
            .withExternal().source(AgentState.DEV).target(AgentState.TESTER).event(AgentEvent.FINISH_TASK)
            .and()
            
            // --- FLUJO DE TESTING ---
            // Si el Tester da el visto bueno, se prepara el cierre del proyecto
            .withExternal().source(AgentState.TESTER).target(AgentState.HITL_CIERRE).event(AgentEvent.SUCCESS)
            .and()
            // Si las pruebas fallan, el código vuelve al Desarrollador para corrección (Bug Loop)
            .withExternal().source(AgentState.TESTER).target(AgentState.DEV).event(AgentEvent.FAIL)
            .and()
            // Si se excede el número de intentos, se escala el problema
            .withExternal().source(AgentState.TESTER).target(AgentState.HITL_ESCALADO).event(AgentEvent.MAX_RETRIES)
            .and()
            
            // --- CIERRE DEL PROYECTO ---
            // Tras la validación final del cliente, el workflow termina
            .withExternal().source(AgentState.HITL_CIERRE).target(AgentState.FINALIZADO).event(AgentEvent.APPROVE);
    }
}
