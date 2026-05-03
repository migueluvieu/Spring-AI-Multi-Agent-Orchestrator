package com.springai.apps.openai.multiagent.services;

import com.springai.apps.openai.multiagent.config.DynamicChatModelFactory;
import com.springai.apps.openai.multiagent.constants.MultiAgentConstants;
import com.springai.apps.openai.multiagent.state.AgentEvent;
import com.springai.apps.openai.multiagent.state.AgentState;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Servicio de orquestación para flujos de trabajo multi-agente basados en IA.
 * Gestiona el ciclo de vida de los agentes (PO, Analista, Dev, Tester), la máquina de estados,
 * el sistema de archivos del workspace y la comunicación reactiva mediante SSE.
 */
@Service
public class MultiAgentWorkflowService {

    /**
     * Pool de hilos para ejecutar las tareas de los agentes IA en segundo plano.
     * Es IMPRESCINDIBLE para no bloquear el hilo de la petición HTTP (Tomcat),
     * permitiendo que el flujo SSE (Server-Sent Events) funcione de forma reactiva
     * y evitando Timeouts durante el procesamiento de la IA.
     */
    private final ExecutorService executor = Executors.newCachedThreadPool();
    
    private final DynamicChatModelFactory chatModelFactory;
    private final StateMachine<AgentState, AgentEvent> stateMachine;
    private final AgentPromptService promptService;

    /** Ruta del workspace definida en application.properties */
    @Value("${app.multiagent.workspace:./tmp/Multiagente}")
    private String workspacePath;

    public MultiAgentWorkflowService(DynamicChatModelFactory chatModelFactory, StateMachine<AgentState, AgentEvent> stateMachine, AgentPromptService promptService) {
        this.chatModelFactory = chatModelFactory;
        this.stateMachine = stateMachine;
        this.promptService = promptService;
    }

    /**
     * Inicia el workflow del Product Owner para la definición de requisitos.
     * @param prompt Requisito inicial o idea de negocio.
     * @param model Modelo de lenguaje a utilizar.
     * @param feedback Feedback opcional del usuario para refinamiento (HITL).
     * @return SseEmitter para el streaming de la respuesta y eventos de estado.
     */
    public SseEmitter startPoWorkflow(String prompt, String model, String feedback) {
        SseEmitter emitter = new SseEmitter(0L);

        executor.execute(() -> {
            try {
                // Centraliza la preparación del entorno y el arranque de la máquina de estados
                prepareWorkflowEnvironment();

                sendEventStateChange(emitter, MultiAgentConstants.STATE_PO);
                sendEventThinking(emitter, "Product Owner está analizando el requerimiento...");

                ChatModel chatModel = chatModelFactory.getModel(model);
                ChatClient chatClient = ChatClient.builder(chatModel)
                        .defaultAdvisors(new SimpleLoggerAdvisor())
                        .build();

                String systemPrompt = promptService.getPoPrompt();
                String userPrompt = (feedback != null && !feedback.isBlank())
                        ? "Requisito original:\n" + prompt + "\n\nFeedback del usuario para REESCRIBIR y MEJORAR los requisitos:\n" + feedback
                        : prompt;

                // Ejecución del stream reactivo
                Flux<ChatResponse> stream = chatClient.prompt().system(systemPrompt).user(userPrompt).stream().chatResponse();
                handleStream(emitter, stream, model, MultiAgentConstants.FILE_REQUISITOS, "HITL_PO");

            } catch (Exception e) {
                handleError(emitter, e);
            }
        });

        return emitter;
    }

    /**
     * Inicia el workflow del Analista para diseño técnico y análisis de repositorio.
     * Utiliza herramientas de inspección de código y clonación.
     */
    public SseEmitter startAnalystWorkflow(String repo, String model, String feedback) {
        SseEmitter emitter = new SseEmitter(0L);

        executor.execute(() -> {
            try {
                prepareWorkflowEnvironment();
                sendEventStateChange(emitter, MultiAgentConstants.STATE_ANALISTA);
                sendEventThinking(emitter, "Analista está clonando e inspeccionando el repositorio...");

                ChatModel chatModel = chatModelFactory.getModel(model);
                ChatClient chatClient = ChatClient.builder(chatModel)
                        .defaultAdvisors(new SimpleLoggerAdvisor())
                        .defaultToolNames(MultiAgentConstants.ANALYST_TOOLS)
                        .build();

                String systemPrompt = promptService.getAnalystPrompt(workspacePath);
                String requirements = readFileContent(MultiAgentConstants.FILE_REQUISITOS, "Requisitos no proporcionados.");

                String userPrompt = "URL Repositorio objetivo: " + repo + "\n" +
                        "Ruta de destino para clonación: " + workspacePath + "/repo\n\n" +
                        "Requisitos Funcionales a implementar:\n" + requirements;
                if (feedback != null && !feedback.isBlank()) {
                    userPrompt += "\n\nFeedback del usuario para REESCRIBIR/CORREGIR el diseño técnico:\n" + feedback;
                }

                Flux<ChatResponse> stream = chatClient.prompt().system(systemPrompt).user(userPrompt).stream().chatResponse();
                handleStream(emitter, stream, model, MultiAgentConstants.FILE_DISENO_TECNICO, "HITL_ANALISTA");

            } catch (Exception e) {
                handleError(emitter, e);
            }
        });

        return emitter;
    }

