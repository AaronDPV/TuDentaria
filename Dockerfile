# ==========================================
# STAGE 1: Compilar la aplicación Spring Boot
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copiar pom.xml y descargar dependencias en modo batch
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar código fuente y empaquetar JAR ejecutable
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==========================================
# STAGE 2: Imagen final para ejecución en nube (Render / Railway / Docker)
# ==========================================
FROM eclipse-temurin:17-jre
WORKDIR /app

# Crear directorios persistentes para subida de fotos de doctores y datos locales
RUN mkdir -p uploads data && chmod 777 uploads data

# Copiar el JAR generado desde la etapa de compilación
COPY --from=build /app/target/tudentaria-*.jar app.jar

# Exponer el puerto predeterminado (Render y Railway inyectan PORT dinámicamente)
EXPOSE 8080

# Variables de entorno optimizadas para contenedores cloud (incluso planes de 512 MB RAM)
ENV PORT=8080 \
    SPRING_JPA_SHOW_SQL=false \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC -Xss512k -Djava.net.preferIPv4Stack=true -Djava.security.egd=file:/dev/./urandom"

# Comando de inicio
ENTRYPOINT ["java", "-jar", "app.jar"]
