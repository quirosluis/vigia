# ---- Etapa 1: compilar ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -B -pl backend -am package -Dmaven.test.skip=true

# ---- Etapa 2: ejecutar (solo JRE, sin Maven ni código fuente) ----
FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home vigia
WORKDIR /app
COPY --from=build /src/backend/target/backend-*.jar app.jar
USER vigia
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]