    /**
     * Inicia el flujo del Desarrollador para implementar los cambios en el código.
     * Requiere acceso a herramientas de edición de archivos y Git.
     */
    public SseEmitter startDevWorkflow(String model) {
        SseEmitter emitter = new SseEmitter(0L);

        executor.execute(() -> {
            try {
                prepareWorkflowEnvironment();
                sendEventStateChange(emitter, MultiAgentConstants.STATE_DEV);
                sendEventThinking(emitter, "Desarrollador está preparando la rama y analizando el código...");

                ChatModel chatModel = chatModelFactory.getModel(model);
                ChatClient chatClient = ChatClient.builder(chatModel)
                        .defaultAdvisors(new SimpleLoggerAdvisor())
                        .defaultToolNames(MultiAgentConstants.DEV_TOOLS)
                        .build();

                String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String systemPrompt = promptService.getDevPrompt(currentDate, workspacePath);

                String design = readFileContent(MultiAgentConstants.FILE_DISENO_TECNICO, "No disponible.");

                // OPTIMIZACIÓN DE TOKENS: Se elimina la inyección de Requisitos.md para el Developer.
                // El diseño técnico ya debe contener instrucciones suficientes y condensadas.
                String userPrompt = "Diseño Técnico a implementar:\n" + design;

                Flux<ChatResponse> stream = chatClient.prompt().system(systemPrompt).user(userPrompt).stream().chatResponse();
                handleStream(emitter, stream, model, MultiAgentConstants.FILE_IMPLEMENTACION, "HITL_DEV");

            } catch (Exception e) {
                handleError(emitter, e);
            }
        });

        return emitter;
    }

    /**
     * Inicia el flujo del Tester para generar planes de prueba basados en los requisitos e implementación.
     */
    public SseEmitter startTesterWorkflow(String model) {
        SseEmitter emitter = new SseEmitter(0L);

        executor.execute(() -> {
            try {
                prepareWorkflowEnvironment();
                sendEventStateChange(emitter, MultiAgentConstants.STATE_TESTER);
                sendEventThinking(emitter, "Tester está generando el plan de pruebas exhaustivo...");

                ChatModel chatModel = chatModelFactory.getModel(model);
                ChatClient chatClient = ChatClient.builder(chatModel)
                        .defaultAdvisors(new SimpleLoggerAdvisor())
                        .build();

                String systemPrompt = promptService.getTesterPrompt();

                String requirements = readFileContent(MultiAgentConstants.FILE_REQUISITOS, "No disponibles.");
                String implementation = readFileContent(MultiAgentConstants.FILE_IMPLEMENTACION, "No disponible.");

                // OPTIMIZACIÓN DE TOKENS: El Tester valida los requisitos contra la implementación.
                // Eliminamos el Diseño Técnico del contexto para ahorrar tokens.
                String userPrompt = "Requisitos Funcionales:\n" + requirements + "\n\nCódigo de Implementación:\n" + implementation;

                Flux<ChatResponse> stream = chatClient.prompt().system(systemPrompt).user(userPrompt).stream().chatResponse();
                handleStream(emitter, stream, model, MultiAgentConstants.FILE_PLAN_PRUEBAS, "HITL_CIERRE", true);

            } catch (Exception e) {
                handleError(emitter, e);
            }
        });

        return emitter;
    }

    /**
     * Procesa el feedback del usuario (Aprobar/Rechazar) enviando el evento a la máquina de estados.
     */
    public void processHitlFeedback(String action) {
        stateMachine.sendEvent(MessageBuilder.withPayload(AgentEvent.valueOf(action)).build());
    }

