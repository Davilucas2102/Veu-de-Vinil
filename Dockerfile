
# Etapa 1: compilação
FROM maven:3.9.16-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml ./
COPY src src

RUN mvn -B -DskipTests package

# Etapa 2: execução
FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/quarkus-app/ ./

EXPOSE 8080

CMD ["java", "-jar", "quarkus-run.jar"]
