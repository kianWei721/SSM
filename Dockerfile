FROM node:22-bookworm-slim AS frontend
WORKDIR /workspace/frontend
COPY frontend/package*.json ./
RUN if [ -f package-lock.json ]; then npm ci --no-audit --no-fund; else npm install --no-audit --no-fund; fi
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /workspace
COPY pom.xml ./
COPY src/ src/
COPY WebContent/ WebContent/
COPY --from=frontend /workspace/WebContent/app/ WebContent/app/
RUN mvn -B -ntp -Dmaven.test.skip=true clean package

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
    && groupadd --system estate && useradd --system --gid estate --home-dir /app estate \
    && mkdir -p /app/data && chown -R estate:estate /app
COPY --from=backend --chown=estate:estate /workspace/target/real-estate.war /app/real-estate.war
USER estate
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=4s --start-period=25s --retries=6 CMD curl -fsS http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/real-estate.war"]
