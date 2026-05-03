package com.springai.apps.openai.multiagent.tools;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.util.function.Function;

@Configuration
public class GitTools {

    public record GitCloneRequest(String repoUrl, String destPath) {}
    public record GitResponse(String status) {}

    @Bean
    @Description("Clona un repositorio git en el workspace indicado")
    public Function<GitCloneRequest, GitResponse> cloneRepository() {
        return request -> {
            try {
                java.io.File destDir = new java.io.File(request.destPath());
                // Asegurar que el padre existe
                if (destDir.getParentFile() != null && !destDir.getParentFile().exists()) {
                    destDir.getParentFile().mkdirs();
                }

                ProcessBuilder pb = new ProcessBuilder("git", "clone", request.repoUrl(), request.destPath());
                pb.inheritIO();
                Process p = pb.start();
                int exitCode = p.waitFor();
                
                if (exitCode == 0) {
                    return new GitResponse("Repositorio clonado exitosamente en " + request.destPath());
                } else {
                    return new GitResponse("Error al clonar el repositorio. Código de salida: " + exitCode + ". Asegúrate de que la URL sea correcta y tengas permisos.");
                }
            } catch (Exception e) {
                return new GitResponse("Error fatal durante la clonación: " + e.getMessage());
            }
        };
    }

    public record GitBranchRequest(String workspacePath, String branchName) {}

    @Bean
    @Description("Crea y se mueve a una nueva rama en el repositorio git local especificado")
    public Function<GitBranchRequest, GitResponse> createBranch() {
        return request -> {
            try {
                ProcessBuilder pb = new ProcessBuilder("git", "checkout", "-b", request.branchName());
                pb.directory(new java.io.File(request.workspacePath()));
                pb.inheritIO();
                Process p = pb.start();
                int exitCode = p.waitFor();
                if (exitCode == 0) {
                    return new GitResponse("Rama " + request.branchName() + " creada exitosamente en " + request.workspacePath());
                } else {
                    return new GitResponse("Error creando rama. Código de salida: " + exitCode);
                }
            } catch (Exception e) {
                return new GitResponse("Error ejecutando comando git: " + e.getMessage());
            }
        };
    }

    public record GitCommitRequest(String workspacePath, String commitMessage) {}

    @Bean
    @Description("Agrega los cambios al stage y realiza un commit en el repositorio git local especificado")
    public Function<GitCommitRequest, GitResponse> commitChanges() {
        return request -> {
            try {
                // git add .
                ProcessBuilder addPb = new ProcessBuilder("git", "add", ".");
                addPb.directory(new java.io.File(request.workspacePath()));
                addPb.inheritIO();
                Process addProcess = addPb.start();
                int addExitCode = addProcess.waitFor();
                if (addExitCode != 0) {
                    return new GitResponse("Error al ejecutar git add. Código de salida: " + addExitCode);
                }

                // git commit -m
                ProcessBuilder commitPb = new ProcessBuilder("git", "commit", "-m", request.commitMessage());
                commitPb.directory(new java.io.File(request.workspacePath()));
                commitPb.inheritIO();
                Process commitProcess = commitPb.start();
                int commitExitCode = commitProcess.waitFor();
                
                if (commitExitCode == 0) {
                    return new GitResponse("Commit exitoso con mensaje: " + request.commitMessage());
                } else if (commitExitCode == 1) {
                    return new GitResponse("No hay cambios para hacer commit.");
                } else {
                    return new GitResponse("Error ejecutando git commit. Código de salida: " + commitExitCode);
                }
            } catch (Exception e) {
                return new GitResponse("Error ejecutando comandos git: " + e.getMessage());
            }
        };
    }
}
