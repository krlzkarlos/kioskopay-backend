# ===== Etapa 1: compilar el .jar con Maven =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ===== Etapa 2: imagen liviana solo con el JRE =====
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=America/Lima
RUN useradd -r -s /bin/false kiosco && mkdir -p /app/logs && chown -R kiosco /app
COPY --from=build /app/target/kioscopay-backend.jar app.jar
USER kiosco
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
