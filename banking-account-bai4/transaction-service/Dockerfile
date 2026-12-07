# Build the executable Spring Boot JAR inside Docker.
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package

# Run the application using only Java 17 JRE.
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S banking && adduser -S banking -G banking
COPY --from=builder /app/target/transaction-service.jar app.jar
USER banking
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
