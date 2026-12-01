# syntax=docker/dockerfile:1

# ---------- Stage 1: build the jar with Maven + JDK 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# The cache mount keeps ~/.m2 between builds, so dependencies are downloaded once, not every time.
# Tests are skipped here: run them with `./mvnw verify` on your machine or in CI.
# (The repository test needs Docker/Testcontainers, which isn't available inside `docker build`.)
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -DskipTests && cp target/*.jar app.jar

# ---------- Stage 2: slim runtime (JRE only: no Maven, no JDK, no sources) ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Don't run as root inside the container.
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/app.jar app.jar
USER spring
EXPOSE 8081
# Size the heap from the container's memory limit, not the host's.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
