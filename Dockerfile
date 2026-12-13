# 1. Build the React PWA
FROM node:22-alpine AS web
WORKDIR /web
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Build the Spring Boot jar with the PWA inside as static files
FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /api
# Maven Central answers busy shared build machines (GitHub runners, Render) with
# 429 Too Many Requests. Retry those downloads with a pause instead of failing the build.
ENV MAVEN_ARGS="-Daether.connector.http.retryHandler.count=8 -Daether.connector.http.retryHandler.interval=10000 -Daether.connector.http.retryHandler.serviceUnavailable=429,503"
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=web /web/dist ./src/main/resources/static
RUN mvn -B -q package -DskipTests

# 3. Run
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=api /api/target/onandon.jar app.jar
RUN mkdir -p /app/data
ENV PORT=8080 JAVA_OPTS="-Xmx300m"
EXPOSE 8080
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
