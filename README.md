# 🤖 Spring AI Multi-Agent Orchestrator

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green.svg)
![Spring AI](https://img.shields.io/badge/Spring_AI-Latest-blue.svg)
![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)
![Architecture](https://img.shields.io/badge/Architecture-Agentic-purple.svg)

Un framework base robusto y componente experimental diseñado para la integración y orquestación de agentes de Inteligencia Artificial utilizando el módulo **OpenAI de Spring AI**.

Este proyecto no es solo una llamada a una API; es una **arquitectura agéntica completa** donde diferentes roles de IA interactúan de forma secuencial y colaborativa para completar el ciclo de vida de desarrollo de software (SDLC).

---

## 🎯 Finalidad del Componente

El objetivo principal de este componente es demostrar cómo gestionar flujos de trabajo complejos con múltiples agentes IA (Product Owner, Analista, Desarrollador, Tester). En lugar de centrarse en una Interfaz de Usuario compleja (la cual es deliberadamente minimalista y sencilla), el foco reside enteramente en el **backend, la ingeniería de prompts y la gestión de estado**.

### Características Principales

*   **🧠 Arquitectura Agéntica**: Agentes especializados con roles, herramientas (Functions/Tools) y contextos aislados interactuando entre sí.
*   **🚦 Máquina de Estados (Spring State Machine)**: El flujo de trabajo está gobernado estrictamente por un autómata que garantiza transiciones seguras (PO -> Analista -> Dev -> Tester -> Cierre).
*   **📂 Prompts Externalizados**: Los prompts del sistema no están "hardcodeados" en el código fuente. Se cargan y persisten desde un directorio `/prompts` en la raíz del proyecto. Esto permite **modificar el comportamiento de los agentes en tiempo de ejecución (Hot Reloading)** sin necesidad de recompilar la aplicación.
*   **🔌 Repositorios Locales y Remotos**: Soporta flujos de trabajo sobre repositorios 100% locales (clonación, creación de ramas, commits locales y merges). 
    *   *Evolutivo:* El sistema está preparado para que, si se utiliza un origen remoto (ej. GitHub), el proceso final de integración pueda evolucionar para consumir la API REST del proveedor y automatizar la creación de una **Pull Request**.

---

## ⚡ Flujo Técnico (Under the Hood)

Para proporcionar una experiencia interactiva y reactiva sin bloqueos (non-blocking), el sistema implementa una arquitectura basada en eventos y flujos de datos asíncronos.

### SSE (Server-Sent Events) y Streaming de IA

En lugar de esperar a que el LLM genere la respuesta completa (lo cual podría causar Timeouts HTTP en tareas complejas), el backend utiliza `Flux` (Reactor) nativo de Spring AI para consumir el **Stream** del modelo en tiempo real. 

A medida que el modelo devuelve "chunks" (fragmentos de texto), el servicio backend los inyecta en un túnel unidireccional **SSE** hacia el frontend. Esto permite:
1. Imprimir por consola/interfaz cada mensaje devuelto al instante (efecto máquina de escribir).
2. Evitar el colapso del hilo principal de las peticiones HTTP (Tomcat).
3. Proveer feedback visual en tiempo real de que el agente está "pensando" y trabajando en el contexto.

### 📊 Gestión y Consumo de Tokens

El sistema intercepta los metadatos de respuesta (`ChatResponse`) al finalizar el stream para capturar el consumo exacto de la petición a la IA. En la interfaz se muestra y calcula en tiempo real:
*   **In (Prompt Tokens)**: Tokens consumidos por el prompt del sistema y el contexto inyectado (archivos leídos).
*   **Out (Generation Tokens)**: Tokens generados en la respuesta del agente.
*   **Agente (Total)**: Consumo absoluto de la iteración actual.
*   **Acumulado y Coste Total**: Métricas globales que persisten a lo largo de la sesión para el control presupuestario de las peticiones.

---

## 📈 Diagramas de Arquitectura

### 1. Diagrama de Estados (Workflow de Agentes)

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> PO : START
    
    state "Product Owner" as PO
    state "Analista de Sistemas" as ANA
    state "Desarrollador" as DEV
    state "QA Tester" as QA
    state "Cierre (Merge Local / Push)" as CIERRE
    
    PO --> ANA : HITL Approve
    ANA --> DEV : HITL Approve
    DEV --> QA : HITL Approve
    QA --> CIERRE : HITL Approve
    CIERRE --> [*] : SUCCESS
    
    note right of PO: Genera Requisitos.md
    note right of ANA: Clona repo local, lee código\nGenera DisenoTecnico.md
    note left of DEV: Crea branch, usa tools (write_code)\nHace Commit local
    note left of QA: Validaciones, Genera PlanPruebas.md
```

### 2. Flujo de Comunicación Reactivo (SSE & Stream)

```mermaid
sequenceDiagram
    participant UI as Frontend (UI)
    participant C as Controller
    participant W as WorkflowService
    participant SM as StateMachine
    participant AI as Spring AI (LLM)
    
    UI->>C: GET /api/workflow/{agent}
    C->>W: startAgentWorkflow()
    W->>SM: sendEvent(START/NEXT)
    
    note over W,AI: Ejecución asíncrona en hilo separado
    W->>AI: prompt().stream()
    
    loop Server-Sent Events (SSE)
        AI-->>W: Chunk (Texto Parcial)
        W-->>UI: Evento: CHUNK
    end
    
    AI-->>W: OnComplete() + Metadata (Usage Tokens)
    W-->>UI: Evento: METRICS (In/Out/Total Tokens)
    W-->>UI: Evento: FILE_GENERATED (Base64 Docs)
    W-->>UI: Evento: HITL_REQUIRED (Espera Input Humano)
```

---

## 🛠️ Tecnologías Principales
*   **Java 17+**
*   **Spring Boot 3.x**
*   **Spring AI** (Módulo Chat Client OpenAI y Tool Calling)
*   **Spring State Machine**
*   **SSE (Server-Sent Events)** para flujos de datos asíncronos hacia web.
*   **Vanilla JS / HTML / TailwindCSS** (Capa de presentación minimalista enfocada en testeo).
