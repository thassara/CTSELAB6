FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

COPY . .
RUN mvn -pl inventory-service -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=builder /workspace/inventory-service/target/inventory-service-1.0.0.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
