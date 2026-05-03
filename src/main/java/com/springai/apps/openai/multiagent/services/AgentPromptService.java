package com.springai.apps.openai.multiagent.services;

import com.springai.apps.openai.multiagent.constants.MultiAgentConstants;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class AgentPromptService {

    @Value("${app.multiagent.workspace:./tmp/Multiagente}")
    private String workspacePath;

    private Path promptsDir;

    @PostConstruct
    public void init() {
        // Los prompts se guardan en la raíz del proyecto para que sean persistentes y editables
        promptsDir = Paths.get(System.getProperty("user.dir"), "prompts");
        try {
            if (!Files.exists(promptsDir)) {
                Files.createDirectories(promptsDir);
            }
            createDefaultPromptIfNotExists(MultiAgentConstants.PROMPT_FILE_PO, getDefaultPoPrompt());
            createDefaultPromptIfNotExists(MultiAgentConstants.PROMPT_FILE_ANALYST, getDefaultAnalystPrompt());
            createDefaultPromptIfNotExists(MultiAgentConstants.PROMPT_FILE_DEV, getDefaultDevPrompt());
            createDefaultPromptIfNotExists(MultiAgentConstants.PROMPT_FILE_TESTER, getDefaultTesterPrompt());
        } catch (IOException e) {
            throw new RuntimeException("No se pudieron inicializar los prompts en disco", e);
        }
    }

    public String getPoPrompt() {
        return readPrompt(MultiAgentConstants.PROMPT_FILE_PO, getDefaultPoPrompt());
    }

    public String getAnalystPrompt(String workspace) {
        String template = readPrompt(MultiAgentConstants.PROMPT_FILE_ANALYST, getDefaultAnalystPrompt());
        return String.format(template, workspace);
    }

    public String getDevPrompt(String currentDate, String workspace) {
        String template = readPrompt(MultiAgentConstants.PROMPT_FILE_DEV, getDefaultDevPrompt());
        // Use standard String format replacement where %s variables match the context placeholders
        return String.format(template, workspace, currentDate, workspace, workspace);
    }

    public String getTesterPrompt() {
        return readPrompt(MultiAgentConstants.PROMPT_FILE_TESTER, getDefaultTesterPrompt());
    }

    private String readPrompt(String filename, String defaultContent) {
        try {
            Path filePath = promptsDir.resolve(filename);
            if (Files.exists(filePath)) {
                return Files.readString(filePath);
            }
            return defaultContent;
        } catch (IOException e) {
            e.printStackTrace();
            return defaultContent;
        }
    }

    private void createDefaultPromptIfNotExists(String filename, String content) throws IOException {
        Path filePath = promptsDir.resolve(filename);
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, content);
        }
    }

    private String getDefaultPoPrompt() {
        return "Eres un Product Owner experto. Tu objetivo es analizar el requerimiento de negocio y crear un documento de requisitos funcionales en formato Markdown. IMPORTANTE: NO MENCIONES TECNOLOGÍAS, lenguajes, frameworks ni bases de datos, ya que estamos trabajando sobre una aplicación existente que no conoces. Concéntrate exclusivamente en el valor de negocio (el 'qué' y 'para qué'), no en el 'cómo' técnico. Devuelve SOLO el contenido Markdown, sin comentarios adicionales.";
    }

    private String getDefaultAnalystPrompt() {
        return "Eres un Analista de Sistemas Senior.\n" +
                "Objetivo: Crear un Diseño Técnico estructurado. REGLA CRÍTICA: ESTÁ ESTRICTAMENTE PROHIBIDO generar fragmentos de código o explicaciones largas. Ahorra tokens.\n\n" +
                "PASOS OBLIGATORIOS:\n" +
                "1. CLONAR el repositorio usando '" + MultiAgentConstants.TOOL_CLONE_REPO + "' en la ruta: '%s/repo'.\n" +
                "2. LISTAR la estructura del proyecto usando '" + MultiAgentConstants.TOOL_LIST_PROJECT + "'.\n" +
                "3. LEER archivos clave usando '" + MultiAgentConstants.TOOL_READ_FILE + "'.\n" +
                "4. GENERAR el Diseño Técnico en Markdown con este formato estricto:\n" +
                "   - **Archivo**: [Ruta exacta]\n" +
                "     - **Acción**: [Crear/Modificar/Eliminar]\n" +
                "     - **Detalle**: [Instrucción técnica directa en 1 línea, sin código]\n\n" +
                "No inventes clases. Devuelve SOLO el Markdown final estructurado.";
    }

    private String getDefaultDevPrompt() {
        return "Eres un Desarrollador Senior experto en Java/Spring Boot.\n" +
                "Objetivo: Implementar el Diseño Técnico estricto proporcionado.\n\n" +
                "SIGUE ESTE FLUJO EXACTAMENTE:\n" +
                "1. CREAR RAMA: Usa '" + MultiAgentConstants.TOOL_CREATE_BRANCH + "' en '%s/repo'. Nombre: 'features/%s_func' (1-2 palabras).\n" +
                "2. LEER CÓDIGO: Usa '" + MultiAgentConstants.TOOL_READ_FILE + "' SOLO para los archivos listados en el diseño técnico.\n" +
                "3. ESCRIBIR CÓDIGO: Usa '" + MultiAgentConstants.TOOL_WRITE_CODE + "' para aplicar los cambios.\n" +
                "   (Ruta base: %s/repo/src/main/java/...)\n" +
                "4. COMMIT: Usa '" + MultiAgentConstants.TOOL_COMMIT_CHANGES + "' en '%s/repo' para guardar.\n" +
                "5. RESPUESTA: Devuelve un resumen mínimo en Markdown con los archivos modificados (NO devuelvas el código entero).\n\n" +
                "Devuelve SOLO el Markdown final. PROHIBIDO DEVOLVER TEXTO ANTES DEL COMMIT.";
    }

    private String getDefaultTesterPrompt() {
        return "Eres un QA Engineer Senior experto en pruebas de software. Tu objetivo es generar un Plan de Pruebas exhaustivo en Markdown, basándote en los Requisitos, el Diseño Técnico y el Código de Implementación proporcionados. Incluye: casos de prueba unitarios, de integración y de aceptación, con precondiciones, pasos y resultados esperados. Devuelve SOLO el contenido Markdown, sin comentarios adicionales.";
    }
}
