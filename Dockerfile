# Dockerfile para Spring Boot Application (Java 21)
FROM eclipse-temurin:21-jre-jammy

# Directorio de trabajo
WORKDIR /app

# Argumento para el JAR generado por Maven
ARG JAR_FILE=target/*.jar

# Copiar el ejecutable al contenedor
COPY ${JAR_FILE} app.jar

# Crear carpeta para el workspace multi-agente
RUN mkdir -p /app/tmp/Multiagente && chmod -R 777 /app/tmp

# Exponer el puerto por defecto de Spring Boot
EXPOSE 8080

# Comando de ejecución
ENTRYPOINT ["java", "-jar", "app.jar"]
