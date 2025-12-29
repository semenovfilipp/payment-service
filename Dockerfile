FROM maven:3.9.2-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src/main/assembly ./src/main/assembly
COPY src ./src



RUN mvn clean package -DskipTests

# --- Stage 3: Runtime ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/payment-service /app

ENTRYPOINT ["java", "-cp", "*:lib/*", "com.qeepl.PaymentServiceApplicationKt"]
