package com.springai.apps.openai.multiagent.tools;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.function.Function;

@Configuration
public class MavenTools {

    public record MavenRequest(String workspacePath) {}
    public record MavenResponse(boolean success, String outputLog) {}

    @Bean
    @Description("Ejecuta 'mvn test' en el directorio especificado y devuelve el resultado de los tests JUnit")
    public Function<MavenRequest, MavenResponse> runMavenTest() {
        return request -> {
            StringBuilder output = new StringBuilder();
            boolean success = false;
            try {
                ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", "mvn test");
                builder.directory(new File(request.workspacePath()));
                builder.redirectErrorStream(true);
                
                Process process = builder.start();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
                
                int exitCode = process.waitFor();
                success = (exitCode == 0);
            } catch (Exception e) {
                return new MavenResponse(false, "Fallo al ejecutar proceso maven: " + e.getMessage());
            }
            return new MavenResponse(success, output.toString());
        };
    }
}
