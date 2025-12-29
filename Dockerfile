# --- Stage 0: Build python-client ---
FROM gradle:8.7-jdk17 AS python-client-build
WORKDIR /client

COPY python-client ./python-client
COPY custom-templates ./custom-templates
COPY src/main/resources/python-spec ./python-spec

RUN cd python-client && \
    gradle clean publishToMavenLocal

# --- Stage 1: Build telegram-init-data ---
FROM maven:3.9.2-eclipse-temurin-17 AS telegram-build
WORKDIR /telegram

COPY telegram-init-data/pom.xml .
COPY telegram-init-data/src ./src

RUN mvn clean install -DskipTests

# --- Stage 2: Build act-core ---
FROM maven:3.9.2-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src/main/assembly ./src/main/assembly
COPY src ./src

# Копируем Maven локальный репозиторий из python-client-build
COPY --from=python-client-build /root/.m2 /root/.m2
# Копируем telegram-init-data из telegram-build
COPY --from=telegram-build /root/.m2 /root/.m2

RUN mvn clean package -DskipTests

# --- Stage 3: Runtime ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/act-core /app

ENTRYPOINT ["java", "-cp", "*:lib/*", "com.activarium.core.ActivariumApplicationKt"]
