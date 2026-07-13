
# --- Build stage ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml first so Maven's dependency layer caches independently of
# source changes - editing a .java file won't force a full re-download.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Runtime stage ---
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

COPY --from=build /app/target/quiz-socket-0.1.0.jar app.jar

# Cloud Run injects PORT at runtime; application.yml reads it via
# ${PORT:8080}, so no hardcoded EXPOSE value controls actual binding.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