    /**
     * Realiza el push de los cambios locales al repositorio remoto configurado.
     * @param originUrl URL del repositorio Git remoto.
     * @return JSON string con el status y mensaje del resultado.
     */
    public String pushToOrigin(String originUrl) {
        try {
            Path repoPath = Paths.get(workspacePath, "repo");

            // Configuración del remoto origin
            ProcessBuilder remotePb = new ProcessBuilder("git", "remote", "add", "origin", originUrl);
            remotePb.directory(repoPath.toFile());
            remotePb.start().waitFor();

            ProcessBuilder setUrlPb = new ProcessBuilder("git", "remote", "set-url", "origin", originUrl);
            setUrlPb.directory(repoPath.toFile());
            setUrlPb.start().waitFor();

            // Detección de la rama actual para el push
            ProcessBuilder branchPb = new ProcessBuilder("git", "branch", "--show-current");
            branchPb.directory(repoPath.toFile());
            Process branchProcess = branchPb.start();
            String currentBranch = new String(branchProcess.getInputStream().readAllBytes()).trim();

            if (currentBranch.isEmpty()) {
                return "{\"status\": \"error\", \"message\": \"No se pudo determinar la rama actual.\"}";
            }

            ProcessBuilder pushPb = new ProcessBuilder("git", "push", "-u", "origin", currentBranch);
            pushPb.directory(repoPath.toFile());
            pushPb.inheritIO();
            int exitCode = pushPb.start().waitFor();

            if (exitCode == 0) {
                return "{\"status\": \"success\", \"message\": \"Push realizado correctamente a " + originUrl + " en rama " + currentBranch + "\"}";
            } else {
                return "{\"status\": \"error\", \"message\": \"Error al realizar push. Código: " + exitCode + "\"}";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"status\": \"error\", \"message\": \"Excepción al hacer push: " + e.getMessage() + "\"}";
        }
    }

    private void handleStream(SseEmitter emitter, Flux<ChatResponse> stream, String model, String filename, String nextState) {
        handleStream(emitter, stream, model, filename, nextState, false);
    }

    /**
     * Maneja el flujo de respuesta de la IA, emite eventos SSE y persiste el resultado final en disco.
     * @param isFinalTask Si es true, envía el evento SUCCESS a la máquina de estados.
     */
    private void handleStream(SseEmitter emitter, Flux<ChatResponse> stream, String model, String filename, String nextState, boolean isFinalTask) {
        StringBuilder generatedContent = new StringBuilder();
        final Long[] promptTokens = {0L};
        final Long[] genTokens = {0L};
        final Long[] totalTokens = {0L};
        final boolean[] firstChunkReceived = {false};

        stream.doOnNext(response -> {
            try {
                if (response.getResult() != null && response.getResult().getOutput() != null) {
                    String chunk = response.getResult().getOutput().getText();
                    if (chunk != null) {
                        // Detiene la animación de 'pensando' al recibir el primer chunk de texto
                        if (!firstChunkReceived[0]) {
                            sendEvent(emitter, "STOP_THINKING", "status", "ok");
                            firstChunkReceived[0] = true;
                        }
                        sendChunk(emitter, chunk);
                        generatedContent.append(chunk);
                    }
                }
                // Extracción de métricas de uso de tokens
                if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
                    Usage usage = response.getMetadata().getUsage();
                    if (usage.getTotalTokens() != null && usage.getTotalTokens().intValue() > 0) {
                        promptTokens[0] = usage.getPromptTokens() != null ? usage.getPromptTokens().longValue() : 0L;
                        genTokens[0] = usage.getCompletionTokens() != null ? usage.getCompletionTokens().longValue() : 0L;
                        totalTokens[0] = usage.getTotalTokens().longValue();
                        System.out.println("[METRICS] Tokens capturados: Prompt=" + promptTokens[0] + ", Gen=" + genTokens[0] + ", Total=" + totalTokens[0]);
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException("Error enviando chunk", e);
            }
        }).doOnComplete(() -> {
            // Persistencia asíncrona una vez finalizado el stream
            executor.execute(() -> {
                try {
                    Path docsPath = Paths.get(workspacePath, "docs");
                    if (!Files.exists(docsPath)) Files.createDirectories(docsPath);
                    Path filePath = docsPath.resolve(filename);
                    Files.writeString(filePath, generatedContent.toString());

                    // Notificación en el log de la UI sobre la creación del archivo
                    String notif = "\\n\\n[INFO] Generado documento físico en: " + filePath.toString().replace("\\", "\\\\");
                    sendChunk(emitter, notif);

                    // Envío del archivo en Base64 para visualización inmediata
                    String fileContentBase64 = Base64.getEncoder().encodeToString(generatedContent.toString().getBytes(StandardCharsets.UTF_8));
                    sendEventFileGenerated(emitter, filename, fileContentBase64);

                    sendEventMetrics(emitter, promptTokens[0], genTokens[0], totalTokens[0], model);

                    // Transición de estado: FINISH_TASK si hay HITL pendiente o SUCCESS si es el fin del workflow
                    stateMachine.sendEvent(MessageBuilder.withPayload(isFinalTask ? AgentEvent.SUCCESS : AgentEvent.FINISH_TASK).build());
                    sendEventHitlRequired(emitter, nextState);
                    
                    emitter.complete();
                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
            });
        }).doOnError(e -> handleError(emitter, e)).subscribe();
    }

    // --- Métodos de utilidad para envío de eventos SSE estructurados ---

    private void sendChunk(SseEmitter emitter, String content) throws IOException {
        String escapedChunk = content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_CHUNK + "\",\"content\":\"" + escapedChunk + "\"}"));
    }

    private void sendEventThinking(SseEmitter emitter, String message) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_THINKING + "\",\"message\":\"" + message + "\"}"));
    }

    private void sendEvent(SseEmitter emitter, String type, String key, String val) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + type + "\",\"" + key + "\":\"" + val + "\"}"));
    }

    private void sendEventStateChange(SseEmitter emitter, String state) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_STATE_CHANGE + "\",\"state\":\"" + state + "\"}"));
    }

    private void sendEventHitlRequired(SseEmitter emitter, String state) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_HITL_REQUIRED + "\",\"state\":\"" + state + "\"}"));
    }

    private void sendEventFileGenerated(SseEmitter emitter, String filename, String contentBase64) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_FILE_GENERATED + "\",\"filename\":\"" + filename + "\",\"content\":\"" + contentBase64 + "\"}"));
    }

    private void sendEventMetrics(SseEmitter emitter, long promptTokens, long genTokens, long totalTokens, String model) throws IOException {
        emitter.send(SseEmitter.event().name("message").data("{\"type\":\"" + MultiAgentConstants.EVENT_METRICS + "\",\"promptTokens\":" + promptTokens + ",\"genTokens\":" + genTokens + ",\"tokens\":" + totalTokens + ",\"model\":\"" + model + "\"}"));
    }

    private void handleError(SseEmitter emitter, Throwable e) {
        e.printStackTrace();
        try {
            String errMsg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"").replace("\n", " ") : "Unknown error";
            emitter.send(SseEmitter.event().name("error").data("{\"type\":\"" + MultiAgentConstants.EVENT_ERROR + "\",\"content\":\"" + errMsg + "\"}"));
        } catch (Exception ignored) {}
        emitter.complete();
    }

    /**
     * Prepara el entorno para un nuevo workflow si el sistema está en reposo o finalizado.
     * Limpia el sistema de archivos y reinicia la máquina de estados enviando el evento START.
     * El evento START provoca la transición inicial definida en la configuración de la máquina.
     */
    private void prepareWorkflowEnvironment() {
        if (isStateMachineIdleOrFinished()) {
            // Limpieza quirúrgica del workspace físico
            forceCleanWorkspace(workspacePath);
            new File(workspacePath).mkdirs();

            // Reinicio de la máquina de estados si estaba en un estado final
            if (stateMachine.getState() != null && 
               (stateMachine.getState().getId() == AgentState.FINALIZADO || 
                stateMachine.getState().getId() == AgentState.HITL_CIERRE)) {
                stateMachine.stop();
            }
            
            stateMachine.start();
            
            /**
             * El método sendEvent() envía señales a la StateMachine.
             * Estas señales disparan las transiciones (transitions) configuradas, 
             * moviendo el sistema al siguiente estado lógico (ej. de IDLE a PO).
             */
            stateMachine.sendEvent(MessageBuilder.withPayload(AgentEvent.START).build());
        }
    }

    private boolean isStateMachineIdleOrFinished() {
        if (stateMachine.getState() == null) return true;
        AgentState state = stateMachine.getState().getId();
        return state == AgentState.IDLE || state == AgentState.FINALIZADO || state == AgentState.HITL_CIERRE;
    }

    /**
     * Limpieza recursiva del workspace. Asegura que los archivos bloqueados se marquen como escribibles.
     */
    private void forceCleanWorkspace(String pathStr) {
        Path path = Paths.get(pathStr);
        if (!Files.exists(path)) return;
        try {
            Files.walk(path)
                .sorted(java.util.Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        File file = p.toFile();
                        if (!file.canWrite()) {
                            file.setWritable(true);
                        }
                        Files.delete(p);
                    } catch (IOException e) {
                        System.err.println("No se pudo borrar: " + p + " - " + e.getMessage());
                    }
                });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Lee el contenido de un archivo generado en la carpeta de documentación.
     */
    private String readFileContent(String filename, String defaultMsg) {
        Path docsPath = Paths.get(workspacePath, "docs");
        Path filePath = docsPath.resolve(filename);
        if (Files.exists(filePath)) {
            try {
                return Files.readString(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return defaultMsg;
    }
}
