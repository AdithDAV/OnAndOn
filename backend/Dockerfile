# Build from the repository root so the shared exercise list is included:
#   docker build -f backend/Dockerfile .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY shared ./shared
COPY backend/pom.xml ./backend/pom.xml
RUN mvn -q -B -f backend/pom.xml dependency:go-offline
COPY backend/src ./backend/src
RUN mvn -q -B -f backend/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 app
COPY --from=build /src/backend/target/fittrack-backend-*.jar app.jar
USER app
# Render's free plan has 512 MB of memory.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
