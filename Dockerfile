# ─────────────────────────────────────────────────────────────────────────────
# Catsweeper — Dockerfile for Render deployment
#
# Multi-stage build:
#   1. Build the React frontend (Vite)
#   2. Build the Spring Boot backend JAR (bundles the frontend)
#   3. Slim runtime image — just JRE + the JAR
#
# Render auto-detects this Dockerfile when "Docker" is selected as the language.
# ─────────────────────────────────────────────────────────────────────────────

# ── Stage 1 — Builder (JDK + Maven + Node) ────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder

# Install Node.js 20 for the frontend build
RUN apt-get update && apt-get install -y curl && \
    curl -fsSL https://deb.nodesource.com/setup_20.x | bash - && \
    apt-get install -y nodejs && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY . .

# Build the React frontend
WORKDIR /app/frontend
RUN npm install --no-audit --no-fund && npm run build

# Make sure the build output lands in backend's static folder.
# Vite might output to ./dist (default) OR directly to backend's static
# folder (if vite.config.js was configured that way). Handle both:
RUN mkdir -p /app/backend/src/main/resources/static && \
    if [ -d "dist" ]; then \
      cp -r dist/. /app/backend/src/main/resources/static/; \
    fi

# Build the Spring Boot backend (bundles the static files)
WORKDIR /app/backend
RUN mvn -B package -DskipTests

# ── Stage 2 — Runtime (just JRE + JAR) ────────────────────────────────────────
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the fat JAR from the builder stage — wildcard avoids hard-coding the version
COPY --from=builder /app/backend/target/catsweeper-backend-*.jar app.jar

# Render sets a PORT env var (usually 10000). application.properties honors it
# via ${PORT:8080} — defaulting to 8080 locally, whatever Render provides in
# production.
EXPOSE 8080
CMD ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
