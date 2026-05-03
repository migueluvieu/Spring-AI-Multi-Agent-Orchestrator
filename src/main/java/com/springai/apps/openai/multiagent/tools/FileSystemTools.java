package com.springai.apps.openai.multiagent.tools;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.function.Function;

@Configuration
public class FileSystemTools {

    public record DirectoryRequest(String path) {}
    public record DirectoryResponse(String status) {}

    @Bean
    @Description("Limpia o elimina todo el contenido de un directorio")
    public Function<DirectoryRequest, DirectoryResponse> clearDirectory() {
        return request -> {
            try {
                Path path = Paths.get(request.path());
                if (Files.exists(path)) {
                    Files.walk(path)
                        .sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try {
                                File file = p.toFile();
                                if (!file.canWrite()) file.setWritable(true);
                                Files.delete(p);
                            } catch (Exception e) {
                                System.err.println("Error borrando elemento: " + p + " - " + e.getMessage());
                            }
                        });
                }
                Files.createDirectories(path);
                return new DirectoryResponse("Directorio limpiado robustamente: " + request.path());
            } catch (Exception e) {
                return new DirectoryResponse("Error fatal limpiando directorio: " + e.getMessage());
            }
        };
    }
}
