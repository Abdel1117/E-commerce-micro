# syntax=docker/dockerfile:1

# ---------- Stage 1: build the jar with Maven + JDK 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# Cache ~/.m2 between builds. Tests run with `./mvnw verify` outside Docker.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -DskipTests && cp target/*.jar app.jar

# ---------- Stage 2: slim runtime (JRE only) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/app.jar app.jar
USER spring
EXPOSE 8082
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
