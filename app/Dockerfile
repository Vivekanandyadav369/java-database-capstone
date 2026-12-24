# Stage 1: Build the Spring Boot application
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /workspace

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests


# Stage 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder --chown=10001:10001 \
    /workspace/target/back-end-0.0.1-SNAPSHOT.jar \
    /app/app.jar

# Run as a non-root user
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
