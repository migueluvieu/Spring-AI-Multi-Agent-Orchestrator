package com.springai.apps.openai.multiagent.tools;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Configuration
public class WorkspaceTools {

    public record WorkspaceRequest(String path) {}
    public record FileReadRequest(String filePath) {}
    public record WorkspaceResponse(String content) {}

    @Bean
    @Description("Lista la estructura de archivos y carpetas de un directorio dado para entender la arquitectura del proyecto")
    public Function<WorkspaceRequest, WorkspaceResponse> listProjectStructure() {
        return request -> {
            try {
                Path root = Paths.get(request.path());
                if (!Files.exists(root)) {
                    return new WorkspaceResponse("Error: El path especificado no existe: " + request.path());
                }

                StringBuilder sb = new StringBuilder();
                sb.append("Estructura de archivos en: ").append(request.path()).append("\n");
                
                try (Stream<Path> stream = Files.walk(root, 3)) { // Profundidad 3 para no saturar
                    List<String> files = stream
                            .filter(p -> !p.toString().contains(".git"))
                            .filter(p -> !p.toString().contains("target"))
                            .map(p -> root.relativize(p).toString())
                            .collect(Collectors.toList());
                    
                    for (String file : files) {
                        if (file.isEmpty()) continue;
                        sb.append("- ").append(file).append("\n");
                    }
                }
                return new WorkspaceResponse(sb.toString());
            } catch (Exception e) {
                return new WorkspaceResponse("Error listando archivos: " + e.getMessage());
            }
        };
    }

    @Bean
    @Description("Lee el contenido de un archivo específico (ej. una clase Java) para analizar su código")
    public Function<FileReadRequest, WorkspaceResponse> readFileContent() {
        return request -> {
            try {
                Path path = Paths.get(request.filePath());
                if (!Files.exists(path)) {
                    return new WorkspaceResponse("Error: El archivo no existe: " + request.filePath());
                }
                String content = Files.readString(path);
                return new WorkspaceResponse("Contenido de " + request.filePath() + ":\n\n" + content);
            } catch (IOException e) {
                return new WorkspaceResponse("Error leyendo archivo: " + e.getMessage());
            }
        };
    }

    public record FileWriteRequest(String filePath, String content) {}

    @Bean
    @Description("Escribe código fuente en un archivo físico en el repositorio (lo crea o lo sobrescribe)")
    public Function<FileWriteRequest, WorkspaceResponse> writeCodeToFile() {
        return request -> {
            try {
                Path path = Paths.get(request.filePath());
                Files.createDirectories(path.getParent());
                Files.writeString(path, request.content());
                return new WorkspaceResponse("Archivo escrito correctamente: " + request.filePath());
            } catch (IOException e) {
                return new WorkspaceResponse("Error escribiendo archivo: " + e.getMessage());
            }
        };
    }
}
